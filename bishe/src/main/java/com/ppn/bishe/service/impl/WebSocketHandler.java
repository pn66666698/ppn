package com.ppn.bishe.service.impl;

import com.ppn.bishe.entity.TMessage;
import com.ppn.bishe.entity.TUser;
import com.ppn.bishe.mapper.TMessageMapper;
import com.ppn.bishe.mapper.TUserMapper;
import com.ppn.bishe.security.util.JwtTokenUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/***
 @auth 潘
 com.ppn.bishe.service.impl,
 30925
 2025/10/26
 */

@Slf4j
@Component
@ServerEndpoint("/websocket/{token}")
public class WebSocketHandler {
 // 静态变量：在线用户会话、注入的Bean（不依赖实例）
 private static AtomicInteger onlineCount = new AtomicInteger(0);
 private static Map<String, Session> onLineSessionMap = new ConcurrentHashMap<>();
 private static JwtTokenUtil jwtTokenUtil;
 private static TMessageMapper messageMapper;
 private static TUserMapper userMapper;
 private static final ObjectMapper objectMapper = new ObjectMapper();

 // 静态注入setter（不变）
 @Autowired
 public void setJwtTokenUtil(JwtTokenUtil jwtTokenUtil) {
  WebSocketHandler.jwtTokenUtil = jwtTokenUtil;
 }
 @Autowired
 public void setMessageMapper(TMessageMapper messageMapper) {
  WebSocketHandler.messageMapper = messageMapper;
 }
 @Autowired
 public void setUserMapper(TUserMapper userMapper) {
  WebSocketHandler.userMapper = userMapper;
 }

 // ------------------- 原有实例方法（onOpen、onClose、onMessage等不变）-------------------
 private String token;
 private Session session;
 private String currentUserId;

 @OnOpen
 public void onOpen(@PathParam("token") String token, Session session) {
  this.token = token;
  this.session = session;
  try {
   if (!jwtTokenUtil.validateToken(token)) {
    log.error("token验证失败");
    session.close(new CloseReason(CloseReason.CloseCodes.PROTOCOL_ERROR, "token无效"));
    return;
   }
   Integer userId = jwtTokenUtil.getUserIdFromToken(token);
   if (userId == null) {
    log.error("用户id解析失败");
    session.close(new CloseReason(CloseReason.CloseCodes.PROTOCOL_ERROR, "用户id解析失败"));
    return;
   }
   this.currentUserId = userId.toString();
   onLineSessionMap.put(currentUserId, session);
   onlineCount.incrementAndGet();
   log.info("用户{}连接成功，当前在线人数：{}", userId, onlineCount.get());
  } catch (Exception e) {
   log.error("连接建立失败", e);
   try {
    if (session.isOpen()) session.close();
   } catch (IOException ex) {}
  }
 }

 @OnClose
 public void onClose(Session session, CloseReason closeReason) {
  if (currentUserId != null) {
   onLineSessionMap.remove(currentUserId);
   onlineCount.decrementAndGet();
   log.info("用户{}退出，当前在线人数：{}", currentUserId, onlineCount.get());
  }
 }

 @OnMessage
 public void sendMessage(String message, Session session) {
  try {
   if (currentUserId == null) return;
   JsonNode jsonNode = objectMapper.readTree(message);
   String toUserId = jsonNode.get("toUserId").asText();
   String content = jsonNode.get("content").asText();
   if (toUserId == null || content == null) {
    this.session.getBasicRemote().sendText("消息格式错误：需包含toUserId和content");
    return;
   }
   sendToOne(toUserId, content); // 实例内调用实例方法（WebSocket连接内发送）
  } catch (Exception e) {
   log.error("处理消息失败", e);
   try {
    this.session.getBasicRemote().sendText("消息处理失败：" + e.getMessage());
   } catch (IOException ex) {}
  }
 }

 @OnError
 public void onError(Session session, Throwable error) {
  log.error("WebSocket错误：{}", error.getMessage());
  error.printStackTrace();
 }

