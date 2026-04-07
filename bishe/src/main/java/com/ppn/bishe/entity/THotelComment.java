package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 酒店点评表：存储用户对酒店订单的评价和评分信息
 * t_hotel_comment
 */
@Data
@TableName("t_hotel_comment")
public class THotelComment implements Serializable {
    /**
     * 点评ID
     */
    @TableId(type = IdType.AUTO,value = "comment_id")
    private Integer commentId;

    /**
     * 关联酒店订单
     */
    private Integer hotelOrderId;

    /**
     * 关联用户
     */
    private Integer userId;

    /**
     * 点评内容
     */
    private String content;

    /**
     * 评分（1-5分）
     */
    private Integer score;

    /**
     * 点评图片（逗号分隔）
     */
    private String imgUrls;

    /**
     * 创建时间
     */
    private Date createTime;

    private static final long serialVersionUID = 1L;
}