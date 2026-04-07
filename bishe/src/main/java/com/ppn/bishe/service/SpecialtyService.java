package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.dto.PageResult;
import com.ppn.bishe.entity.TSpecialty;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/11
 */
public interface SpecialtyService {
 // 新增特产
 Result<?> addSpecialty(TSpecialty specialty);



 // 查询特产详情
 Result<?> getSpecialtyDetail(Integer specialtyId);

 // 更新特产信息
 Result<?> updateSpecialty(TSpecialty specialty);

 // 删除特产
 Result<?> deleteSpecialty(Integer specialtyId);

 // 变更特产状态（上架/下架）
 Result<?> updateStatus(Integer specialtyId, Integer status);

 Result<PageResult<TSpecialty>> getSpecialtyList(Integer pageNum, Integer pageSize, String key);
}
