package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 酒店表：存储酒店详细信息，包括位置、价格、星级等
 * t_hotel
 */
@Data
@TableName("t_hotel")
public class THotel implements Serializable {
    /**
     * 酒店ID
     */
    @TableId(type = IdType.AUTO, value = "hotel_id")
    private Integer hotelId;

    /**
     * 酒店名称
     */
    private String hotelName;

    /**
     * 关联商家
     */
    private Integer merchantId;

    /**
     * 地址
     */
    private String address;

    /**
     * 纬度（如36.6514°）
     */
    private BigDecimal latitude;

    /**
     * 经度（如117.1235°）
     */
    private BigDecimal longitude;

    /**
     * 电话
     */
    private String phone;

    /**
     * 封面图
     */
    private String coverImg;

    /**
     * 详情描述
     */
    private String detailDesc;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 星级（0-5）
     */
    private Integer starLevel;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    /**
     * 状态：1营业，0停业
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}