package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 旅游订单表：存储用户预订旅游线路的订单信息
 * t_travel_order
 */
@Data
@TableName("t_travel_order")
public class TTravelOrder implements Serializable {
    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO, value = "order_id")
    private Integer orderId;

    /**
     * 关联用户
     */
    private Integer userId;

    /**
     * 关联旅游线路
     */
    private Integer routeId;

    /**
     * 订单号（唯一）
     */
    private String orderNo;

    /**
     * 下单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date orderTime;

    /**
     * 支付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date payTime;

    /**
     * 总价
     */
    private BigDecimal totalPrice;

    /**
     * 订单状态：待支付、已支付、已完成、已取消
     */
    private Object orderStatus;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系人电话
     */
    private String contactPhone;

    /**
     * 出行人信息（JSON格式）
     */
    private String travelers;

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