// MessageBody.java - 消息体封装类
package com.ppn.bishe.vo;

import lombok.Data;

import java.util.Date;

/**
 * 客服消息载体（前后端交互用）
 */
@Data
public class MessageBody {
    // 消息类型：chat(聊天消息)、system(系统通知)、typing(正在输入)、command(客服命令)
    private String type;
    // 发送者ID（t_user.user_id）
    private Integer fromId;
    // 发送者名称（t_user.username）
    private String fromName;
    // 发送者角色（user/admin）
    private String fromRole;
    // 接收者名称（t_user.username）
    private String toName;
    // 消息内容
    private String content;
    // 消息状态（sending/sent/delivered/read/failed，对应t_chat_message.message_status）
    private String status = "sending";
    // 发送时间
    private Date sendTime;
    // 附件相关（对应t_chat_message.file_url/file_name/file_size）
    private String fileUrl;
    private String fileName;
    private Long fileSize;

    // 工厂方法：创建聊天消息
    public static MessageBody createChatMessage(String fromName, String toName, String content) {
        MessageBody msg = new MessageBody();
        msg.setType("chat");
        msg.setFromName(fromName);
        msg.setToName(toName);
        msg.setContent(content);
        msg.setStatus("sent");
        return msg;
    }

    // 工厂方法：创建系统通知
    public static MessageBody createSystemMessage(String content) {
        MessageBody msg = new MessageBody();
        msg.setType("system");
        msg.setContent(content);
        msg.setStatus("sent");
        return msg;
    }

    // 工厂方法：创建正在输入提示
    public static MessageBody createTypingMessage(String fromName, String toName, boolean isTyping) {
        MessageBody msg = new MessageBody();
        msg.setType("typing");
        msg.setFromName(fromName);
        msg.setToName(toName);
        msg.setContent(isTyping ? "正在输入..." : "");
        return msg;
    }
}