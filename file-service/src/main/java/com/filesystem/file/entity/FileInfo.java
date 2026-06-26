package com.filesystem.file.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_file")
public class FileInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文件唯一标识 */
    private String fileKey;

    /** 用户ID */
    private Long userId;

    /** 父目录ID，0表示根目录 */
    private Long parentId;

    /** 文件名 */
    private String fileName;

    /** 文件类型: folder-文件夹, file-文件 */
    private String fileType;

    /** 文件后缀 */
    private String suffix;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文件MD5 */
    private String md5;

    /** 文件分类: text, image, video, audio, office, other */
    private String category;

    /** MinIO存储路径 */
    private String storagePath;

    /** 是否删除: 0-正常, 1-回收站, 2-彻底删除 */
    private Integer isDeleted;

    /** 回收站删除时间（30天后自动清除） */
    private LocalDateTime recycleTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
