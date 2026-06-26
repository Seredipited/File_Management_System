package com.filesystem.common.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 文件工具类
 */
public class FileUtils {

    /** 文本文件后缀 */
    public static final Set<String> TEXT_SUFFIX = new HashSet<>(Arrays.asList(
            "txt", "md", "json", "xml", "html", "css", "js", "java", "py", "c", "cpp",
            "sql", "yaml", "yml", "properties", "log"
    ));

    /** 图片文件后缀 */
    public static final Set<String> IMAGE_SUFFIX = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico", "tiff"
    ));

    /** 视频文件后缀 */
    public static final Set<String> VIDEO_SUFFIX = new HashSet<>(Arrays.asList(
            "mp4", "avi", "mkv", "mov", "wmv", "flv", "webm", "m4v", "3gp"
    ));

    /** 音频文件后缀 */
    public static final Set<String> AUDIO_SUFFIX = new HashSet<>(Arrays.asList(
            "mp3", "wav", "flac", "aac", "ogg", "wma", "m4a"
    ));

    /** Office文档后缀 */
    public static final Set<String> OFFICE_SUFFIX = new HashSet<>(Arrays.asList(
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "pdf"
    ));

    /**
     * 获取文件后缀
     */
    public static String getSuffix(String fileName) {
        if (fileName == null) return "";
        int idx = fileName.lastIndexOf('.');
        if (idx == -1) return "";
        return fileName.substring(idx + 1).toLowerCase();
    }

    /**
     * 获取文件类型分类
     */
    public static String getFileType(String suffix) {
        if (TEXT_SUFFIX.contains(suffix)) return "text";
        if (IMAGE_SUFFIX.contains(suffix)) return "image";
        if (VIDEO_SUFFIX.contains(suffix)) return "video";
        if (AUDIO_SUFFIX.contains(suffix)) return "audio";
        if (OFFICE_SUFFIX.contains(suffix)) return "office";
        return "other";
    }

    /**
     * 格式化文件大小
     */
    public static String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }

    /**
     * 游客上传限制: 500MB
     */
    public static final long GUEST_UPLOAD_LIMIT = 500L * 1024 * 1024;

    /**
     * 登录用户上传限制: 5GB
     */
    public static final long USER_UPLOAD_LIMIT = 5L * 1024 * 1024 * 1024;
}
