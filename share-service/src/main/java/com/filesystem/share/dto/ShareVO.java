package com.filesystem.share.dto;

import com.filesystem.share.entity.ShareInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分享信息VO")
public class ShareVO {

    private Long id;
    private String shareCode;
    private String shareUrl;
    private Long fileId;
    private String fileName;
    private Long fileSize;
    private String fileSizeStr;
    private String extractCode;
    private LocalDateTime expireTime;
    private Integer viewCount;
    private Integer downloadCount;
    private Integer status;
    private LocalDateTime createTime;

    public static ShareVO fromEntity(ShareInfo entity) {
        return ShareVO.builder()
                .id(entity.getId())
                .shareCode(entity.getShareCode())
                .shareUrl(entity.getShareUrl())
                .fileId(entity.getFileId())
                .extractCode(entity.getExtractCode())
                .expireTime(entity.getExpireTime())
                .viewCount(entity.getViewCount())
                .downloadCount(entity.getDownloadCount())
                .status(entity.getStatus())
                .createTime(entity.getCreateTime())
                .build();
    }
}
