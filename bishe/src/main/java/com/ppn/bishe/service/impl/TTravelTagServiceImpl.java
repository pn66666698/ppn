package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.*;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.TTravelTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/14
 */
@Service
@Slf4j
public class TTravelTagServiceImpl extends ServiceImpl<TTravelTagMapper, TTravelTag> implements TTravelTagService {

 @Autowired
 private TTravelTagMapper tagMapper;

 @Autowired
 private TResourceTagMapper resourceTagMapper;

 @Autowired
 private THotelMerchantMapper hotelMerchantMapper;

 @Autowired
 private TScenicSpotMapper spotMapper;
 /**
  * 分页查询标签（支持类型筛选+关键词搜索）
  */
 @Override
 public Result<?> queryTagPage(Integer pageNum, Integer pageSize, String tagType, String keyword) {
  // 计算分页偏移量
  int offset = (pageNum - 1) * pageSize;
  // 1. 查询当前页标签列表
  List<TTravelTag> tagList = tagMapper.selectTagPage(
          offset, pageSize, tagType, keyword
  );
  // 2. 查询总条数（用于分页控件）
  Long total = tagMapper.countTagPage(tagType, keyword);
  // 3. 组装分页结果（包含总条数、总页数、当前页数据）
  PageResult<TTravelTag> pageResult = new PageResult<>(
          total,
          tagList
  );
  return new Result<>(true, OK, "查询成功", pageResult);
 }

 @Override
 public Result<?> addTag(TTravelTag tag) {
  boolean result = save(tag);
  if(result ){
   return new Result<>(true, OK, "添加成功");
  }
  return new Result<>(false, ERROR, "添加失败");
 }

 @Override
 public Result<?> updateTag(TTravelTag tag) {
  TTravelTag oldTag = getById(tag.getTagId());
  if(oldTag == null){
   return new Result<>(false, ERROR, "标签不存在");
  }
  boolean result = updateById(tag);
  if(result){
   return new Result<>(true, OK, "修改成功");
  }
  return new Result<>(false, ERROR, "修改失败");
 }

 @Override
 public Result<?> deleteTag(Integer tagId) {
  TTravelTag tag = getById(tagId);
  if(tag == null){
   return new Result<>(false, ERROR, "标签不存在");
  }
  boolean result = removeById(tagId);
  if(result){
   return new Result<>(true, OK, "删除成功");
  }
  return new Result<>(false, ERROR, "删除失败");
 }

 @Override
 public Result<?> getTagList(String tagType) {
  QueryWrapper queryWrapper = new QueryWrapper<>();
  queryWrapper.eq("tag_type", tagType);
  List<TTravelTag> tagList = tagMapper.selectList(queryWrapper);
  return new Result<>(true, OK, "查询成功", tagList);
 }

 @Override
 public Result<?> getTagById(Integer tagId) {
  TTravelTag tag = getById(tagId);
  if(tag != null){
   return new Result<>(true, OK, "查询成功", tag);
  }
  return new Result<>(false, ERROR, "标签不存在");
 }

 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> bindResourceTag(Integer resourceId, List<Integer> tagIds) {
  try {
   TUser user = getCurrentUser();
   if (user == null) {
    return new Result<>(false, ERROR, "用户不存在");
   }

   TScenicSpot spot = spotMapper.selectById(resourceId);
   if (spot == null) {
    return new Result<>(false, ERROR, "景点不存在");
   }

   // 标签去重
   List<Integer> distinctTagIds = tagIds.stream().distinct().collect(Collectors.toList());
   if (distinctTagIds.isEmpty()) {
    return new Result<>(false, ERROR, "标签ID列表不能为空");
   }

   // 验证用户权限和资源归属
   boolean isAdmin = "admin".equals(user.getRole());
   boolean isRouteMerchant = "route_merchant".equals(user.getRole());

   if (!isAdmin && !isRouteMerchant) {
    return new Result<>(false, ERROR, "权限不足，仅管理员和旅游商家可操作");
   }
   // 商家验证资源归属
   if (isRouteMerchant) {
    THotelMerchant merchant = hotelMerchantMapper.selectByUserId(user.getUserId());
    if (merchant == null) {
     return new Result<>(false, ERROR, "您不是旅游商家，无法绑定标签");
    }
    // 验证景点是否属于该商家
    if ( !spot.getMerchantId().equals(merchant.getMerchantId()) && spot.getMerchantId() == null) {
     return new Result<>(false, ERROR, "您不是该景点的商家，无法绑定标签");
    }
   }
   // 查询有效的景点类型标签
   List<TTravelTag> validTags = tagMapper.selectValidTagsByType(distinctTagIds, "scenic");
   List<Integer> validTagIds = validTags.stream()
           .map(TTravelTag::getTagId)
           .collect(Collectors.toList());
   // 识别不存在或类型不符的标签
   List<Integer> invalidTagIds = distinctTagIds.stream()
           .filter(id -> !validTagIds.contains(id))
           .collect(Collectors.toList());
   // 查询已绑定的标签
   List<TResourceTag> existingTags = resourceTagMapper.selectList(
           new QueryWrapper<TResourceTag>()
                   .eq("resource_id", resourceId)
                   .eq("resource_type", "scenic")
   );
   List<Integer> existingTagIds = existingTags.stream()
           .map(TResourceTag::getTagId) // 修正：使用getTagId()
           .collect(Collectors.toList());
   // 删除已绑定但不在新标签列表中的标签
   if (!existingTagIds.isEmpty()) {
    List<Integer> tagsToRemove = existingTagIds.stream()
            .filter(id -> !validTagIds.contains(id))
            .collect(Collectors.toList());
    if (!tagsToRemove.isEmpty()) {
     resourceTagMapper.delete(new QueryWrapper<TResourceTag>()
             .eq("resource_id", resourceId)
             .eq("resource_type", "scenic")
             .in("tag_id", tagsToRemove));
    }
   }

   // 新增未绑定的标签
   List<Integer> tagsToAdd = validTagIds.stream()
           .filter(id -> !existingTagIds.contains(id))
           .collect(Collectors.toList());

   if (!tagsToAdd.isEmpty()) {
    // 建议使用批量插入提高效率
    List<TResourceTag> resourceTags = tagsToAdd.stream().map(tagId -> {
     TResourceTag resourceTag = new TResourceTag();
     resourceTag.setResourceType("scenic");
     resourceTag.setResourceId(resourceId);
     resourceTag.setTagId(tagId);
     return resourceTag;
    }).collect(Collectors.toList());

    // 假设有批量插入方法
//    resourceTagMapper.batchInsert(resourceTags);
    // 如果没有批量插入方法，可以使用循环
     resourceTags.forEach(resourceTagMapper::insert);
   }

   // 准备返回结果
   Map<String, Object> resultData = new HashMap<>();
   resultData.put("已绑定的标签", validTagIds);
   resultData.put("新增标签", tagsToAdd);
   resultData.put("不存在或类型不符的标签", invalidTagIds);

   return new Result<>(true, OK, "绑定成功", resultData);

  } catch (Exception e) {
   log.error("绑定标签失败", e); // 记录详细错误信息
   return new Result<>(false, ERROR, "绑定失败：" + e.getMessage());
  }
 }

