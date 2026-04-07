package com.ppn.bishe.vo;

import lombok.Data;

/**
 * 标签前端展示DTO（数据传输对象）
 */
@Data
public class TravelTagVO {
    private Integer tagId;         // 标签ID（前端绑定用）
    private String tagName;        // 标签名称（前端显示）
    private String tagType;        // 标签类型（用于筛选）
    private String tagDesc;        // 标签描述（鼠标悬停提示）
    private Integer relateCount;   // 关联资源数量（热门标签展示用）
}
