package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 定制方案明细表：存储每日具体行程
 * t_custom_plan_detail
 */
@Data
@TableName("t_custom_plan_detail")
public class TCustomPlanDetail implements Serializable {
    /**
     * 明细ID
     */
    @TableId(value = "detail_id", type = IdType.AUTO)
    private Integer detailId;

    /**
     * 关联定制方案（t_custom_plan.plan_id）
     */
    private Integer planId;

    /**
     * 第几天（如1=第1天）
     */
    private Integer dayNum;

    /**
     * 时间段（上午/下午/晚上）
     */
    private String timePeriod;

    /**
     * 关联景点（t_scenic_spot.spot_id）
     */
    private Integer scenicId;

    /**
     * 关联酒店（t_hotel.hotel_id）
     */
    private Integer hotelId;

    /**
     * 关联美食（t_food.food_id）
     */
    private Integer foodId;

    /**
     * 行程内容（如“上午游览蜈支洲岛，中午吃海鲜大排档”）
     */
    private String content;

    /**
     * 该环节费用（元）
     */
    private BigDecimal cost;

    private static final long serialVersionUID = 1L;
}