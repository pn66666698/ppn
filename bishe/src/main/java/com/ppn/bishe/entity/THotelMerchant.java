package com.ppn.bishe.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * t_hotel_merchant
 */

//酒店商家表
@Data
public class THotelMerchant implements Serializable {
    /**
     * 商家ID
     */
    private Integer merchantId;

    /**
     * 关联用户表
     */
    private Integer userId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系人
     */
    private String contactPerson;

    private Date createTime;

    private Date updateTime;

    /**
     * 状态：1营业，0停业
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}