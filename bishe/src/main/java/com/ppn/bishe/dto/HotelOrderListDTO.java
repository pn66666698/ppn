package com.ppn.bishe.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 酒店订单列表DTO（商家/管理员端共用）
 */
@Data
public class HotelOrderListDTO {
    // 订单核心信息
    private Integer orderId;
    private String orderNo;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String roomType;
    private Integer roomNum;
    private BigDecimal totalPrice;
    private String orderStatus; // to_pay/paid/completed/cancelled
    private Date createTime;
    // 关联信息（商家端需显示酒店名，管理员端需显示商家名+酒店名）
    private String hotelName; // 酒店名称（t_hotel.hotel_name）
    private String merchantName; // 商家名称（t_hotel_merchant.merchant_name，仅管理员端显示）
    // 联系人信息（用于商家联系用户）
    private String contactName;
    private String contactPhone;
}