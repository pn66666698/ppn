package com.ppn.bishe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.entity.THotel;
import com.ppn.bishe.entity.THotelImage;
import com.ppn.bishe.entity.THotelMerchant;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.THotelImageMapper;
import com.ppn.bishe.mapper.THotelMapper;
import com.ppn.bishe.mapper.THotelMerchantMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/10
 */
@RestController
@RequestMapping("/hotelImage")
@Api(tags = "酒店图片管理")
@Slf4j
public class HotelImageController {
 @Autowired
 private THotelImageMapper imageMapper;
 @Autowired
 private TUserMapper userMapper;

 @Autowired
 private THotelMerchantMapper hotelMerchantMapper;

 @Autowired
 private THotelMapper hotelMapper;
 // 单次批量删除最大数量限制
 private static final int BATCH_DELETE_MAX = 10;
 @PostMapping("/addImage/{hotelId}") // 修复路径变量名
 @ApiOperation("添加轮播图")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 public Result<?> addHotelImage(
         @PathVariable Integer hotelId,
         @RequestParam String url) {
  try {
   // 参数校验
   if (hotelId == null || hotelId <= 0) {
    return new Result<>(false, StatusCode.ERROR, "酒店ID必须为正整数");
   }
   if (url == null || url.trim().isEmpty()) {
    return new Result<>(false, StatusCode.ERROR, "图片URL不能为空");
   }
   // 校验酒店存在
   THotel hotel = hotelMapper.selectById(hotelId);
   if (hotel == null) {
    return new Result<>(false, StatusCode.ERROR, "该酒店不存在");
   }
   // 获取当前用户
   String username = SecurityUtil.getCurrentUsername();
   TUser user = userMapper.getUserByName(username);
   // 权限判断：Admin直接添加
   if ("admin".equals(user.getRole().toString())) {
    return doAddImage(hotelId, url);
   }
   // 权限判断：商家需校验归属
   THotelMerchant merchant = hotelMerchantMapper.selectByUserId(user.getUserId());
   if (merchant == null) {
    return new Result<>(false, StatusCode.ERROR, "您不是酒店商家，无法添加图片");
   }
   if (!hotel.getMerchantId().equals(merchant.getMerchantId())) { // 修复比较方式
    return new Result<>(false, StatusCode.ERROR, "您不是该酒店的商家，无法添加图片");
   }

   // 商家添加轮播图
   return doAddImage(hotelId, url);

  } catch (Exception e) {
   log.error("添加轮播图失败：hotelId={}, url={}", hotelId, url, e);
   return new Result<>(false, StatusCode.ERROR, "添加失败：系统异常");
  }
 }


