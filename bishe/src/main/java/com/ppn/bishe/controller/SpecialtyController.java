package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TSpecialty;
import com.ppn.bishe.service.SpecialtyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @auth 潘
 * com.ppn.bishe.controller,
 * 30925
 * 2025/10/11
 */
@RestController
@RequestMapping("/specialty")
@Api(tags = "特产管理")
public class SpecialtyController {

    @Autowired
    private SpecialtyService specialtyService;

    /**
     * 新增特产（管理员）
     */
    @PostMapping("/addSpecialty")
    @ApiOperation("添加特产")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> addSpecialty(@RequestBody TSpecialty specialty) {
        return specialtyService.addSpecialty(specialty);
    }

    /**
     * 分页查询特产列表（公开接口）
     */
    @GetMapping("/list")
    @ApiOperation("分页查询特产列表")
    public Result<PageResult<TSpecialty>> getSpecialtyList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("特产关键字（模糊查询）") @RequestParam(required = false) String key

    ) {
        return specialtyService.getSpecialtyList(pageNum, pageSize, key);
    }

    /**
     * 查询特产详情（公开接口）
     */
    @GetMapping("/detail/{specialtyId}")
    @ApiOperation("查询特产详情")
    public Result<?> getSpecialtyDetail(@ApiParam("特产ID") @PathVariable Integer specialtyId) {
        return specialtyService.getSpecialtyDetail(specialtyId);
    }

    /**
     * 更新特产信息（管理员）
     */
    @PutMapping("/update")
    @ApiOperation("更新特产信息")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> updateSpecialty(@RequestBody TSpecialty specialty) {
        return specialtyService.updateSpecialty(specialty);
    }

    /**
     * 删除特产（管理员）
     */
    @DeleteMapping("/{specialtyId}")
    @ApiOperation("删除特产")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> deleteSpecialty(@ApiParam("特产ID") @PathVariable Integer specialtyId) {
        return specialtyService.deleteSpecialty(specialtyId);
    }

    /**
     * 变更特产状态（上架/下架，管理员）
     */
    @PutMapping("/updateStatus")
    @ApiOperation("变更特产状态（1上架，0下架）")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> updateStatus(
            @ApiParam("特产ID") @RequestParam Integer specialtyId,
            @ApiParam("状态（1上架，0下架）") @RequestParam Integer status
    ) {
        return specialtyService.updateStatus(specialtyId, status);
    }
}
    