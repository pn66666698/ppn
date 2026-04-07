package com.ppn.bishe.service;

import com.ppn.bishe.entity.TCustomRequire;

/**
 * 异步方案生成服务：专门处理耗时的方案匹配逻辑
 */
public interface AsyncPlanService {

    /**
     * 异步生成定制方案
     * @param require 用户提交的定制需求
     */
    void asyncGeneratePlan(TCustomRequire require);
}