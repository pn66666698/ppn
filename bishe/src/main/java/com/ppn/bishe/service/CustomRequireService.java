package com.ppn.bishe.service;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.entity.TCustomRequire;
import com.ppn.bishe.vo.AddCustomRequireVO;

/***
 @auth 潘
 com.ppn.bishe.service,
 30925
 2025/10/15
 */
public interface CustomRequireService {
 Result<?> addCustomRequire(AddCustomRequireVO addCustomRequireVO);


 Result<?> editCustomRequire(TCustomRequire customRequire);

 Result<?> deleteCustomRequire(Integer id);

 Result<?> queryPage(Integer pageNum, Integer pageSize, String key);

 Result<?> queryRequireDetailById(Integer id);
}
