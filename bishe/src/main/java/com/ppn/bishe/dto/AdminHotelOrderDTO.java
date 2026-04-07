package com.ppn.bishe.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/23
 */
@Data
@ApiModel("酒店订单分页查询VO（含用户+酒店+商户信息）")
public class AdminHotelOrderDTO {
 // ------------------------------ 订单核心信息 ------------------------------
 @ApiModelProperty("订单ID")
 private Integer orderId;

 @ApiModelProperty("订单号")
 private String orderNo;

 @ApiModelProperty("入住时间（格式：yyyy-MM-dd HH:mm）")
 @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
 private Date checkInTime;

 @ApiModelProperty("离店时间（格式：yyyy-MM-dd HH:mm）")
 @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
 private Date checkOutTime;

 @ApiModelProperty("房型名称")
 private String roomType;

 @ApiModelProperty("房间数量")
 private Integer roomNum;

 @ApiModelProperty("订单总金额（元）")
 private BigDecimal totalPrice;

 @ApiModelProperty("订单状态（原始值：to_pay/paid/completed/cancelled）")
 private String orderStatus;

 @ApiModelProperty("订单状态（中文描述：待支付/已支付/已完成/已取消）")
 private String orderStatusDesc;

 @ApiModelProperty("联系人姓名")
 private String contactName;

 @ApiModelProperty("联系人电话")
 private String contactPhone;

 @ApiModelProperty("下单时间")
 @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
 private Date createTime;

 @ApiModelProperty("支付时间（未支付则为null）")
 @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
 private Date payTime;

 // ------------------------------ 关联用户信息 ------------------------------
 @ApiModelProperty("用户ID")
 private Integer userId;

 @ApiModelProperty("用户昵称")
 private String userNickname;

 @ApiModelProperty("用户手机号")
 private String userPhone;

 // ------------------------------ 关联酒店信息 ------------------------------
 @ApiModelProperty("酒店ID")
 private Integer hotelId;

 @ApiModelProperty("酒店名称")
 private String hotelName;

 @ApiModelProperty("酒店地址")
 private String hotelAddress;

 @ApiModelProperty("酒店星级（0-5）")
 private Integer hotelStarLevel;

 @ApiModelProperty("酒店联系电话")
 private String hotelPhone;

 // ------------------------------ 关联商户信息 ------------------------------
 @ApiModelProperty("商户ID")
 private Integer merchantId;

 @ApiModelProperty("商户名称")
 private String merchantName;

 @ApiModelProperty("商户联系人")
 private String merchantContactPerson;

 @ApiModelProperty("商户联系电话")
 private String merchantContactPhone;
}
