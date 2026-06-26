package com.filesystem.common.constant;

/**
 * Redis Key 常量
 */
public class RedisKey {

    /** 用户登录token前缀 */
    public static final String USER_TOKEN = "user:token:";

    /** 用户空间使用量 */
    public static final String USER_SPACE_USED = "user:space:used:";

    /** 文件MD5缓存（秒传用） */
    public static final String FILE_MD5 = "file:md5:";

    /** 分片上传进度 */
    public static final String CHUNK_UPLOAD = "chunk:upload:";

    /** 分享链接缓存 */
    public static final String SHARE_LINK = "share:link:";

    /** 验证码前缀 */
    public static final String VERIFY_CODE = "verify:code:";

    /** 第三方登录state */
    public static final String OAUTH_STATE = "oauth:state:";
}
