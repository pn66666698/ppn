package com.ppn.bishe.service.impl;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.HotelOrderListDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.TurnoverDTO;
import com.ppn.bishe.service.HotelAdminOrderService;
import com.ppn.bishe.vo.UpdateOrderStatusVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/12
 */
@Service
@Slf4j
public class HotelAdminOrderServiceImpl implements HotelAdminOrderService {
 @Override
 public Result<PageResult<HotelOrderListDTO>> getAdminOrderPage(Integer pageNum, Integer pageSize, Integer merchantId, String status, String key) {
  return null;
 }

 @Override
 public Result<List<TurnoverDTO>> statAdminTurnover(String timeType, LocalDate startDate, LocalDate endDate, Integer merchantId) {
  return null;
 }

 @Override
 public Result<?> updateOrderStatus(UpdateOrderStatusVO statusVO) {
  return null;
 }
}
