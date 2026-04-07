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
 * 特产表：存储地方特产商品信息，可由商家或平台销售
 * t_specialty
 */
@Data
@TableName("t_specialty")
public class TSpecialty implements Serializable {
    /**
     * 特产ID
     */
    @TableId(value = "specialty_id", type = IdType.AUTO)
    private Integer specialtyId;

    /**
     * 特产名称
     */
    private String specialtyName;

    /**
     * 特产描述
     */
    private String specialtyDesc;

    /**
     * 地址（可选）
     */
    private String address;

    /**
     * 封面图
     */
    private String coverImg;

    /**
     * 详情图
     */
    private String detailImg;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 关联商家（null为平台自营）
     */
    private Integer sellerId;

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
     * 状态：1上架，0下架
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}