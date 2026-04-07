package com.ppn.bishe.service.impl;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TScenicSpot;
import com.ppn.bishe.mapper.TScenicSpotMapper;
import com.ppn.bishe.service.ScenicSpotService;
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
 * 2025/10/12
 */
@Service
@Slf4j
public class ScenicSpotServiceImpl implements ScenicSpotService {

 @Autowired
 private TScenicSpotMapper scenicSpotMapper;

 // 缓存键前缀（与其他模块区分）
 private final static String SCENIC_KEY = "scenic:";
 private final static String SCENIC_DETAIL_KEY = "scenic:detail:";

 @Autowired
 private StringRedisTemplate stringRedisTemplate;

 @Override
 public Result<?> addScenicSpot(TScenicSpot scenicSpot) {
  // 参数校验
  Assert.hasText(scenicSpot.getSpotName(), "景点名称不能为空");
  Assert.hasText(scenicSpot.getAddress(), "地址不能为空");
  Assert.notNull(scenicSpot.getLatitude(), "纬度不能为空");
  Assert.notNull(scenicSpot.getLongitude(), "经度不能为空");
  Assert.hasText(scenicSpot.getOpenTime(), "开放时间不能为空");

  Assert.notNull(scenicSpot.getEstimatedPlayTime(), "预计玩时长不能为空");
  // 门票价格默认为0（免费）
  if (scenicSpot.getTicketPrice() == null) {
   scenicSpot.setTicketPrice(BigDecimal.ZERO);
  } else {
   Assert.isTrue(scenicSpot.getTicketPrice().compareTo(BigDecimal.ZERO) >= 0, "门票价格不能为负数");
  }
  // 推荐等级默认0（0-5）
  // 状态默认开放（1）
  if (scenicSpot.getStatus() == null) {
   scenicSpot.setStatus(1);
  }
  // 执行新增
  int insert = scenicSpotMapper.insert(scenicSpot);
  if (insert > 0) {
   // 清除列表缓存
   clearScenicCache();
   log.info("新增景点成功，ID：{}", scenicSpot.getSpotId());
   return new Result<>(true, OK, "添加成功");
  }
  log.error("新增景点失败");
  return new Result<>(false, ERROR, "添加失败");
 }


 @Override
 public Result<?> getScenicDetail(Integer spotId) {
  // 参数校验
  Assert.notNull(spotId, "景点ID不能为空");
  // 先查缓存
  String cacheKey = SCENIC_DETAIL_KEY + spotId;
  // 实际项目建议用RedisTemplate存储序列化对象，此处简化
  // 查数据库
  TScenicSpot scenicSpot = scenicSpotMapper.selectById(spotId);
  if (scenicSpot == null) {
   return new Result<>(false, ERROR, "景点不存在");
  }
  // 存入缓存（1小时过期）
  stringRedisTemplate.opsForValue().set(cacheKey, scenicSpot.toString(), 3600, java.util.concurrent.TimeUnit.SECONDS);
  return new Result<>(true, OK, "查询成功", scenicSpot);
 }

 @Override
 public Result<?> updateScenicSpot(TScenicSpot scenicSpot) {
  // 参数校验
  Assert.notNull(scenicSpot.getSpotId(), "景点ID不能为空");
  Assert.hasText(scenicSpot.getSpotName(), "景点名称不能为空");
  if (scenicSpot.getTicketPrice() != null) {
   Assert.isTrue(scenicSpot.getTicketPrice().compareTo(BigDecimal.ZERO) >= 0, "门票价格不能为负数");
  }
  // 校验景点是否存在
  TScenicSpot oldScenic = scenicSpotMapper.selectById(scenicSpot.getSpotId());
  Assert.notNull(oldScenic, "景点不存在");
  // 更新时间
  scenicSpot.setUpdateTime(new Date());
  // 执行更新
  int update = scenicSpotMapper.updateById(scenicSpot);
  if (update > 0) {
   // 清除缓存
   clearScenicCache();
   stringRedisTemplate.delete(SCENIC_DETAIL_KEY + scenicSpot.getSpotId());
   log.info("更新景点成功，ID：{}", scenicSpot.getSpotId());
   return new Result<>(true, OK, "更新成功");
  }
  log.error("更新景点失败，ID：{}", scenicSpot.getSpotId());
  return new Result<>(false, ERROR, "更新失败");
 }

 @Override
 public Result<?> deleteScenicSpot(Integer spotId) {
  // 参数校验
  Assert.notNull(spotId, "景点ID不能为空");

  // 校验存在性
  TScenicSpot scenicSpot = scenicSpotMapper.selectById(spotId);
  Assert.notNull(scenicSpot, "景点不存在");

  // 执行删除
  int delete = scenicSpotMapper.deleteById(spotId);
  if (delete > 0) {
   // 清除缓存
   clearScenicCache();
   stringRedisTemplate.delete(SCENIC_DETAIL_KEY + spotId);
   log.info("删除景点成功，ID：{}", spotId);
   return new Result<>(true, OK, "删除成功");
  }
  log.error("删除景点失败，ID：{}", spotId);
  return new Result<>(false, ERROR, "删除失败");
 }

 @Override
 public Result<?> updateStatus(Integer spotId, Integer status) {
  // 参数校验
  Assert.notNull(spotId, "景点ID不能为空");
  Assert.isTrue(status == 0 || status == 1, "状态只能是0（关闭）或1（开放）");

  // 校验存在性
  TScenicSpot scenicSpot = scenicSpotMapper.selectById(spotId);
  Assert.notNull(scenicSpot, "景点不存在");

  // 更新状态
  scenicSpot.setStatus(status);
  scenicSpot.setUpdateTime(new Date());
  int update = scenicSpotMapper.updateById(scenicSpot);
  if (update > 0) {
   // 清除缓存
   clearScenicCache();
   stringRedisTemplate.delete(SCENIC_DETAIL_KEY + spotId);
   log.info("更新景点状态成功，ID：{}，状态：{}", spotId, status);
   return new Result<>(true, OK, "状态更新成功");
  }
  log.error("更新景点状态失败，ID：{}", spotId);
  return new Result<>(false, ERROR, "状态更新失败");
 }

 @Override
 public Result<PageResult<TScenicSpot>> getScenicList(Integer pageNum, Integer pageSize, String key) {
  Integer offset = (pageNum - 1) * pageSize;
  Long total = scenicSpotMapper.countScenicSpot(key);
  List<TScenicSpot> list = scenicSpotMapper.listScenicSpot(offset, pageSize, key);
  PageResult<TScenicSpot> pageResult = new PageResult<>(total, list);
  return new Result<>(true, OK, "查询成功", pageResult);

 }

 /**
  * 清除景点列表缓存
  */
 private void clearScenicCache() {
  stringRedisTemplate.delete(SCENIC_KEY);
  log.info("清除景点列表缓存成功");
 }
}
