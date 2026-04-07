package com.ppn.bishe.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;

/**
 * 旅游订单创建参数VO（对应t_travel_order表）
 */
@Data
@ApiModel(description = "创建旅游订单的请求参数")
public class AddTravelOrderVO {

    @ApiModelProperty(value = "旅游线路ID（t_travel_route.route_id）", required = true, example = "1")
    @NotNull(message = "旅游线路ID不能为空")
    private Integer routeId;

    @ApiModelProperty(value = "联系人姓名", required = true, example = "张三")
    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @ApiModelProperty(value = "联系人电话", required = true, example = "13800138000")
    @NotBlank(message = "联系人电话不能为空")
    private String contactPhone;

    @ApiModelProperty(value = "出行人信息（JSON格式，如[{\"name\":\"张三\",\"idCard\":\"110101********1234\"}]）", required = true)
    @NotBlank(message = "出行人信息不能为空") // 校验JSON字符串非空
    private String travelers; // 对应t_travel_order的travelers字段（JSON）
}