package com.filesystem.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_share")
public class ShareInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分享码 */
    private String shareCode;

    /** 分享链接 */
    private String shareUrl;

    /** 文件ID */
    private Long fileId;

    /** 分享者用户ID */
    private Long userId;

    /** 提取码 */
    private String extractCode;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 浏览次数 */
    private Integer viewCount;

    /** 下载次数 */
    private Integer downloadCount;

    /** 状态: 1-有效, 0-已取消 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
