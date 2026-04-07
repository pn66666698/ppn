package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TScenicSpot;
import com.ppn.bishe.service.ScenicSpotService;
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
 * 2025/10/12
 */
@RestController
@RequestMapping("/scenic")
@Api(tags = "景点管理")
public class  ScenicSpotController {

    @Autowired
    private ScenicSpotService scenicSpotService;

    /**
     * 新增景点（管理员）
     */
    @PostMapping("/addScenicSpot")
    @ApiOperation("添加景点")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> addScenicSpot(@RequestBody TScenicSpot scenicSpot) {
        return scenicSpotService.addScenicSpot(scenicSpot);
    }

    /**
     * 分页查询景点列表（公开接口）
     */
    @GetMapping("/list")
    @ApiOperation("分页查询景点列表")
    public Result<PageResult<TScenicSpot>> getScenicList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("景点关键字（模糊查询）") @RequestParam(required = false) String key
    ) {
        return scenicSpotService.getScenicList(pageNum, pageSize, key);
    }

    /**
     * 查询景点详情（公开接口）
     */
    @GetMapping("/detail/{spotId}")
    @ApiOperation("查询景点详情")
    public Result<?> getScenicDetail(@ApiParam("景点ID") @PathVariable Integer spotId) {
        return scenicSpotService.getScenicDetail(spotId);
    }

    /**
     * 更新景点信息（管理员）
     */
    @PutMapping("/update")
    @ApiOperation("更新景点信息")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> updateScenicSpot(@RequestBody TScenicSpot scenicSpot) {
        return scenicSpotService.updateScenicSpot(scenicSpot);
    }

    /**
     * 删除景点（管理员）
     */
    @DeleteMapping("/{spotId}")
    @ApiOperation("删除景点")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> deleteScenicSpot(@ApiParam("景点ID") @PathVariable Integer spotId) {
        return scenicSpotService.deleteScenicSpot(spotId);
    }

    /**
     * 变更景点状态（开放/关闭，管理员）
     */
    @PutMapping("/updateStatus")
    @ApiOperation("变更景点状态（1开放，0关闭）")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> updateStatus(
            @ApiParam("景点ID") @RequestParam Integer spotId,
            @ApiParam("状态（1开放，0关闭）") @RequestParam Integer status
    ) {
        return scenicSpotService.updateStatus(spotId, status);
    }
}
    