 /**
  * 删除轮播图并自动调整剩余图片排序
  * 核心逻辑：删除后将后续图片的sort依次减1，保证排序连续
  */
 @DeleteMapping("/deleteCarousel/{imageId}")
 @ApiOperation("删除轮播图（自动调整排序）")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 @Transactional(rollbackFor = Exception.class) // 事务保证：删除和排序调整要么同时成功，要么同时失败
 public Result<?> deleteCarousel(
         @ApiParam(value = "轮播图ID", required = true, example = "1")
         @PathVariable Integer imageId) {
  try {
   // 1. 参数校验
   if (imageId == null || imageId <= 0) {
    return new Result<>(false, StatusCode.ERROR, "轮播图ID必须为正整数");
   }

   // 2. 校验轮播图是否存在，且为轮播图类型
   THotelImage image = imageMapper.selectById(imageId);
   if (image == null) {
    return new Result<>(false, StatusCode.ERROR, "该轮播图不存在或已被删除");
   }
   if (image.getImageType() != 1) {
    return new Result<>(false, StatusCode.ERROR, "只能删除轮播图类型的图片");
   }
   Integer hotelId = image.getHotelId(); // 记录所属酒店ID，用于后续权限校验和排序调整

   // 3. 校验酒店是否存在
   THotel hotel = hotelMapper.selectById(hotelId);
   if (hotel == null) {
    return new Result<>(false, StatusCode.ERROR, "轮播图所属酒店不存在");
   }

   // 4. 权限校验（管理员可删除任意，商家只能删除自己的）
   String username = SecurityUtil.getCurrentUsername();
   TUser user = userMapper.getUserByName(username);
   if (!"admin".equals(user.getRole().toString())) {
    // 非管理员：校验是否为酒店所属商家
    THotelMerchant merchant = hotelMerchantMapper.selectByUserId(user.getUserId());
    if (merchant == null || !hotel.getMerchantId().equals(merchant.getMerchantId())) {
     log.warn("商家[{}]尝试删除非自己的轮播图：imageId={}, hotelId={}", username, imageId, hotelId);
     return new Result<>(false, StatusCode.ERROR, "无权限删除该轮播图");
    }
   }

   // 5. 记录被删除图片的排序值（用于后续调整其他图片）
   int deletedSort = image.getSort();

   // 6. 执行删除操作
   int deleteCount = imageMapper.deleteById(imageId);
   if (deleteCount <= 0) {
    log.error("删除轮播图失败：数据库执行失败，imageId={}", imageId);
    return new Result<>(false, StatusCode.ERROR, "删除失败，请重试");
   }

   // 7. 调整剩余轮播图的排序（核心逻辑）
   // 7.1 查询该酒店剩余的轮播图，且排序值大于被删除的图片（这些需要前移）
   List<THotelImage> remainingImages = imageMapper.selectList(
           new QueryWrapper<THotelImage>()
                   .eq("hotel_id", hotelId)
                   .eq("image_type",1)
                   .gt("sort", deletedSort) // 只查询排序在被删除图片之后的
                   .orderByAsc("sort") // 按原排序升序查询，保证调整后顺序正确
   );

   // 7.2 批量更新排序值（每个图片的sort减1）
   if (!remainingImages.isEmpty()) {
    List<THotelImage> updateList = remainingImages.stream().map(img -> {
     THotelImage updateImg = new THotelImage();
     updateImg.setImageId(img.getImageId());
     updateImg.setSort(img.getSort() - 1); // 排序值减1
     return updateImg;
    }).collect(Collectors.toList());

    // 批量更新（若使用MyBatis-Plus，可自定义批量更新方法）
    updateList.forEach(img -> imageMapper.updateById(img));
    log.info("调整轮播图排序：hotelId={}，被删除排序={}，调整数量={}",
            hotelId, deletedSort, updateList.size());
   }

   log.info("轮播图删除成功：imageId={}，hotelId={}，操作人={}", imageId, hotelId, username);
   return new Result<>(true, StatusCode.OK, "轮播图删除成功");

  } catch (Exception e) {
   log.error("删除轮播图异常：imageId={}", imageId, e);
   return new Result<>(false, StatusCode.ERROR, "删除失败：系统异常");
  }
 }

