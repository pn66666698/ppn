package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.TurnoverDTO;

import java.time.LocalDate;
import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/12    
 */
public interface HotelMerchantOrderService {
 Result<?> getMerchantOrderPage(Integer pageNum, Integer pageSize, String key);

 Result<List<TurnoverDTO>> statMerchantTurnover(String timeType, LocalDate startDate, LocalDate endDate);

 Result<?> updateOrderStatus(Integer orderId);

 Result<?> getOrderDetail(Integer id);

 Result<?> deleteOrder(Integer orderId);
}
