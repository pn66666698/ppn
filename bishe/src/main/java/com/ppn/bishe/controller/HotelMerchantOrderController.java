package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.service.HotelMerchantOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/12
 */
@RestController
@RequestMapping("/api/merchant/hotel/order")
@Api(tags = "商家端-酒店订单管理")
@PreAuthorize("hasAuthority('hotel_merchant')") // 仅商家角色可访问
public class HotelMerchantOrderController {
 @Autowired
 private HotelMerchantOrderService merchantOrderService;

 @ApiOperation("分页查询我的酒店订单")
 @GetMapping("/page")
 @PreAuthorize("hasAuthority('hotel_merchant')")
 public Result<?> getOrderPage(
         @RequestParam(defaultValue = "1") Integer pageNum,
         @RequestParam(defaultValue = "10") Integer pageSize,
         @RequestParam(required = false) String key
 ) {
  return merchantOrderService.getMerchantOrderPage(pageNum, pageSize, key);
 }

 @GetMapping("/detail/{id}")
 @PreAuthorize("hasAuthority('hotel_merchant')")
 @ApiOperation("查询酒店订单详情")
 public Result<?> getOrderDetail(@PathVariable Integer id) {
  return merchantOrderService.getOrderDetail(id);
 }

 @ApiOperation("更新订单状态")
 @PostMapping("/update-status/{orderId}")
 public Result<?> updateOrderStatus(@PathVariable Integer orderId) {
  return merchantOrderService.updateOrderStatus(orderId);
 }

 @DeleteMapping("/{orderId}")
 @ApiOperation("删除订单")
 public Result<?> deleteOrder(@PathVariable Integer orderId) {
  return merchantOrderService.deleteOrder(orderId);
 }
}
