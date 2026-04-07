package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 定制旅游方案表：存储为用户生成的完整定制方案
 * t_custom_plan
 */
@Data
@TableName("t_custom_plan")
public class TCustomPlan implements Serializable {
    /**
     * 方案ID
     */
    @TableId(value = "plan_id",type = IdType.AUTO)
    private Integer planId;

    /**
     * 关联用户
     */
    private Integer userId;

    /**
     * 关联定制需求（t_custom_require.require_id，可为null：系统主动推荐）
     */
    @TableField(value = "require_id")
    private Integer requireId;

    /**
     * 方案名称（如“三亚3天2晚亲子游”）
     */
    private String planName;

    /**
     * 方案总预算（元）
     */
    private BigDecimal totalBudget;

    /**
     * 行程总天数
     */
    private Integer totalDays;

    /**
     * 建议出发日期
     */
    private Date startDate;

    /**
     * 方案状态：草稿/已发布/用户接受/用户拒绝
     */
    private Object planStatus;

    /**
     * 生成时间
     */
    private Date createTime;

    private static final long serialVersionUID = 1L;
}