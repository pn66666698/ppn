package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.TravelOrderDetailDTO;
import com.ppn.bishe.vo.AddTravelOrderVO;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/13
 */
public interface TTravelOrderService {


 /**
  * 分页查询当前用户的旅游订单
  * @param pageNum 页码（默认1）
  * @param pageSize 每页条数（默认10）
  * @param key 搜索关键词（可选）
  */
 Result<?> queryToPayPage(Integer pageNum, Integer pageSize, String key);

 /**
  * 删除旅游订单（仅允许删除“待支付”或“已取消”状态的订单）
  */
 Result<?> delete(Integer orderId);

 /**
  * 取消旅游订单（仅允许取消“待支付”状态的订单）
  */
 Result<?> cancelOrder(Integer orderId);

 /**
  * 查看旅游订单详情（含线路信息）
  */
 Result<TravelOrderDetailDTO> getOrderDetail(Integer orderId);

 Result<?> addTravelOrder(AddTravelOrderVO orderVO);


 Result<?> queryPaidPage(Integer pageNum, Integer pageSize, String key);

 Result<?> queryAllPage(Integer pageNum, Integer pageSize, String key);
}
