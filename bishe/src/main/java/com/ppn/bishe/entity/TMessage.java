package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息记录表：存储用户间的点对点消息
 * t_message
 */
@Data
@TableName("t_message")
public class TMessage implements Serializable {
    /**
     * 自增主键：消息ID
     */
    @TableId(value = "message_id",type = IdType.AUTO)
    private Long messageId;

    /**
     * 发送者用户ID（关联 t_user.user_id）
     */
    private Integer senderUserId;

    /**
     * 接受者用户ID（关联 t_user.user_id）
     */
    private Integer receiverUserId;

    /**
     * 消息内容（文本/富文本等）
     */
    private String messageContent;

    /**
     * 消息类型：文本/图片/文件
     */
    private Object messageType;

    /**
     * 消息状态：未读/已读/已删除
     */
    private Object messageStatus;

    /**
     * 发送时间（默认当前时间）
     */
    private Date sendTime;

    /**
     * 阅读时间（未读时为NULL）
     */
    private Date readTime;

    /**
     * 是否已撤回：0=未撤回，1=已撤回
     */
    private Boolean isRecalled;

    /**
     * 文件URL（仅 message_type=file 时有效）
     */
    private String fileUrl;

    /**
     * 文件名（仅 message_type=file 时有效）
     */
    private String fileName;

    private static final long serialVersionUID = 1L;
}