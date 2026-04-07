package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 景点表：存储旅游景点基础信息
 * t_scenic_spot
 */
@Data
@TableName("t_scenic_spot")
public class TScenicSpot implements Serializable {
    /**
     * 景点ID
     */
    @TableId(value = "spot_id", type = IdType.AUTO)
    private Integer spotId;

    /**
     * 景点名称
     */
    private String spotName;

    /**
     * 景点描述
     */
    private String spotDesc;

    @TableField(value = "estimated_play_time")
    private Integer estimatedPlayTime;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 纬度
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 封面图URL
     */
    private String coverImg;

    /**
     * 详情图URL（多图用逗号分隔）
     */
    private String detailImg;

    /**
     * 门票价格（0表示免费）
     */
    private BigDecimal ticketPrice;

    /**
     * 开放时间（如：08:00-18:00）
     */
    private String openTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态：1开放，0关闭
     */
    private Integer status;

    private String merchantId;
    private static final long serialVersionUID = 1L;
}
    