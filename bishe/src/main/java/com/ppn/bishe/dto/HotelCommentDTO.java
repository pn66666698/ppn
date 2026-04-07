package com.ppn.bishe.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 酒店点评DTO（用于前端展示）
 */
@Data
public class HotelCommentDTO {
    private Integer commentId;         // 点评ID
    private Integer hotelOrderId;      // 关联订单ID
    private Integer userId;            // 评价用户ID
    private String userNickname;       // 用户昵称（来自t_user）
    private String userAvatar;         // 用户头像（来自t_user）
    private Integer score;             // 评分（1-5分）
    private String content;            // 点评内容
    private String imgUrls;   // 图片URLs（逗号分隔）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;  // 评价时间


}