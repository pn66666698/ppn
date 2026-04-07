package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TCustomPlan;
import com.ppn.bishe.entity.TCustomPlanDetail;
import com.ppn.bishe.entity.TCustomRequire;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/27
 */
public interface AdminRequireService {
    Result<?> queryPage(Integer pageNum, Integer pageSize, String key);

    Result<?> queryDetail(Integer id);
    Result<?> delete(Integer id);



    Result<?> updateRequire(TCustomRequire require);

    Result<?> updatePlan(TCustomPlan plan);

    Result<?> addPlanDetail(Integer planId, TCustomPlanDetail planDetail);
}
