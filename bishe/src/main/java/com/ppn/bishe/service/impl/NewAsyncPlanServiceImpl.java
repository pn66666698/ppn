package com.ppn.bishe.service.impl;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ppn.bishe.entity.*;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.service.NewAsyncPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 定制旅游方案生成服务实现类
 * 负责根据用户需求生成个性化的旅游行程方案
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NewAsyncPlanServiceImpl implements NewAsyncPlanService {

 private final TCustomRequireMapper requireMapper;
 private final TCustomPlanMapper planMapper;
 private final TCustomPlanDetailMapper detailMapper;
 private final TScenicSpotMapper spotMapper;
 private final TTravelTagMapper tagMapper;
 private final TResourceTagMapper resourceTagMapper;
 private final TFoodMapper foodMapper;
 private final THotelMapper hotelMapper;

 // 预算分配权重
 private static final BigDecimal SPOT_BUDGET_WEIGHT = new BigDecimal("0.7");
 private static final BigDecimal FOOD_BUDGET_WEIGHT = new BigDecimal("0.1");
 private static final BigDecimal HOTEL_BUDGET_WEIGHT = new BigDecimal("0.2");
 private static final BigDecimal BUDGET_BUFFER = new BigDecimal("1.1"); // 110%预算缓冲

 // 最大游玩时间（分钟），超过则单独安排一天
 private static final int MAX_PLAY_TIME_PER_SPOT = 300;

 @Async("newPlanGenerateExecutor")
 @Override
 @Transactional(rollbackFor = Exception.class)
 public void generateNewPlan(TCustomRequire require) {
  try {
   log.info("开始生成定制旅游方案，需求ID: {}", require.getRequireId());

   // 1. 获取用户需求信息
   BigDecimal totalBudget = require.getBudget();
   Integer travelPeople = require.getTravelPeople();
   Integer expectedDays = require.getExpectDays();
   String preferType = require.getPreferType();

   // 2. 根据偏好类型获取标签
   TTravelTag travelTag = getTagsByPreferType(preferType);
   if (travelTag == null) {
    log.warn("未找到匹配的标签，使用默认处理逻辑");
    travelTag = getDefaultTag();
   }
   // 3. 获取标签对应的景点资源
   List<Integer> taggedSpotIds = getTaggedSpotIds(travelTag.getTagId());

   // 4. 统计标签景点分布，找到景点最多的省份
   String targetProvince = findBestProvince(taggedSpotIds);
   if (targetProvince == null) {
    log.error("未找到合适的省份，方案生成失败");
    updateRequireStatus(require.getRequireId(), "match_failed");
    return;
   }
   log.info("确定目标省份: {}", targetProvince);

   // 5. 生成旅游方案
   TravelPlanResult planResult = generateTravelPlan(
           require, travelTag, taggedSpotIds, targetProvince,
           totalBudget, travelPeople, expectedDays
   );
   // 6. 保存方案到数据库
   if (planResult != null) {
    saveTravelPlan(require, planResult);
    updateRequireStatus(require.getRequireId(), "completed");
    log.info("旅游方案生成成功，方案ID: {}", planResult.getPlanId());
   } else {
    updateRequireStatus(require.getRequireId(), "generate_error");
    log.error("旅游方案生成失败");
   }
  } catch (Exception e) {
   log.error("生成旅游方案时发生异常", e);
   updateRequireStatus(require.getRequireId(), "generate_error");
  }
 }

 /**
  * 根据偏好类型获取标签
  */
 private TTravelTag getTagsByPreferType(String preferType) {
  return tagMapper.selectOne(new LambdaQueryWrapper<TTravelTag>()
          .eq(TTravelTag::getTagName, preferType));
 }

 /**
  * 获取默认标签（当用户偏好类型没有匹配时使用）
  */
 private TTravelTag getDefaultTag() {
  // 返回标签ID为4的"自然风光"作为默认标签
  return tagMapper.selectById(4);
 }

 /**
  * 获取指定标签下的所有景点ID
  */
 private List<Integer> getTaggedSpotIds(Integer tagId) {
  return resourceTagMapper.selectList(
                  new LambdaQueryWrapper<TResourceTag>()
                          .eq(TResourceTag::getTagId, tagId)
                          .eq(TResourceTag::getResourceType, "scenic")
          ).stream()
          .map(TResourceTag::getResourceId)
          .collect(Collectors.toList());
 }

 /**
  * 找到最适合的旅游省份
  * 优先选择标签景点最多的省份，同时考虑酒店资源充足性
  */
 private String findBestProvince(List<Integer> taggedSpotIds) {
  if (taggedSpotIds.isEmpty()) {
   // 如果没有标签景点，选择所有景点中数量最多的省份
   return findProvinceWithMostSpots(getAllSpots());
  }
  // 获取所有标签景点
  List<TScenicSpot> taggedSpots = spotMapper.selectBatchIds(taggedSpotIds).stream()
          .filter(spot -> spot.getStatus() == 1)
          .collect(Collectors.toList());

  if (taggedSpots.isEmpty()) {
   return findProvinceWithMostSpots(getAllSpots());
  }

  // 统计标签景点省份分布
  Map<String, Integer> provinceTagCount = countSpotsByProvince(taggedSpots);

  // 按标签景点数量排序
  List<Map.Entry<String, Integer>> sortedProvinces = provinceTagCount.entrySet()
          .stream()
          .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
          .collect(Collectors.toList());

  // 选择资源最充足的省份
  for (Map.Entry<String, Integer> entry : sortedProvinces) {
   String province = entry.getKey();
   if (isProvinceResourceAdequate(province)) {
    return province;
   } else {
    log.warn("省份 {} 资源不足，尝试下一个省份", province);
   }
  }

  // 如果所有标签景点省份都不合适，选择所有景点中资源最充足的省份
  String bestProvince = findBestProvinceFromAllSpots();
  if (bestProvince != null) {
   return bestProvince;
  }

  // 如果还是没有合适的省份，选择景点最多的省份（放宽资源要求）
  log.warn("未找到资源充足的省份，选择景点最多的省份");
  return findProvinceWithMostSpots(getAllSpots());
 }

 /**
  * 获取所有可用景点
  */
 private List<TScenicSpot> getAllSpots() {
  return spotMapper.selectList(new LambdaQueryWrapper<TScenicSpot>()
          .eq(TScenicSpot::getStatus, 1));
 }

 /**
  * 统计景点按省份分布
  */
 private Map<String, Integer> countSpotsByProvince(List<TScenicSpot> spots) {
  Map<String, Integer> provinceCount = new HashMap<>();
  for (TScenicSpot spot : spots) {
   String province = extractProvinceFromAddress(spot.getAddress());
   provinceCount.put(province, provinceCount.getOrDefault(province, 0) + 1);
  }
  return provinceCount;
 }

 /**
  * 从地址中提取省份信息
  */
 private String extractProvinceFromAddress(String address) {
  if (address == null || address.isEmpty()) {
   return "未知";
  }
  // 提取前2-3个字符作为省份标识
  return address.substring(0, Math.min(3, address.length()));
 }

 /**
  * 检查省份资源是否充足（景点和酒店）
  */
 private boolean isProvinceResourceAdequate(String province) {
  // 检查景点数量
  long spotCount = spotMapper.selectCount(new LambdaQueryWrapper<TScenicSpot>()
          .like(TScenicSpot::getAddress, province)
          .eq(TScenicSpot::getStatus, 1));
  // 检查酒店数量
  long hotelCount = hotelMapper.selectCount(new LambdaQueryWrapper<THotel>()
          .like(THotel::getAddress, province)
          .eq(THotel::getStatus, 1));
  // 资源充足标准：至少3个景点和1个酒店（降低标准）
  boolean adequate = spotCount >= 3 && hotelCount >= 1;
  log.debug("省份 {} 资源检查 - 景点: {}, 酒店: {}, 充足: {}",
          province, spotCount, hotelCount, adequate);
  return adequate;
 }

 /**
  * 从所有景点中找到资源最充足的省份
  */
 private String findBestProvinceFromAllSpots() {
  List<TScenicSpot> allSpots = getAllSpots();
  Map<String, Integer> provinceCount = countSpotsByProvince(allSpots);

  return provinceCount.entrySet().stream()
          .filter(entry -> isProvinceResourceAdequate(entry.getKey()))
          .max(Map.Entry.comparingByValue())
          .map(Map.Entry::getKey)
          .orElse(null);
 }

 /**
  * 找到景点数量最多的省份
  */
 private String findProvinceWithMostSpots(List<TScenicSpot> spots) {
  Map<String, Integer> provinceCount = countSpotsByProvince(spots);
  return provinceCount.entrySet().stream()
          .max(Map.Entry.comparingByValue())
          .map(Map.Entry::getKey)
          .orElse(null);
 }

 /**
  * 生成完整的旅游方案
  */
 private TravelPlanResult generateTravelPlan(TCustomRequire require, TTravelTag tag,
                                             List<Integer> taggedSpotIds, String targetProvince,
                                             BigDecimal totalBudget, Integer travelPeople,
                                             Integer expectedDays) {
  try {
   // 获取目标省份的所有景点
   List<TScenicSpot> provinceSpots = getSpotsByProvince(targetProvince);
   List<TScenicSpot> taggedSpotsInProvince = filterTaggedSpots(provinceSpots, taggedSpotIds);

   // 景点选择策略：优先标签景点，再补充其他景点
   List<TScenicSpot> selectedSpots = selectSpotsForTravel(
           taggedSpotsInProvince, provinceSpots, targetProvince,
           totalBudget, travelPeople, expectedDays
   );

   if (selectedSpots.isEmpty()) {
    log.error("无法选择足够的景点，方案生成失败");
    return null;
   }
   // 安排每日行程
   List<DailySchedule> dailySchedules = arrangeDailySchedule(selectedSpots, travelPeople);
   // 为每天安排餐饮和住宿
   dailySchedules = arrangeFoodAndHotel(dailySchedules, targetProvince, travelPeople);
   // 计算总费用
   BigDecimal totalCost = calculateTotalCost(dailySchedules, travelPeople);
   // 创建方案结果
   return TravelPlanResult.builder()
           .selectedSpots(selectedSpots)
           .dailySchedules(dailySchedules)
           .totalCost(totalCost)
           .totalDays(dailySchedules.size())
           .build();
  } catch (Exception e) {
   log.error("生成旅游方案时发生异常", e);
   return null;
  }
 }

 /**
  * 获取指定省份的所有景点
  */
 private List<TScenicSpot> getSpotsByProvince(String province) {
  return spotMapper.selectList(new LambdaQueryWrapper<TScenicSpot>()
          .like(TScenicSpot::getAddress, province)
          .eq(TScenicSpot::getStatus, 1));
 }

 /**
  * 过滤出带标签的景点
  */
 private List<TScenicSpot> filterTaggedSpots(List<TScenicSpot> spots, List<Integer> taggedSpotIds) {
  return spots.stream()
          .filter(spot -> taggedSpotIds.contains(spot.getSpotId()))
          .collect(Collectors.toList());
 }

 /**
  * 选择旅游景点 - 优化版本，避免预算不足问题
  */
 private List<TScenicSpot> selectSpotsForTravel(List<TScenicSpot> taggedSpots,
                                                List<TScenicSpot> allSpots,
                                                String province,
                                                BigDecimal totalBudget,
                                                Integer travelPeople,
                                                Integer expectedDays) {
  List<TScenicSpot> selectedSpots = new ArrayList<>();
  BigDecimal spotBudget = totalBudget.multiply(SPOT_BUDGET_WEIGHT);
  BigDecimal maxSpotBudget = spotBudget.multiply(BUDGET_BUFFER);
  BigDecimal currentCost = BigDecimal.ZERO;

  log.info("景点预算: {} (总预算: {}, 权重: {})", spotBudget, totalBudget, SPOT_BUDGET_WEIGHT);

  // 第一阶段：优先选择免费的标签景点
  List<TScenicSpot> freeTaggedSpots = taggedSpots.stream()
          .filter(spot -> spot.getTicketPrice() == null || spot.getTicketPrice().compareTo(BigDecimal.ZERO) == 0)
          .collect(Collectors.toList());

  List<TScenicSpot> availableTaggedSpots = new ArrayList<>(freeTaggedSpots);
  while (!availableTaggedSpots.isEmpty() && selectedSpots.size() < expectedDays * 2) {
   TScenicSpot nextSpot = findNextSpotByDistance(selectedSpots, availableTaggedSpots);
   BigDecimal spotCost = calculateSpotCost(nextSpot, travelPeople);

   selectedSpots.add(nextSpot);
   currentCost = currentCost.add(spotCost);
   availableTaggedSpots.remove(nextSpot);
   log.debug("选择免费标签景点: {}, 费用: {}, 累计: {}",
           nextSpot.getSpotName(), spotCost, currentCost);
  }

  // 第二阶段：选择付费的标签景点（在预算范围内）
  List<TScenicSpot> paidTaggedSpots = taggedSpots.stream()
          .filter(spot -> spot.getTicketPrice() != null && spot.getTicketPrice().compareTo(BigDecimal.ZERO) > 0)
          .collect(Collectors.toList());

  availableTaggedSpots = new ArrayList<>(paidTaggedSpots);
  while (!availableTaggedSpots.isEmpty() && selectedSpots.size() < expectedDays * 2) {
   TScenicSpot nextSpot = findNextSpotByDistance(selectedSpots, availableTaggedSpots);
   BigDecimal spotCost = calculateSpotCost(nextSpot, travelPeople);

   if (currentCost.add(spotCost).compareTo(maxSpotBudget) <= 0) {
    selectedSpots.add(nextSpot);
    currentCost = currentCost.add(spotCost);
    availableTaggedSpots.remove(nextSpot);
    log.debug("选择付费标签景点: {}, 费用: {}, 累计: {}",
            nextSpot.getSpotName(), spotCost, currentCost);
   } else {
    log.debug("预算不足，停止选择付费标签景点");
    break;
   }
  }

  // 第三阶段：如果标签景点不够，补充其他免费景点
  if (selectedSpots.size() < expectedDays) {
   List<TScenicSpot> otherSpots = allSpots.stream()
           .filter(spot -> !taggedSpots.contains(spot))
           .collect(Collectors.toList());

   List<TScenicSpot> freeOtherSpots = otherSpots.stream()
           .filter(spot -> spot.getTicketPrice() == null || spot.getTicketPrice().compareTo(BigDecimal.ZERO) == 0)
           .collect(Collectors.toList());

   while (!freeOtherSpots.isEmpty() && selectedSpots.size() < expectedDays * 2) {
    TScenicSpot nextSpot = findNextSpotByDistance(selectedSpots, freeOtherSpots);
    BigDecimal spotCost = calculateSpotCost(nextSpot, travelPeople);

    selectedSpots.add(nextSpot);
    currentCost = currentCost.add(spotCost);
    freeOtherSpots.remove(nextSpot);
    log.debug("选择免费补充景点: {}, 费用: {}, 累计: {}",
            nextSpot.getSpotName(), spotCost, currentCost);
   }
  }

  // 第四阶段：补充其他付费景点（在预算范围内）
  if (selectedSpots.size() < expectedDays) {
   List<TScenicSpot> otherSpots = allSpots.stream()
           .filter(spot -> !taggedSpots.contains(spot))
           .filter(spot -> spot.getTicketPrice() != null && spot.getTicketPrice().compareTo(BigDecimal.ZERO) > 0)
           .collect(Collectors.toList());

   while (!otherSpots.isEmpty() && selectedSpots.size() < expectedDays * 2) {
    TScenicSpot nextSpot = findNextSpotByDistance(selectedSpots, otherSpots);
    BigDecimal spotCost = calculateSpotCost(nextSpot, travelPeople);

    if (currentCost.add(spotCost).compareTo(maxSpotBudget) <= 0) {
     selectedSpots.add(nextSpot);
     currentCost = currentCost.add(spotCost);
     otherSpots.remove(nextSpot);
     log.debug("选择付费补充景点: {}, 费用: {}, 累计: {}",
             nextSpot.getSpotName(), spotCost, currentCost);
    } else {
     log.debug("预算不足，停止选择付费补充景点");
     break;
    }
   }
  }

  // 第五阶段：如果本省景点仍然不够，从邻近省份补充免费景点
  if (selectedSpots.size() < expectedDays) {
   selectedSpots = supplementWithNearbyProvinceSpots(selectedSpots, province,
           totalBudget, travelPeople, expectedDays, currentCost, maxSpotBudget);
  }

  log.info("最终选择 {} 个景点，总费用: {}", selectedSpots.size(), currentCost);
  return selectedSpots;
 }

 /**
  * 根据距离找到下一个景点
  */
 private TScenicSpot findNextSpotByDistance(List<TScenicSpot> selectedSpots, List<TScenicSpot> availableSpots) {
  if (selectedSpots.isEmpty()) {
   // 第一个景点选择评分最高或最热门的
   return availableSpots.stream()
           .max(Comparator.comparing(spot -> spot.getTicketPrice() != null ?
                   spot.getTicketPrice() : BigDecimal.ZERO))
           .orElse(availableSpots.isEmpty() ? null : availableSpots.get(0));
  }

  TScenicSpot lastSpot = selectedSpots.get(selectedSpots.size() - 1);
  return availableSpots.stream()
          .min(Comparator.comparing(spot -> calculateDistance(lastSpot, spot)))
          .orElse(availableSpots.isEmpty() ? null : availableSpots.get(0));
 }

 /**
  * 计算两个景点之间的距离（简化版，使用经纬度）
  */
 private double calculateDistance(TScenicSpot spot1, TScenicSpot spot2) {
  if (spot1 == null || spot2 == null) {
   return Double.MAX_VALUE;
  }
  // 使用简化的距离计算，实际应该使用Haversine公式
  double latDiff = spot1.getLatitude().doubleValue() - spot2.getLatitude().doubleValue();
  double lonDiff = spot1.getLongitude().doubleValue() - spot2.getLongitude().doubleValue();
  return Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
 }

 /**
  * 计算景点费用
  */
 private BigDecimal calculateSpotCost(TScenicSpot spot, Integer travelPeople) {
  BigDecimal ticketPrice = spot.getTicketPrice() != null ?
          spot.getTicketPrice() : BigDecimal.ZERO;
  return ticketPrice.multiply(new BigDecimal(travelPeople));
 }

 /**
  * 从邻近省份补充景点 - 优化版本，优先补充免费景点
  */
 private List<TScenicSpot> supplementWithNearbyProvinceSpots(List<TScenicSpot> selectedSpots,
                                                             String currentProvince,
                                                             BigDecimal totalBudget,
                                                             Integer travelPeople,
                                                             Integer expectedDays,
                                                             BigDecimal currentCost,
                                                             BigDecimal maxSpotBudget) {
  if (selectedSpots.isEmpty()) {
   return selectedSpots;
  }

  TScenicSpot lastSpot = selectedSpots.get(selectedSpots.size() - 1);

  // 获取所有其他省份的景点
  List<TScenicSpot> allSpots = getAllSpots();
  List<TScenicSpot> otherProvinceSpots = allSpots.stream()
          .filter(spot -> !extractProvinceFromAddress(spot.getAddress()).equals(currentProvince))
          .collect(Collectors.toList());

  // 按距离排序
  otherProvinceSpots.sort(Comparator.comparing(spot -> calculateDistance(lastSpot, spot)));

  List<TScenicSpot> supplementedSpots = new ArrayList<>(selectedSpots);

  // 先补充免费景点
  List<TScenicSpot> freeOtherSpots = otherProvinceSpots.stream()
          .filter(spot -> spot.getTicketPrice() == null || spot.getTicketPrice().compareTo(BigDecimal.ZERO) == 0)
          .collect(Collectors.toList());

  for (TScenicSpot spot : freeOtherSpots) {
   if (supplementedSpots.size() >= expectedDays * 2) {
    break;
   }

   BigDecimal spotCost = calculateSpotCost(spot, travelPeople);
   supplementedSpots.add(spot);
   currentCost = currentCost.add(spotCost);
   log.debug("从邻近省份补充免费景点: {}, 费用: {}", spot.getSpotName(), spotCost);
  }

  // 再补充付费景点（在预算范围内）
  List<TScenicSpot> paidOtherSpots = otherProvinceSpots.stream()
          .filter(spot -> spot.getTicketPrice() != null && spot.getTicketPrice().compareTo(BigDecimal.ZERO) > 0)
          .collect(Collectors.toList());

  for (TScenicSpot spot : paidOtherSpots) {
   if (supplementedSpots.size() >= expectedDays * 2) {
    break;
   }

   BigDecimal spotCost = calculateSpotCost(spot, travelPeople);
   if (currentCost.add(spotCost).compareTo(maxSpotBudget) <= 0) {
    supplementedSpots.add(spot);
    currentCost = currentCost.add(spotCost);
    log.debug("从邻近省份补充付费景点: {}, 费用: {}", spot.getSpotName(), spotCost);
   } else {
    log.debug("预算不足，停止补充邻近省份付费景点");
    break;
   }
  }

  log.info("从邻近省份补充了 {} 个景点", supplementedSpots.size() - selectedSpots.size());
  return supplementedSpots;
 }

 /**
  * 安排每日行程
  */
 private List<DailySchedule> arrangeDailySchedule(List<TScenicSpot> selectedSpots, Integer travelPeople) {
  List<DailySchedule> schedules = new ArrayList<>();
  int dayIndex = 1;
  int spotIndex = 0;

  while (spotIndex < selectedSpots.size()) {
   DailySchedule dailySchedule = new DailySchedule();
   dailySchedule.setDayNumber(dayIndex);
   TScenicSpot morningSpot = selectedSpots.get(spotIndex);
   dailySchedule.setMorningSpot(morningSpot);
   spotIndex++;

   // 检查上午景点是否需要全天游玩
   if (morningSpot.getEstimatedPlayTime() > MAX_PLAY_TIME_PER_SPOT) {
    // 这个景点需要全天游玩
    dailySchedule.setAfternoonSpot(null);
    log.debug("第{}天: 景点{}游玩时间超过{}分钟，单独安排一天",
            dayIndex, morningSpot.getSpotName(), MAX_PLAY_TIME_PER_SPOT);
   } else if (spotIndex < selectedSpots.size()) {
    // 安排下午景点
    TScenicSpot afternoonSpot = selectedSpots.get(spotIndex);
    dailySchedule.setAfternoonSpot(afternoonSpot);
    spotIndex++;
    log.debug("第{}天: 上午{}, 下午{}",
            dayIndex, morningSpot.getSpotName(), afternoonSpot.getSpotName());
   } else {
    log.debug("第{}天: 上午{}", dayIndex, morningSpot.getSpotName());
   }

   schedules.add(dailySchedule);
   dayIndex++;
  }

  log.info("共安排 {} 天行程", schedules.size());
  return schedules;
 }

 /**
  * 为每天安排餐饮和住宿
  */
 private List<DailySchedule> arrangeFoodAndHotel(List<DailySchedule> schedules,
                                                 String province, Integer travelPeople) {
  for (int i = 0; i < schedules.size(); i++) {
   DailySchedule schedule = schedules.get(i);

   // 安排午餐 - 如果只有上午景点，午餐不计费
   if (schedule.getAfternoonSpot() != null) {
    TScenicSpot lunchSpot = schedule.getMorningSpot();
    schedule.setLunchFood(findNearestFood(lunchSpot, province));
   } else {
    // 只有上午景点，午餐在景点就餐，不计费
    schedule.setLunchFood(null);
   }

   // 安排晚餐
   TScenicSpot dinnerSpot = schedule.getAfternoonSpot() != null ?
           schedule.getAfternoonSpot() : schedule.getMorningSpot();
   schedule.setDinnerFood(findNearestFood(dinnerSpot, province));

   // 安排酒店（选择离下午景点或唯一景点最近的酒店）
   TScenicSpot hotelSpot = schedule.getAfternoonSpot() != null ?
           schedule.getAfternoonSpot() : schedule.getMorningSpot();
   schedule.setHotel(findNearestHotel(hotelSpot, province));

   // 计算当天费用
   schedule.setDailyCost(calculateDailyCost(schedule, travelPeople));

   log.debug("第{}天安排 - 午餐: {}, 晚餐: {}, 酒店: {}",
           schedule.getDayNumber(),
           schedule.getLunchFood() != null ? schedule.getLunchFood().getFoodName() : "景点就餐",
           schedule.getDinnerFood() != null ? schedule.getDinnerFood().getFoodName() : "无",
           schedule.getHotel() != null ? schedule.getHotel().getHotelName() : "无");
  }

  return schedules;
 }

 /**
  * 查找最近的餐饮
  */
 private TFood findNearestFood(TScenicSpot spot, String province) {
  List<TFood> foods = foodMapper.selectList(new LambdaQueryWrapper<TFood>()
          .like(TFood::getAddress, province)
          .eq(TFood::getStatus, 1));

  if (foods.isEmpty()) {
   return null;
  }

  return foods.stream()
          .min(Comparator.comparing(food -> calculateDistance(spot, food)))
          .orElse(foods.get(0));
 }

 /**
  * 计算景点和美食之间的距离（简化版）
  */
 private double calculateDistance(TScenicSpot spot, TFood food) {
  double latDiff = spot.getLatitude().doubleValue() - food.getLatitude().doubleValue();
  double lonDiff = spot.getLongitude().doubleValue() - food.getLongitude().doubleValue();
  return Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
 }

 /**
  * 查找最近的酒店
  */
 private THotel findNearestHotel(TScenicSpot spot, String province) {
  List<THotel> hotels = hotelMapper.selectList(new LambdaQueryWrapper<THotel>()
          .like(THotel::getAddress, province)
          .eq(THotel::getStatus, 1));

  if (hotels.isEmpty()) {
   return null;
  }

  return hotels.stream()
          .min(Comparator.comparing(hotel -> calculateDistance(spot, hotel)))
          .orElse(hotels.get(0));
 }

 /**
  * 计算景点和酒店之间的距离（简化版）
  */
 private double calculateDistance(TScenicSpot spot, THotel hotel) {
  double latDiff = spot.getLatitude().doubleValue() - hotel.getLatitude().doubleValue();
  double lonDiff = spot.getLongitude().doubleValue() - hotel.getLongitude().doubleValue();
  return Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
 }

 /**
  * 计算单日费用
  */
 private BigDecimal calculateDailyCost(DailySchedule schedule, Integer travelPeople) {
  BigDecimal cost = BigDecimal.ZERO;

  // 景点费用
  cost = cost.add(calculateSpotCost(schedule.getMorningSpot(), travelPeople));
  if (schedule.getAfternoonSpot() != null) {
   cost = cost.add(calculateSpotCost(schedule.getAfternoonSpot(), travelPeople));
  }

  // 餐饮费用（午餐不计费如果只有上午景点）
  if (schedule.getAfternoonSpot() != null && schedule.getLunchFood() != null) {
   cost = cost.add(calculateFoodCost(schedule.getLunchFood(), travelPeople));
  }
  if (schedule.getDinnerFood() != null) {
   cost = cost.add(calculateFoodCost(schedule.getDinnerFood(), travelPeople));
  }

  // 酒店费用
  if (schedule.getHotel() != null) {
   cost = cost.add(calculateHotelCost(schedule.getHotel(), travelPeople));
  }

  return cost;
 }

 /**
  * 计算餐饮费用
  */
 private BigDecimal calculateFoodCost(TFood food, Integer travelPeople) {
  BigDecimal foodPrice = food.getPrice() != null ? food.getPrice() : BigDecimal.ZERO;
  return foodPrice.multiply(new BigDecimal(travelPeople));
 }

 /**
  * 计算酒店费用
  */
 private BigDecimal calculateHotelCost(THotel hotel, Integer travelPeople) {
  // 假设每个房间住2人
  int rooms = (int) Math.ceil(travelPeople / 2.0);
  return hotel.getPrice().multiply(new BigDecimal(rooms));
 }

 /**
  * 计算总费用
  */
 private BigDecimal calculateTotalCost(List<DailySchedule> schedules, Integer travelPeople) {
  return schedules.stream()
          .map(DailySchedule::getDailyCost)
          .reduce(BigDecimal.ZERO, BigDecimal::add);
 }

 /**
  * 保存旅游方案到数据库
  */
 private void saveTravelPlan(TCustomRequire require, TravelPlanResult planResult) {
  // 创建主方案
  TCustomPlan plan = new TCustomPlan();
  plan.setUserId(require.getUserId());
  plan.setRequireId(require.getRequireId());
  plan.setPlanName(require.getRequireContent() + " 定制方案（" +
          extractProvinceFromAddress(planResult.getSelectedSpots().get(0).getAddress()) +
          "，" + planResult.getTotalDays() + "天，期望" + require.getExpectDays() + "天）");
  plan.setTotalBudget(planResult.getTotalCost());
  plan.setTotalDays(planResult.getTotalDays());
  plan.setPlanStatus("published");

  planMapper.insert(plan);
  planResult.setPlanId(plan.getPlanId());

  // 保存每日行程明细
  savePlanDetails(plan.getPlanId(), planResult.getDailySchedules());
 }

 /**
  * 保存方案明细
  */
 private void savePlanDetails(Integer planId, List<DailySchedule> dailySchedules) {
  for (DailySchedule schedule : dailySchedules) {
   // 上午行程
   TCustomPlanDetail morningDetail = createPlanDetail(
           planId, schedule.getDayNumber(), "上午",
           schedule.getMorningSpot(), null, null,
           "游览" + schedule.getMorningSpot().getSpotName(),
           calculateSpotCost(schedule.getMorningSpot(), 1) // 按1人计算单价
   );
   detailMapper.insert(morningDetail);

   // 午餐
   if (schedule.getLunchFood() != null && schedule.getAfternoonSpot() != null) {
    TCustomPlanDetail lunchDetail = createPlanDetail(
            planId, schedule.getDayNumber(), "午餐",
            null, null, schedule.getLunchFood(),
            "享用" + schedule.getLunchFood().getFoodName(),
            schedule.getLunchFood().getPrice()
    );
    detailMapper.insert(lunchDetail);
   } else if (schedule.getAfternoonSpot() == null) {
    // 只有上午景点，午餐在景点就餐
    TCustomPlanDetail lunchDetail = createPlanDetail(
            planId, schedule.getDayNumber(), "午餐",
            null, null, null,
            "在" + schedule.getMorningSpot().getSpotName() + "就餐",
            BigDecimal.ZERO
    );
    detailMapper.insert(lunchDetail);
   }

   // 下午行程（如果有）
   if (schedule.getAfternoonSpot() != null) {
    TCustomPlanDetail afternoonDetail = createPlanDetail(
            planId, schedule.getDayNumber(), "下午",
            schedule.getAfternoonSpot(), null, null,
            "游览" + schedule.getAfternoonSpot().getSpotName(),
            calculateSpotCost(schedule.getAfternoonSpot(), 1)
    );
    detailMapper.insert(afternoonDetail);
   }

   // 晚餐
   if (schedule.getDinnerFood() != null) {
    TCustomPlanDetail dinnerDetail = createPlanDetail(
            planId, schedule.getDayNumber(), "晚餐",
            null, null, schedule.getDinnerFood(),
            "享用" + schedule.getDinnerFood().getFoodName(),
            schedule.getDinnerFood().getPrice()
    );
    detailMapper.insert(dinnerDetail);
   }

   // 酒店
   if (schedule.getHotel() != null) {
    TCustomPlanDetail hotelDetail = createPlanDetail(
            planId, schedule.getDayNumber(), "晚上",
            null, schedule.getHotel(), null,
            "入住" + schedule.getHotel().getHotelName(),
            calculateHotelCost(schedule.getHotel(), 1)
    );
    detailMapper.insert(hotelDetail);
   }
  }

  log.info("成功保存 {} 天的行程明细", dailySchedules.size());
 }

 /**
  * 创建方案明细对象
  */
 private TCustomPlanDetail createPlanDetail(Integer planId, Integer dayNum, String timePeriod,
                                            TScenicSpot scenic, THotel hotel, TFood food,
                                            String content, BigDecimal cost) {
  TCustomPlanDetail detail = new TCustomPlanDetail();
  detail.setPlanId(planId);
  detail.setDayNum(dayNum);
  detail.setTimePeriod(timePeriod);
  detail.setContent(content);
  detail.setCost(cost);

  if (scenic != null) detail.setScenicId(scenic.getSpotId());
  if (hotel != null) detail.setHotelId(hotel.getHotelId());
  if (food != null) detail.setFoodId(food.getFoodId());

  return detail;
 }

 /**
  * 更新需求状态
  */
 private void updateRequireStatus(Integer requireId, String status) {
  TCustomRequire require = new TCustomRequire();
  require.setRequireId(requireId);
  require.setStatus(status);
  requireMapper.updateById(require);
 }

 /**
  * 每日行程安排内部类
  */
 @Data
 @Builder
 @AllArgsConstructor
 @NoArgsConstructor
 private static class DailySchedule {
  private Integer dayNumber;
  private TScenicSpot morningSpot;
  private TScenicSpot afternoonSpot;
  private TFood lunchFood;
  private TFood dinnerFood;
  private THotel hotel;
  private BigDecimal dailyCost;
 }

 /**
  * 旅游方案结果内部类
  */
 @Data
 @Builder
 @AllArgsConstructor
 @NoArgsConstructor
 private static class TravelPlanResult {
  private List<TScenicSpot> selectedSpots;
  private List<DailySchedule> dailySchedules;
  private BigDecimal totalCost;
  private Integer totalDays;
  private Integer planId;
 }
}