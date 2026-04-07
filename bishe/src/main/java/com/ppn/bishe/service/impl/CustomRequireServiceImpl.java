package com.ppn.bishe.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.RequireDTO;
import com.ppn.bishe.entity.*;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.AsyncPlanService;
import com.ppn.bishe.service.CustomRequireService;
import com.ppn.bishe.service.NewAsyncPlanService;
import com.ppn.bishe.vo.AddCustomRequireVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.ppn.bishe.common.RequireStatus.REQUIRE_STATUS_HANDLING;
import static com.ppn.bishe.common.RequireStatus.REQUIRE_STATUS_WAIT;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/15
 */
@Service
@Slf4j
public class CustomRequireServiceImpl extends ServiceImpl<TCustomRequireMapper, TCustomRequire> implements CustomRequireService {
 @Autowired
 private TCustomRequireMapper customRequireMapper;
 @Autowired
 private AsyncPlanService asyncPlanService;
 @Autowired
 private NewAsyncPlanService planService;
 @Autowired
 private TCustomPlanMapper customPlanMapper;
 @Autowired
 private TCustomPlanDetailMapper customPlanDetailMapper;
 @Override
 @Transactional
 public Result<?> addCustomRequire(AddCustomRequireVO addCustomRequireVO) {
  QueryWrapper<TCustomRequire> queryWrapper = new QueryWrapper<>();
  queryWrapper.eq("user_id", getCurrentUser().getUserId())
          // 状态为待处理或处理中时不允许添加新需求
          .in("status", REQUIRE_STATUS_WAIT, REQUIRE_STATUS_HANDLING);

  // 检查是否存在符合条件的订单
  boolean hasUnfinishedRequire = baseMapper.exists(queryWrapper);
  if (hasUnfinishedRequire) {
   return new Result<>(false, StatusCode.ERROR, "您有未完成或待处理的需求，请处理完毕后再添加新需求");
  }
  TCustomRequire tCustomRequire = BeanUtil.copyProperties(addCustomRequireVO, TCustomRequire.class);
  tCustomRequire.setUserId(getCurrentUser().getUserId());
  tCustomRequire.setCreateTime(new Date());
  tCustomRequire.setUpdateTime(new Date());
  tCustomRequire.setStatus(REQUIRE_STATUS_WAIT);
  save(tCustomRequire);
  planService.generateNewPlan(tCustomRequire);
  return new Result<>(true, StatusCode.OK, "添加成功");
 }

 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> editCustomRequire(TCustomRequire customRequire) {
  // 1. 校验主键ID（必须传，否则无法定位记录）
  if (customRequire.getRequireId() == null) {
   return new Result<>(false, StatusCode.ERROR, "需求ID不能为空");
  }

  // 2. 校验需求是否存在
  TCustomRequire oldRequire = getById(customRequire.getRequireId());
  if (oldRequire == null) {
   return new Result<>(false, StatusCode.ERROR, "需求不存在");
  }

  // 3. 校验权限（只能修改自己的需求）
  TUser currentUser = getCurrentUser();
  if (currentUser == null || !oldRequire.getUserId().equals(currentUser.getUserId())) {
   return new Result<>(false, StatusCode.ERROR, "无权修改他人需求");
  }

  // 4. 检查是否修改了preferType字段（修复空指针问题）
  boolean isPreferTypeChanged = false;
  String newPreferType = customRequire.getPreferType();
  String oldPreferType = oldRequire.getPreferType();

  if (newPreferType != null) {
   if (oldPreferType == null || !newPreferType.equals(oldPreferType)) {
    isPreferTypeChanged = true;

    // 4.1 校验标签是否存在
    if (!validatePreferType(newPreferType)) {
     return new Result<>(false, StatusCode.ERROR, "请选择有效的偏好类型");
    }

    // 4.2 检查需求状态是否为"已完成"或"已取消"
    if (!isHadling(oldRequire)) {
     return new Result<>(false, StatusCode.ERROR,
             "只有待处理的需求才能修改偏好类型");
    }
    // 4.3 删除相关的计划和计划详情
    deleteRelatedPlans(oldRequire.getRequireId(), currentUser.getUserId());
    // 4.4 重置状态为待处理，准备重新生成方案
    oldRequire.setStatus(REQUIRE_STATUS_WAIT);
   }
  }

  try {
   // 5. 拷贝非null字段（只更新前端传入的字段，null字段不更新）
   BeanUtil.copyProperties(customRequire, oldRequire, CopyOptions.create().setIgnoreNullValue(true));
   // 6. 更新时间
   oldRequire.setUpdateTime(new Date());
   // 7. 执行更新
   boolean success = updateById(oldRequire);
   if (success) {
    // 8. 如果修改了preferType，使用异步线程池重新生成方案
    if (isPreferTypeChanged) {
     asyncPlanService.asyncGeneratePlan(oldRequire);
     return new Result<>(true, StatusCode.OK, "修改成功，正在重新生成方案");
    }
    return new Result<>(true, StatusCode.OK, "修改成功");
   } else {
    return new Result<>(false, StatusCode.ERROR, "修改失败");
   }

  } catch (Exception e) {
   log.error("修改需求失败，需求ID: {}", customRequire.getRequireId(), e);
   return new Result<>(false, StatusCode.ERROR, "修改失败，系统异常");
  }
 }
 @Autowired
 private TTravelTagMapper travelTagMapper;

 /**
  * 校验偏好类型是否为有效标签
  */
 private boolean validatePreferType(String preferType) {
  if (preferType == null || preferType.trim().isEmpty()) {
   return false;
  }
  return checkTagExists(preferType);
 }

