package com.ppn.bishe.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/23
 */
@Data
public class AdminTravelOrderDetailDTO {
 // 订单基本信息
 private Integer orderId;
 private String orderNo;
 private BigDecimal totalPrice;
 private String orderStatus;
 private String contactName;
 private String contactPhone;
 private LocalDateTime createTime;
 private LocalDateTime payTime;
 private String travelers; // 出行人信息（JSON格式）

 // 用户信息
 private Integer userId;
 private String userNickname;
 private String userPhone;
 private String userEmail;
 private String userAvatar;

 // 旅游路线信息
 private Integer routeId;
 private String routeName;
 private String routeDesc;
 private BigDecimal routePrice;
 private String duration;
 private String startPlace;
 private String endPlace;
 private LocalDateTime departureTime;
 private String coverImg;
 private String detailImg;

 // 商家信息
 private Integer merchantId;
 private String merchantName;
 private String merchantContactPerson;
 private String merchantContactPhone;
}
