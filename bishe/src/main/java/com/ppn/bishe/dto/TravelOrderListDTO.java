package com.ppn.bishe.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 旅游订单列表DTO（用户端分页查询用）
 */
@Data
public class TravelOrderListDTO {
    // 订单核心信息
    private Integer orderId;
    private String orderNo;
    private Date orderTime; // 下单时间（t_travel_order.order_time）
    private BigDecimal totalPrice; // 订单总价
    private String orderStatus; // 订单状态：to_pay/paid/completed/cancelled
    private String contactName; // 联系人
    private String contactPhone; // 联系电话

    private String coverImg;
    // 关联旅游线路信息（用户需直观看到线路信息）
    private String routeName; // 线路名称（t_travel_route.route_name）
    private String startPlace; // 出发地（t_travel_route.start_place）
    private String endPlace; // 目的地（t_travel_route.end_place）
    private String duration; // 行程时长（如“3日2晚”，t_travel_route.duration）


}