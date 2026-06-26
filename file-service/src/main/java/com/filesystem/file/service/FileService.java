package com.filesystem.file.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.filesystem.common.constant.RedisKey;
import com.filesystem.common.exception.BusinessException;
import com.filesystem.common.result.ResultCode;
import com.filesystem.common.utils.FileUtils;
import com.filesystem.file.config.MinioConfig;
import com.filesystem.file.dto.FileCheckDTO;
import com.filesystem.file.dto.FileVO;
import com.filesystem.file.entity.FileInfo;
import com.filesystem.file.mapper.FileInfoMapper;
import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileService {

    private final FileInfoMapper fileInfoMapper;
    private final MinioClient minioClient;
    private final MinioConfig minioConfig;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;

    /** 分片大小: 5MB */
    private static final long CHUNK_SIZE = 5 * 1024 * 1024;
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + File.separator + "chunks";

    /**
     * 检查文件MD5（秒传 / 断点续传）
     */
    public FileCheckDTO checkFile(String md5, String fileName, Long userId) {
        try {
            // 检查是否已存在相同MD5的文件（秒传）
            // 使用 last 添加 LIMIT 1 避免全表扫描，使用参数化方式更安全
            LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<FileInfo>()
                    .eq(FileInfo::getMd5, md5)
                    .eq(FileInfo::getIsDeleted, 0);
            wrapper.last("LIMIT 1");
            FileInfo existFile = fileInfoMapper.selectOne(wrapper);

            if (existFile != null) {
                // 秒传：直接复制文件记录
                return FileCheckDTO.builder()
                        .exist(true)
                        .fileId(existFile.getId())
                        .build();
            }

            // 检查分片上传进度（断点续传）
            String chunkKey = RedisKey.CHUNK_UPLOAD + md5;
            List<Integer> uploadedChunks = new ArrayList<>();
            try {
                List<Object> list = redisTemplate.opsForList().range(chunkKey, 0, -1);
                if (list != null && !list.isEmpty()) {
                    uploadedChunks = list.stream()
                            .map(o -> {
                                try {
                                    return Integer.parseInt(String.valueOf(o));
                                } catch (NumberFormatException ex) {
                                    log.warn("分片索引格式错误: value={}, md5={}", o, md5);
                                    return null;
                                }
                            })
                            .filter(java.util.Objects::nonNull)
                            .collect(Collectors.toList());
                }
            } catch (Exception e) {
                log.warn("读取Redis分片进度失败: md5={}, error={}", md5, e.getMessage());
            }

            // 兜底：Redis不可用时，从磁盘分片文件恢复进度
            if (uploadedChunks.isEmpty()) {
                try {
                    Path chunkDir = Paths.get(TEMP_DIR, md5);
                    if (Files.exists(chunkDir)) {
                        File[] chunkFiles = chunkDir.toFile().listFiles(f -> f.getName().matches("\\d+"));
                        if (chunkFiles != null && chunkFiles.length > 0) {
                            uploadedChunks = Arrays.stream(chunkFiles)
                                    .map(f -> {
                                        try {
                                            return Integer.parseInt(f.getName());
                                        } catch (NumberFormatException ex) {
                                            return null;
                                        }
                                    })
                                    .filter(java.util.Objects::nonNull)
                                    .collect(Collectors.toList());
                            log.info("Redis不可用，从磁盘恢复分片进度: md5={}, chunks={}", md5, uploadedChunks);
                            // 尝试回补 Redis 记录
                            try {
                                for (Integer idx : uploadedChunks) {
                                    redisTemplate.opsForList().rightPush(chunkKey, idx);
                                }
                                redisTemplate.expire(chunkKey, 24, TimeUnit.HOURS);
                            } catch (Exception ignored) {}
                        }
                    }
                } catch (Exception e) {
                    log.warn("从磁盘恢复分片进度失败: md5={}, error={}", md5, e.getMessage());
                }
            }

            return FileCheckDTO.builder()
                    .exist(false)
                    .uploadedChunks(uploadedChunks)
                    .build();
        } catch (Exception e) {
            log.error("检查文件MD5失败: md5={}, fileName={}, userId={}", md5, fileName, userId, e);
            // 返回不存在，让前端走正常上传流程
            return FileCheckDTO.builder()
                    .exist(false)
                    .uploadedChunks(new ArrayList<>())
                    .build();
        }
    }

    /**
     * 分片上传
     */
    public String uploadChunk(MultipartFile file, String md5, Integer chunkIndex, Integer totalChunks) {
        try {
            // 创建临时目录
            Path chunkDir = Paths.get(TEMP_DIR, md5);
            Files.createDirectories(chunkDir);

            // 保存分片到临时目录
            Path chunkPath = chunkDir.resolve(String.valueOf(chunkIndex));
            file.transferTo(chunkPath.toFile());

            // 记录已上传的分片（Redis可能不可用，降级处理）
            String chunkKey = RedisKey.CHUNK_UPLOAD + md5;
            try {
                redisTemplate.opsForList().rightPush(chunkKey, chunkIndex);
                redisTemplate.expire(chunkKey, 24, TimeUnit.HOURS);
            } catch (Exception e) {
                log.warn("Redis记录分片失败（非致命）: chunk={}, md5={}, error={}", chunkIndex, md5, e.getMessage());
            }

            // 检查是否所有分片都已上传
            try {
                Long uploadedCount = redisTemplate.opsForList().size(chunkKey);
                if (uploadedCount != null && uploadedCount.intValue() >= totalChunks) {
                    return "MERGE_READY";
                }
            } catch (Exception e) {
                log.warn("Redis检查分片数量失败（非致命）: md5={}, error={}", md5, e.getMessage());
            }
            return "CHUNK_OK";
        } catch (IOException e) {
            log.error("分片上传失败: chunk={}, md5={}", chunkIndex, md5, e);
            throw new BusinessException("分片上传失败: " + e.getMessage());
        }
    }

    /**
     * 合并分片并上传到MinIO
     */
    public FileVO mergeChunks(String md5, String fileName, Long userId, Long parentId) throws Exception {
        Path chunkDir = Paths.get(TEMP_DIR, md5);
        String suffix = FileUtils.getSuffix(fileName);
        String fileKey = IdUtil.fastSimpleUUID() + "." + suffix;
        Path mergedPath = chunkDir.resolve("merged" + (suffix.isEmpty() ? "" : "." + suffix));

        // 使用分布式锁防止并发合并（Redisson不可用时降级为无锁模式）
        RLock lock = null;
        boolean locked = false;
        try {
            lock = redissonClient.getLock("merge:" + md5);
            locked = lock.tryLock(5, 30, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("获取分布式锁失败（非致命，降级为无锁模式）: md5={}, error={}", md5, e.getMessage());
        }

        try {
            // 合并分片
            try (FileOutputStream fos = new FileOutputStream(mergedPath.toFile());
                 BufferedOutputStream bos = new BufferedOutputStream(fos)) {
                File[] chunks = chunkDir.toFile().listFiles(f -> f.getName().matches("\\d+"));
                if (chunks != null) {
                    Arrays.sort(chunks, Comparator.comparingInt(f -> Integer.parseInt(f.getName())));
                    for (File chunk : chunks) {
                        Files.copy(chunk.toPath(), bos);
                    }
                }
            }

            // 上传到MinIO
            long fileSize = mergedPath.toFile().length();
            String objectName = userId + "/" + fileKey;

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(objectName)
                    .stream(new FileInputStream(mergedPath.toFile()), fileSize, -1)
                    .contentType(getContentType(suffix))
                    .build());

            // 计算文件MD5
            String fileMd5 = cn.hutool.crypto.digest.DigestUtil.md5Hex(mergedPath.toFile());

            // 保存文件信息
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileKey(fileKey);
            fileInfo.setUserId(userId);
            fileInfo.setParentId(parentId != null ? parentId : 0L);
            fileInfo.setFileName(fileName);
            fileInfo.setFileType("file");
            fileInfo.setSuffix(suffix);
            fileInfo.setFileSize(fileSize);
            fileInfo.setMd5(fileMd5);
            fileInfo.setCategory(FileUtils.getFileType(suffix));
            fileInfo.setStoragePath(objectName);
            fileInfo.setIsDeleted(0);

            fileInfoMapper.insert(fileInfo);

            // 缓存MD5用于秒传（Redis不可用时非致命）
            try {
                redisTemplate.opsForValue().set(RedisKey.FILE_MD5 + fileMd5, objectName, 30, TimeUnit.DAYS);
            } catch (Exception e) {
                log.warn("缓存MD5失败（非致命）: md5={}, error={}", fileMd5, e.getMessage());
            }

            // 清理临时文件和Redis
            cleanupChunks(md5, chunkDir);

            return FileVO.fromEntity(fileInfo);
        } catch (Exception e) {
            log.error("合并文件失败: md5={}, fileName={}", md5, fileName, e);
            throw new BusinessException("合并文件失败: " + e.getMessage());
        } finally {
            if (locked && lock != null && lock.isHeldByCurrentThread()) {
                try { lock.unlock(); } catch (Exception ignored) {}
            }
        }
    }

    /**
     * 秒传：利用已有MD5复制文件记录
     */
    public FileVO instantUpload(String md5, String fileName, Long userId, Long parentId) {
        FileInfo existFile = fileInfoMapper.selectOne(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getMd5, md5)
                .eq(FileInfo::getIsDeleted, 0)
                .last("LIMIT 1"));

        if (existFile == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }

        String suffix = FileUtils.getSuffix(fileName);
        String fileKey = IdUtil.fastSimpleUUID() + "." + suffix;

        FileInfo fileInfo = new FileInfo();
        fileInfo.setFileKey(fileKey);
        fileInfo.setUserId(userId);
        fileInfo.setParentId(parentId != null ? parentId : 0L);
        fileInfo.setFileName(fileName);
        fileInfo.setFileType("file");
        fileInfo.setSuffix(suffix);
        fileInfo.setFileSize(existFile.getFileSize());
        fileInfo.setMd5(md5);
        fileInfo.setCategory(existFile.getCategory());
        fileInfo.setStoragePath(existFile.getStoragePath());
        fileInfo.setIsDeleted(0);

        fileInfoMapper.insert(fileInfo);
        return FileVO.fromEntity(fileInfo);
    }

    /**
     * 创建文件夹
     */
    public FileVO createFolder(String folderName, Long userId, Long parentId) {
        FileInfo folder = new FileInfo();
        folder.setFileKey(IdUtil.fastSimpleUUID());
        folder.setUserId(userId);
        folder.setParentId(parentId != null ? parentId : 0L);
        folder.setFileName(folderName);
        folder.setFileType("folder");
        folder.setIsDeleted(0);

        fileInfoMapper.insert(folder);
        return FileVO.fromEntity(folder);
    }

    /**
     * 获取文件列表
     */
    public List<FileVO> listFiles(Long userId, Long parentId) {
        List<FileInfo> files = fileInfoMapper.selectList(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getUserId, userId)
                .eq(FileInfo::getParentId, parentId != null ? parentId : 0L)
                .eq(FileInfo::getIsDeleted, 0)
                .orderByDesc(FileInfo::getFileType)
                .orderByDesc(FileInfo::getCreateTime));

        return files.stream().map(f -> {
            FileVO vo = FileVO.fromEntity(f);
            if ("file".equals(f.getFileType())) {
                vo.setPreviewUrl("/file/preview/" + f.getId());
                vo.setDownloadUrl("/file/download/" + f.getId());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 获取文件夹树（用于移动文件时选择目标文件夹）
     */
    public List<FileVO> getFolderTree(Long userId) {
        // 获取用户所有文件夹
        List<FileInfo> allFolders = fileInfoMapper.selectList(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getUserId, userId)
                .eq(FileInfo::getFileType, "folder")
                .eq(FileInfo::getIsDeleted, 0)
                .orderByAsc(FileInfo::getCreateTime));

        List<FileVO> allFolderVos = allFolders.stream()
                .map(FileVO::fromEntity)
                .collect(Collectors.toList());

        // 构建树：从根节点（parentId=0）开始递归
        return buildTree(allFolderVos, 0L);
    }

    private List<FileVO> buildTree(List<FileVO> allFolders, Long parentId) {
        List<FileVO> result = new ArrayList<>();
        for (FileVO vo : allFolders) {
            Long voParentId = vo.getParentId() != null ? vo.getParentId() : 0L;
            if (voParentId.equals(parentId)) {
                List<FileVO> children = buildTree(allFolders, vo.getId());
                vo.setChildren(children.isEmpty() ? null : children);
                result.add(vo);
            }
        }
        return result;
    }

    /**
     * 重命名文件
     */
    public void renameFile(Long fileId, String newName, Long userId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        file.setFileName(newName);
        fileInfoMapper.updateById(file);
    }

    /**
     * 移动文件
     */
    public void moveFile(Long fileId, Long targetParentId, Long userId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        file.setParentId(targetParentId);
        fileInfoMapper.updateById(file);
    }

    /**
     * 删除文件到回收站
     */
    public void deleteToRecycle(Long fileId, Long userId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        file.setIsDeleted(1);
        file.setRecycleTime(LocalDateTime.now());
        fileInfoMapper.updateById(file);
    }

    /**
     * 回收站列表
     */
    public List<FileVO> listRecycle(Long userId) {
        List<FileInfo> files = fileInfoMapper.selectList(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getUserId, userId)
                .eq(FileInfo::getIsDeleted, 1)
                .orderByDesc(FileInfo::getRecycleTime));

        return files.stream().map(FileVO::fromEntity).collect(Collectors.toList());
    }

    /**
     * 还原文件
     */
    public void restoreFile(Long fileId, Long userId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.RECYCLE_NOT_FOUND);
        }
        file.setIsDeleted(0);
        file.setRecycleTime(null);
        fileInfoMapper.updateById(file);
    }

    /**
     * 彻底删除
     */
    public void permanentDelete(Long fileId, Long userId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null || !file.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        file.setIsDeleted(2);
        fileInfoMapper.updateById(file);
    }

    /**
     * 获取文件预览URL
     */
    public String getPreviewUrl(Long fileId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(file.getStoragePath())
                    .method(Method.GET)
                    .expiry(1, TimeUnit.HOURS)
                    .build());
        } catch (Exception e) {
            throw new BusinessException("获取预览链接失败");
        }
    }

    /**
     * 获取下载URL
     */
    public String getDownloadUrl(Long fileId) {
        FileInfo file = fileInfoMapper.selectById(fileId);
        if (file == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(file.getStoragePath())
                    .method(Method.GET)
                    .expiry(30, TimeUnit.MINUTES)
                    .build());
        } catch (Exception e) {
            throw new BusinessException("获取下载链接失败");
        }
    }

    /**
     * 获取用户已用空间
     */
    public Long getUserUsedSpace(Long userId) {
        List<FileInfo> files = fileInfoMapper.selectList(new LambdaQueryWrapper<FileInfo>()
                .eq(FileInfo::getUserId, userId)
                .eq(FileInfo::getFileType, "file")
                .eq(FileInfo::getIsDeleted, 0));
        return files.stream().mapToLong(FileInfo::getFileSize).sum();
    }

    private void cleanupChunks(String md5, Path chunkDir) throws IOException {
        try {
            redisTemplate.delete(RedisKey.CHUNK_UPLOAD + md5);
        } catch (Exception e) {
            log.warn("清理Redis分片记录失败（非致命）: md5={}, error={}", md5, e.getMessage());
        }
        if (Files.exists(chunkDir)) {
            Files.walk(chunkDir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try { Files.delete(p); } catch (IOException ignored) {}
                    });
        }
    }

    /**
     * 获取文件信息
     */
    public FileInfo getFileInfo(Long fileId) {
        return fileInfoMapper.selectById(fileId);
    }

    /**
     * 获取文件流（从 MinIO）
     */
    public InputStream getFileStream(String storagePath) throws Exception {
        return minioClient.getObject(GetObjectArgs.builder()
                .bucket(minioConfig.getBucketName())
                .object(storagePath)
                .build());
    }

    /**
     * 获取文件 Content-Type
     */
    public String getContentType(String suffix) {
        Map<String, String> map = new HashMap<>();
        map.put("jpg", "image/jpeg");
        map.put("jpeg", "image/jpeg");
        map.put("png", "image/png");
        map.put("gif", "image/gif");
        map.put("webp", "image/webp");
        map.put("svg", "image/svg+xml");
        map.put("bmp", "image/bmp");
        map.put("ico", "image/x-icon");
        map.put("mp4", "video/mp4");
        map.put("webm", "video/webm");
        map.put("avi", "video/x-msvideo");
        map.put("mov", "video/quicktime");
        map.put("mp3", "audio/mpeg");
        map.put("wav", "audio/wav");
        map.put("ogg", "audio/ogg");
        map.put("flac", "audio/flac");
        map.put("pdf", "application/pdf");
        map.put("doc", "application/msword");
        map.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        map.put("xls", "application/vnd.ms-excel");
        map.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        map.put("ppt", "application/vnd.ms-powerpoint");
        map.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        map.put("txt", "text/plain");
        map.put("md", "text/markdown");
        map.put("json", "application/json");
        map.put("xml", "application/xml");
        map.put("html", "text/html");
        map.put("css", "text/css");
        map.put("js", "application/javascript");
        return map.getOrDefault(suffix, "application/octet-stream");
    }
}
