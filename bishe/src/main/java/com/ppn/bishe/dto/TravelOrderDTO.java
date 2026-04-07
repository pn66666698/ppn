package com.ppn.bishe.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 旅游订单视图对象
 */
@Data
public class TravelOrderDTO {
    /**
     * 订单ID
     */
    private Integer orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单总价
     */
    private BigDecimal totalPrice;

    /**
     * 订单状态：to_pay, paid, completed, cancelled
     */
    private String orderStatus;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系人电话
     */
    private String contactPhone;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss" ,timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 支付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss" ,timezone = "GMT+8")
    private LocalDateTime payTime;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 用户昵称
     */
    private String userNickname;

    /**
     * 用户手机号
     */
    private String userPhone;

    /**
     * 线路名称
     */
    private String routeName;

    /**
     * 行程时长（如：3日2晚）
     */
    private String duration;

    /**
     * 出发地
     */
    private String startPlace;

    /**
     * 目的地
     */
    private String endPlace;

    /**
     * 商家名称
     */
    private String merchantName;
}