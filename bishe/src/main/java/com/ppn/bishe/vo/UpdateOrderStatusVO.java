package com.ppn.bishe.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotNull;

/**
 * 订单状态更新请求VO（仅支持：paid→completed）
 */
@Data
@ApiModel(description = "订单状态更新参数")
public class UpdateOrderStatusVO {
    @ApiModelProperty(value = "订单ID", required = true, example = "1")
    @NotNull(message = "订单ID不能为空")
    private Integer orderId;

    @ApiModelProperty(value = "目标状态（仅支持completed）", required = true, example = "completed")
    @NotNull(message = "目标状态不能为空")
    private String targetStatus; // 仅允许传入"completed"
}