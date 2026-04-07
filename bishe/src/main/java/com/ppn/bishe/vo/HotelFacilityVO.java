package com.ppn.bishe.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/***
 @auth 潘
 com.ppn.bishe.vo,
 30925
 2025/10/10
 */
@Data
public class HotelFacilityVO {
 // 新增：编辑时需要传入设施ID
 @NotNull(message = "设施ID不能为空")
 @Positive(message = "设施ID必须为正整数")
 private Integer facilityId;

 @NotNull(message = "酒店ID不能为空")
 @Positive(message = "酒店ID必须为正整数")
 private Integer hotelId;

 @NotBlank(message = "设施名称不能为空")
 private String facilityName;

 private String facilityDesc;

 private String facilityImg;

 private Integer sort = 0;
}
