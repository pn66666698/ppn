package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.AdminHotelOrderDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.THotelOrder;
import com.ppn.bishe.mapper.AdminHotelOrderMapper;
import com.ppn.bishe.mapper.THotelOrderMapper;
import com.ppn.bishe.mapper.THotelRoomMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.models.auth.In;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/23
 */
@RestController
@RequestMapping("/admin/hotelOrder")
@Api(tags = "酒店订单管理")
public class AdminHotelOrderController {
 @Autowired
 private AdminHotelOrderMapper adminHotelOrderMapper;
 @Autowired
 private THotelRoomMapper roomMapper;
 @Autowired
 private THotelOrderMapper orderMapper;
 @GetMapping("/queryByPage")
 @PreAuthorize("hasAuthority('admin')")
 @ApiOperation("分页查询酒店订单")

 public Result<?> queryByPage(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10")Integer pageSize,
                              @RequestParam(required = false)String key){
  Integer offset = (pageNum - 1) * pageSize;
  Long count = adminHotelOrderMapper.countByCondition(key);
  List<AdminHotelOrderDTO> list = adminHotelOrderMapper.queryByPage(offset, pageSize, key);

  PageResult pageResult = new PageResult(count,list);
  return new Result<>(true,OK,"查询成功",pageResult);

 }
 @PreAuthorize("hasAuthority('admin')")
 @GetMapping("/getDetail/{orderId}")
 public Result<?> getDetail(@PathVariable Integer orderId){
  AdminHotelOrderDTO dto = adminHotelOrderMapper.getDetail(orderId);
  return new Result<>(true,OK,"查询成功",dto);
 }

 @PreAuthorize("hasAuthority('admin')")
 @PutMapping("/updateOrderStatus/{orderId}")
 @ApiOperation("更新订单状态")
 @Transactional
 public Result<?> updateOrderStatus(@PathVariable Integer orderId){

  THotelOrder order = orderMapper.selectByPrimaryKey(orderId);
  if(order == null){
   return new Result<>(false,OK,"订单不存在");
  }
  if(!"paid".equals(order.getOrderStatus())){
   return new Result<>(false,OK,"订单未支付");
  }
  int flag = adminHotelOrderMapper.updateOrderStatus(orderId);
  if(flag > 0){
   roomMapper.updateRoomNum(order.getRoomId(),order.getRoomNum());
   return new Result<>(true,OK,"更新成功");
  }
  throw new RuntimeException("更新失败");


 }

 @DeleteMapping("/{orderId}")
 @PreAuthorize("hasAuthority('admin')")
 @ApiOperation("删除订单")
 public Result<?> deleteOrder(@PathVariable Integer orderId){
  THotelOrder order = orderMapper.selectByPrimaryKey(orderId);
  if(order == null){
   return new Result<>(false,OK,"订单不存在");
  }
  if(!"completed".equals(order.getOrderStatus()) && !"cancelled".equals(order.getOrderStatus())){
   return new Result<>(false,OK,"订单未完成");
  }
  int flag = adminHotelOrderMapper.deleteOrder(orderId);
  if(flag > 0){
   roomMapper.updateRoomNum(order.getRoomId(),order.getRoomNum());
   return new Result<>(true,OK,"删除成功");
  }
  return new Result<>(false,OK,"删除失败");
 }

}
