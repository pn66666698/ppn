package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TCustomPlan;
import com.ppn.bishe.entity.TCustomRequire;
import com.ppn.bishe.service.AdminRequireService;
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
 2025/10/26
 */
@RestController
@RequestMapping("/admin/require")
@Api(tags = "管理员需求管理")
public class AdminRequireController {
 @Autowired
 private AdminRequireService adminRequireService;

 @GetMapping("/queryPage")
 @ApiOperation("分页查询需求")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> queryPage(@RequestParam (defaultValue = "1") @Min(value = 1) Integer pageNum,
                            @RequestParam(defaultValue = "10")@Min(value = 1) Integer pageSize,
                            @RequestParam(required = false) String key){

  return adminRequireService.queryPage(pageNum, pageSize, key);
 }

 @GetMapping("/detail/{id}")
 @ApiOperation("查询需求详情")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> queryDetail(@PathVariable Integer id){
  return adminRequireService.queryDetail(id);
 }

 @DeleteMapping("/{id}")
 @ApiOperation("删除需求")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> delete(@PathVariable Integer id){
  return adminRequireService.delete(id);
 }


 @PutMapping("/updateRequire")
 @ApiOperation("修改需求")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> update(
         @RequestBody TCustomRequire require) {
  return adminRequireService.updateRequire(require);
 }

 @PutMapping("/updatePlan")
 @ApiOperation("修改需求计划")
 @PreAuthorize("hasAuthority('admin')")
 public Result<?> updatePlan(
         @RequestBody TCustomPlan plan) {
  return adminRequireService.updatePlan(plan);
 }



}
