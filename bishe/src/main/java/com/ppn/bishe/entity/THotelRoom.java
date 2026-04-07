package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 酒店房型表：存储房型、价格、库存等预订核心信息
 * t_hotel_room
 */
@Data
@TableName("t_hotel_room")
public class THotelRoom implements Serializable {
    /**
     * 房型ID
     */
    @TableId(value = "room_id", type = IdType.AUTO)
    private Integer roomId;

    /**
     * 关联酒店ID
     */
    private Integer hotelId;

    /**
     * 房型名称（如“欢阁大床房”）
     */
    private String roomName;

    /**
     * 房间面积（㎡）
     */
    private BigDecimal area;

    /**
     * 床型（如“1.8m大床”）
     */
    private String bedType;

    /**
     * 单价（元/晚）
     */
    private BigDecimal price;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 房间设施（逗号分隔，如“WiFi,独立卫浴”）
     */
    private String facilities;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;
    private String img;

    private static final long serialVersionUID = 1L;
}