 /**
  * 批量删除轮播图
  * 特性：
  * 1. 仅允许删除同一酒店的轮播图
  * 2. 自动调整剩余图片排序（保持连续）
  * 3. 事务保证操作原子性
  */
 @DeleteMapping("/batchDelete")
 @ApiOperation("批量删除轮播图")
 @PreAuthorize("hasAnyAuthority('admin','hotel_merchant')")
 @Transactional(rollbackFor = Exception.class)
 public Result<?> batchDeleteCarousel(
         @ApiParam(value = "轮播图ID列表", required = true)
         @RequestBody List<Integer> imageIdList) {
  try {
   // 1. 基础参数校验
   if (imageIdList == null || imageIdList.isEmpty()) {
    return new Result<>(false, StatusCode.ERROR, "请选择至少一张轮播图");
   }
   if (imageIdList.size() > BATCH_DELETE_MAX) {
    return new Result<>(false, StatusCode.ERROR, "单次最多删除" + BATCH_DELETE_MAX + "张轮播图");
   }
   // 校验ID合法性
   boolean hasInvalidId = imageIdList.stream().anyMatch(id -> id == null || id <= 0);
   if (hasInvalidId) {
    return new Result<>(false, StatusCode.ERROR, "轮播图ID必须为正整数");
   }

   // 2. 查询待删除的轮播图信息
   List<THotelImage> imagesToDelete = imageMapper.selectBatchIds(imageIdList);
   if (imagesToDelete.isEmpty()) {
    return new Result<>(false, StatusCode.ERROR, "所选轮播图不存在或已被删除");
   }

   // 3. 验证所有图片属于同一酒店且为轮播图类型
   Integer targetHotelId = imagesToDelete.get(0).getHotelId();
   for (THotelImage image : imagesToDelete) {
    // 校验图片类型
    if (image.getImageType() != 1) {
     return new Result<>(false, StatusCode.ERROR, "只能删除轮播图类型的图片（ID:" + image.getImageId() + "）");
    }
    // 校验酒店一致性
    if (!image.getHotelId().equals(targetHotelId)) {
     return new Result<>(false, StatusCode.ERROR, "只能批量删除同一酒店的轮播图");
    }
   }

   // 4. 验证酒店存在性
   THotel hotel = hotelMapper.selectById(targetHotelId);
   if (hotel == null) {
    return new Result<>(false, StatusCode.ERROR, "轮播图所属酒店不存在");
   }

   // 5. 权限校验
   String username = SecurityUtil.getCurrentUsername();
   TUser currentUser = userMapper.getUserByName(username);
   if (!"admin".equals(currentUser.getRole().toString())) {
    // 商家角色：验证是否为酒店所属商家
    THotelMerchant merchant = hotelMerchantMapper.selectByUserId(currentUser.getUserId());
    if (merchant == null) {
     return new Result<>(false, StatusCode.ERROR, "您不是酒店商家，无操作权限");
    }
    if (!merchant.getMerchantId().equals(hotel.getMerchantId())) {
     return new Result<>(false, StatusCode.ERROR, "无权限删除其他商家的轮播图");
    }
   }

   // 6. 记录待删除的排序值（用于后续调整）
   Set<Integer> deletedSortSet = imagesToDelete.stream()
           .map(THotelImage::getSort)
           .collect(Collectors.toSet());

   // 7. 执行批量删除
   int deleteCount = imageMapper.deleteBatchIds(imageIdList);
   log.info("批量删除轮播图：酒店ID={}, 删除数量={}, 操作人={}",
           targetHotelId, deleteCount, username);

   // 8. 调整剩余轮播图的排序（核心逻辑）
   // 8.1 查询剩余的轮播图（按原排序升序）
   List<THotelImage> remainingImages = imageMapper.selectList(
           new QueryWrapper<THotelImage>()
                   .eq("hotel_id", targetHotelId)
                   .eq("image_type", 1)
                   .orderByAsc("sort")
   );

   // 8.2 重新计算排序值（跳过已删除的排序）
   int newSort = 1;
   for (THotelImage image : remainingImages) {
    // 如果当前排序不在删除列表中，更新为连续排序
    if (!deletedSortSet.contains(image.getSort())) {
     image.setSort(newSort);
     imageMapper.updateById(image);
     newSort++;
    }
   }

   return new Result<>(true, StatusCode.OK, "成功删除" + deleteCount + "张轮播图，排序已自动调整");

  } catch (Exception e) {
   log.error("批量删除轮播图异常：imageIdList={}", imageIdList, e);
   return new Result<>(false, StatusCode.ERROR, "删除失败：" + e.getMessage());
  }
 }

 @GetMapping("/getCarousel/{hotelId}")
 @ApiOperation("获取酒店轮播图")
 public Result<?> getCarousel(@PathVariable Integer hotelId) {
  if(hotelId == null || hotelId <= 0){
   return new Result<>(false, StatusCode.ERROR, "酒店ID必须为正整数");
  }
  THotel hotel = hotelMapper.selectById(hotelId);
  if(hotel == null){
   return new Result<>(false, StatusCode.ERROR, "该酒店不存在");
  }
  List<THotelImage> list = imageMapper.selectList(new QueryWrapper<THotelImage>().eq("hotel_id", hotelId)
          .eq("image_type", 1));
  return new Result<>(true, StatusCode.OK, "查询成功", list);
 }

  // 公共添加方法
 private Result<?> doAddImage(Integer hotelId, String url) {
  List<THotelImage> list = imageMapper.selectList(
          new QueryWrapper<THotelImage>()
                  .eq("hotel_id", hotelId)
                  .eq("image_type", 1) // 使用常量
  );
  long count = list.size(); // 优化计数方式
  if (count >= 10) { // 修复数量判断
   return new Result<>(false, StatusCode.ERROR, "最多添加10张图片");
  }
  THotelImage image = new THotelImage();
  image.setHotelId(hotelId);
  image.setImageUrl(url);
  image.setImageType(1);
  image.setSort((int) (count + 1));
  image.setCreateTime(LocalDateTime.now());
  imageMapper.insert(image);
  return new Result<>(true, StatusCode.OK, "添加成功");
 }
}
