package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TTravelRoute;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/11
 */
public interface TTravelRouteService {
 Result<?> addRoute(TTravelRoute tTravelRoute);

 Result<?> queryPage(Integer pageNum, Integer pageSize, String key);

 Result<?> queryPageMerchant(Integer pageNum, Integer pageSize, String key);

 Result<?> deleteRoute(Integer routeId);

 Result<?> updateRoute(TTravelRoute tTravelRoute);

 Result<?> updateStatus(Integer routeId, Integer status);

    Result<?> getDetail(Integer travelId);
}
