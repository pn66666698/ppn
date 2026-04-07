package com.ppn.bishe.dto;

import com.ppn.bishe.entity.TCustomPlan;
import com.ppn.bishe.entity.TCustomPlanDetail;
import com.ppn.bishe.entity.TCustomRequire;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/27
 */
/**
 * 管理员修改需求的DTO（包含需求、方案、明细）
 */
@Data
public class AdminRequireUpdateDTO {
 @NotNull(message = "需求ID不能为空")
 private Integer requireId; // 需求ID（用于校验）

 @Valid // 级联校验
 private TCustomRequire require; // 需求信息

 @Valid
 private TCustomPlan plan; // 方案信息（可为null，若为null则不修改方案）

 @Valid
 private List<TCustomPlanDetail> planDetails; // 明细列表（可为null，若为null则不修改明细）
}
