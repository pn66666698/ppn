package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 旅游标签字典表：用于资源与用户偏好的匹配
 * t_travel_tag
 */
@Data
@TableName("t_travel_tag")
public class TTravelTag implements Serializable {
    /**
     * 标签ID
     */
    @TableId(value = "tag_id",type = IdType.AUTO)
    private Integer tagId;

    /**
     * 标签名称（如“亲子游”“海景房”“川菜”）
     */
    private String tagName;

    /**
     * 标签分类（scenic：景点；hotel：酒店；food：美食）
     */
    private String tagType;

    /**
     * 标签描述
     */
    private String tagDesc;

    private static final long serialVersionUID = 1L;
}