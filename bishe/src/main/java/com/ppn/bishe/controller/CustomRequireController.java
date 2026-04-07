package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TCustomRequire;
import com.ppn.bishe.service.CustomRequireService;
import com.ppn.bishe.vo.AddCustomRequireVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/15
 */
@RestController
@RequestMapping("/customRequire")
@Api(tags = "定制需求管理")
public class CustomRequireController {
    @Autowired
    private CustomRequireService customRequireService;

    @PostMapping("/addCustomRequire")
    @ApiOperation("添加定制需求")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> addCustomRequire(@RequestBody AddCustomRequireVO addCustomRequireVO) {
        return customRequireService.addCustomRequire(addCustomRequireVO);
    }

    @PreAuthorize("hasAuthority('user')")
    @PutMapping("/editCustomRequire")
    @ApiOperation("修改定制需求")
    public Result<?> editCustomRequire(@RequestBody TCustomRequire customRequire) {
        return customRequireService.editCustomRequire(customRequire);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除定制需求")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> deleteCustomRequire(@PathVariable Integer id) {
        return customRequireService.deleteCustomRequire(id);
    }

    @GetMapping("/queryPage")
    @ApiOperation("分页查询定制需求列表")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> queryPage(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam(required = false) String key){
        return customRequireService.queryPage(pageNum,pageSize,key);
    }

    @GetMapping("/queryById/{id}")
    @ApiOperation("查询定制需求详情")
    @PreAuthorize("hasAuthority('user')")
    public Result<?> queryById(@PathVariable Integer id){
        return customRequireService.queryRequireDetailById(id);
    }
}
