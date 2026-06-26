package com.filesystem.file.controller;

import com.filesystem.common.result.R;
import com.filesystem.file.dto.FileCheckDTO;
import com.filesystem.file.dto.FileVO;
import com.filesystem.file.entity.FileInfo;
import com.filesystem.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "文件服务", description = "文件上传、分片上传、秒传、预览、下载、回收站等")
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Slf4j
public class FileController {

    private final FileService fileService;

    @Operation(summary = "检查文件MD5（秒传/断点续传）")
    @GetMapping("/check")
    public R<FileCheckDTO> checkFile(
            @RequestParam String md5,
            @RequestParam String fileName,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            return R.ok(fileService.checkFile(md5, fileName, userId));
        } catch (Exception e) {
            log.error("checkFile接口异常: md5={}, fileName={}", md5, fileName, e);
            // 降级：返回不存在，让前端走正常上传流程
            return R.ok(FileCheckDTO.builder()
                    .exist(false)
                    .uploadedChunks(new ArrayList<>())
                    .build());
        }
    }

    @Operation(summary = "分片上传")
    @PostMapping(value = "/chunk-upload", consumes = "multipart/form-data")
    public R<String> chunkUpload(
            @RequestPart("file") MultipartFile file,
            @RequestParam("md5") String md5,
            @RequestParam("chunkIndex") Integer chunkIndex,
            @RequestParam("totalChunks") Integer totalChunks,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            return R.ok(fileService.uploadChunk(file, md5, chunkIndex, totalChunks));
        } catch (Exception e) {
            log.error("chunkUpload接口异常: md5={}, chunkIndex={}", md5, chunkIndex, e);
            return R.fail("分片上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "合并分片")
    @PostMapping("/merge-chunks")
    public R<FileVO> mergeChunks(
            @RequestParam String md5,
            @RequestParam String fileName,
            @RequestParam(required = false) Long parentId,
            HttpServletRequest request) {
        try {
            Long userId = getUserId(request);
            return R.ok(fileService.mergeChunks(md5, fileName, userId, parentId));
        } catch (Exception e) {
            log.error("mergeChunks接口异常: md5={}, fileName={}", md5, fileName, e);
            return R.fail("合并文件失败: " + e.getMessage());
        }
    }

    @Operation(summary = "秒传")
    @PostMapping("/instant-upload")
    public R<FileVO> instantUpload(
            @RequestParam String md5,
            @RequestParam String fileName,
            @RequestParam(required = false) Long parentId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        return R.ok(fileService.instantUpload(md5, fileName, userId, parentId));
    }

    @Operation(summary = "创建文件夹")
    @PostMapping("/folder/create")
    public R<FileVO> createFolder(
            @RequestParam String folderName,
            @RequestParam(required = false) Long parentId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        return R.ok(fileService.createFolder(folderName, userId, parentId));
    }

    @Operation(summary = "获取文件列表")
    @GetMapping("/list")
    public R<List<FileVO>> listFiles(
            @RequestParam(required = false) Long parentId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        return R.ok(fileService.listFiles(userId, parentId));
    }

    @Operation(summary = "获取文件夹树（移动文件时选择目标）")
    @GetMapping("/folder-tree")
    public R<List<FileVO>> getFolderTree(HttpServletRequest request) {
        Long userId = getUserId(request);
        return R.ok(fileService.getFolderTree(userId));
    }

    @Operation(summary = "重命名文件")
    @PutMapping("/rename/{fileId}")
    public R<Void> renameFile(
            @PathVariable Long fileId,
            @RequestParam String newName,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        fileService.renameFile(fileId, newName, userId);
        return R.ok();
    }

    @Operation(summary = "移动文件")
    @PutMapping("/move/{fileId}")
    public R<Void> moveFile(
            @PathVariable Long fileId,
            @RequestParam Long targetParentId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        fileService.moveFile(fileId, targetParentId, userId);
        return R.ok();
    }

    @Operation(summary = "删除文件到回收站")
    @DeleteMapping("/delete/{fileId}")
    public R<Void> deleteFile(
            @PathVariable Long fileId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        fileService.deleteToRecycle(fileId, userId);
        return R.ok();
    }

    @Operation(summary = "回收站列表")
    @GetMapping("/recycle/list")
    public R<List<FileVO>> recycleList(HttpServletRequest request) {
        Long userId = getUserId(request);
        return R.ok(fileService.listRecycle(userId));
    }

    @Operation(summary = "还原文件")
    @PutMapping("/recycle/restore/{fileId}")
    public R<Void> restoreFile(
            @PathVariable Long fileId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        fileService.restoreFile(fileId, userId);
        return R.ok();
    }

    @Operation(summary = "彻底删除")
    @DeleteMapping("/recycle/permanent/{fileId}")
    public R<Void> permanentDelete(
            @PathVariable Long fileId,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        fileService.permanentDelete(fileId, userId);
        return R.ok();
    }

    @Operation(summary = "获取预览URL")
    @GetMapping("/preview/{fileId}")
    public R<String> preview(
            @PathVariable Long fileId,
            HttpServletRequest request) {
        return R.ok(fileService.getPreviewUrl(fileId));
    }

    @Operation(summary = "获取下载URL")
    @GetMapping("/download/{fileId}")
    public R<String> download(
            @PathVariable Long fileId,
            HttpServletRequest request) {
        return R.ok(fileService.getDownloadUrl(fileId));
    }

    @Operation(summary = "文件流（代理访问MinIO，支持在线预览Office/PDF等）")
    @GetMapping("/stream/{fileId}")
    public void streamFile(
            @PathVariable Long fileId,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            FileInfo file = fileService.getFileInfo(fileId);
            if (file == null) {
                response.setStatus(404);
                response.getWriter().write("File not found");
                return;
            }

            String fileName = file.getFileName();
            String suffix = (fileName != null && fileName.contains(".")) 
                    ? fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase() : "";
            String contentType = fileService.getContentType(suffix);

            response.setContentType(contentType);
            // inline 让浏览器尝试预览而非下载
            String encodedName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "inline; filename=\"" + encodedName + "\"");
            response.setHeader("Content-Length", String.valueOf(file.getFileSize()));

            try (InputStream inputStream = fileService.getFileStream(file.getStoragePath());
                 OutputStream outputStream = response.getOutputStream()) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
        } catch (Exception e) {
            log.error("文件流读取失败: fileId={}", fileId, e);
            try {
                response.setStatus(500);
                response.getWriter().write("Stream error: " + e.getMessage());
            } catch (IOException ignored) {}
        }
    }

    private Long getUserId(HttpServletRequest request) {
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null || "0".equals(userIdHeader) || userIdHeader.isEmpty()) {
            return 0L; // 游客
        }
        try {
            return Long.parseLong(userIdHeader);
        } catch (NumberFormatException e) {
            log.warn("X-User-Id 格式异常: {}", userIdHeader);
            return 0L; // 降级为游客
        }
    }
}