 // 实例方法sendToOne（仅WebSocket连接内调用，不变）
 public void sendToOne(String toUserId, String message) {
  try {
   Integer senderUserId = Integer.valueOf(currentUserId);
   TMessage tMessage = buildMessage(senderUserId, Integer.parseInt(toUserId), message);
   Session toSession = onLineSessionMap.get(toUserId);
   if (toSession == null) {
    checkUserExists(Integer.parseInt(toUserId));
    messageMapper.insert(tMessage);
    this.session.getBasicRemote().sendText("对方离线，消息已保存");
   } else {
    messageMapper.insert(tMessage);
    toSession.getAsyncRemote().sendText(message);
    this.session.getBasicRemote().sendText("消息发送成功");
   }
  } catch (Exception e) {
   log.error("发送消息失败", e);
   try {
    this.session.getBasicRemote().sendText("发送失败：" + e.getMessage());
   } catch (IOException ex) {}
  }
 }

 // ------------------- 核心：完善静态方法sendToUser（供Controller调用）-------------------
 /**
  * 静态方法：供ChatController调用，不依赖实例变量
  * @param senderUserId 发送者ID（从Security获取）
  * @param toUserIdStr 接收者ID（字符串，避免前端传递数字类型问题）
  * @param message 消息内容
  * @return 发送结果
  */
 public static String sendToUser(Integer senderUserId, String toUserIdStr, String message) {
  // 1. 参数校验（避免NumberFormatException）
  if (senderUserId == null) {
   throw new IllegalArgumentException("发送者ID不能为空");
  }
  if (toUserIdStr == null || toUserIdStr.trim().isEmpty()) {
   throw new IllegalArgumentException("接收者ID不能为空");
  }
  if (message == null || message.trim().isEmpty()) {
   throw new IllegalArgumentException("消息内容不能为空");
  }

  Integer toUserId;
  try {
   toUserId = Integer.parseInt(toUserIdStr); // 转换接收者ID，提前捕获格式错误
  } catch (NumberFormatException e) {
   throw new IllegalArgumentException("接收者ID格式错误，需为数字");
  }

  try {
   // 2. 校验接收者是否存在
   checkUserExists(toUserId);

   // 3. 构建消息实体
   TMessage tMessage = buildMessage(senderUserId, toUserId, message);

   // 4. 判断接收者是否在线，发送消息
   Session toSession = onLineSessionMap.get(toUserIdStr); // 用字符串ID匹配在线会话
   if (toSession == null) {
    // 接收者离线：存入数据库
    messageMapper.insert(tMessage);
    return "对方当前离线，消息已保存";
   } else {
    // 接收者在线：存入数据库 + 推送实时消息
    messageMapper.insert(tMessage);
    toSession.getAsyncRemote().sendText(message); // 异步推送
    return "消息发送成功，对方已在线接收";
   }
  } catch (Exception e) {
   log.error("静态方法发送消息失败", e);
   throw new RuntimeException(e.getMessage());
  }
 }

 // ------------------- 工具方法（抽取重复逻辑）-------------------
 /**
  * 构建TMessage实体
  */
 private static TMessage buildMessage(Integer senderUserId, Integer receiverUserId, String content) {
  TMessage tMessage = new TMessage();
  tMessage.setSenderUserId(senderUserId);
  tMessage.setReceiverUserId(receiverUserId);
  tMessage.setMessageContent(content);
  tMessage.setMessageStatus("unread");
  tMessage.setMessageType("text");
  tMessage.setSendTime(new Date());
  tMessage.setIsRecalled(false);
  return tMessage;
 }

 /**
  * 校验用户是否存在
  */
 private static void checkUserExists(Integer userId) {
  TUser user = userMapper.selectById(userId);
  if (user == null) {
   throw new IllegalArgumentException("接收者用户" + userId + "不存在");
  }
 }
}