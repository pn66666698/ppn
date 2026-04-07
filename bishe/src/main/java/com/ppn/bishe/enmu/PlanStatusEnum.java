package com.ppn.bishe.enmu;

/**
 * 方案状态枚举（与t_custom_plan.plan_status字段一致）
 */
public enum PlanStatusEnum {
    DRAFT("draft", "草稿"),
    PUBLISHED("published", "已发布"),
    ACCEPTED("accepted", "用户接受"),
    REJECTED("rejected", "用户拒绝");

    private final String code;
    private final String desc;

    PlanStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }
}