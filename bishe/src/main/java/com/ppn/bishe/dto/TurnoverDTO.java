package com.ppn.bishe.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 营业额统计DTO（按日/月/年）
 */
@Data
public class TurnoverDTO {
    private String time; // 时间维度：日（2025-10-12）、月（2025-10）、年（2025）
    private BigDecimal totalAmount; // 该时间段总营业额（仅统计order_status=paid/completed的订单）
    private Integer orderCount; // 该时间段订单数量（同上）
}