package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付记录表：存储支付宝沙箱支付的流水信息
 * t_payment
 */
@Data
@TableName("t_payment")
public class TPayment implements Serializable {
    /**
     * 支付记录ID
     */
    @TableId(value = "payment_id",type = IdType.AUTO)
    private Integer paymentId;

    /**
     * 订单类型：hotel=酒店订单，travel=旅游订单
     */
    private Object orderType;

    /**
     * 关联订单ID（对应t_hotel_order或t_travel_order的order_id）
     */
    private Integer orderId;

    /**
     * 关联订单号（与对应订单表的order_no一致）
     */
    private String orderNo;

    /**
     * 支付宝沙箱交易号（回调通知中返回）
     */
    private String paymentNo;

    /**
     * 支付金额（与订单total_price一致）
     */
    private BigDecimal totalAmount;

    /**
     * 支付方式：alipay_sandbox=支付宝沙箱
     */
    private String payType;

    /**
     * 支付状态：wait=待支付，success=支付成功，fail=支付失败
     */
    private Object payStatus;

    /**
     * 支付宝回调时间
     */
    private Date callbackTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}