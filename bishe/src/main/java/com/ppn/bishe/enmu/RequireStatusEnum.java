package com.ppn.bishe.enmu;

/**
 * 需求状态枚举（与t_custom_require.status字段一致）
 */
public enum RequireStatusEnum {
    TO_HANDLE("to_handle", "待处理"),
    HANDLING("handling", "处理中"),
    COMPLETED("completed", "已完成"),
    MATCH_FAILED("match_failed", "资源匹配失败"),
    GENERATE_ERROR("generate_error", "生成异常");

    private final String code;
    private final String desc;

    RequireStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }
}



