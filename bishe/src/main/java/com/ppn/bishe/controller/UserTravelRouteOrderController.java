package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.TravelOrderDetailDTO;
import com.ppn.bishe.service.TTravelOrderService;
import com.ppn.bishe.vo.AddTravelOrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/13
 */
@RestController
@RequestMapping("/userTravelRoute")
@Api(tags = "用户旅游订单管理")
public class UserTravelRouteOrderController {
 @Autowired
 private TTravelOrderService travelOrderService;
 /**
  * 创建旅游订单（需登录，仅普通用户可操作）
  */
 @PostMapping("/add")
 @ApiOperation("创建旅游订单（需登录，仅普通用户可操作）")
 @PreAuthorize("hasAuthority('user')") // 仅普通用户（t_user.role=user）可调用
 public Result<?> addTravelOrder(@Valid @RequestBody AddTravelOrderVO orderVO) {
  return travelOrderService.addTravelOrder(orderVO);
 }

 /**
  * 分页查询用户旅游订单
  */
 @GetMapping("/queryToPayPage")
 @ApiOperation("分页查询用户待支付旅游订单")
 @PreAuthorize("hasAuthority('user')")
 public Result<?> queryToPayPage(
         @RequestParam(defaultValue = "1") @Min(value = 1) Integer pageNum,
         @RequestParam(defaultValue = "10") @Min(value = 1) Integer pageSize,
         @RequestParam(required = false) String key
 ) {
  return travelOrderService.queryToPayPage(pageNum, pageSize, key);
 }


 @GetMapping("/queryPaidPage")
 @ApiOperation("分页查询用户待出行旅游订单")
 @PreAuthorize("hasAuthority('user')")
 public Result<?> queryPaidPage(
         @RequestParam(defaultValue = "1") @Min(value = 1) Integer pageNum,
         @RequestParam(defaultValue = "10") @Min(value = 1) Integer pageSize,
         @RequestParam(required = false) String key
 ) {
  return travelOrderService.queryPaidPage(pageNum, pageSize, key);
 }

 @GetMapping("/queryAllPage")
 @ApiOperation("分页查询用户待支付旅游订单")
 @PreAuthorize("hasAuthority('user')")
 public Result<?> queryAllPage(
         @RequestParam(defaultValue = "1") @Min(value = 1) Integer pageNum,
         @RequestParam(defaultValue = "10") @Min(value = 1) Integer pageSize,
         @RequestParam(required = false) String key
 ) {
  return travelOrderService.queryAllPage(pageNum, pageSize, key);
 }


 /**
  * 删除用户旅游订单（仅“待支付”或“已取消”可删除）
  */
 @DeleteMapping("/delete/{orderId}")
 @ApiOperation("删除用户旅游订单（仅“已完成”或“已取消”状态可删除）")
 @PreAuthorize("hasAuthority('user')")
 public Result<?> delete(
         @ApiParam(value = "旅游订单ID", required = true)
         @PathVariable Integer orderId
 ) {
  return travelOrderService.delete(orderId);
 }

 /**
  * 取消旅游订单（仅“待支付”订单可取消）
  */
 @PutMapping("/cancel/{orderId}")
 @ApiOperation("取消旅游订单（仅“待支付”订单可取消）")
 @PreAuthorize("hasAuthority('user')")
 public Result<?> cancelOrder(
         @ApiParam(value = "旅游订单ID", required = true)
         @PathVariable Integer orderId
 ) {
  return travelOrderService.cancelOrder(orderId);
 }

 /**
  * 查询旅游订单详情（含旅游线路完整信息）
  */
 @GetMapping("/detail/{orderId}")
 @ApiOperation("查询旅游订单详情（含旅游线路完整信息）")
 @PreAuthorize("hasAuthority('user')")
 public Result<TravelOrderDetailDTO> getOrderDetail(
         @ApiParam(value = "旅游订单ID", required = true)
         @PathVariable Integer orderId
 ) {
  return travelOrderService.getOrderDetail(orderId);
 }

}
