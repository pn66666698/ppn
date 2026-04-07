package com.ppn.bishe.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 旅游订单折线图数据DTO
 */
@Data
public class TravelOrderLineChartDTO {
    // x轴：日期（格式：yyyy-MM-dd）
    private List<String> dates = new ArrayList<>();
    // y轴1：每日订单数量
    private List<Integer> orderCounts = new ArrayList<>();
    // y轴2：每日订单总金额
    private List<BigDecimal> totalAmounts = new ArrayList<>();
}