 /**
  * 取消绑定资源标签
  * @param resourceId 资源ID（景点ID）
  * @param tagIds 需要取消绑定的标签ID列表
  * @return 操作结果
  */
 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> unbindResourceTag(Integer resourceId, List<Integer> tagIds) {
  try {
   // 1. 验证当前用户
   TUser user = getCurrentUser();
   if (user == null) {
    return new Result<>(false, ERROR, "用户不存在或未登录");
   }

   // 2. 验证景点资源存在
   TScenicSpot spot = spotMapper.selectById(resourceId);
   if (spot == null) {
    return new Result<>(false, ERROR, "景点不存在");
   }

   // 3. 验证用户权限
   String userRole = user.getRole().toString();
   if (!"admin".equals(userRole) && !"route_merchant".equals(userRole)) {
    return new Result<>(false, ERROR, "权限不足，仅管理员和旅游商家可操作");
   }

   // 4. 商家验证资源归属
   if ("route_merchant".equals(userRole)) {
    THotelMerchant merchant = hotelMerchantMapper.selectByUserId(user.getUserId());
    if (merchant == null) {
     return new Result<>(false, ERROR, "您不是旅游商家，无法操作标签");
    }

    if (spot.getMerchantId() == null && !spot.getMerchantId().equals(merchant.getMerchantId())) {
     return new Result<>(false, ERROR, "您不是该景点的商家，无法操作标签");
    }
   }

   // 5. 处理标签ID（去重和空值判断）
   if (tagIds == null || tagIds.isEmpty()) {
    return new Result<>(false, ERROR, "标签ID列表不能为空");
   }
   List<Integer> distinctTagIds = tagIds.stream().distinct().collect(Collectors.toList());

   // 6. 查询该资源已绑定的标签
   QueryWrapper<TResourceTag> queryWrapper = new QueryWrapper<>();
   queryWrapper.eq("resource_id", resourceId)
           .eq("resource_type", "scenic")
           .in("tag_id", distinctTagIds);

   List<TResourceTag> boundTags = resourceTagMapper.selectList(queryWrapper);
   List<Integer> actuallyBoundIds = boundTags.stream()
           .map(TResourceTag::getTagId)
           .collect(Collectors.toList());

   // 7. 识别未绑定的标签ID
   List<Integer> unboundTagIds = distinctTagIds.stream()
           .filter(id -> !actuallyBoundIds.contains(id))
           .collect(Collectors.toList());

   // 8. 执行取消绑定操作
   if (!actuallyBoundIds.isEmpty()) {
    resourceTagMapper.delete(queryWrapper);
    log.info("资源 {} 成功取消绑定标签: {}", resourceId, actuallyBoundIds);
   }

   // 9. 准备返回结果
   Map<String, Object> resultData = new HashMap<>();
   resultData.put("resourceId", resourceId);
   resultData.put("成功取消绑定的标签", actuallyBoundIds);
   resultData.put("未绑定的标签（无需取消）", unboundTagIds);

   String message = String.format("成功取消绑定 %d 个标签", actuallyBoundIds.size());
   if (!unboundTagIds.isEmpty()) {
    message += String.format("，%d 个标签未绑定无需取消", unboundTagIds.size());
   }

   return new Result<>(true, OK, message, resultData);

  } catch (Exception e) {
   log.error("取消绑定标签失败", e);
   return new Result<>(false, ERROR, "取消绑定失败：" + e.getMessage());
  }
 }

 @Override
 public Result<?> getResourceTagList(Integer resourceId) {
  List<TTravelTag> tTravelTags = tagMapper.selectByResourceId(resourceId);
  return new Result<>(true, OK, "获取成功", tTravelTags);

 }

 @Override
 public Result<?> getAll() {
  List<TTravelTag> tTravelTags = tagMapper.selectList(null);
  return new Result<>(true, OK, "获取成功", tTravelTags);
 }


 @Autowired
 private TUserMapper userMapper;
 private TUser getCurrentUser(){
  String username = SecurityUtil.getCurrentUsername();
  return userMapper.getUserByName( username);
 }
}
