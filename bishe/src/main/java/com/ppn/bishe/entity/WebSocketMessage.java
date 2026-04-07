package com.ppn.bishe.entity;

import lombok.Data;
import java.util.Map;

@Data
public class WebSocketMessage {
    private String type;
    private String sessionId;
    private Integer targetId;
    private String content;
    private String messageType;
    private Long messageId;
    private Map<String, Object> extra;
}