package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.HotelOrderListDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.TurnoverDTO;
import com.ppn.bishe.vo.UpdateOrderStatusVO;

import java.time.LocalDate;
import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/12    
 */
public interface HotelAdminOrderService {
 Result<PageResult<HotelOrderListDTO>> getAdminOrderPage(Integer pageNum, Integer pageSize, Integer merchantId, String status, String key);

 Result<List<TurnoverDTO>> statAdminTurnover(String timeType, LocalDate startDate, LocalDate endDate, Integer merchantId);

 Result<?> updateOrderStatus(UpdateOrderStatusVO statusVO);
}
