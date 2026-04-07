package com.ppn.bishe.dto;

import lombok.Data;

import java.util.Date;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/26
 */
@Data
public class AdminChatDTO {
     private Integer userId;
     private String username;
     private String avatar;
     private String LatestMessage;
     private Integer unreadCount;
     private Date lastMessageTime;
}
