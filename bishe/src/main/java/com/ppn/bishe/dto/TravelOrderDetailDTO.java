package com.ppn.bishe.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 旅游订单详情DTO（用户端查看详情用）
 */
@Data
public class TravelOrderDetailDTO {
    // 订单基础信息
    private Integer orderId;
    private String orderNo;
    private Date orderTime;
    private Date payTime;
    private BigDecimal totalPrice;
    private String orderStatus;
    private String contactName;
    private String contactPhone;
    private String travelers; // 完整出行人JSON（前端可解析展示）
    private Date createTime;
    private Date updateTime;

    // 关联旅游线路完整信息
    private Integer routeId;
    private String routeName;
    private String routeDesc; // 线路描述
    private String coverImg; // 线路封面图
    private String startPlace;
    private String endPlace;
    private String duration; // 行程时长
    private String departureTime; // 出发时间（t_travel_route.departure_time）
    private BigDecimal routePrice; // 线路单价（参考用）
}