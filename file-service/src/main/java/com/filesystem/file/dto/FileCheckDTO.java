package com.filesystem.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文件检查响应（秒传/断点续传）")
public class FileCheckDTO {

    @Schema(description = "文件是否已存在（可秒传）")
    private Boolean exist;

    @Schema(description = "文件ID（秒传成功时返回）")
    private Long fileId;

    @Schema(description = "已上传的分片索引列表（断点续传）")
    private List<Integer> uploadedChunks;
}
