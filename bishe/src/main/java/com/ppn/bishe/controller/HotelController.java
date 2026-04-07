package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.service.HotelService;
import com.ppn.bishe.vo.HotelFacilityVO;
import com.ppn.bishe.vo.HotelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/10
 */
@RestController
@Api(tags = "酒店管理")
@RequestMapping("/hotel")
public class HotelController {
 @Autowired
 private HotelService hotelService;

 @GetMapping("/getAllHotel")
 @ApiOperation("获取所有酒店信息")
 //获取所有酒店信息
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> getAllHotel(){
  return hotelService.getAllHotel();
 }
 @ApiOperation("分页查询商户酒店信息")
 @GetMapping("/queryMerchantHotelPage")
 @PreAuthorize("hasAuthority('hotel_merchant')")

 public Result<?> queryMerchantHotelPage(@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为1")Integer pageNum,
                                         @RequestParam(defaultValue = "10")@Min(value = 1, message = "页大小最小为1") Integer pageSize,
                                         @RequestParam(required = false) String key){
  return hotelService.queryMerchantHotelPage(pageNum, pageSize, key);
 }
 @GetMapping("/getAllMerchant")
 @ApiOperation("获取所有商户信息")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> getAllMerchant(){
  return hotelService.getAllMerchant();
 }

 //新增酒店信息
 /**
  * 新增酒店
  * - Admin角色：可指定merchantId，给任意商家添加酒店
  * - 酒店商家角色：自动关联当前商家ID，无需传merchantId
  */
 @PostMapping("/addHotel")
 @ApiOperation("新增酒店信息")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')") // 仅Admin和酒店商家可访问
 public Result<?> addHotel(
         @ApiParam(value = "酒店信息", required = true)
         @RequestBody @Validated HotelVO hotelVO) { // @Validated 开启参数校验
  return hotelService.addHotel(hotelVO);
 }

 @ApiOperation("编辑酒店信息")
 @PutMapping("/editHotel")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> editHotel(@RequestBody THotel tHotel){
  return hotelService.editHotel(tHotel);
 }
 @ApiOperation("分页查询酒店信息")
 @GetMapping("/queryByPage")

 public Result<?> queryByPage(@RequestParam(defaultValue = "1") @Min(value = 1, message = "页码最小为1")Integer pageNum,
                              @RequestParam(defaultValue = "10")@Min(value = 1, message = "页大小最小为1") Integer pageSize,
                              @RequestParam(required = false) String key){
    return hotelService.queryByPage(pageNum, pageSize, key);
 }

 @ApiOperation("删除酒店信息")
 @DeleteMapping("/{id}")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> deleteHotel(@PathVariable Integer id){
  return hotelService.deleteHotel(id);
 }


 @ApiOperation("获取酒店设施")
 @GetMapping("/getHotelFacility/{id}")
 public Result<?> getHotelFacility(@PathVariable Integer id){
  return hotelService.getHotelFacility(id);
 }

 @ApiOperation("添加酒店设施")
 @PostMapping("/addHotelFacility")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> addHotelFacility(@RequestBody HotelFacilityVO hotelFacilityVO){
  return hotelService.addHotelFacility(hotelFacilityVO);
 }

 @ApiOperation("删除酒店设施")
 @DeleteMapping("/deleteHotelFacility/{id}")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> deleteHotelFacility(@PathVariable Integer id){
  return hotelService.deleteHotelFacility(id);
 }

 @ApiOperation("编辑酒店设施")
 @PutMapping("/editHotelFacility")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> editHotelFacility(
         @ApiParam(value = "设施信息（需包含facilityId和hotelId）", required = true)
         @RequestBody @Validated HotelFacilityVO hotelFacilityVO) {
  return hotelService.editHotelFacility(hotelFacilityVO);
 }


 @GetMapping("/getDetail")
 public Result<?> getHotelDetail(@RequestParam Integer hotelId){
  return hotelService.getDetail(hotelId);
 }



}
