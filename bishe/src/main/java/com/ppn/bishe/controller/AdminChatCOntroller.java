package com.ppn.bishe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import com.ppn.bishe.dto.AdminChatDTO;
import com.ppn.bishe.entity.TMessage;
import com.ppn.bishe.mapper.TMessageMapper;
import com.ppn.bishe.security.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

import static com.ppn.bishe.common.StatusCode.OK;

/***
 @auth 潘
 com.ppn.bishe.controller,
 30925
 2025/10/26
 */
@RestController
@RequestMapping("/admin/chat")
public class AdminChatCOntroller {
 @Autowired
 private TMessageMapper messageMapper;
 //查询所有的用户历史消息
 @GetMapping("/getAllHistory")
 private Result<?> getAllHistory(){

  Integer currentUserId = SecurityUtil.getCurrentUserId();
  List<AdminChatDTO> list = messageMapper.getAllHistory(currentUserId);
  return new Result<>(true, OK, "查询成功", list);
 }

 /**
  * 查询与指定用户的历史消息，并将未读消息标记为已读
  * @param userId 目标用户ID
  */
 @GetMapping("/getAllHistory/{userId}")
 public Result<?> getHistoryWithUser(@PathVariable Integer userId) {  // 方法名更清晰
  Integer adminId = SecurityUtil.getCurrentUserId();
  if (adminId == null) {
   return new Result<>(false, StatusCode.ERROR,"未获取到管理员信息");
  }

  // 1. 查询与该用户的所有消息（双向）
  List<TMessage> messageList = messageMapper.selectList(new QueryWrapper<TMessage>()
          .eq("sender_user_id", adminId).eq("receiver_user_id", userId)
          .or()
          .eq("sender_user_id", userId).eq("receiver_user_id", adminId)
          .orderByAsc("send_time")  // 按发送时间升序（ oldest → newest）
  );

  // 2. 筛选出「用户发给管理员且未读」的消息ID
  List<Long> unreadMessageIds = messageList.stream()
          .filter(msg -> "unread".equals(msg.getMessageStatus())  // 状态为未读
                  && msg.getReceiverUserId().equals(adminId)  // 接收者是当前管理员
                  && msg.getSenderUserId().equals(userId))  // 发送者是目标用户
          .map(TMessage::getMessageId)
          .collect(Collectors.toList());

  // 3. 批量标记未读消息为已读（如果有未读消息）
  if (!unreadMessageIds.isEmpty()) {
   messageMapper.updateStatus(unreadMessageIds, adminId);
  }

  return new Result<>(true, OK, "查询成功", messageList);
 }


}
