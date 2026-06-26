package com.filesystem.admin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_file")
public class FileInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileKey;
    private Long userId;
    private Long parentId;
    private String fileName;
    private String fileType;
    private String suffix;
    private Long fileSize;
    private String md5;
    private String category;
    private String storagePath;
    private Integer isDeleted;
    private LocalDateTime recycleTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
