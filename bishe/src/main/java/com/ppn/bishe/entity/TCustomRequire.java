package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 定制需求表：存储用户的个性化旅游定制需求信息
 * t_custom_require
 */
@Data
@TableName("t_custom_require")
public class TCustomRequire implements Serializable {
    /**
     * 需求ID
     */
    @TableId(value = "require_id", type = IdType.AUTO)
    private Integer requireId;
    /**
     * 关联用户
     */
    private Integer userId;

    /**
     * 需求核心内容
     */
    private String requireContent;

    /**
     * 详细描述
     */
    private String requireDesc;

    /**
     * 预算
     */
    private BigDecimal budget;

    /**
     * 出行人数
     */
    private Integer travelPeople;

    /**
     * 期望行程天数
     */
    @TableField(value = "expect_days")
    private Integer expectDays;

    /**
     * 偏好类型（逗号分隔，如“自然风光,亲子”）
     */
    @TableField(value = "prefer_type")
    private String preferType;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 状态：待处理、处理中、已完成
     */
    private Object status;

    /**
     * 处理人（关联管理员）
     */
    private Integer handlerId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}