package com.ppn.bishe.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MerchantHotelOrderDTO {
    // 订单基本信息
    private Integer orderId;
    private String orderNo;
    private BigDecimal totalPrice;
    private String orderStatus;
    private String contactName;
    private String contactPhone;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String roomType;
    private Integer roomNum;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime updateTime;
    
    // 酒店信息
    private Integer hotelId;
    private String hotelName;
    private String hotelAddress;
    private String hotelPhone;
    private BigDecimal hotelStarLevel;
    
    // 商家信息
    private Integer merchantId;
    private String merchantName;
    private String merchantContactPerson;
    private String merchantContactPhone;
    
    // 用户信息（订单用户）
    private Integer userId;
    private String userNickname;
    private String userPhone;
}