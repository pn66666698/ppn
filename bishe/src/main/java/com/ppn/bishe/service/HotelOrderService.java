package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.vo.AddHotelOrderVO;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/11
 */
public interface HotelOrderService {
 Result<?> queryToPayPage(Integer pageNum, Integer pageSize, String key);

 Result<?> delete(Integer orderId);

 Result<?> cancelOrder(Integer orderId);

 Result<?> getOrderDetail(Integer orderId);

 Result<?> addHotelOrder(AddHotelOrderVO orderVO);


 Result<?> queryToGoPage(Integer pageNum, Integer pageSize, String key);

 Result<?> queryAllPage(Integer pageNum, Integer pageSize, String key);
}
