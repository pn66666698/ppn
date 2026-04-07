package com.ppn.bishe.constants;

/***
 @auth 潘
 com.ppn.bishe.constans,
 30925
 2025/11/3
 */
public class MQConstants {
 public static final String HOTEL_DELAY_EXCHANGE_NAME = "hotel.delay.direct";
 public static final String HOTEL_DELAY_QUEUE_NAME = "hotel.delay.order.queue";
 public static final String HOTEL_DELAY_ROUTING_KEY = "hotel.delay.order.query";
 // 添加测试时间常量
 public static final Integer TEST_DELAY_TIME = 60000; // 1分钟测试
 public static final Integer PRODUCTION_DELAY_TIME = 30 * 60 * 1000; // 30分钟生产


 public static final String TRAVEL_DELAY_EXCHANGE_NAME = "travel.delay.direct";
 public static final String TRAVEL_DELAY_QUEUE_NAME = "travel.delay.order.queue";
 public static final String TRAVEL_DELAY_ROUTING_KEY = "travel.delay.order.query";
}
