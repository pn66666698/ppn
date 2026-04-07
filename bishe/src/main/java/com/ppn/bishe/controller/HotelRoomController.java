package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.THotelRoom;
import com.ppn.bishe.service.HotelRoomService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/10
 */
@RestController
@RequestMapping("/hotelRoom")
@Api(tags = "酒店房型管理")
public class HotelRoomController {
 @Autowired
 private HotelRoomService hotelRoomService;

 @ApiOperation("添加酒店房型")
 @PostMapping("/addHotelRoom")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> addHotelRoom(@RequestBody THotelRoom tHotelRoom){
  return hotelRoomService.addHotelRoom(tHotelRoom);
 }

 @PutMapping("/updateHotelRoom")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 @ApiOperation("修改酒店房型")
 public Result<?> updateHotelRoom(@RequestBody THotelRoom tHotelRoom){
  return hotelRoomService.updateHotelRoom(tHotelRoom);
 }


 @DeleteMapping("/{roomId}")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 @ApiOperation("删除酒店房型")
 public Result<?> deleteHotelRoom(@PathVariable Integer roomId){
  return hotelRoomService.deleteHotelRoom(roomId);
 }

 @ApiOperation("分页条件查询房型")
 @GetMapping("/page/{hotelId}")
 public Result<?> queryPage(@PathVariable Integer hotelId,
                            @RequestParam(defaultValue = "1") @Min(value = 1) Integer pageNum,
                            @RequestParam(defaultValue = "10")@Min(value = 1) Integer pageSize,
                            @RequestParam(required = false) String key){
  return hotelRoomService.queryPage(hotelId, pageNum, pageSize, key);
 }


}
