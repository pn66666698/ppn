package com.ppn.bishe.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;


@Data
@NoArgsConstructor
public class HotelVO {

 /**
  * 酒店名称（t_hotel.hotel_name）
  * 非空，长度1-100
  */
 @NotBlank(message = "酒店名称不能为空")
 @Length(min = 1, max = 100, message = "酒店名称长度需在1-100字符之间")
 private String hotelName;

 /**
  * 关联商家ID（t_hotel.merchant_id）
  * - Admin角色：必填（需指定给哪个商家加酒店）
  * - 酒店商家角色：无需传（后端自动获取当前商家ID）
  */
 private Integer merchantId;

 /**
  * 酒店地址（t_hotel.address）
  * 非空，长度1-200
  */
 @NotBlank(message = "酒店地址不能为空")
 @Length(min = 1, max = 200, message = "酒店地址长度需在1-200字符之间")
 private String address;

 /**
  * 纬度（t_hotel.latitude）
  * 非空，范围-90~90
  */
 @NotNull(message = "纬度不能为空")
 private BigDecimal latitude;

 /**
  * 经度（t_hotel.longitude）
  * 非空，范围-180~180
  */
 @NotNull(message = "经度不能为空")
 private BigDecimal longitude;

 /**
  * 酒店电话（t_hotel.phone）
  * 非空，匹配手机号/固话格式
  */
 @NotBlank(message = "酒店电话不能为空")
 @Pattern(regexp = "^(1[3-9]\\d{9}|0\\d{2,3}-\\d{7,8})$", message = "电话格式不正确（手机号或固话，固话需加区号）")
 private String phone;

 /**
  * 封面图URL（t_hotel.cover_img）
  * 非空（前端需上传图片并返回URL）
  */
 @NotBlank(message = "酒店封面图不能为空")
 private String coverImg;

 /**
  * 酒店详情描述（t_hotel.detail_desc）
  * 可选，长度不超过2000
  */
 @Length(max = 2000, message = "酒店详情描述不能超过2000字符")
 private String detailDesc;

 /**
  * 参考价格（t_hotel.price）
  * 非空，最小0.01
  */
 @NotNull(message = "酒店价格不能为空")
 @DecimalMin(value = "0.01", message = "酒店价格不能小于0.01")
 private BigDecimal price;

 /**
  * 酒店星级（t_hotel.star_level）
  * 可选，默认0（无星级），范围0-5
  */
 private Integer starLevel = 0;
}