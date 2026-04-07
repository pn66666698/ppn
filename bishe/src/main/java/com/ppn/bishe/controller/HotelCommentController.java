package com.ppn.bishe.controller;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.HotelCommentDTO;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.service.HotelCommentService;
import com.ppn.bishe.vo.HotelCommentVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/10
 */
@RestController
@RequestMapping("/hotelComment")
@Api(tags = "酒店点评管理")
public class HotelCommentController {
 @Autowired
 private HotelCommentService hotelCommentService;


 /**
  * 分页条件查询酒店点评
  * 支持按评分筛选，默认按评价时间倒序
  */
 @GetMapping("/page/{hotelId}")
 @ApiOperation("分页查询酒店点评")
 public Result<PageResult<HotelCommentDTO>> queryPage(
         @PathVariable @NotNull(message = "酒店ID不能为空") Integer hotelId,
         @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码不能小于1") Integer pageNum,
         @RequestParam(defaultValue = "10") @Min(value = 1, message = "每页条数不能小于1") Integer pageSize,
         @RequestParam(required = false) @Min(value = 1, message = "评分必须为1-5分")
         @Max(value = 5, message = "评分必须为1-5分") Integer score) { // 新增评分筛选条件

  PageResult<HotelCommentDTO> result = hotelCommentService.queryCommentPage(
          hotelId, pageNum, pageSize, score);
  return new Result<>(true,OK,"查询成功", result);
 }

 /**
  * 删除酒店点评
  * 不同角色有不同权限
  */
 @DeleteMapping("/{commentId}")
 @ApiOperation("删除酒店点评")

 public Result<?> deleteComment(@PathVariable Integer commentId) {
  return hotelCommentService.deleteComment(commentId);
 }

 @PostMapping("/add/{hotelId}")
 @ApiOperation("添加酒店点评")
 @PreAuthorize("hasAnyAuthority('user')") // 仅普通用户可点评
 public Result<?> addComment(@RequestBody HotelCommentVO hotelCommentVO,@PathVariable Integer hotelId) {
  return hotelCommentService.addComment(hotelId,hotelCommentVO);
 }



}
