package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.*;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.entity.THotelOrder;
import com.ppn.bishe.entity.TTravelOrder;
import com.ppn.bishe.entity.TTravelRoute;
import com.ppn.bishe.mapper.AdminHotelOrderMapper;
import com.ppn.bishe.mapper.AdminTravelOrderMapper;
import com.ppn.bishe.mapper.THotelMapper;
import com.ppn.bishe.mapper.TTravelRouteMapper;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static java.awt.image.ImageObserver.ERROR;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/11/1
 */  
@RestController
@RequestMapping("/view/order")
@RequiredArgsConstructor
@Api(tags = "订单可视化")
public class AdminPayController {

 private final AdminHotelOrderMapper hotelOrderMapper;
 private final AdminTravelOrderMapper adminTravelOrderMapper;
 private final TTravelRouteMapper routeMapper;

 private final THotelMapper hotelMapper;


 @GetMapping("/hotel/page")
 public Result<?> queryHotelIdPage(@RequestParam (defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize){
  Integer offset = (pageNum - 1) * pageSize;
  List<NewA> list = hotelMapper.page(offset,pageSize);
  Long count = hotelMapper.count();
  PageResult pageResult = new PageResult(count,list);
  return new Result<>(true, 200, "查询成功", pageResult);

 }
 @GetMapping("/{hotelId}")
 public Result<?> query(@PathVariable Long hotelId){
  //非空判断
  if (hotelId == null) {
   return new Result<>(false, ERROR, "参数错误");
  }
  THotel hotel = hotelMapper.selectById(hotelId);
  if (hotel == null) {
   return new Result<>(false, ERROR, "不存在该酒店");
  }
  //获取酒店订单
  List<THotelOrder > list = hotelOrderMapper.selectByHotelId(hotelId);
  Map<Object, List<THotelOrder>> collect = list.stream().collect(Collectors.groupingBy(THotelOrder::getOrderStatus));

  // 计算各状态订单数量
  Map<Object, Object> stats = new HashMap<>();
  for(Map.Entry<Object, List<THotelOrder>> entry : collect.entrySet()){
   String status = (String) entry.getKey();
   List<THotelOrder> orders = entry.getValue();

   Map<String, Object> statusInfo = new HashMap<>();
   statusInfo.put("count", orders.size());
   statusInfo.put("totalAmount", orders.stream()
           .map(THotelOrder::getTotalPrice)
           .reduce(BigDecimal.ZERO, BigDecimal::add));

   stats.put(status, statusInfo);

  }
  Map<String,Object> result = new HashMap<>();
  result.put("统计信息", stats);
  result.put("订单总数", list.size());
  return new Result<>(true, 200, "查询成功", result);
 }


 @GetMapping("/hotel/{hotelId}")
 public Result<?> queryHotelByBudget(@PathVariable Long hotelId) {
  // 1. 参数校验
  if (hotelId == null) {
   return new Result<>(false, ERROR, "参数错误：酒店ID不能为空");
  }
  THotel hotel = hotelMapper.selectById(hotelId);
  if (hotel == null) {
   return new Result<>(false, ERROR, "不存在该酒店");
  }

  // 2. 获取该酒店的所有订单
  List<THotelOrder> allOrders = hotelOrderMapper.selectByHotelId(hotelId);
  if (allOrders.isEmpty()) {
   return new Result<>(true, 200, "该酒店暂无订单数据", new HotelOrderLineChartDTO());
  }

  // 3. 过滤有效订单（排除to_pay、cancelled状态）
  List<THotelOrder> validOrders = allOrders.stream()
          .filter(order -> {
           String status = order.getOrderStatus().toString(); // 转换状态为字符串
           return !"to_pay".equals(status) && !"cancelled".equals(status);
          })
          .collect(Collectors.toList());

  // 4. 按日期分组统计（使用创建时间的日期分组）
  // 注意：若需要按"支付时间"统计，可替换为order.getPayTime()
  Map<String, List<THotelOrder>> dailyOrders = validOrders.stream()
          .collect(Collectors.groupingBy(order -> {
           // 将Date转换为LocalDate并格式化为"yyyy-MM-dd"
           Date createTime = order.getCreateTime();
           if (createTime == null) {
            return "未知日期"; // 处理异常数据
           }
           LocalDate localDate = createTime.toInstant()
                   .atZone(ZoneId.systemDefault())
                   .toLocalDate();
           return localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
          }));

  // 5. 排序日期（确保折线图按时间顺序展示）
  List<String> sortedDates = new ArrayList<>(dailyOrders.keySet());
  sortedDates.sort(Comparator.naturalOrder()); // 按日期升序排列

  // 6. 封装折线图数据
  HotelOrderLineChartDTO chartDTO = new HotelOrderLineChartDTO();
  for (String date : sortedDates) {
   List<THotelOrder> ordersOfDay = dailyOrders.get(date);
   // 每日订单数量
   int count = ordersOfDay.size();
   // 每日订单总金额
   BigDecimal totalAmount = ordersOfDay.stream()
           .map(THotelOrder::getTotalPrice)
           .filter(Objects::nonNull) // 过滤空金额（避免计算错误）
           .reduce(BigDecimal.ZERO, BigDecimal::add);

   chartDTO.getDates().add(date);
   chartDTO.getOrderCounts().add(count);
   chartDTO.getTotalAmounts().add(totalAmount);
  }

  return new Result<>(true, 200, "折线图数据查询成功", chartDTO);
 }


 @GetMapping("/travel/page")
 public Result<?> queryTravelPage(@RequestParam (defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize){

  Integer offset = (pageNum - 1) * pageSize;
  List<NewB> list = routeMapper.queryPage(offset,pageSize);
  Long count = routeMapper.count();
  PageResult pageResult = new PageResult(count,list);
  return new Result<>(true, 200, "查询成功", pageResult);

 }

 @GetMapping("/travel/{routeId}")
 public Result<?> queryTravelOrderStats(@PathVariable Long routeId) {
  // 1. 参数校验
  if (routeId == null) {
   return new Result<>(false, ERROR, "参数错误：旅游路线ID不能为空");
  }
  // 校验旅游路线是否存在
  TTravelRoute route = routeMapper.selectById(routeId);
  if (route == null) {
   return new Result<>(false, ERROR, "不存在该旅游路线");
  }

  // 2. 获取该路线的所有旅游订单
  List<TTravelOrder> list = adminTravelOrderMapper.selectByRouteId(routeId); // 需在Mapper中添加该方法
  if (list.isEmpty()) {
   Map<String, Object> emptyResult = new HashMap<>();
   emptyResult.put("统计信息", new HashMap<>());
   emptyResult.put("订单总数", 0);
   return new Result<>(true, 200, "该旅游路线暂无订单数据", emptyResult);
  }

  // 3. 按订单状态分组统计（与酒店逻辑一致）
  Map<Object, List<TTravelOrder>> statusGroup = list.stream()
          .collect(Collectors.groupingBy(TTravelOrder::getOrderStatus));

  Map<Object, Object> stats = new HashMap<>();
  for (Map.Entry<Object, List<TTravelOrder>> entry : statusGroup.entrySet()) {
   String status = entry.getKey().toString();
   List<TTravelOrder> orders = entry.getValue();

   Map<String, Object> statusInfo = new HashMap<>();
   statusInfo.put("count", orders.size());
   // 统计该状态下总金额
   BigDecimal totalAmount = orders.stream()
           .map(TTravelOrder::getTotalPrice)
           .filter(Objects::nonNull)
           .reduce(BigDecimal.ZERO, BigDecimal::add);
   statusInfo.put("totalAmount", totalAmount);

   stats.put(status, statusInfo);
  }

  // 4. 封装结果
  Map<String, Object> result = new HashMap<>();
  result.put("统计信息", stats);
  result.put("订单总数", list.size());
  return new Result<>(true, 200, "旅游路线订单统计查询成功", result);
 }

 @GetMapping("/travel/line/{routeId}")
 public Result<?> queryTravelOrderLineChart(@PathVariable Long routeId) {
  // 1. 参数校验
  if (routeId == null) {
   return new Result<>(false, ERROR, "参数错误：旅游路线ID不能为空");
  }
  TTravelRoute route = routeMapper.selectById(routeId);
  if (route == null) {
   return new Result<>(false, ERROR, "不存在该旅游路线");
  }

  // 2. 获取该路线的所有旅游订单
  List<TTravelOrder> allOrders = adminTravelOrderMapper.selectByRouteId(routeId); // 复用上面的Mapper方法
  if (allOrders.isEmpty()) {
   return new Result<>(true, 200, "该旅游路线暂无订单数据", new TravelOrderLineChartDTO());
  }

  // 3. 过滤有效订单（排除待支付、已取消）
  List<TTravelOrder> validOrders = allOrders.stream()
          .filter(order -> {
           String status = order.getOrderStatus().toString();
           return !"to_pay".equals(status) && !"cancelled".equals(status);
          })
          .collect(Collectors.toList());

  // 4. 按日期分组（按订单创建时间分组，支持替换为支付时间）
  Map<String, List<TTravelOrder>> dailyOrders = validOrders.stream()
          .collect(Collectors.groupingBy(order -> {
           Date createTime = order.getCreateTime();
           if (createTime == null) {
            return "未知日期";
           }
           // Date转LocalDate，格式化为yyyy-MM-dd
           LocalDate localDate = createTime.toInstant()
                   .atZone(ZoneId.systemDefault())
                   .toLocalDate();
           return localDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
          }));

  // 5. 日期排序（保证折线图时间顺序）
  List<String> sortedDates = new ArrayList<>(dailyOrders.keySet());
  sortedDates.sort(Comparator.naturalOrder());

  // 6. 封装折线图数据
  TravelOrderLineChartDTO chartDTO = new TravelOrderLineChartDTO();
  for (String date : sortedDates) {
   List<TTravelOrder> ordersOfDay = dailyOrders.get(date);
   int count = ordersOfDay.size();
   // 计算当日总金额
   BigDecimal totalAmount = ordersOfDay.stream()
           .map(TTravelOrder::getTotalPrice)
           .filter(Objects::nonNull)
           .reduce(BigDecimal.ZERO, BigDecimal::add);

   chartDTO.getDates().add(date);
   chartDTO.getOrderCounts().add(count);
   chartDTO.getTotalAmounts().add(totalAmount);
  }

  return new Result<>(true, 200, "旅游路线折线图数据查询成功", chartDTO);
 }
}
