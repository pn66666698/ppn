package com.ppn.bishe.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 酒店订单创建参数VO
 * 用于接收前端传递的订单信息，并进行参数校验
 */
@Data
@ApiModel(description = "创建酒店订单的请求参数")
public class AddHotelOrderVO {

    @ApiModelProperty(value = "酒店ID", required = true, example = "1")
    @NotNull(message = "酒店ID不能为空")
    private Integer hotelId;

    @ApiModelProperty(value = "房型ID", required = true, example = "1")
    @NotNull(message = "房型ID不能为空")
    private Integer roomId;

    @ApiModelProperty(value = "入住时间", required = true, example = "2025-10-15 14:00:00")
    @NotNull(message = "入住时间不能为空")
    @FutureOrPresent(message = "入住时间必须是当前或未来时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") // 前端传递的时间格式
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime checkInTime;

    @ApiModelProperty(value = "离店时间", required = true, example = "2025-10-18 12:00:00")
    @NotNull(message = "离店时间不能为空")
    @FutureOrPresent(message = "离店时间必须是当前或未来时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime checkOutTime;

    @ApiModelProperty(value = "预订房间数量", required = true, example = "1")
    @NotNull(message = "房间数量不能为空")
    @Min(value = 1, message = "房间数量至少为1间")
    private Integer roomNum;

    @ApiModelProperty(value = "联系人姓名", required = true, example = "张三")
    @NotBlank(message = "联系人姓名不能为空")
    private String contactName;

    @ApiModelProperty(value = "联系人电话", required = true, example = "13800138000")
    @NotBlank(message = "联系人电话不能为空")
    private String contactPhone;
}
