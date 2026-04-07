package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.HotelOrderListDTO;
import com.ppn.bishe.dto.MerchantHotelOrderDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.TurnoverDTO;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.entity.THotelMerchant;
import com.ppn.bishe.entity.THotelOrder;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.HotelMerchantOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/12
 */
@Service
@Slf4j
public class HotelMerchantOrderServiceImpl implements HotelMerchantOrderService {
 @Autowired
 private THotelMerchantMapper merchantMapper;
 @Autowired
 private HotelMerchantOrderMapper orderMapper;

 @Autowired
 private THotelMapper hotelMapper;
 @Override
 public Result<?> getMerchantOrderPage(Integer pageNum, Integer pageSize,  String key) {
  TUser user = getCurrentUser();
  THotelMerchant tHotelMerchant = merchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
          .eq("user_id", user.getUserId()));
  if (tHotelMerchant == null) {
   return new Result<>(false, ERROR, "商家信息不存在");
  }
  Integer offset = (pageNum - 1) * pageSize;
  Long count  = orderMapper.countByCondition(user.getUserId(), key);
  List<HotelOrderListDTO> list = orderMapper.queryByPage(user.getUserId(), offset, pageSize, key);
  PageResult pageResult = new PageResult<>(count, list);
  return new Result<>(true, OK, "查询成功", pageResult);

 }

 @Override
 public Result<List<TurnoverDTO>> statMerchantTurnover(String timeType, LocalDate startDate, LocalDate endDate) {
  return null;
 }

 @Autowired
 private THotelRoomMapper roomMapper;
 @Override
 public Result<?> updateOrderStatus(Integer orderId) {
  TUser user = getCurrentUser();
  THotelMerchant merchant = merchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
          .eq("user_id", user.getUserId()));
  if (merchant == null) {
   return new Result<>(false, ERROR, "商家信息不存在");
  }
  THotelOrder order = orderMapper.selectOne(new QueryWrapper<THotelOrder>()
          .eq("order_id", orderId));
  if(order == null){
   return new Result<>(false, ERROR, "订单不存在");
  }
  THotel hotel = hotelMapper.selectOne(new QueryWrapper<THotel>()
          .eq("hotel_id", order.getHotelId()));
  // 检查酒店是否存在
  if (hotel == null) {
   return new Result<>(false, ERROR, "订单对应的酒店不存在");
  }
  // 检查酒店是否属于当前商家
  if(!hotel.getMerchantId().equals(merchant.getMerchantId())){
   return new Result<>(false, ERROR, "不能修改其他商家的订单状态");
  }
  if(!"paid".equals(order.getOrderStatus())){
   return new Result<>(false, ERROR, "只能修改已支付的订单状态");
  }
  int flag = orderMapper.updateOrderStatus(orderId);
  if (flag > 0) {
   roomMapper.updateRoomNum(order.getRoomId(),order.getRoomNum());
   return new Result<>(true, OK, "修改成功");
  }
  return new Result<>(false, ERROR, "修改失败");


 }

 @Override
 public Result<?> getOrderDetail(Integer id) {
  TUser user = getCurrentUser();
  THotelMerchant merchant = merchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
          .eq("user_id", user.getUserId()));
  if (merchant == null) {
   return new Result<>(false, ERROR, "商家信息不存在");
  }
  THotelOrder order = orderMapper.selectOne(new QueryWrapper<THotelOrder>()
          .eq("order_id", id));
  if(order == null){
   return new Result<>(false, ERROR, "订单不存在");
  }
  THotel hotel = hotelMapper.selectOne(new QueryWrapper<THotel>()
          .eq("hotel_id", order.getHotelId()));
  // 检查酒店是否存在
  if (hotel == null) {
   return new Result<>(false, ERROR, "订单对应的酒店不存在");
  }
  // 检查酒店是否属于当前商家
  if(!hotel.getMerchantId().equals(merchant.getMerchantId())){
   return new Result<>(false, ERROR, "不能查询其他商家的订单详情");
  }
  MerchantHotelOrderDTO list = orderMapper.selectDetail(user.getUserId(), id);
  return new Result<>(true, OK, "查询成功", list);
 }

 @Override
 public Result<?> deleteOrder(Integer orderId) {
  TUser user = getCurrentUser();
  THotelMerchant merchant = merchantMapper.selectOne(new QueryWrapper<THotelMerchant>()
          .eq("user_id", user.getUserId()));
  if (merchant == null) {
   return new Result<>(false, ERROR, "商家信息不存在");
  }
  THotelOrder order = orderMapper.selectOne(new QueryWrapper<THotelOrder>()
          .eq("order_id",orderId));
  if(order == null){
   return new Result<>(false, ERROR, "订单不存在");
  }
  THotel hotel = hotelMapper.selectOne(new QueryWrapper<THotel>()
          .eq("hotel_id", order.getHotelId()));
  // 检查酒店是否存在
  if (hotel == null) {
   return new Result<>(false, ERROR, "订单对应的酒店不存在");
  }
  // 检查酒店是否属于当前商家
  if(!hotel.getMerchantId().equals(merchant.getMerchantId())){
   return new Result<>(false, ERROR, "不能查询其他商家的订单详情");
  }
  orderMapper.deleteById(orderId);
  return new Result<>(true, OK, "删除成功");
 }

 @Autowired
 private TUserMapper userMapper;
 private TUser getCurrentUser() {
  return userMapper.getUserByName(SecurityUtil.getCurrentUsername());
 }
}
