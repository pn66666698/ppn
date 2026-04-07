package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TScenicSpot;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/11    
 */
public interface ScenicSpotService {
     // 新增景点
     Result<?> addScenicSpot(TScenicSpot scenicSpot);



     // 查询景点详情
     Result<?> getScenicDetail(Integer spotId);

     // 更新景点信息
     Result<?> updateScenicSpot(TScenicSpot scenicSpot);

     // 删除景点
     Result<?> deleteScenicSpot(Integer spotId);

     // 变更景点状态（开放/关闭）
     Result<?> updateStatus(Integer spotId, Integer status);

     Result<PageResult<TScenicSpot>> getScenicList(Integer pageNum, Integer pageSize, String key);
}
