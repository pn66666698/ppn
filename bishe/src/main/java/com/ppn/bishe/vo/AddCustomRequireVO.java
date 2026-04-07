package com.ppn.bishe.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/***
 @auth 潘
 com.ppn.bishe.vo,
 30925
 2025/10/15
 */
@Data
@ApiModel("添加需求VO")
public class AddCustomRequireVO {

 @NotNull(message = "请填写需求内容")
 private String requireContent;
 @NotNull(message = "请填写需求描述")
 private String requireDesc;
 @NotNull(message = "请填写预算")
 private BigDecimal budget;
 @NotNull(message = "请填写出行人数")
 private Integer travelPeople;
 @NotNull(message = "请填写出行天数")
 private Integer expectDays;
 @NotNull(message = "请填写偏好类型（逗号分隔，如“自然风光,亲子”）")
 private String preferType;
 @NotNull(message = "请填写联系方式")
 private String contactPhone;


}
