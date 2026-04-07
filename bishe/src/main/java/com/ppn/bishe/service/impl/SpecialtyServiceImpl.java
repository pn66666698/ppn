package com.ppn.bishe.service.impl;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TSpecialty;
import com.ppn.bishe.mapper.TSpecialtyMapper;
import com.ppn.bishe.service.SpecialtyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static com.ppn.bishe.common.StatusCode.ERROR;
import static com.ppn.bishe.common.StatusCode.OK;

/**
 * @auth 潘
 * com.ppn.bishe.service.impl,
 * 30925
 * 2025/10/11
 */
@Service
@Slf4j
public class SpecialtyServiceImpl implements SpecialtyService {

 @Autowired
 private TSpecialtyMapper specialtyMapper;

 // 缓存键前缀（与美食模块区分）
 private final static String SPECIALTY_KEY = "specialty:";
 private final static String SPECIALTY_DETAIL_KEY = "specialty:detail:";

 @Autowired
 private StringRedisTemplate stringRedisTemplate;

 @Override
 public Result<?> addSpecialty(TSpecialty specialty) {
  // 参数校验
  Assert.hasText(specialty.getSpecialtyName(), "特产名称不能为空");
  Assert.notNull(specialty.getPrice(), "价格不能为空");
  Assert.isTrue(specialty.getPrice().compareTo(BigDecimal.ZERO) >= 0, "价格不能为负数");

  // 状态默认上架（1）
  if (specialty.getStatus() == null) {
   specialty.setStatus(1);
  }
  specialty.setCreateTime(new Date());
  specialty.setUpdateTime(new Date());
  // 执行新增
  int insert = specialtyMapper.insert(specialty);
  if (insert > 0) {
   // 清除列表缓存
   clearSpecialtyCache();
   log.info("新增特产成功，ID：{}", specialty.getSpecialtyId());
   return new Result<>(true, OK, "添加成功");
  }
  log.error("新增特产失败");
  return new Result<>(false, ERROR, "添加失败");
 }



 @Override
 public Result<?> getSpecialtyDetail(Integer specialtyId) {
  // 参数校验
  Assert.notNull(specialtyId, "特产ID不能为空");

  // 先查缓存（实际项目建议用RedisTemplate存储对象）
  String cacheKey = SPECIALTY_DETAIL_KEY + specialtyId;
  // 此处省略缓存查询逻辑

  // 查数据库
  TSpecialty specialty = specialtyMapper.selectById(specialtyId);
  if (specialty == null) {
   return new Result<>(false, ERROR, "特产不存在");
  }

  // 存入缓存（1小时过期）
  stringRedisTemplate.opsForValue().set(cacheKey, specialty.toString(), 3600, java.util.concurrent.TimeUnit.SECONDS);

  return new Result<>(true, OK, "查询成功", specialty);
 }

 @Override
 public Result<?> updateSpecialty(TSpecialty specialty) {
  // 参数校验
  Assert.notNull(specialty.getSpecialtyId(), "特产ID不能为空");
  Assert.hasText(specialty.getSpecialtyName(), "特产名称不能为空");
  if (specialty.getPrice() != null) {
   Assert.isTrue(specialty.getPrice().compareTo(BigDecimal.ZERO) >= 0, "价格不能为负数");
  }

  // 校验特产是否存在
  TSpecialty oldSpecialty = specialtyMapper.selectById(specialty.getSpecialtyId());
  Assert.notNull(oldSpecialty, "特产不存在");

  // 更新时间
  specialty.setUpdateTime(new Date());

  // 执行更新
  int update = specialtyMapper.updateById(specialty);
  if (update > 0) {
   // 清除缓存
   clearSpecialtyCache();
   stringRedisTemplate.delete(SPECIALTY_DETAIL_KEY + specialty.getSpecialtyId());
   log.info("更新特产成功，ID：{}", specialty.getSpecialtyId());
   return new Result<>(true, OK, "更新成功");
  }
  log.error("更新特产失败，ID：{}", specialty.getSpecialtyId());
  return new Result<>(false, ERROR, "更新失败");
 }

 @Override
 public Result<?> deleteSpecialty(Integer specialtyId) {
  // 参数校验
  Assert.notNull(specialtyId, "特产ID不能为空");

  // 校验存在性
  TSpecialty specialty = specialtyMapper.selectById(specialtyId);
  Assert.notNull(specialty, "特产不存在");

  // 执行删除
  int delete = specialtyMapper.deleteById(specialtyId);
  if (delete > 0) {
   // 清除缓存
   clearSpecialtyCache();
   stringRedisTemplate.delete(SPECIALTY_DETAIL_KEY + specialtyId);
   log.info("删除特产成功，ID：{}", specialtyId);
   return new Result<>(true, OK, "删除成功");
  }
  log.error("删除特产失败，ID：{}", specialtyId);
  return new Result<>(false, ERROR, "删除失败");
 }

 @Override
 public Result<?> updateStatus(Integer specialtyId, Integer status) {
  // 参数校验
  Assert.notNull(specialtyId, "特产ID不能为空");
  Assert.isTrue(status == 0 || status == 1, "状态只能是0（下架）或1（上架）");

  // 校验存在性
  TSpecialty specialty = specialtyMapper.selectById(specialtyId);
  Assert.notNull(specialty, "特产不存在");

  // 更新状态
  specialty.setStatus(status);
  specialty.setUpdateTime(new Date());
  int update = specialtyMapper.updateById(specialty);
  if (update > 0) {
   // 清除缓存
   clearSpecialtyCache();
   stringRedisTemplate.delete(SPECIALTY_DETAIL_KEY + specialtyId);
   log.info("更新特产状态成功，ID：{}，状态：{}", specialtyId, status);
   return new Result<>(true, OK, "状态更新成功");
  }
  log.error("更新特产状态失败，ID：{}", specialtyId);
  return new Result<>(false, ERROR, "状态更新失败");
 }

 @Override
 public Result<PageResult<TSpecialty>> getSpecialtyList(Integer pageNum, Integer pageSize, String key) {
  Integer offset = (pageNum - 1) * pageSize;
  Long total = specialtyMapper.countSpecialty(key);
  List<TSpecialty> list = specialtyMapper.listSpecialty(offset, pageSize, key);
  PageResult<TSpecialty> pageResult = new PageResult<>(total, list);
  return new Result<>(true, OK, "查询成功", pageResult);

 }

 /**
  * 清除特产列表缓存
  */
 private void clearSpecialtyCache() {
  stringRedisTemplate.delete(SPECIALTY_KEY);
  log.info("清除特产列表缓存成功");
 }
}
