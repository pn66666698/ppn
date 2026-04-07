package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.dto.RequireDTO;
import com.ppn.bishe.entity.TCustomPlan;
import com.ppn.bishe.entity.TCustomPlanDetail;
import com.ppn.bishe.entity.TCustomRequire;
import com.ppn.bishe.mapper.AdminRequireMapper;
import com.ppn.bishe.mapper.TCustomPlanDetailMapper;
import com.ppn.bishe.mapper.TCustomPlanMapper;
import com.ppn.bishe.mapper.TCustomRequireMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.AdminRequireService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/27
 */
@Service
@Slf4j
public class AdminRequireServiceImpl implements AdminRequireService {
 @Autowired
 private AdminRequireMapper adminRequireMapper;
 @Autowired
 private TCustomRequireMapper tCustomRequireMapper;
 @Autowired
 private TCustomPlanMapper planMapper;
 @Autowired
 private TCustomPlanDetailMapper detailMapper;
 @Override
 public Result<?> queryPage(Integer pageNum, Integer pageSize, String key) {
  Integer offset = (pageNum - 1) * pageSize;
  Long count = adminRequireMapper.countByCondition(key);
  List<TCustomRequire> list = adminRequireMapper.selectByPage(offset, pageSize, key);
  PageResult pageResult = new PageResult(count,list);
  return new Result<>(true, StatusCode.OK, "查询成功", pageResult);

 }

 @Override
 public Result<?> queryDetail(Integer id) {
  try {
   // 1. 查询需求基本信息
   TCustomRequire require = tCustomRequireMapper.selectByPrimaryKey( id);
   if (require == null) {
    return new Result<>(false, StatusCode.ERROR, "需求不存在");
   }



   // 3. 创建返回VO
   RequireDTO detailVO = new RequireDTO();
   detailVO.setRequire(require);


   detailVO.setCanViewPlan(true);

    // 查询关联的计划
    TCustomPlan plan = planMapper.selectOne(new QueryWrapper<TCustomPlan>()
            .eq("require_id", id));
    detailVO.setPlan(plan);

    // 如果计划存在，查询计划明细
    if (plan != null) {
     List<TCustomPlanDetail> planDetails = detailMapper.selectList(
             new QueryWrapper<TCustomPlanDetail>()
                     .eq("plan_id", plan.getPlanId())
                     .orderByAsc("day_num",
                             "FIELD(time_period, '上午', '下午', '晚上', '午餐', '晚餐')"));
     detailVO.setPlanDetails(planDetails);

   }

   return new Result<>(true, StatusCode.OK, "查询成功", detailVO);

  } catch (Exception e) {
   log.error("查询需求详情失败，需求ID: {}", id, e);
   return new Result<>(false, StatusCode.ERROR, "查询失败，系统异常");
  }
 }

 @Transactional(rollbackFor = Exception.class)
 @Override
 public Result<?> delete(Integer id){
  try {
   TCustomRequire require = tCustomRequireMapper.selectByPrimaryKey(id);
   if(require == null){
    return new Result<>(false, StatusCode.ERROR, "需求不存在");
   }
   TCustomPlan plan = planMapper.selectOne(new QueryWrapper<TCustomPlan>()
           .eq("require_id", id));
   if (plan != null) {
    List<TCustomPlanDetail> details = detailMapper.selectList(new QueryWrapper<TCustomPlanDetail>()
           .eq("plan_id", plan.getPlanId()));
    if (details.size()>0) {
     detailMapper.delete(new QueryWrapper<TCustomPlanDetail>()
             .eq("plan_id", plan.getPlanId()));
    }
    planMapper.deleteById(plan.getPlanId());
   }
   tCustomRequireMapper.deleteById(id);
   return new Result<>(true, StatusCode.OK, "删除成功");
  } catch (Exception e) {
   log.info("删除需求[{}]失败", id);
   throw new RuntimeException(e);
  }
 }

 @Override
 public Result<?> updateRequire(TCustomRequire require) {
  try {
   Integer userId = SecurityUtil.getCurrentUserId();
   TCustomRequire tCustomRequire = tCustomRequireMapper.selectById(require.getRequireId());
   if(tCustomRequire == null){
    return new Result<>(false, StatusCode.ERROR, "需求不存在");
   }
   tCustomRequire.setUserId(tCustomRequire.getUserId());
   tCustomRequire.setRequireContent(require.getRequireContent() != null ?require.getRequireContent() : tCustomRequire.getRequireContent());
   tCustomRequire.setRequireDesc(require.getRequireDesc() != null ?require.getRequireDesc() : tCustomRequire.getRequireDesc());
   tCustomRequire.setBudget(tCustomRequire.getBudget());
   tCustomRequire.setTravelPeople(tCustomRequire.getTravelPeople());
   tCustomRequire.setExpectDays(tCustomRequire.getExpectDays());
   tCustomRequire.setPreferType(tCustomRequire.getPreferType());
   tCustomRequire.setContactPhone(tCustomRequire.getContactPhone());
   tCustomRequire.setUpdateTime(new Date());
   tCustomRequire.setStatus(tCustomRequire.getStatus());
   tCustomRequire.setHandlerId(userId);
   tCustomRequire.setCreateTime(tCustomRequire.getCreateTime());
   tCustomRequireMapper.updateById(require);
   return new Result<>(true, StatusCode.OK, "修改成功");
  } catch (Exception e) {
   log.info("修改需求[{}]失败", require.getRequireId());
   throw new RuntimeException(e);
  }

 }

 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> updatePlan(TCustomPlan plan) {
  Integer userId = SecurityUtil.getCurrentUserId();
  TCustomPlan tCustomPlan = planMapper.selectById(plan.getPlanId());
  if(tCustomPlan == null){
   return new Result<>(false, StatusCode.ERROR, "方案不存在");
  }
  tCustomPlan.setUserId(tCustomPlan.getUserId());
  tCustomPlan.setRequireId(tCustomPlan.getRequireId());
  tCustomPlan.setPlanName(plan.getPlanName() != null ? plan.getPlanName() : tCustomPlan.getPlanName());
  tCustomPlan.setTotalBudget(tCustomPlan.getTotalBudget());
  tCustomPlan.setTotalDays(tCustomPlan.getTotalDays());
  tCustomPlan.setStartDate(tCustomPlan.getStartDate());
  tCustomPlan.setPlanStatus(tCustomPlan.getPlanStatus());
  tCustomPlan.setCreateTime(tCustomPlan.getCreateTime());
  planMapper.updateById(tCustomPlan);
  return new Result<>(true, StatusCode.OK, "修改成功");
 }

 @Override
 @Transactional(rollbackFor = Exception.class)
 public Result<?> addPlanDetail(Integer planId, TCustomPlanDetail planDetail) {
  try {
   Integer userId = SecurityUtil.getCurrentUserId();
   //插入之后重新计算总花费
   TCustomPlan tCustomPlan = planMapper.selectById(planId);
   tCustomPlan.setTotalBudget(tCustomPlan.getTotalBudget().add(planDetail.getCost()));

   detailMapper.insert(planDetail);

  } catch (Exception e) {
   log.info("添加方案[{}]明细失败", planId);
   throw new RuntimeException(e);
  }
  return null;
 }


}
