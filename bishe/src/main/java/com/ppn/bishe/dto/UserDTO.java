package com.ppn.bishe.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/***
 @auth 潘
 com.ppn.bishe.dto,
 30925
 2025/10/9
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
 private Integer userId;
 private String username;
 private String phone;
 private String email;
 @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
 private LocalDateTime createTime;
 @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
 private LocalDateTime updateTime;
 private String nickName;
 private String avatar;
}
