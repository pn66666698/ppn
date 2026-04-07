package com.ppn.bishe.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 订单详情 VO（含酒店图片）
 */
@Data
public class OrderDetailDTO {
    // 订单基本信息（t_hotel_order）
    private Integer orderId;
    private String orderNo;
    private String orderStatus;
    private String orderStatusText; // 状态中文描述

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date checkInTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date checkOutTime;

    private Integer roomNum; // 房间数量
    private BigDecimal totalPrice;
    private String contactName;
    private String contactPhone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime payTime;

    // 酒店信息（t_hotel，封面图来自本表cover_img）
    private Integer hotelId;
    private String hotelName;
    private String hotelAddress;
    private String hotelPhone;
    private Integer starLevel; // 酒店星级
    private String hotelCoverImage; // 直接使用t_hotel.cover_img
    private String hotelDesc; // 酒店详情描述

    // 房间信息（t_hotel_room）
    private Integer roomId;
    private String roomName; // 房型名称
    private BigDecimal roomArea; // 面积（㎡）
    private String bedType; // 床型
    private String roomFacilities; // 房间设施（逗号分隔）
    private BigDecimal roomPrice; // 单价（元/晚）

}