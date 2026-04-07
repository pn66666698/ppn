package com.ppn.bishe.dto;

import lombok.Data;

import java.math.BigDecimal;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/11
 */
@Data
public class HotelOrderDTO {
     // 订单基本信息
     private Integer orderId;
     private String orderNo;
     private String orderStatus; // 订单状态：to_pay/paid/completed/cancelled
     private String orderStatusText; // 状态中文描述，前端直接展示

     // 时间信息（格式化后字符串，避免前端处理）
     private String checkInTime; // 入住时间，格式：yyyy-MM-dd HH:mm
     private String checkOutTime; // 离店时间，格式：yyyy-MM-dd HH:mm
     private String createTime; // 创建时间，格式：yyyy-MM-dd HH:mm

     // 酒店信息（关联查询，前端无需二次请求）
     private String hotelName;
     private String coverImg;
     private String hotelAddress;
     private String hotelPhone;

     // 房间信息
     private String roomType;
     private Integer roomNum;

     // 价格信息
     private BigDecimal totalPrice;

     // 联系人信息
     private String contactName;
     private String contactPhone;

}