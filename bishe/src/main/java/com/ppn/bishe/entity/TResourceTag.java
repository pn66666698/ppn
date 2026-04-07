package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 资源-标签关联表：给景点/酒店/美食打标签，用于匹配用户偏好
 * t_resource_tag
 */
@Data
@TableName("t_resource_tag")
public class TResourceTag implements Serializable {
    /**
     * 关联ID
     */
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;

    /**
     * 资源类型（scenic：景点；hotel：酒店；food：美食）
     */
    private String resourceType;

    /**
     * 资源ID（对应t_scenic_spot.spot_id/t_hotel.hotel_id等）
     */
    private Integer resourceId;

    /**
     * 关联标签（t_travel_tag.tag_id）
     */
    private Integer tagId;

    private static final long serialVersionUID = 1L;
}