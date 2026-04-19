package vip.xialei.ai.exception;

/**
 * 错误码枚举
 */
public enum ErrorCode {

    // 系统错误 1xxx
    SYSTEM_ERROR("1000", "系统内部错误"),
    PARAM_INVALID("1001", "参数无效"),
    REQUEST_TIMEOUT("1002", "请求超时"),

    // 业务错误 2xxx
    BUSINESS_ERROR("2000", "业务处理失败"),
    RESOURCE_NOT_FOUND("2001", "资源不存在"),
    RESOURCE_ALREADY_EXISTS("2002", "资源已存在"),
    OPERATION_FAILED("2003", "操作失败"),

    // 第三方服务错误 3xxx
    AI_SERVICE_ERROR("3000", "AI 服务调用失败"),
    AI_SERVICE_UNAVAILABLE("3001", "AI 服务不可用"),

    // 验证码错误 31xx
    VERIFY_CODE_ERROR("3101", "验证码错误"),
    VERIFY_CODE_EXPIRED("3102", "验证码已过期"),
    VERIFY_CODE_USED("3103", "验证码已使用"),
    VERIFY_CODE_FREQUENT("3104", "发送太频繁，请稍后再试"),

    // 认证授权错误 4xxx
    UNAUTHORIZED("4001", "未授权"),
    FORBIDDEN("4003", "禁止访问"),
    TOKEN_INVALID("4004", "Token 无效"),
    TOKEN_EXPIRED("4005", "Token 已过期"),
    ACCOUNT_DISABLED("4006", "账户已被禁用");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
