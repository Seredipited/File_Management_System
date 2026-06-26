package com.filesystem.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码（加密） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像 */
    private String avatar;

    /** 角色: USER-普通用户, ADMIN-管理员 */
    private String role;

    /** 用户状态: 0-禁用, 1-正常 */
    private Integer status;

    /** 总存储空间（字节）默认5GB */
    private Long totalSpace;

    /** 已用存储空间（字节） */
    private Long usedSpace;

    /** 第三方登录类型: wechat, qq, github */
    private String thirdPartyType;

    /** 第三方登录openId */
    private String thirdPartyOpenId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
