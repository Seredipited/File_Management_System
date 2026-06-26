package com.filesystem.common.result;

/**
 * 响应状态码枚举
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    PARAM_ERROR(400, "参数错误"),
    USER_NOT_FOUND(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    USER_EXIST(1003, "用户已存在"),
    FILE_NOT_FOUND(2001, "文件不存在"),
    FILE_UPLOAD_ERROR(2002, "文件上传失败"),
    FILE_SIZE_EXCEED(2003, "文件大小超出限制"),
    FILE_TYPE_NOT_SUPPORT(2004, "文件类型不支持"),
    FILE_EXIST(2005, "文件已存在（秒传成功）"),
    SHARE_EXPIRED(3001, "分享已过期"),
    SHARE_NOT_FOUND(3002, "分享不存在"),
    SPACE_NOT_ENOUGH(4001, "存储空间不足"),
    RECYCLE_NOT_FOUND(4002, "回收站文件不存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
