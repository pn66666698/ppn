package com.ppn.bishe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.entity.TMessage;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.TMessageMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import com.ppn.bishe.service.impl.WebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/26
 */
@RestController
@RequestMapping("/chat")
@Slf4j
public class ChatController {

 @Autowired
 private TMessageMapper messageMapper;
 @Autowired
 private TUserMapper userMapper;
 // 发送消息接口：调用WebSocketHandler的静态方法sendToUser
 @GetMapping("/send")
 public Result<?> send(
         @RequestParam(required = true) String toUserId,  // 强制要求toUserId必传
         @RequestParam(required = true) String message    // 强制要求message必传
 ) {
  try {
   // 1. 获取当前登录用户ID（发送者ID，从Security获取，无需前端传递）
   Integer senderUserId = SecurityUtil.getCurrentUserId();
   if (senderUserId == null) {
    return new Result<>(false, StatusCode.ERROR, "未获取到发送者信息");
   }

   // 2. 调用WebSocketHandler的静态方法发送消息（不依赖实例变量）
   String result = WebSocketHandler.sendToUser(senderUserId, toUserId, message);
   return new Result<>(true, StatusCode.OK, result);
  } catch (Exception e) {
   log.error("发送消息异常", e);
   return new Result<>(false, StatusCode.ERROR, "发送失败：" + e.getMessage());
  }
 }


 @GetMapping("/getHistory/{userId}")
 public Result<?> getHistory(@PathVariable("userId") Integer userId){
  Integer currentUserId = SecurityUtil.getCurrentUserId();
  if(currentUserId == userId){
   return new Result<>(false,StatusCode.ERROR,"不能查看自己的聊天记录");
  }
  TUser user = userMapper.selectByPrimaryKey(userId);
  if(user == null){
   return new Result<>(false,StatusCode.ERROR,"用户不存在");
  }
  List<TMessage> tMessages = messageMapper.selectList(new QueryWrapper<TMessage>()
          .eq("sender_user_id", currentUserId) // 原 from_user_id → 改为 sender_user_id
          .eq("receiver_user_id", userId)       // 原 to_user_id → 改为 receiver_user_id
          .or()
          .eq("receiver_user_id", currentUserId) // 原 to_user_id → 改为 receiver_user_id
          .eq("sender_user_id", userId)           // 原 from_user_id → 改为 sender_user_id
          .orderByAsc("send_time")); // 建议加 Asc 明确正序，避免默认倒序
  return new Result<>(true,StatusCode.OK,"查询成功",tMessages);
 }
}
