package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 酒店图片表：存储酒店轮播图、详情图等多图信息
 * t_hotel_image
 */
@Data
@TableName("t_hotel_image")
public class THotelImage implements Serializable {
    /**
     * 图片ID
     */
    @TableId(value = "image_id", type = IdType.AUTO)
    private Integer imageId;

    /**
     * 关联酒店ID
     */
    private Integer hotelId;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 图片类型：1=封面轮播图，2=详情图，3=房型图
     */
    private Integer imageType;

    /**
     * 排序（值越小越靠前）
     */
    private Integer sort;

    private LocalDateTime createTime;

    private static final long serialVersionUID = 1L;
}