 /**
  * 检查标签是否存在
  */
 private boolean checkTagExists(String tagName) {
  try {
   QueryWrapper<TTravelTag> wrapper = new QueryWrapper<>();
   wrapper.eq("tag_name", tagName);
   return travelTagMapper.selectCount(wrapper) > 0;
  } catch (Exception e) {
   log.error("检查标签存在性失败: {}", tagName, e);
   return false;
  }
 }

 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> deleteCustomRequire(Integer id) {
  TCustomRequire oldRequire = getById(id);
  if(oldRequire == null){
   return new Result<>(false, StatusCode.ERROR, "需求不存在");
  }
  TUser currentUser = getCurrentUser();
  if (!oldRequire.getUserId().equals(currentUser.getUserId())) {
   return new Result<>(false, StatusCode.ERROR, "无权修改他人需求");
  }

  // 只能删除已完成或已取消的需求
  if (!isCompletedOrCancelled(oldRequire)) {
   return new Result<>(false, StatusCode.ERROR, "只能删除已完成或已取消的需求");
  }
  // 删除相关的计划和计划详情
  deleteRelatedPlans(id, currentUser.getUserId());
  // 最后删除需求本身
  boolean success = removeById(id);
  return success ?
          new Result<>(true, StatusCode.OK, "删除成功") :
          new Result<>(false, StatusCode.ERROR, "删除失败");
 }

 private boolean isCompletedOrCancelled(TCustomRequire oldRequire) {
  return "completed".equals(oldRequire.getStatus()) || "cancelled".equals(oldRequire.getStatus())
          || "generate_error".equals(oldRequire.getStatus());
 }

 @Override
 public Result<?> queryPage(Integer pageNum, Integer pageSize, String key) {
  TUser currentUser = getCurrentUser();
  Integer offset = (pageNum - 1) * pageSize;
  Long count = customRequireMapper.countByCondition(currentUser.getUserId(), key);
  List<TCustomRequire> list = customRequireMapper.selectByPage(currentUser.getUserId(),
          offset, pageSize, key);
  PageResult pageResult = new PageResult<>(count, list);
  return new Result<>(true, StatusCode.OK, "查询成功", pageResult);
 }

 @Override
 public Result<?> queryRequireDetailById(Integer id) {
  try {
   // 1. 查询需求基本信息
   TCustomRequire require = getById(id);
   if (require == null) {
    return new Result<>(false, StatusCode.ERROR, "需求不存在");
   }

   // 2. 权限校验（只能查看自己的需求）
   TUser currentUser = getCurrentUser();
   if (currentUser == null || !require.getUserId().equals(currentUser.getUserId())) {
    return new Result<>(false, StatusCode.ERROR, "无权查看他人需求");
   }

   // 3. 创建返回VO
   RequireDTO detailVO = new RequireDTO();
   detailVO.setRequire(require);

   // 4. 只有状态为completed时才查询计划和明细
   boolean isCompleted = "completed".equals(require.getStatus());
   detailVO.setCanViewPlan(isCompleted);

   if (isCompleted) {
    // 查询关联的计划
    TCustomPlan plan = customPlanMapper.selectOne(new QueryWrapper<TCustomPlan>()
            .eq("require_id", id)
            .eq("user_id", currentUser.getUserId()));
    detailVO.setPlan(plan);

    // 如果计划存在，查询计划明细
    if (plan != null) {
     List<TCustomPlanDetail> planDetails = customPlanDetailMapper.selectList(
             new QueryWrapper<TCustomPlanDetail>()
                     .eq("plan_id", plan.getPlanId())
                     .orderByAsc("day_num",
                             "FIELD(time_period, '上午', '下午', '晚上', '午餐', '晚餐')"));
     detailVO.setPlanDetails(planDetails);
    }
   }

   return new Result<>(true, StatusCode.OK, "查询成功", detailVO);

  } catch (Exception e) {
   log.error("查询需求详情失败，需求ID: {}", id, e);
   return new Result<>(false, StatusCode.ERROR, "查询失败，系统异常");
  }
 }

 /**
  * 检查需求状态是否为"已完成"或"已取消"
  */
 private boolean isHadling(TCustomRequire require) {
  return "handling".equals(require.getStatus());
 }

 /**
  * 删除与需求相关的所有计划和计划详情
  */
 private void deleteRelatedPlans(Integer requireId, Integer userId) {
  try {
   // 查找相关的计划
   TCustomPlan plan = customPlanMapper.selectOne(new QueryWrapper<TCustomPlan>()
           .eq("require_id", requireId)
           .eq("user_id", userId));

   // 如果计划存在，删除相关的计划详情和计划
   if (plan != null) {
    // 删除有关的计划详情
    List<TCustomPlanDetail> detailList = customPlanDetailMapper.selectList(new QueryWrapper<TCustomPlanDetail>()
            .eq("plan_id", plan.getPlanId()));

    if (!detailList.isEmpty()) {
     List<Integer> collect = detailList.stream()
             .map(TCustomPlanDetail::getDetailId)
             .collect(Collectors.toList());
     customPlanDetailMapper.deleteByIds(collect);
     log.info("删除需求[{}]的{}条计划详情", requireId, detailList.size());
    }

    // 删除有关的计划
    customPlanMapper.deleteById(plan.getPlanId());
    log.info("删除需求[{}]的计划，planId: {}", requireId, plan.getPlanId());
   } else {
    log.info("需求[{}]没有关联的计划，跳过删除", requireId);
   }
  } catch (Exception e) {
   log.error("删除需求[{}]相关计划失败", requireId, e);
   throw new RuntimeException("删除相关计划失败", e);
  }
 }

 @Autowired
 private TUserMapper userMapper;
 private TUser getCurrentUser(){
  String username = SecurityUtil.getCurrentUsername();
  return userMapper.getUserByName(username);
 }
}
