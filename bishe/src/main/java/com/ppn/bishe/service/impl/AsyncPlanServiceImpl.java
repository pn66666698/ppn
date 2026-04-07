package com.ppn.bishe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.ppn.bishe.entity.*;
import com.ppn.bishe.mapper.*;
import com.ppn.bishe.service.AsyncPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AsyncPlanServiceImpl implements AsyncPlanService {

    @Autowired
    private TCustomPlanMapper customPlanMapper;
    @Autowired
    private TCustomPlanDetailMapper planDetailMapper;
    @Autowired
    private TCustomRequireMapper customRequireMapper;
    @Autowired
    private TScenicSpotMapper scenicSpotMapper;
    @Autowired
    private THotelMapper hotelMapper;
    @Autowired
    private TFoodMapper foodMapper;
    @Autowired
    private TResourceTagMapper resourceTagMapper;
    @Autowired
    private TTravelTagMapper travelTagMapper;

    /**
     * 异步生成定制方案：优先匹配用户期望天数，景点数量动态调整
     */
    @Async("planGenerateExecutor")
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void asyncGeneratePlan(TCustomRequire require) {
        Integer requireId = require.getRequireId();
        String threadName = Thread.currentThread().getName();
        log.info("线程[{}]开始处理需求[{}]的定制方案生成", threadName, requireId);
        // 1. 初始化需求状态为「处理中」
        updateRequireStatus(requireId, "handling");
        try {
            Integer userId = require.getUserId();
            // 关键：获取用户期望天数（假设TCustomRequire有expectedDays字段，默认1天）
            Integer userExpectedDays = require.getExpectDays() != null && require.getExpectDays() > 0
                    ? require.getExpectDays()
                    : 1;
            log.info("需求[{}]用户期望行程天数：{}天", requireId, userExpectedDays);

            // 2. 按用户偏好标签匹配景点（原标签景点）
            TTravelTag tag = travelTagMapper.selectOne(new QueryWrapper<TTravelTag>()
                    .eq("tag_name", require.getPreferType()));
            if (tag == null) {
                log.error("需求[{}]未匹配到偏好标签，终止方案生成", requireId);
                updateRequireStatus(requireId, "match_failed");
                return;
            }
            List<TResourceTag> resourceTags = resourceTagMapper.selectList(new QueryWrapper<TResourceTag>()
                    .eq("tag_id", tag.getTagId()));
            if (CollectionUtils.isEmpty(resourceTags)) {
                log.error("需求[{}]无关联标签的资源，终止方案生成", requireId);
                updateRequireStatus(requireId, "match_failed");
                return;
            }
            // 提取原标签对应的景点ID（用于区分和优先保留）
            Set<Integer> originalTagSpotIds = resourceTags.stream()
                    .map(TResourceTag::getResourceId)
                    .collect(Collectors.toSet());

            // 3. 筛选目标省份和城市（基于原标签景点）
            List<TScenicSpot> originalTagScenics = scenicSpotMapper.selectList(new QueryWrapper<TScenicSpot>()
                    .in("spot_id", originalTagSpotIds)
                    .eq("status", 1)); // 仅原标签的可用景点

            if (CollectionUtils.isEmpty(originalTagScenics)) {
                log.error("需求[{}]无可用原标签景点，终止方案生成", requireId);
                updateRequireStatus(requireId, "match_failed");
                return;
            }

            // 3.1 确定目标省份（原标签景点最多的省份）
            Map<String, List<TScenicSpot>> provinceScenicMap = originalTagScenics.stream()
                    .filter(spot -> extractProvince(spot.getAddress()) != null)
                    .collect(Collectors.groupingBy(spot -> extractProvince(spot.getAddress())));
            if (CollectionUtils.isEmpty(provinceScenicMap)) {
                log.error("需求[{}]所有原标签景点无法提取省份，终止方案生成", requireId);
                updateRequireStatus(requireId, "match_failed");
                return;
            }
            String targetProvince = getMostResourceProvince(provinceScenicMap);
            List<TScenicSpot> provinceOriginalTagScenics = provinceScenicMap.get(targetProvince);
            log.info("需求[{}]匹配目标省份：{}（含原标签景点{}个）",
                    requireId, targetProvince, provinceOriginalTagScenics.size());

            // 3.2 确定目标城市（省内原标签景点最多的城市）
            Map<String, Integer> cityCountMap = provinceOriginalTagScenics.stream()
                    .map(spot -> extractCity(spot.getAddress(), targetProvince))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(city -> city, count -> 1, Integer::sum));
            String targetCity = getMostScenicCity(cityCountMap);
            if (targetCity == null) {
                log.error("需求[{}]目标省份[{}]内未找到有效城市，终止方案生成", requireId, targetProvince);
                updateRequireStatus(requireId, "match_failed");
                return;
            }
            log.info("目标省份[{}]内原标签景点最多的城市：{}", targetProvince, targetCity);

            // 3.3 筛选目标城市内的原标签景点
            List<TScenicSpot> targetCityOriginalTagScenics = provinceOriginalTagScenics.stream()
                    .filter(spot -> targetCity.equals(extractCity(spot.getAddress(), targetProvince)))
                    .collect(Collectors.toList());
            int originalTagCountInCity = targetCityOriginalTagScenics.size();
            log.info("目标城市[{}]内原标签景点数量：{}个", targetCity, originalTagCountInCity);

            // 4. 核心优化：基于用户期望天数计算目标景点数量（每天2个景点）
            int targetSpotCount = userExpectedDays * 2; // 期望天数×2=目标景点数
            log.info("基于期望天数[{}天]，目标景点数量：{}个", userExpectedDays, targetSpotCount);

            // 5. 初始化候选景点（优先保留原标签景点）
            List<TScenicSpot> candidateScenics = new ArrayList<>(targetCityOriginalTagScenics);
            // 计算景点预算（总预算60%，允许10%超支）
            BigDecimal totalBudget = require.getBudget();
            BigDecimal spotBudget = totalBudget.multiply(new BigDecimal("0.6"));
            BigDecimal maxSpotBudget = spotBudget.multiply(new BigDecimal("1.1"));
            Integer people = require.getTravelPeople() == null ? 1 : require.getTravelPeople();

            // 6. 分场景补充/筛选景点，使数量接近目标
            if (candidateScenics.size() < targetSpotCount) {
                // 场景1：当前景点不足，补充城市内非标签景点（优先满足数量，再控制预算）
                log.info("当前景点数量[{}] < 目标[{}]，开始补充非标签景点", candidateScenics.size(), targetSpotCount);
                // 查询目标城市内所有可用非标签景点
                List<TScenicSpot> cityAllScenics = getAvailableScenicsInCity(targetCity, targetProvince);
                List<TScenicSpot> nonTagScenics = cityAllScenics.stream()
                        .filter(spot -> !originalTagSpotIds.contains(spot.getSpotId())) // 排除原标签
                        .filter(spot -> spot.getTicketPrice() != null) // 有价格
                        .sorted(Comparator.comparing(TScenicSpot::getTicketPrice)) // 优先便宜的（控制预算）
                        .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(nonTagScenics)) {
                    log.warn("目标城市[{}]无可用非标签景点，无法补充", targetCity);
                } else {
                    // 计算当前已选景点的总费用
                    BigDecimal currentTotal = calculateScenicTotalCost(candidateScenics, people);
                    // 补充非标签景点，直到达到目标数量或超预算
                    for (TScenicSpot nonTagSpot : nonTagScenics) {
                        if (candidateScenics.size() >= targetSpotCount) {
                            break; // 已达到目标数量，停止补充
                        }
                        BigDecimal spotCost = nonTagSpot.getTicketPrice().multiply(new BigDecimal(people));
                        // 允许超预算但最多不超过目标数量所需的最小费用（避免为了数量过度超支）
                        if (currentTotal.add(spotCost).compareTo(maxSpotBudget) <= 0) {
                            candidateScenics.add(nonTagSpot);
                            currentTotal = currentTotal.add(spotCost);
                            log.info("补充非标签景点[{}]，当前数量{}，总费用{}",
                                    nonTagSpot.getSpotName(), candidateScenics.size(), currentTotal);
                        } else {
                            log.warn("补充景点[{}]后费用{}超过预算上限{}，停止补充",
                                    nonTagSpot.getSpotName(), currentTotal.add(spotCost), maxSpotBudget);
                            break;
                        }
                    }
                }
                log.info("补充后景点数量：{}个（目标{}个）", candidateScenics.size(), targetSpotCount);
            } else if (candidateScenics.size() > targetSpotCount) {
                // 场景2：当前景点过多，按优先级筛选（原标签优先，再按价格升序）
                log.info("当前景点数量[{}] > 目标[{}]，开始筛选", candidateScenics.size(), targetSpotCount);
                // 排序规则：原标签景点在前，非标签在后；同类型内按价格升序
                List<TScenicSpot> sortedCandidates = candidateScenics.stream()
                        .sorted((s1, s2) -> {
                            boolean s1IsOriginal = originalTagSpotIds.contains(s1.getSpotId());
                            boolean s2IsOriginal = originalTagSpotIds.contains(s2.getSpotId());
                            if (s1IsOriginal && !s2IsOriginal) return -1; // 原标签优先
                            if (!s1IsOriginal && s2IsOriginal) return 1;
                            // 同类型按价格升序
                            return s1.getTicketPrice().compareTo(s2.getTicketPrice());
                        })
                        .collect(Collectors.toList());
                // 截取前N个（目标数量）
                candidateScenics = sortedCandidates.subList(0, targetSpotCount);
                log.info("筛选后保留景点数量：{}个（目标{}个）", candidateScenics.size(), targetSpotCount);
            }

            // 7. 最终预算校验（确保总费用不超上限）
            List<TScenicSpot> suitableScenics = filterByBudget(candidateScenics, maxSpotBudget, people);
            if (CollectionUtils.isEmpty(suitableScenics)) {
                log.error("需求[{}]目标城市[{}]内无符合预算的景点，终止方案生成", requireId, targetCity);
                updateRequireStatus(requireId, "match_failed");
                return;
            }

            // 8. 计算最终行程天数（确保接近用户期望）
            int finalDays = (int) Math.ceil(suitableScenics.size() / 2.0);
            log.info("最终景点数量{}个，生成{}天行程（用户期望{}天）",
                    suitableScenics.size(), finalDays, userExpectedDays);

            // 9. 推荐目标城市内的酒店（总预算15%）
            BigDecimal hotelBudget = totalBudget.multiply(new BigDecimal("0.15"));
            Map<Integer, THotel> dayHotelMap = recommendHotelsForScenics(
                    suitableScenics, targetProvince, targetCity, requireId, hotelBudget, finalDays);
            if (CollectionUtils.isEmpty(dayHotelMap)) {
                log.error("需求[{}]目标城市[{}]内酒店推荐失败，终止方案生成", requireId, targetCity);
                updateRequireStatus(requireId, "generate_error");
                return;
            }

            // 10. 推荐目标城市内的美食（总预算25%）
            BigDecimal foodBudget = totalBudget.multiply(new BigDecimal("0.25"));
            Map<Integer, List<TFood>> dayFoodMap = recommendFoodsForScenics(
                    suitableScenics, dayHotelMap, targetProvince, targetCity, requireId, foodBudget, finalDays);

            // 11. 计算总花费
            BigDecimal scenicTotalCost = calculateScenicTotalCost(suitableScenics, people);
            BigDecimal hotelTotalCost = dayHotelMap.values().stream()
                    .filter(hotel -> hotel.getPrice() != null)
                    .map(THotel::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal foodTotalCost = dayFoodMap.values().stream()
                    .flatMap(List::stream)
                    .filter(food -> food.getPrice() != null)
                    .map(TFood::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalCost = scenicTotalCost.add(hotelTotalCost).add(foodTotalCost);
            log.info("需求[{}]实际总花费：景点{} + 酒店{} + 美食{} = 合计{}",
                    requireId, scenicTotalCost, hotelTotalCost, foodTotalCost, totalCost);

            // 12. 生成方案主表记录（标注与期望天数的差异）
            TCustomPlan plan = new TCustomPlan();
            plan.setUserId(userId);
            plan.setRequireId(requireId);
            plan.setPlanName(String.format("%s 定制方案（%s-%s，%d天，期望%d天）",
                    require.getRequireContent(), targetProvince, targetCity, finalDays, userExpectedDays));
            plan.setTotalBudget(totalCost);
            plan.setTotalDays(finalDays);
            plan.setPlanStatus("published");
            plan.setCreateTime(new Date());
            customPlanMapper.insert(plan);
            Integer planId = plan.getPlanId();
            log.info("需求[{}]方案主表创建成功，planId={}", requireId, planId);

            // 13. 生成每天的行程明细
            List<TCustomPlanDetail> detailList = new ArrayList<>();
            Map<Integer, List<TScenicSpot>> dayScenicMap = groupScenicsByDay(suitableScenics);
            for (Map.Entry<Integer, List<TScenicSpot>> entry : dayScenicMap.entrySet()) {
                Integer day = entry.getKey();
                List<TScenicSpot> dayScenics = entry.getValue();
                THotel hotel = dayHotelMap.get(day);
                List<TFood> dayFoods = dayFoodMap.getOrDefault(day, new ArrayList<>());

                // 上午景点明细
                if (!dayScenics.isEmpty()) {
                    TScenicSpot morningSpot = dayScenics.get(0);
                    TCustomPlanDetail morningDetail = buildScenicDetail(planId, day, "上午", morningSpot, people);
                    detailList.add(morningDetail);
                }
                // 下午景点明细
                if (dayScenics.size() > 1) {
                    TScenicSpot afternoonSpot = dayScenics.get(1);
                    TCustomPlanDetail afternoonDetail = buildScenicDetail(planId, day, "下午", afternoonSpot, people);
                    detailList.add(afternoonDetail);
                }
                // 酒店明细
                if (hotel != null) {
                    TCustomPlanDetail hotelDetail = buildHotelDetail(planId, day, hotel);
                    detailList.add(hotelDetail);
                }
                // 美食明细（午餐、晚餐）
                for (int i = 0; i < dayFoods.size(); i++) {
                    TFood food = dayFoods.get(i);
                    String mealTime = i == 0 ? "午餐" : "晚餐";
                    TCustomPlanDetail foodDetail = buildFoodDetail(planId, day, mealTime, food);
                    detailList.add(foodDetail);
                }
            }

            // 批量插入行程明细
            if (!detailList.isEmpty()) {
                planDetailMapper.batchInsert(detailList);
                log.info("需求[{}]生成{}条行程明细，planId={}", requireId, detailList.size(), planId);
            }

            // 14. 更新需求状态
            updateRequireStatus(requireId, "completed");
            log.info("线程[{}]完成需求[{}]的定制方案生成，实际天数{}（期望{}天），planId={}",
                    threadName, requireId, finalDays, userExpectedDays, planId);

        } catch (Exception e) {
            log.error("需求[{}]生成方案异常", requireId, e);
            updateRequireStatus(requireId, "generate_error");
        }
    }

    /**
     * 按预算筛选景点（确保总费用不超上限）
     */
    private List<TScenicSpot> filterByBudget(List<TScenicSpot> candidates, BigDecimal maxBudget, Integer people) {
        if (CollectionUtils.isEmpty(candidates)) {
            return Collections.emptyList();
        }
        // 按价格升序排序（尽量保留更多景点）
        List<TScenicSpot> sorted = candidates.stream()
                .filter(spot -> spot.getTicketPrice() != null)
                .sorted(Comparator.comparing(TScenicSpot::getTicketPrice))
                .collect(Collectors.toList());

        BigDecimal currentTotal = BigDecimal.ZERO;
        List<TScenicSpot> result = new ArrayList<>();
        for (TScenicSpot spot : sorted) {
            BigDecimal spotCost = spot.getTicketPrice().multiply(new BigDecimal(people));
            if (currentTotal.add(spotCost).compareTo(maxBudget) <= 0) {
                result.add(spot);
                currentTotal = currentTotal.add(spotCost);
            } else {
                break;
            }
        }
        log.info("预算筛选后保留{}个景点，总费用{}（上限{}）", result.size(), currentTotal, maxBudget);
        return result;
    }

    /**
     * 计算景点总费用（单价×人数）
     */
    private BigDecimal calculateScenicTotalCost(List<TScenicSpot> scenics, Integer people) {
        if (CollectionUtils.isEmpty(scenics) || people == null || people <= 0) {
            return BigDecimal.ZERO;
        }
        return scenics.stream()
                .filter(spot -> spot.getTicketPrice() != null)
                .map(spot -> spot.getTicketPrice().multiply(new BigDecimal(people)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查询目标城市内所有可用景点（用于补充）
     */
    private List<TScenicSpot> getAvailableScenicsInCity(String targetCity, String targetProvince) {
        return scenicSpotMapper.selectList(new QueryWrapper<TScenicSpot>()
                .like("address", targetCity)
                .like("address", targetProvince)
                .eq("status", 1)
                .isNotNull("ticket_price")
                .select("spot_id", "spot_name", "address", "latitude", "longitude", "ticket_price"));
    }

    /**
     * 从地址中提取省份
     */
    private String extractProvince(String address) {
        if (StringUtils.isEmpty(address)) {
            log.warn("地址为空，无法提取省份");
            return null;
        }
        List<String> municipalities = Arrays.asList("北京市", "上海市", "天津市", "重庆市");
        for (String municipality : municipalities) {
            if (address.startsWith(municipality)) {
                return municipality;
            }
        }
        int provinceEndIndex = address.indexOf("省");
        if (provinceEndIndex > 0) {
            return address.substring(0, provinceEndIndex + 1);
        }
        if (address.startsWith("内蒙古自治区")) {
            return "内蒙古自治区";
        }
        log.warn("地址[{}]无法匹配标准省份格式，返回空", address);
        return null;
    }

    /**
     * 从地址中提取城市（基于目标省份）
     */
    private String extractCity(String address, String targetProvince) {
        if (StringUtils.isEmpty(address) || StringUtils.isEmpty(targetProvince)) {
            return null;
        }
        if (targetProvince.endsWith("市")) {
            return targetProvince;
        }
        String addressWithoutProvince = address.substring(targetProvince.length());
        int cityEndIndex = addressWithoutProvince.indexOf("市");
        if (cityEndIndex > 0) {
            return addressWithoutProvince.substring(0, cityEndIndex + 1);
        }
        log.warn("地址[{}]在省份[{}]下无法提取城市，返回空", address, targetProvince);
        return null;
    }

    /**
     * 获取资源数量最多的省份
     */
    private String getMostResourceProvince(Map<String, List<TScenicSpot>> provinceResourceMap) {
        if (CollectionUtils.isEmpty(provinceResourceMap)) {
            return null;
        }
        String mostProvince = null;
        int maxCount = 0;
        for (Map.Entry<String, List<TScenicSpot>> entry : provinceResourceMap.entrySet()) {
            if (entry.getValue().size() > maxCount) {
                maxCount = entry.getValue().size();
                mostProvince = entry.getKey();
            }
        }
        return mostProvince;
    }

    /**
     * 更新定制需求的状态
     */
    private void updateRequireStatus(Integer requireId, String status) {
        TCustomRequire require = new TCustomRequire();
        require.setRequireId(requireId);
        require.setStatus(status);
        require.setUpdateTime(new Date());
        customRequireMapper.updateById(require);
        log.info("需求[{}]状态更新为：{}", requireId, status);
    }

    /**
     * 为每天行程推荐目标城市内的美食
     */
    private Map<Integer, List<TFood>> recommendFoodsForScenics(
            List<TScenicSpot> scenics, Map<Integer, THotel> dayHotelMap,
            String targetProvince, String targetCity, Integer requireId,
            BigDecimal foodTotalBudget, int totalDays) { // 传入最终天数
        Map<Integer, List<TScenicSpot>> dayScenicMap = groupScenicsByDay(scenics);

        BigDecimal dailyFoodBudget = foodTotalBudget.divide(
                new BigDecimal(totalDays), 2, RoundingMode.HALF_UP);
        log.info("需求[{}]美食总预算{}，共{}天，日均预算{}",
                requireId, foodTotalBudget, totalDays, dailyFoodBudget);

        List<TFood> availableFoods = getAvailableFoodsInCity(targetCity, targetProvince);
        if (CollectionUtils.isEmpty(availableFoods)) {
            log.error("目标城市[{}]无可用美食，终止推荐", targetCity);
            return Collections.emptyMap();
        }

        Map<Integer, List<TFood>> dayFoodMap = new HashMap<>();
        for (Map.Entry<Integer, List<TScenicSpot>> entry : dayScenicMap.entrySet()) {
            int day = entry.getKey();
            List<TScenicSpot> dayScenics = entry.getValue();
            THotel dayHotel = dayHotelMap.get(day);

            List<TFood> dayFoods = new ArrayList<>(2);
            // 午餐（靠近当天第一个景点）
            if (!dayScenics.isEmpty()) {
                TScenicSpot lunchRefSpot = dayScenics.get(0);
                TFood lunch = recommendSingleMeal(
                        availableFoods, lunchRefSpot.getLatitude().doubleValue(),
                        lunchRefSpot.getLongitude().doubleValue(), dailyFoodBudget, "午餐");
                if (lunch != null) {
                    dayFoods.add(lunch);
                }
            }
            // 晚餐（靠近当天酒店）
            if (dayHotel != null) {
                TFood dinner = recommendSingleMeal(
                        availableFoods, dayHotel.getLatitude().doubleValue(),
                        dayHotel.getLongitude().doubleValue(), dailyFoodBudget, "晚餐");
                if (dinner != null) {
                    dayFoods.add(dinner);
                }
            }

            log.info("第{}天推荐美食{}个：{}", day, dayFoods.size(),
                    dayFoods.stream().map(TFood::getFoodName).collect(Collectors.joining("、")));
            dayFoodMap.put(day, dayFoods);
        }

        return dayFoodMap;
    }

    /**
     * 推荐单餐美食
     */
    private TFood recommendSingleMeal(
            List<TFood> foods, double refLat, double refLng, BigDecimal dailyBudget, String mealType) {
        BigDecimal singleMealBudget = dailyBudget.multiply(new BigDecimal("0.5"));
        List<TFood> budgetFoods = foods.stream()
                .filter(food -> food.getPrice() != null
                        && food.getPrice().compareTo(BigDecimal.ZERO) > 0
                        && food.getPrice().compareTo(singleMealBudget) <= 0)
                .collect(Collectors.toList());

        if (!budgetFoods.isEmpty()) {
            return sortFoodsByDistanceAndRecommend(budgetFoods, refLat, refLng).get(0);
        }

        List<TFood> sortedAll = sortFoodsByDistanceAndRecommend(foods, refLat, refLng);
        if (!sortedAll.isEmpty()) {
            TFood overBudgetFood = sortedAll.get(0);
            BigDecimal over = overBudgetFood.getPrice().subtract(singleMealBudget);
            log.warn("{}无符合预算的美食（单餐预算{}），选最近的[{}]（价格{}，超支{}）",
                    mealType, singleMealBudget, overBudgetFood.getFoodName(),
                    overBudgetFood.getPrice(), over);
            return overBudgetFood;
        }

        log.warn("{}无可用美食", mealType);
        return null;
    }

    /**
     * 按「距离最近+推荐度最高」排序美食
     */
    private List<TFood> sortFoodsByDistanceAndRecommend(List<TFood> foods, double refLat, double refLng) {
        return foods.stream()
                .map(food -> {
                    double distance = calculateDistance(
                            refLat, refLng,
                            food.getLatitude().doubleValue(),
                            food.getLongitude().doubleValue()
                    );
                    return new AbstractMap.SimpleEntry<>(food,
                            new double[]{distance, food.getRecommendLevel() != null ? food.getRecommendLevel() : 0});
                })
                .sorted((e1, e2) -> {
                    int distanceCompare = Double.compare(e1.getValue()[0], e2.getValue()[0]);
                    if (distanceCompare != 0) {
                        return distanceCompare;
                    }
                    return Double.compare(e2.getValue()[1], e1.getValue()[1]);
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 获取目标城市内的可用美食
     */
    private List<TFood> getAvailableFoodsInCity(String targetCity, String targetProvince) {
        return foodMapper.selectList(new QueryWrapper<TFood>()
                .like("address", targetCity)
                .like("address", targetProvince)
                .eq("status", 1)
                .isNotNull("latitude")
                .isNotNull("longitude")
                .isNotNull("price")
                .select("food_id", "food_name", "address", "latitude", "longitude", "price", "recommend_level"));
    }

    /**
     * 为景点列表推荐目标城市内的酒店
     */
    private Map<Integer, THotel> recommendHotelsForScenics(
            List<TScenicSpot> scenics, String targetProvince, String targetCity,
            Integer requireId, BigDecimal hotelTotalBudget, int totalDays) { // 传入最终天数
        Map<Integer, List<TScenicSpot>> dayScenicMap = groupScenicsByDay(scenics);

        BigDecimal dailyHotelBudget = hotelTotalBudget.divide(
                new BigDecimal(totalDays), 2, RoundingMode.HALF_UP);
        log.info("景点按天分组完成，共{}天，酒店总预算{}，日均预算{}",
                totalDays, hotelTotalBudget, dailyHotelBudget);

        List<THotel> availableHotels = getAvailableHotelsInCity(targetCity, targetProvince).stream()
                .filter(hotel -> hotel.getPrice() != null && hotel.getPrice().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(availableHotels)) {
            log.error("需求[{}]目标城市[{}]无可用酒店（有效价格）", requireId, targetCity);
            return Collections.emptyMap();
        }

        if (availableHotels.size() == 1) {
            return handleSingleHotelScenario(availableHotels.get(0), totalDays, hotelTotalBudget, requireId);
        } else {
            return recommendHotelsForMultiDays(dayScenicMap, availableHotels, dailyHotelBudget);
        }
    }

    /**
     * 按天分组景点（每天上午/下午各1个）
     */
    private Map<Integer, List<TScenicSpot>> groupScenicsByDay(List<TScenicSpot> scenics) {
        Map<Integer, List<TScenicSpot>> dayMap = new HashMap<>();
        for (int i = 0; i < scenics.size(); i++) {
            int day = i / 2 + 1;
            dayMap.computeIfAbsent(day, k -> new ArrayList<>()).add(scenics.get(i));
        }
        return dayMap;
    }

    /**
     * 获取目标城市内的可用酒店
     */
    private List<THotel> getAvailableHotelsInCity(String targetCity, String targetProvince) {
        return hotelMapper.selectList(new QueryWrapper<THotel>()
                .like("address", targetCity)
                .like("address", targetProvince)
                .eq("status", 1)
                .isNotNull("latitude")
                .isNotNull("longitude")
                .select("hotel_id", "hotel_name", "address", "latitude", "longitude", "price", "star_level"));
    }

    /**
     * 处理仅1家酒店的场景
     */
    private Map<Integer, THotel> handleSingleHotelScenario(
            THotel onlyHotel, int totalDays, BigDecimal hotelTotalBudget, Integer requireId) {
        BigDecimal hotelTotalCost = onlyHotel.getPrice().multiply(new BigDecimal(totalDays));
        if (hotelTotalCost.compareTo(hotelTotalBudget) > 0) {
            BigDecimal overBudget = hotelTotalCost.subtract(hotelTotalBudget);
            log.warn("需求[{}]仅1家酒店[{}]，总费用{}超预算{}（超支{}），仍复用",
                    requireId, onlyHotel.getHotelName(), hotelTotalCost, hotelTotalBudget, overBudget);
        } else {
            log.info("需求[{}]仅1家酒店[{}]，总费用{}≤预算{}，所有天复用",
                    requireId, onlyHotel.getHotelName(), hotelTotalCost, hotelTotalBudget);
        }

        Map<Integer, THotel> dayHotelMap = new HashMap<>(totalDays);
        for (int day = 1; day <= totalDays; day++) {
            dayHotelMap.put(day, onlyHotel);
        }
        return dayHotelMap;
    }

    /**
     * 多家酒店场景：每天推荐最近且符合预算的酒店
     */
    private Map<Integer, THotel> recommendHotelsForMultiDays(
            Map<Integer, List<TScenicSpot>> dayScenicMap, List<THotel> hotels, BigDecimal dailyHotelBudget) {
        Map<Integer, THotel> dayHotelMap = new HashMap<>();
        THotel lastHotel = null;

        for (Map.Entry<Integer, List<TScenicSpot>> entry : dayScenicMap.entrySet()) {
            int day = entry.getKey();
            List<TScenicSpot> dayScenics = entry.getValue();
            TScenicSpot refSpot = dayScenics.get(0);
            double refLat = refSpot.getLatitude().doubleValue();
            double refLng = refSpot.getLongitude().doubleValue();

            List<THotel> budgetHotels = hotels.stream()
                    .filter(hotel -> hotel.getPrice().compareTo(dailyHotelBudget) <= 0)
                    .collect(Collectors.toList());

            THotel todayHotel;
            if (!budgetHotels.isEmpty()) {
                todayHotel = sortHotelsByDistance(budgetHotels, refLat, refLng).get(0);
                log.info("第{}天预算内有{}家酒店，选最近的[{}]（单价{}≤日均预算{}）",
                        day, budgetHotels.size(), todayHotel.getHotelName(),
                        todayHotel.getPrice(), dailyHotelBudget);
            } else {
                todayHotel = sortHotelsByDistance(hotels, refLat, refLng).get(0);
                BigDecimal overDaily = todayHotel.getPrice().subtract(dailyHotelBudget);
                log.warn("第{}天无符合预算的酒店（日均预算{}），选最近的[{}]（单价{}，超支{}）",
                        day, dailyHotelBudget, todayHotel.getHotelName(),
                        todayHotel.getPrice(), overDaily);

                if (lastHotel != null) {
                    todayHotel = lastHotel;
                    log.warn("第{}天复用前一天酒店[{}]以控制预算", day, lastHotel.getHotelName());
                }
            }

            dayHotelMap.put(day, todayHotel);
            lastHotel = todayHotel;
        }
        return dayHotelMap;
    }

    /**
     * 按距离排序酒店（从近到远）
     */
    private List<THotel> sortHotelsByDistance(List<THotel> hotels, double refLat, double refLng) {
        return hotels.stream()
                .map(hotel -> {
                    double distance = calculateDistance(
                            refLat, refLng,
                            hotel.getLatitude().doubleValue(),
                            hotel.getLongitude().doubleValue()
                    );
                    return new AbstractMap.SimpleEntry<>(hotel, distance);
                })
                .sorted(Comparator.comparing(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 计算两点经纬度距离（公里）
     */
    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        final int EARTH_RADIUS = 6371;
        double latDiff = Math.toRadians(lat2 - lat1);
        double lngDiff = Math.toRadians(lng2 - lng1);

        double a = Math.sin(latDiff / 2) * Math.sin(latDiff / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lngDiff / 2) * Math.sin(lngDiff / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS * c;
    }

    /**
     * 获取景点数量最多的城市
     */
    private String getMostScenicCity(Map<String, Integer> cityCountMap) {
        if (cityCountMap.isEmpty()) {
            return null;
        }
        String mostCity = null;
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : cityCountMap.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostCity = entry.getKey();
            }
        }
        return mostCity;
    }

    /**
     * 构建景点明细
     */
    private TCustomPlanDetail buildScenicDetail(Integer planId, Integer day, String timePeriod,
                                                TScenicSpot spot, Integer people) {
        TCustomPlanDetail detail = new TCustomPlanDetail();
        detail.setPlanId(planId);
        detail.setDayNum(day);
        detail.setTimePeriod(timePeriod);
        detail.setScenicId(spot.getSpotId());
        detail.setContent("游览" + spot.getSpotName());
        detail.setCost(spot.getTicketPrice().multiply(new BigDecimal(people)));
        return detail;
    }

    /**
     * 构建酒店明细
     */
    private TCustomPlanDetail buildHotelDetail(Integer planId, Integer day, THotel hotel) {
        TCustomPlanDetail detail = new TCustomPlanDetail();
        detail.setPlanId(planId);
        detail.setDayNum(day);
        detail.setTimePeriod("晚上");
        detail.setHotelId(hotel.getHotelId());
        detail.setContent("入住" + hotel.getHotelName());
        detail.setCost(hotel.getPrice());
        return detail;
    }

    /**
     * 构建美食明细
     */
    private TCustomPlanDetail buildFoodDetail(Integer planId, Integer day, String timePeriod, TFood food) {
        TCustomPlanDetail detail = new TCustomPlanDetail();
        detail.setPlanId(planId);
        detail.setDayNum(day);
        detail.setTimePeriod(timePeriod);
        detail.setFoodId(food.getFoodId());
        detail.setContent("享用" + food.getFoodName());
        detail.setCost(food.getPrice());
        return detail;
    }
}