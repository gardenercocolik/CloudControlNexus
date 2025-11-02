package com.cloudcontrol.nexus.common.constant;

/**
 * 系统常量类
 *
 * @author CloudControl
 */
public class Constants {

    // HTTP状态码
    public static final int SUCCESS_CODE = 200;
    public static final int BAD_REQUEST_CODE = 400;
    public static final int UNAUTHORIZED_CODE = 401;
    public static final int FORBIDDEN_CODE = 403;
    public static final int NOT_FOUND_CODE = 404;
    public static final int INTERNAL_SERVER_ERROR_CODE = 500;

    // JWT相关常量
    public static final String JWT_TOKEN_HEADER = "Authorization";
    public static final String JWT_TOKEN_PREFIX = "Bearer ";
    public static final String JWT_REFRESH_TOKEN_HEADER = "Refresh-Token";

    // 用户相关常量
    public static final String DEFAULT_PASSWORD = "123456";
    public static final String ADMIN_ROLE = "ROLE_ADMIN";
    public static final String USER_ROLE = "ROLE_USER";
    public static final String TERMINAL_ROLE = "ROLE_TERMINAL";

    // 文件上传相关常量
    public static final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB
    public static final String UPLOAD_PATH = "uploads/";

    // 缓存相关常量
    public static final String CACHE_USER_KEY = "user:";
    public static final String CACHE_TERMINAL_KEY = "terminal:";
    public static final String CACHE_PROGRAM_KEY = "program:";
    public static final String CACHE_MEDIA_KEY = "media:";
    public static final int CACHE_EXPIRE_SECONDS = 3600; // 1小时

    // WebSocket相关常量
    public static final String WS_TOPIC_TERMINAL_STATUS = "/topic/terminal/status";
    public static final String WS_TOPIC_COMMAND_RESULT = "/topic/command/result";
    public static final String WS_QUEUE_USER = "/user/queue";

    // 消息队列相关常量
    public static final String QUEUE_COMMAND_EXECUTE = "command.execute";
    public static final String QUEUE_COMMAND_RESULT = "command.result";

    // 终端状态常量
    public static final String TERMINAL_STATUS_ONLINE = "ONLINE";
    public static final String TERMINAL_STATUS_OFFLINE = "OFFLINE";
    public static final String TERMINAL_STATUS_BUSY = "BUSY";
    public static final String TERMINAL_STATUS_ERROR = "ERROR";

    // 命令状态常量
    public static final String COMMAND_STATUS_PENDING = "PENDING";
    public static final String COMMAND_STATUS_EXECUTING = "EXECUTING";
    public static final String COMMAND_STATUS_COMPLETED = "COMPLETED";
    public static final String COMMAND_STATUS_FAILED = "FAILED";
    public static final String COMMAND_STATUS_TIMEOUT = "TIMEOUT";

    // 媒体类型常量
    public static final String MEDIA_TYPE_IMAGE = "IMAGE";
    public static final String MEDIA_TYPE_VIDEO = "VIDEO";
    public static final String MEDIA_TYPE_AUDIO = "AUDIO";
    public static final String MEDIA_TYPE_DOCUMENT = "DOCUMENT";

    // 排程状态常量
    public static final String SCHEDULE_STATUS_ACTIVE = "ACTIVE";
    public static final String SCHEDULE_STATUS_INACTIVE = "INACTIVE";
    public static final String SCHEDULE_STATUS_COMPLETED = "COMPLETED";

    private Constants() {
        // 私有构造函数，防止实例化
    }
}
