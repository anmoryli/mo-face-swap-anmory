package com.anmory.mofaceswap.constant;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午5:54
 */

public enum ResultCode {
    // 成功状态
    SUCCESS(200, "操作成功"),
    CREATED(201, "资源创建成功"),
    ACCEPTED(202, "请求已接受处理"),
    NO_CONTENT(204, "操作成功但无返回内容"),

    // 客户端错误
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "权限不足，拒绝访问"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "不支持的请求方法"),
    REQUEST_TIMEOUT(408, "请求超时"),
    CONFLICT(409, "资源冲突（如已存在）"),
    PAYLOAD_TOO_LARGE(413, "请求数据过大"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的媒体类型"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),

    // 服务器错误
    INTERNAL_ERROR(500, "服务器内部错误"),
    NOT_IMPLEMENTED(501, "功能未实现"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),
    GATEWAY_TIMEOUT(504, "网关超时"),

    // 认证与授权相关
    INVALID_TOKEN(1001, "令牌无效或已过期"),
    TOKEN_REQUIRED(1002, "需要令牌认证"),
    ACCOUNT_LOCKED(1003, "账号已被锁定"),
    ACCOUNT_DISABLED(1004, "账号已被禁用"),
    CREDENTIALS_EXPIRED(1005, "凭证凭证信息已过期"),
    PERMISSION_DENIED(1006, "缺少必要操作权限"),

    // 用户相关
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_EXIST(2002, "用户已存在"),
    USERNAME_PASSWORD_ERROR(2003, "用户名或密码错误"),
    USER_NOT_LOGIN(2004, "用户未登录"),
    PROFILE_INCOMPLETE(2005, "用户资料不完整"),

    // 数据验证相关
    PARAM_NULL(3001, "参数不能为空"),
    PARAM_INVALID(3002, "参数格式无效"),
    PARAM_OUT_OF_RANGE(3003, "参数值超出范围"),
    DATA_VALIDATION_FAILED(3004, "数据验证失败"),

    // 业务逻辑相关
    RESOURCE_EXHAUSTED(4001, "资源已耗尽（如次数用完）"),
    OPERATION_TOO_FREQUENT(4002, "操作过于频繁"),
    BUSINESS_RULE_VIOLATION(4003, "违反业务规则"),
    TASK_IN_PROGRESS(4004, "任务处理中，请稍后查询结果"),
    HISTORY_CLEARED(4005, "历史记录已清除"),
    RESOURCE_NOT_OWNED(4006, "无权操作他人资源"),

    // 第三方服务相关
    CAPTCHA_ERROR(5001, "验证码错误或已过期"),
    EMAIL_SEND_FAIL(5002, "邮件发送失败"),
    SMS_SEND_FAIL(5003, "短信发送失败"),
    PAYMENT_FAILED(5004, "支付失败"),
    THIRD_PARTY_SERVICE_ERROR(5005, "第三方服务调用失败"),

    // 文件相关
    FILE_UPLOAD_FAIL(6001, "文件上传失败"),
    FILE_SIZE_EXCEED(6002, "文件大小超出限制"),
    FILE_TYPE_NOT_ALLOWED(6003, "文件类型不允许"),
    FILE_NOT_FOUND(6004, "文件不存在或已删除");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
