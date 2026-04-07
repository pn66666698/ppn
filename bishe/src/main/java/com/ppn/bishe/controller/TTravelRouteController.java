package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TTravelRoute;
import com.ppn.bishe.service.TTravelRouteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/11
 */
@RestController
@RequestMapping("/tTravelRoute")
@Api(tags = "旅游线路管理")
public class TTravelRouteController {
 @Resource
 private TTravelRouteService tTravelRouteService;

 @PostMapping("/add")
 @ApiOperation("添加旅游线路")
 @PreAuthorize("hasAnyAuthority('admin','route_merchant')")
 public Result<?> addRoute(@RequestBody TTravelRoute tTravelRoute){
  return tTravelRouteService.addRoute(tTravelRoute);
 }


 @GetMapping("/queryPage")
 @ApiOperation("分页查询旅游线路")
 public Result<?> queryPage(@RequestParam(defaultValue = "1") @Min(value = 1) Integer pageNum,
                            @RequestParam(defaultValue = "10") @Min(value = 1) Integer pageSize,
                            @RequestParam(required = false) String key){
  return tTravelRouteService.queryPage(pageNum, pageSize, key);
 }


 @GetMapping("/queryPageMerchant")
 @ApiOperation("分页查询当前商家的线路")
 @PreAuthorize("hasAnyAuthority('route_merchant')")
 public Result<?> queryPageMerchant(@RequestParam(defaultValue = "1") @Min(value = 1) Integer pageNum,
                                    @RequestParam(defaultValue = "10") @Min(value = 1) Integer pageSize,
                                    @RequestParam(required = false) String key){
  return tTravelRouteService.queryPageMerchant(pageNum, pageSize, key);
 }

 /**
  * 删除旅游路线
  * - 管理员：可删除所有路线
  * - 旅游商家：仅可删除自己的路线
  */
 @DeleteMapping("/delete/{routeId}")
 @ApiOperation("删除旅游线路")
 @PreAuthorize("hasAnyAuthority('admin', 'route_merchant')")
 public Result<?> deleteRoute(
         @ApiParam("路线ID") @PathVariable @NotNull(message = "路线ID不能为空") Integer routeId) {
  return tTravelRouteService.deleteRoute(routeId);
 }

 /**
  * 修改旅游路线
  * - 管理员：可修改所有路线
  * - 旅游商家：仅可修改自己的路线
  */
 @PutMapping("/update")
 @ApiOperation("修改旅游线路")
 @PreAuthorize("hasAnyAuthority('admin', 'route_merchant')")
 public Result<?> updateRoute(@RequestBody TTravelRoute tTravelRoute) {
  return tTravelRouteService.updateRoute(tTravelRoute);
 }

 @PutMapping("/updateStatus/{routeId}")
 @ApiOperation("修改旅游线路状态")
 @PreAuthorize("hasAnyAuthority('admin', 'route_merchant')")
 public Result<?> updateStatus(
         @PathVariable @NotNull(message = "路线ID不能为空") Integer routeId,
         @ApiParam("状态") @RequestParam @NotNull(message = "状态不能为空") Integer status) {
  return tTravelRouteService.updateStatus(routeId, status);
 }

 @GetMapping("/detail/{travelId}")
 @ApiOperation("查询旅游线路详情")
 public Result<?> getDetail(@PathVariable Integer travelId){
  return tTravelRouteService.getDetail(travelId);
 }
}
