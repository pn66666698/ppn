package com.ppn.bishe.service.impl;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TFood;
import com.ppn.bishe.mapper.TFoodMapper;
import com.ppn.bishe.service.FoodService;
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
public class FoodServiceImpl implements FoodService {
 @Autowired
 private TFoodMapper foodMapper;
 private final static String FOOD_KEY = "food:";
 private final static String FOOD_DETAIL_KEY = "food:detail:"; // 美食详情缓存键
 @Autowired
 private StringRedisTemplate stringRedisTemplate;

 @Override
 public Result<?> addFood(TFood tFood) {
  // 基础参数校验
  Assert.hasText(tFood.getFoodName(), "美食名称不能为空");
  Assert.hasText(tFood.getAddress(), "地址不能为空");
  Assert.notNull(tFood.getLatitude(), "纬度不能为空");
  Assert.notNull(tFood.getLongitude(), "经度不能为空");

  // 推荐等级限制（0-5）
  if (tFood.getRecommendLevel() == null) {
   tFood.setRecommendLevel(0);
  } else {
   Assert.isTrue(tFood.getRecommendLevel() >= 0 && tFood.getRecommendLevel() <= 5, "推荐等级必须在0-5之间");
  }
  // 价格默认为0
  if (tFood.getPrice() == null) {
   tFood.setPrice(BigDecimal.ZERO);
  }

  // 状态默认为可用（1）
  if (tFood.getStatus() == null) {
   tFood.setStatus(1);
  }tFood.setCreateTime(new Date());
  tFood.setUpdateTime(new Date());
  int insert = foodMapper.insert(tFood);
  if (insert > 0) {
   // 清除缓存
   clearFoodCache();
   log.info("新增美食成功，ID：{}", tFood.getFoodId());
   return new Result<>(true, OK, "添加成功");
  }
  log.error("新增美食失败");
  return new Result<>(false, ERROR, "添加失败");
 }



 @Override
 public Result<?> getFoodDetail(Integer foodId) {
  // 校验参数
  Assert.notNull(foodId, "美食ID不能为空");
  // 先查缓存（实际项目中可使用RedisTemplate存储对象，这里简化处理）
  String cacheKey = FOOD_DETAIL_KEY + foodId;
  // 此处省略Redis查询逻辑，实际应先查缓存，缓存不存在再查数据库
  // 查数据库
  TFood food = foodMapper.selectById(foodId);
  if (food == null) {
   return new Result<>(false, ERROR, "美食不存在");
  }
  // 存入缓存（设置过期时间，如1小时）
  stringRedisTemplate.opsForValue().set(cacheKey, food.toString(), 3600, java.util.concurrent.TimeUnit.SECONDS);
  return new Result<>(true, OK, "查询成功", food);
 }

 @Override
 public Result<?> updateFood(TFood tFood) {
  // 校验参数
  Assert.notNull(tFood.getFoodId(), "美食ID不能为空");
  Assert.hasText(tFood.getFoodName(), "美食名称不能为空");

  // 检查美食是否存在
  TFood oldFood = foodMapper.selectById(tFood.getFoodId());
  Assert.notNull(oldFood, "美食不存在");

  // 推荐等级校验
  if (tFood.getRecommendLevel() != null) {
   Assert.isTrue(tFood.getRecommendLevel() >= 0 && tFood.getRecommendLevel() <= 5, "推荐等级必须在0-5之间");
  }

  // 更新时间自动填充（如果数据库设置了自动更新，这里可省略）
  tFood.setUpdateTime(new Date());

  int update = foodMapper.updateById(tFood);
  if (update > 0) {
   // 清除缓存
   clearFoodCache();
   stringRedisTemplate.delete(FOOD_DETAIL_KEY + tFood.getFoodId());
   log.info("更新美食成功，ID：{}", tFood.getFoodId());
   return new Result<>(true, OK, "更新成功");
  }
  log.error("更新美食失败，ID：{}", tFood.getFoodId());
  return new Result<>(false, ERROR, "更新失败");
 }

 @Override
 public Result<?> deleteFood(Integer foodId) {
  // 校验参数
  Assert.notNull(foodId, "美食ID不能为空");

  // 检查美食是否存在
  TFood food = foodMapper.selectById(foodId);
  Assert.notNull(food, "美食不存在");

  int delete = foodMapper.deleteById(foodId);
  if (delete > 0) {
   // 清除缓存
   clearFoodCache();
   stringRedisTemplate.delete(FOOD_DETAIL_KEY + foodId);
   log.info("删除美食成功，ID：{}", foodId);
   return new Result<>(true, OK, "删除成功");
  }
  log.error("删除美食失败，ID：{}", foodId);
  return new Result<>(false, ERROR, "删除失败");
 }

 @Override
 public Result<?> updateStatus(Integer foodId, Integer status) {
  // 校验参数
  Assert.notNull(foodId, "美食ID不能为空");
  Assert.isTrue(status == 0 || status == 1, "状态只能是0（不可用）或1（可用）");

  // 检查美食是否存在
  TFood food = foodMapper.selectById(foodId);
  Assert.notNull(food, "美食不存在");

  // 更新状态
  food.setStatus(status);
  food.setUpdateTime(new Date());
  int update = foodMapper.updateById(food);
  if (update > 0) {
   // 清除缓存
   clearFoodCache();
   stringRedisTemplate.delete(FOOD_DETAIL_KEY + foodId);
   log.info("更新美食状态成功，ID：{}，状态：{}", foodId, status);
   return new Result<>(true, OK, "状态更新成功");
  }
  log.error("更新美食状态失败，ID：{}", foodId);
  return new Result<>(false, ERROR, "状态更新失败");
 }

 @Override
 public Result<?> getFoodList(Integer pageNum, Integer pageSize, String key) {
  Integer offset = (pageNum - 1) * pageSize;
  List<TFood> foodList = foodMapper.getFoodList(offset, pageSize, key);
  Long count = foodMapper.countFoodList(key);
  PageResult<TFood> pageResult = new PageResult<>(count, foodList);
  return new Result<>(true, OK, "查询成功", pageResult);

 }

 /**
  * 清除美食列表缓存
  */
 private void clearFoodCache() {
  // 实际项目中可使用Redis的keys命令模糊删除，或使用缓存前缀管理
  stringRedisTemplate.delete(FOOD_KEY);
  log.info("清除美食列表缓存成功");
 }
}
