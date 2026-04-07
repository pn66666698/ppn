package com.ppn.bishe.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderStatsDTO {
    private String orderStatus;
    private Long orderCount;
    private BigDecimal totalAmount;
    private BigDecimal avgAmount;
}