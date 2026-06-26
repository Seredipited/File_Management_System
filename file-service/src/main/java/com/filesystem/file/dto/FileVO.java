package com.filesystem.file.dto;

import com.filesystem.file.entity.FileInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文件信息VO")
public class FileVO {

    private Long id;
    private String fileKey;
    private Long parentId;
    private String fileName;
    private String fileType;
    private String suffix;
    private Long fileSize;
    private String fileSizeStr;
    private String md5;
    private String category;
    private String previewUrl;
    private String downloadUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<FileVO> children;

    public static FileVO fromEntity(FileInfo entity) {
        return FileVO.builder()
                .id(entity.getId())
                .fileKey(entity.getFileKey())
                .parentId(entity.getParentId())
                .fileName(entity.getFileName())
                .fileType(entity.getFileType())
                .suffix(entity.getSuffix())
                .fileSize(entity.getFileSize())
                .fileSizeStr(formatSize(entity.getFileSize()))
                .md5(entity.getMd5())
                .category(entity.getCategory())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }

    private static String formatSize(Long size) {
        if (size == null) return "";
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }
}
