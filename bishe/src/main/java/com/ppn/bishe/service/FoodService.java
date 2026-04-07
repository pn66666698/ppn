package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TFood;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/11
 */
public interface FoodService {
 Result<?> addFood(TFood tFood);




 // 查询美食详情
 Result<?> getFoodDetail(Integer foodId);

 // 更新美食信息
 Result<?> updateFood(TFood tFood);

 // 删除美食
 Result<?> deleteFood(Integer foodId);

 // 变更美食状态
 Result<?> updateStatus(Integer foodId, Integer status);

 Result<?> getFoodList(Integer pageNum, Integer pageSize, String key);
}
