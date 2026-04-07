package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.AdminTravelOrderDetailDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.TravelOrderDTO;
import com.ppn.bishe.entity.TTravelOrder;
import com.ppn.bishe.mapper.AdminTravelOrderMapper;
import com.ppn.bishe.mapper.TTravelOrderMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/23
 */
@RestController
@RequestMapping("/admin/travelOrder")
@Api(tags = "旅游订单管理")
public class AdminTravelOrderController {
 @Autowired
 private AdminTravelOrderMapper adminTravelOrderMapper;
 @Autowired
 private TTravelOrderMapper orderMapper;
 @GetMapping("/queryPage")
 @ApiOperation("分页查询旅游订单")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> queryPage(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "10") Integer pageSize,
                            @RequestParam(required = false) String key){
  Integer offset = (pageNum - 1) * pageSize;
  Long count = adminTravelOrderMapper.countByCondition(key);
  List<TravelOrderDTO> list = adminTravelOrderMapper.queryPage(offset, pageSize, key);
  PageResult pageResult = new PageResult(count,list);
  return new Result<>(true,OK,"查询成功",pageResult);

 }
 @GetMapping("/detail/{orderId}")
 @ApiOperation("获取旅游订单详情")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> getOrderDetail(@PathVariable Integer orderId) {
  AdminTravelOrderDetailDTO orderDetail = adminTravelOrderMapper.selectOrderDetailById(orderId);
  if (orderDetail == null) {
   return new Result<>(false, ERROR, "订单不存在", null);
  }
  return new Result<>(true, OK, "查询成功", orderDetail);
 }

 @PutMapping("/updateOrderStatus/{orderId}")
 @ApiOperation("更新订单状态")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> updateOrderStatus(@PathVariable Integer orderId) {
  TTravelOrder tTravelOrder = orderMapper.selectByPrimaryKey(orderId);
  if(tTravelOrder == null){
   return new Result<>(false, ERROR, "订单不存在", null);
  }
  if(!"paid".equals(tTravelOrder.getOrderStatus())){
   return new Result<>(false, ERROR, "只能修改已支付的订单", null);
  }
  int flag = adminTravelOrderMapper.updateOrderStatus(orderId);
  if (flag > 0) {
   return new Result<>(true, OK, "更新成功", null);
  }
  return new Result<>(false, ERROR, "更新失败", null);
 }


 @DeleteMapping("/{orderId}")
 @ApiOperation("删除订单")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> deleteOrder(@PathVariable Integer orderId) {
  TTravelOrder tTravelOrder = orderMapper.selectByPrimaryKey(orderId);
  if(tTravelOrder == null){
   return new Result<>(false, ERROR, "订单不存在", null);
  }
  if(!"completed".equals(tTravelOrder.getOrderStatus()) && !"cancelled".equals(tTravelOrder.getOrderStatus())){
   return new Result<>(false, ERROR, "只能删除已完成或者已取消的订单", null);
  }
  int flag = adminTravelOrderMapper.deleteOrder(orderId);
  if (flag > 0) {
   return new Result<>(true, OK, "删除成功", null);
  }
  return new Result<>(false, ERROR, "删除失败", null);
 }
}
