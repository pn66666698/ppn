package com.ppn.bishe.controller;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/14
 */

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TTravelTag;
import com.ppn.bishe.service.TTravelTagService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/travelTag")
@Api(tags = "标签管理")
public class TTravelTagController {
    @Autowired
    private TTravelTagService tTravelTagService;


    @GetMapping("/getAll")
    @ApiOperation("获取所有标签")
    public Result<?> getAll(){
        return tTravelTagService.getAll();
    }
    /**
     * 1. 分页查询标签（支持类型筛选+关键词搜索）
     * 前端场景：标签管理页面、带搜索的标签选择器
     */
    @GetMapping("/page")
    @ApiOperation("分页查询标签（支持筛选和搜索）")
    public Result<?> queryTagPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String tagType, // 可选：按类型筛选
            @RequestParam(required = false) String keyword) { // 可选：按标签名搜索
        return tTravelTagService.queryTagPage(pageNum, pageSize, tagType, keyword);
    }

    /**
     * 新增标签
     * 权限：管理员（所有类型）、商家（仅旅游线路类型）
     */
    @PostMapping("/add")
    @ApiOperation("新增标签")
    @PreAuthorize("hasAnyAuthority('admin','route_merchant')")
    public Result<?> addTag(@RequestBody TTravelTag tag) {
        return tTravelTagService.addTag(tag);
    }

    /**
     * 修改标签
     * 权限：管理员（所有类型）、商家（仅旅游线路类型）
     */
    @PutMapping("/update")
    @ApiOperation("修改标签")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> updateTag(@RequestBody TTravelTag tag) {
        return tTravelTagService.updateTag(tag);
    }

    @DeleteMapping("/{tagId}")
    @ApiOperation("删除标签")
    @PreAuthorize("hasAuthority('admin')")
    public Result<?> deleteTag(@PathVariable Integer tagId) {
        return tTravelTagService.deleteTag(tagId);
    }

    @GetMapping("/list")
    @ApiOperation("按照类型查找标签")
    public Result<?> getTagList(@RequestParam String tagType) {
        return tTravelTagService.getTagList(tagType);
    }

    /**
     * 查询单个标签详情
     */
    @GetMapping("/{tagId}")
    @ApiOperation("查询标签详情")
    public Result<?> getTagById(@PathVariable Integer tagId) {
        return tTravelTagService.getTagById(tagId);
    }

    @PostMapping("/bindResourceTag/{resourceId}")
    @ApiOperation("绑定资源标签")
    @PreAuthorize("hasAnyAuthority('admin','route_merchant')")
    public Result<?> bindResourceTag(@PathVariable Integer resourceId,
                                     @RequestBody List<Integer> tagIds) {
        return tTravelTagService.bindResourceTag(resourceId, tagIds);
    }


    @PutMapping("/unbindResourceTag/{resourceId}")
    @ApiOperation("解绑资源标签")
    @PreAuthorize("hasAnyAuthority('admin','route_merchant')")
    public Result<?> unbindResourceTag(@PathVariable Integer resourceId,
                                       @RequestBody List<Integer> tagIds) {
        return tTravelTagService.unbindResourceTag(resourceId,tagIds);
    }


    @GetMapping("/tags/{resourceId}")
    @ApiOperation("查询资源标签列表")

    public Result<?> getResourceTagList(@PathVariable Integer resourceId) {
        return tTravelTagService.getResourceTagList(resourceId);
    }

}
