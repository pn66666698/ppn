package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 酒店订单表：存储用户预订酒店的订单信息
 * t_hotel_order
 */
@Data
@TableName("t_hotel_order")
public class THotelOrder implements Serializable {
    /**
     * 订单ID
     */
    @TableId(value = "order_id")
    private Integer orderId;

    /**
     * 关联用户
     */
    private Integer userId;


    /**
     * 关联酒店
     */
    private Integer hotelId;

    /**
     * 订单号（唯一）
     */
    private String orderNo;

    /**
     * 入住时间
     */
    private LocalDateTime checkInTime;

    /**
     * 离店时间
     */
    private LocalDateTime checkOutTime;

    /**
     * 房型
     */
    private String roomType;

    @TableField(value = "room_id")
    private Integer roomId;
    /**
     * 房间数
     */
    private Integer roomNum;

    /**
     * 总价
     */
    private BigDecimal totalPrice;

    /**
     * 订单状态
     */
    private Object orderStatus;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 支付时间
     */
    private Date payTime;

    private static final long serialVersionUID = 1L;
}