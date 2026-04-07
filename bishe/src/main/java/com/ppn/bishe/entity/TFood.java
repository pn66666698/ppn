package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 美食表：存储地方特色美食信息，包括位置、价格和推荐等级
 * t_food
 */
@Data
@TableName("t_food")
public class TFood implements Serializable {
    /**
     * 美食ID
     */
    @TableId(value = "food_id", type = IdType.AUTO)
    private Integer foodId;

    /**
     * 美食名称
     */
    private String foodName;

    /**
     * 美食描述
     */
    private String foodDesc;

    /**
     * 地址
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
     * 推荐等级（0-5）
     */
    private Integer recommendLevel;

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
     * 状态：1可用，0不可用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}