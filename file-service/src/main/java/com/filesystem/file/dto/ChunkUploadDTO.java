package com.filesystem.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "分片上传请求")
public class ChunkUploadDTO {

    @NotBlank(message = "文件MD5不能为空")
    @Schema(description = "文件MD5")
    private String md5;

    @NotNull(message = "分片索引不能为空")
    @Schema(description = "当前分片索引（从0开始）")
    private Integer chunkIndex;

    @NotNull(message = "总分片数不能为空")
    @Schema(description = "总分片数")
    private Integer totalChunks;

    @NotBlank(message = "文件名不能为空")
    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "父目录ID")
    private Long parentId;
}
