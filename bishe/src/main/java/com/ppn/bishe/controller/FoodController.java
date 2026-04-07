package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TFood;
import com.ppn.bishe.service.FoodService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/11
 */
@RestController
@RequestMapping("/food")
@Api(tags = "美食管理")
public class FoodController {
 @Autowired
 private FoodService foodService;


 @PostMapping("/addFood")
 @ApiOperation("添加美食")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> addFood(@RequestBody TFood tFood){
  return foodService.addFood(tFood);
 }

 @GetMapping("/list")
 @ApiOperation("分页查询美食列表")
 public Result<?> getFoodList(
         @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
         @ApiParam("每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
         @ApiParam("美食名称（模糊查询）") @RequestParam(required = false) String key

 ) {
  return foodService.getFoodList(pageNum, pageSize, key);
 }

 @GetMapping("/detail/{foodId}")
 @ApiOperation("查询美食详情")
 public Result<?> getFoodDetail(@ApiParam("美食ID") @PathVariable Integer foodId) {
  return foodService.getFoodDetail(foodId);
 }

 @PutMapping("/update")
 @ApiOperation("更新美食信息")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> updateFood(@RequestBody TFood tFood) {
  return foodService.updateFood(tFood);
 }

 @DeleteMapping("/{foodId}")
 @ApiOperation("删除美食")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> deleteFood(@ApiParam("美食ID") @PathVariable Integer foodId) {
  return foodService.deleteFood(foodId);
 }

 @PutMapping("/updateStatus")
 @ApiOperation("变更美食状态（1可用，0不可用）")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> updateStatus(
         @ApiParam("美食ID") @RequestParam Integer foodId,
         @ApiParam("状态（1可用，0不可用）") @RequestParam Integer status
 ) {
  return foodService.updateStatus(foodId, status);
 }
}
