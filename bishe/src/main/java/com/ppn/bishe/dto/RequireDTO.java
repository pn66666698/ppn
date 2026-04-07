package com.ppn.bishe.dto;

import com.ppn.bishe.entity.TCustomPlan;
import com.ppn.bishe.entity.TCustomPlanDetail;
import com.ppn.bishe.entity.TCustomRequire;
import lombok.Data;

import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/24
 */
@Data

public class RequireDTO {
 private TCustomRequire require;
 private TCustomPlan plan;
 // 计划明细列表（只有状态为completed时才返回）
 private List<TCustomPlanDetail> planDetails;
 // 是否可以查看计划和明细
 private Boolean canViewPlan;
}
