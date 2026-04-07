package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 旅游线路表：存储旅游产品线路信息，包括价格、时长、出发地目的地等
 * t_travel_route
 */
@Data
@TableName("t_travel_route")
public class TTravelRoute implements Serializable {
    /**
     * 线路ID
     */
    @TableId(value = "route_id",type = IdType.AUTO)
    private Integer routeId;

    /**
     * 线路名称
     */
    @NotBlank(message = "线路名称不能为空")
    private String routeName;

    /**
     * 线路描述
     */
    @javax.validation.constraints.NotBlank(message = "线路描述不能为空")
    private String routeDesc;

    /**
     * 原价
     */
    @NotNull(message = "价格不能为空")
    @Min(value = 0,message = "价格不能小于0")
    private BigDecimal price;

    /**
     * 时长（如"3日2晚"）
     */
    @NotNull(message = "时长不能为空")

    private String duration;

    /**
     * 封面图
     */
    private String coverImg;

    /**
     * 详情图
     */
    private String detailImg;

    /**
     * 出发地
     */
    @NotBlank(message = "出发地不能为空")
    private String startPlace;

    /**
     * 目的地
     */
    @NotBlank(message = "目的地不能为空")
    private String endPlace;

    /**
     * 出发时间
     */
    @NotNull(message = "出发时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date departureTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态：1上架，0下架
     */
    private Integer status;

    /**
     * 关联商家（null为平台自营）
     */
    private Integer sellerId;

    private static final long serialVersionUID = 1L;
}