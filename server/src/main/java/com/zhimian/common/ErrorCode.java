package com.zhimian.common;

/**
 * 业务错误码。与 docs/03_接口文档.md §20 一一对应，不得随意增删。
 */
public final class ErrorCode {

    private ErrorCode() {
    }

    public static final int OK = 0;
    public static final int PARAM_ERROR = 1001;
    public static final int UNAUTHORIZED = 1002;
    public static final int FORBIDDEN = 1003;
    public static final int NOT_FOUND = 1004;
    public static final int QUOTA_EXCEEDED = 1005;
    public static final int STATE_NOT_ALLOWED = 1006;
    public static final int FILE_INVALID = 1007;
    public static final int PARSE_FAILED = 1008;
    public static final int AI_ERROR = 1009;
    public static final int DUPLICATE = 1010;
    public static final int BANNED = 1011;
    public static final int BAD_CREDENTIALS = 1012;
    public static final int LOCKED = 1013;
    public static final int COMPANY_NOT_APPROVED = 1014;
    public static final int SERVER_ERROR = 5000;

    public static String defaultMessage(int code) {
        return switch (code) {
            case OK -> "ok";
            case PARAM_ERROR -> "参数错误";
            case UNAUTHORIZED -> "未登录或登录已失效";
            case FORBIDDEN -> "无权限";
            case NOT_FOUND -> "资源不存在";
            case QUOTA_EXCEEDED -> "配额已用完";
            case STATE_NOT_ALLOWED -> "当前状态不允许该操作";
            case FILE_INVALID -> "文件类型或大小不合规";
            case PARSE_FAILED -> "简历解析失败";
            case AI_ERROR -> "AI 服务异常";
            case DUPLICATE -> "重复操作";
            case BANNED -> "账号已被封禁";
            case BAD_CREDENTIALS -> "账号或密码错误";
            case LOCKED -> "账号已锁定";
            case COMPANY_NOT_APPROVED -> "企业未通过审核，暂无法使用该功能";
            case SERVER_ERROR -> "服务端异常";
            default -> "未知错误";
        };
    }
}