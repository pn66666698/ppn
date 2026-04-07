package com.ppn.bishe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 酒店设施表：存储酒店的设施设备信息，如游泳池、健身房等
 * t_hotel_facility
 */
@Data
@TableName("t_hotel_facility")
public class THotelFacility implements Serializable {
    /**
     * 设施ID
     */
    @TableId(value = "facility_id", type = IdType.AUTO)
    private Integer facilityId;

    /**
     * 关联酒店
     */
    private Integer hotelId;

    /**
     * 设施名称
     */
    private String facilityName;

    /**
     * 设施描述
     */
    private String facilityDesc;

    /**
     * 设施图片
     */
    private String facilityImg;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private static final long serialVersionUID = 1L;
}