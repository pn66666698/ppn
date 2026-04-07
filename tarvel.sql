/*
 Navicat Premium Dump SQL

 Source Server         : Ppn
 Source Server Type    : MySQL
 Source Server Version : 80300 (8.3.0)
 Source Host           : localhost:3306
 Source Schema         : tarvel

 Target Server Type    : MySQL
 Target Server Version : 80300 (8.3.0)
 File Encoding         : 65001

 Date: 04/11/2025 00:13:13
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_custom_plan
-- ----------------------------
DROP TABLE IF EXISTS `t_custom_plan`;
CREATE TABLE `t_custom_plan`  (
  `plan_id` int NOT NULL AUTO_INCREMENT COMMENT '方案ID',
  `user_id` int NOT NULL COMMENT '关联用户',
  `require_id` int NULL DEFAULT NULL COMMENT '关联定制需求（t_custom_require.require_id，可为null：系统主动推荐）',
  `plan_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '方案名称（如“三亚3天2晚亲子游”）',
  `total_budget` decimal(10, 2) NOT NULL COMMENT '方案总预算（元）',
  `total_days` int NOT NULL COMMENT '行程总天数',
  `start_date` date NULL DEFAULT NULL COMMENT '建议出发日期',
  `plan_status` enum('draft','published','accepted','rejected') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'draft' COMMENT '方案状态：草稿/已发布/用户接受/用户拒绝',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  PRIMARY KEY (`plan_id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `t_custom_plan_ibfk_2`(`require_id` ASC) USING BTREE,
  CONSTRAINT `t_custom_plan_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_custom_plan_ibfk_2` FOREIGN KEY (`require_id`) REFERENCES `t_custom_require` (`require_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '定制旅游方案表：存储为用户生成的完整定制方案' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_custom_plan_detail
-- ----------------------------
DROP TABLE IF EXISTS `t_custom_plan_detail`;
CREATE TABLE `t_custom_plan_detail`  (
  `detail_id` int NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `plan_id` int NOT NULL COMMENT '关联定制方案（t_custom_plan.plan_id）',
  `day_num` int NOT NULL COMMENT '第几天（如1=第1天）',
  `time_period` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '时间段（上午/下午/晚上）',
  `scenic_id` int NULL DEFAULT NULL COMMENT '关联景点（t_scenic_spot.spot_id）',
  `hotel_id` int NULL DEFAULT NULL COMMENT '关联酒店（t_hotel.hotel_id）',
  `food_id` int NULL DEFAULT NULL COMMENT '关联美食（t_food.food_id）',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '行程内容（如“上午游览蜈支洲岛，中午吃海鲜大排档”）',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '该环节费用（元）',
  PRIMARY KEY (`detail_id`) USING BTREE,
  INDEX `idx_plan_id`(`plan_id` ASC) USING BTREE,
  INDEX `t_custom_plan_detail_ibfk_2`(`scenic_id` ASC) USING BTREE,
  INDEX `t_custom_plan_detail_ibfk_3`(`hotel_id` ASC) USING BTREE,
  INDEX `t_custom_plan_detail_ibfk_4`(`food_id` ASC) USING BTREE,
  CONSTRAINT `t_custom_plan_detail_ibfk_1` FOREIGN KEY (`plan_id`) REFERENCES `t_custom_plan` (`plan_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_custom_plan_detail_ibfk_2` FOREIGN KEY (`scenic_id`) REFERENCES `t_scenic_spot` (`spot_id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `t_custom_plan_detail_ibfk_3` FOREIGN KEY (`hotel_id`) REFERENCES `t_hotel` (`hotel_id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `t_custom_plan_detail_ibfk_4` FOREIGN KEY (`food_id`) REFERENCES `t_food` (`food_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 186 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '定制方案明细表：存储每日具体行程' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_custom_require
-- ----------------------------
DROP TABLE IF EXISTS `t_custom_require`;
CREATE TABLE `t_custom_require`  (
  `require_id` int NOT NULL AUTO_INCREMENT COMMENT '需求ID',
  `user_id` int NOT NULL COMMENT '关联用户',
  `require_content` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '需求核心内容',
  `require_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详细描述',
  `budget` decimal(10, 2) NULL DEFAULT NULL COMMENT '预算',
  `travel_people` int NOT NULL DEFAULT 1 COMMENT '出行人数',
  `expect_days` int NULL DEFAULT NULL COMMENT '期望行程天数',
  `prefer_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '偏好类型（逗号分隔，如“自然风光,亲子”）',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系电话',
  `status` enum('to_handle','handling','completed','match_failed','generate_error') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'to_handle' COMMENT '状态：待处理、处理中、已完成、资源匹配失败、生成异常',
  `handler_id` int NULL DEFAULT NULL COMMENT '处理人（关联管理员）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`require_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `handler_id`(`handler_id` ASC) USING BTREE,
  CONSTRAINT `t_custom_require_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 37 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '定制需求表：存储用户的个性化旅游定制需求信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_food
-- ----------------------------
DROP TABLE IF EXISTS `t_food`;
CREATE TABLE `t_food`  (
  `food_id` int NOT NULL AUTO_INCREMENT COMMENT '美食ID',
  `food_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '美食名称',
  `food_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '美食描述',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地址',
  `latitude` decimal(10, 6) NOT NULL COMMENT '纬度',
  `longitude` decimal(10, 6) NOT NULL COMMENT '经度',
  `cover_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `detail_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详情描述',
  `price` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '价格',
  `recommend_level` tinyint NULL DEFAULT 0 COMMENT '推荐等级（0-5）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1可用，0不可用',
  PRIMARY KEY (`food_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '美食表：存储地方特色美食信息，包括位置、价格和推荐等级' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_hotel
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel`;
CREATE TABLE `t_hotel`  (
  `hotel_id` int NOT NULL AUTO_INCREMENT COMMENT '酒店ID',
  `hotel_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '酒店名称',
  `merchant_id` int NOT NULL COMMENT '关联商家',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地址',
  `latitude` decimal(10, 6) NOT NULL COMMENT '纬度（如36.6514°）',
  `longitude` decimal(10, 6) NOT NULL COMMENT '经度（如117.1235°）',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '电话',
  `cover_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `detail_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '详情描述',
  `price` decimal(10, 2) NOT NULL COMMENT '价格',
  `star_level` tinyint NULL DEFAULT 0 COMMENT '星级（0-5）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1营业，0停业',
  PRIMARY KEY (`hotel_id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `t_hotel_merchant` (`merchant_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 76 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店表：存储酒店详细信息，包括位置、价格、星级等' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_hotel_comment
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel_comment`;
CREATE TABLE `t_hotel_comment`  (
  `comment_id` int NOT NULL AUTO_INCREMENT COMMENT '点评ID',
  `hotel_order_id` int NOT NULL COMMENT '关联酒店订单',
  `user_id` int NOT NULL COMMENT '关联用户',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '点评内容',
  `score` tinyint NOT NULL COMMENT '评分（1-5分）',
  `img_urls` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '点评图片（逗号分隔）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`comment_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `hotel_order_id`(`hotel_order_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_comment_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_hotel_comment_ibfk_2` FOREIGN KEY (`hotel_order_id`) REFERENCES `t_hotel_order` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店点评表：存储用户对酒店订单的评价和评分信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_hotel_facility
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel_facility`;
CREATE TABLE `t_hotel_facility`  (
  `facility_id` int NOT NULL AUTO_INCREMENT COMMENT '设施ID',
  `hotel_id` int NOT NULL COMMENT '关联酒店',
  `facility_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '设施名称',
  `facility_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设施描述',
  `facility_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '设施图片',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`facility_id`) USING BTREE,
  INDEX `hotel_id`(`hotel_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_facility_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `t_hotel` (`hotel_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店设施表：存储酒店的设施设备信息，如游泳池、健身房等' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_hotel_image
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel_image`;
CREATE TABLE `t_hotel_image`  (
  `image_id` int NOT NULL AUTO_INCREMENT COMMENT '图片ID',
  `hotel_id` int NOT NULL COMMENT '关联酒店ID',
  `image_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '图片URL',
  `image_type` tinyint NOT NULL DEFAULT 1 COMMENT '图片类型：1=封面轮播图，2=详情图，3=房型图',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序（值越小越靠前）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`) USING BTREE,
  INDEX `hotel_id`(`hotel_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_image_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `t_hotel` (`hotel_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店图片表：存储酒店轮播图、详情图等多图信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_hotel_merchant
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel_merchant`;
CREATE TABLE `t_hotel_merchant`  (
  `merchant_id` int NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `user_id` int NOT NULL COMMENT '关联用户表',
  `merchant_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商家名称',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系电话',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1营业，0停业',
  PRIMARY KEY (`merchant_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_merchant_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店商家表：存储酒店商家信息，商家可以发布酒店和旅游线路' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_hotel_order
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel_order`;
CREATE TABLE `t_hotel_order`  (
  `order_id` int NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `user_id` int NOT NULL COMMENT '关联用户',
  `hotel_id` int NOT NULL COMMENT '关联酒店',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号（唯一）',
  `check_in_time` datetime NOT NULL COMMENT '入住时间',
  `check_out_time` datetime NOT NULL COMMENT '离店时间',
  `room_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '房型',
  `room_id` int NULL DEFAULT NULL COMMENT '关联房型ID（t_hotel_room.room_id）',
  `room_num` int NULL DEFAULT 1 COMMENT '房间数',
  `total_price` decimal(10, 2) NOT NULL COMMENT '总价',
  `order_status` enum('to_pay','paid','completed','cancelled') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'to_pay' COMMENT '订单状态',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系电话',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `pay_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  PRIMARY KEY (`order_id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `hotel_id`(`hotel_id` ASC) USING BTREE,
  INDEX `t_hotel_order_ibfk_3`(`room_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_order_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_hotel_order_ibfk_2` FOREIGN KEY (`hotel_id`) REFERENCES `t_hotel` (`hotel_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_hotel_order_ibfk_3` FOREIGN KEY (`room_id`) REFERENCES `t_hotel_room` (`room_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1705345026 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店订单表：存储用户预订酒店的订单信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_hotel_room
-- ----------------------------
DROP TABLE IF EXISTS `t_hotel_room`;
CREATE TABLE `t_hotel_room`  (
  `room_id` int NOT NULL AUTO_INCREMENT COMMENT '房型ID',
  `hotel_id` int NOT NULL COMMENT '关联酒店ID',
  `room_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '房型名称（如“欢阁大床房”）',
  `area` decimal(5, 1) NULL DEFAULT NULL COMMENT '房间面积（㎡）',
  `bed_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '床型（如“1.8m大床”）',
  `price` decimal(10, 2) NOT NULL COMMENT '单价（元/晚）',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存数量',
  `facilities` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '房间设施（逗号分隔，如“WiFi,独立卫浴”）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`room_id`) USING BTREE,
  INDEX `hotel_id`(`hotel_id` ASC) USING BTREE,
  CONSTRAINT `t_hotel_room_ibfk_1` FOREIGN KEY (`hotel_id`) REFERENCES `t_hotel` (`hotel_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '酒店房型表：存储房型、价格、库存等预订核心信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_message
-- ----------------------------
DROP TABLE IF EXISTS `t_message`;
CREATE TABLE `t_message`  (
  `message_id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键：消息ID',
  `sender_user_id` int NOT NULL COMMENT '发送者用户ID（关联 t_user.user_id）',
  `receiver_user_id` int NOT NULL COMMENT '接受者用户ID（关联 t_user.user_id）',
  `message_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容（文本/富文本等）',
  `message_type` enum('text','image','file') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'text' COMMENT '消息类型：文本/图片/文件',
  `message_status` enum('unread','read','deleted') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'unread' COMMENT '消息状态：未读/已读/已删除',
  `send_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间（默认当前时间）',
  `read_time` datetime NULL DEFAULT NULL COMMENT '阅读时间（未读时为NULL）',
  `is_recalled` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已撤回：0=未撤回，1=已撤回',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件URL（仅 message_type=file 时有效）',
  `file_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文件名（仅 message_type=file 时有效）',
  PRIMARY KEY (`message_id`) USING BTREE,
  INDEX `idx_sender_receiver`(`sender_user_id` ASC, `receiver_user_id` ASC) USING BTREE,
  INDEX `idx_send_time`(`send_time` DESC) USING BTREE,
  INDEX `idx_receiver_status`(`receiver_user_id` ASC, `message_status` ASC) USING BTREE,
  CONSTRAINT `t_message_ibfk_1` FOREIGN KEY (`sender_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_message_ibfk_2` FOREIGN KEY (`receiver_user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '消息记录表：存储用户间的点对点消息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_payment
-- ----------------------------
DROP TABLE IF EXISTS `t_payment`;
CREATE TABLE `t_payment`  (
  `payment_id` int NOT NULL AUTO_INCREMENT COMMENT '支付记录ID',
  `order_type` enum('hotel','travel') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单类型：hotel=酒店订单，travel=旅游订单',
  `order_id` int NOT NULL COMMENT '关联订单ID（对应t_hotel_order或t_travel_order的order_id）',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '关联订单号（与对应订单表的order_no一致）',
  `payment_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付宝沙箱交易号（回调通知中返回）',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '支付金额（与订单total_price一致）',
  `pay_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'alipay_sandbox' COMMENT '支付方式：alipay_sandbox=支付宝沙箱',
  `pay_status` enum('wait','success','fail') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'wait' COMMENT '支付状态：wait=待支付，success=支付成功，fail=支付失败',
  `callback_time` datetime NULL DEFAULT NULL COMMENT '支付宝回调时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`payment_id`) USING BTREE,
  UNIQUE INDEX `idx_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_payment_no`(`payment_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '支付记录表：存储支付宝沙箱支付的流水信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_plan_feedback
-- ----------------------------
DROP TABLE IF EXISTS `t_plan_feedback`;
CREATE TABLE `t_plan_feedback`  (
  `feedback_id` int NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `plan_id` int NOT NULL COMMENT '关联定制方案',
  `user_id` int NOT NULL COMMENT '关联用户',
  `feedback_type` enum('budget','type','time','other') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '反馈类型：预算/类型/时间/其他',
  `feedback_content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '反馈内容（如“预算超过5000元，希望降低”）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '反馈时间',
  PRIMARY KEY (`feedback_id`) USING BTREE,
  INDEX `idx_plan_id`(`plan_id` ASC) USING BTREE,
  INDEX `t_plan_feedback_ibfk_2`(`user_id` ASC) USING BTREE,
  CONSTRAINT `t_plan_feedback_ibfk_1` FOREIGN KEY (`plan_id`) REFERENCES `t_custom_plan` (`plan_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_plan_feedback_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '方案反馈表：收集用户反馈，优化定制算法' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_resource_tag
-- ----------------------------
DROP TABLE IF EXISTS `t_resource_tag`;
CREATE TABLE `t_resource_tag`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `resource_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资源类型（scenic：景点；hotel：酒店；food：美食）',
  `resource_id` int NOT NULL COMMENT '资源ID（对应t_scenic_spot.spot_id/t_hotel.hotel_id等）',
  `tag_id` int NOT NULL COMMENT '关联标签（t_travel_tag.tag_id）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_resource_tag`(`resource_type` ASC, `resource_id` ASC, `tag_id` ASC) USING BTREE COMMENT '资源-标签组合唯一',
  INDEX `t_resource_tag_ibfk_1`(`tag_id` ASC) USING BTREE,
  CONSTRAINT `t_resource_tag_ibfk_1` FOREIGN KEY (`tag_id`) REFERENCES `t_travel_tag` (`tag_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '资源-标签关联表：给景点/酒店/美食打标签，用于匹配用户偏好' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_scenic_spot
-- ----------------------------
DROP TABLE IF EXISTS `t_scenic_spot`;
CREATE TABLE `t_scenic_spot`  (
  `spot_id` int NOT NULL AUTO_INCREMENT COMMENT '景点ID',
  `spot_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '景点名称',
  `spot_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '景点描述',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '地址',
  `latitude` decimal(10, 6) NOT NULL COMMENT '纬度',
  `longitude` decimal(10, 6) NOT NULL COMMENT '经度',
  `cover_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `detail_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '详情图',
  `ticket_price` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '门票价格',
  `open_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '开放时间（如\"08:00-18:00\"）',
  `estimated_play_time` int NULL DEFAULT 0 COMMENT '预计游玩时间（分钟）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1开放，0关闭',
  `merchant_id` int NULL DEFAULT NULL COMMENT '关联商家（t_hotel_merchant.merchant_id，null为平台自营）',
  PRIMARY KEY (`spot_id`) USING BTREE,
  INDEX `idx_scenic_merchant`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `t_scenic_spot_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `t_hotel_merchant` (`merchant_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 52 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '景点表：存储旅游景点信息，包括位置、门票价格等' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_share_discovery
-- ----------------------------
DROP TABLE IF EXISTS `t_share_discovery`;
CREATE TABLE `t_share_discovery`  (
  `share_id` int NOT NULL AUTO_INCREMENT COMMENT '分享ID',
  `user_id` int NOT NULL COMMENT '关联用户',
  `share_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分享内容',
  `share_imgs` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分享图片（逗号分隔）',
  `like_num` int NULL DEFAULT 0 COMMENT '点赞数',
  `comment_num` int NULL DEFAULT 0 COMMENT '评论数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1可见，0隐藏',
  PRIMARY KEY (`share_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `t_share_discovery_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '分享发现表：存储用户分享的旅游经历和发现' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_specialty
-- ----------------------------
DROP TABLE IF EXISTS `t_specialty`;
CREATE TABLE `t_specialty`  (
  `specialty_id` int NOT NULL AUTO_INCREMENT COMMENT '特产ID',
  `specialty_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '特产名称',
  `specialty_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '特产描述',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地址（可选）',
  `cover_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `detail_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '详情图',
  `price` decimal(10, 2) NOT NULL COMMENT '价格',
  `seller_id` int NULL DEFAULT NULL COMMENT '关联商家（null为平台自营）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1上架，0下架',
  PRIMARY KEY (`specialty_id`) USING BTREE,
  INDEX `seller_id`(`seller_id` ASC) USING BTREE,
  CONSTRAINT `t_specialty_ibfk_1` FOREIGN KEY (`seller_id`) REFERENCES `t_hotel_merchant` (`merchant_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '特产表：存储地方特产商品信息，可由商家或平台销售' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_travel_comment
-- ----------------------------
DROP TABLE IF EXISTS `t_travel_comment`;
CREATE TABLE `t_travel_comment`  (
  `comment_id` int NOT NULL AUTO_INCREMENT COMMENT '点评ID',
  `travel_order_id` int NOT NULL COMMENT '关联旅游订单',
  `user_id` int NOT NULL COMMENT '关联用户',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '点评内容',
  `score` tinyint NOT NULL COMMENT '评分（1-5分）',
  `img_urls` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '点评图片（逗号分隔）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`comment_id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `travel_order_id`(`travel_order_id` ASC) USING BTREE,
  CONSTRAINT `t_travel_comment_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_travel_comment_ibfk_2` FOREIGN KEY (`travel_order_id`) REFERENCES `t_travel_order` (`order_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '旅游点评表：存储用户对旅游订单的评价和评分信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_travel_order
-- ----------------------------
DROP TABLE IF EXISTS `t_travel_order`;
CREATE TABLE `t_travel_order`  (
  `order_id` int NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `user_id` int NOT NULL COMMENT '关联用户',
  `route_id` int NOT NULL COMMENT '关联旅游线路',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号（唯一）',
  `order_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `pay_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `total_price` decimal(10, 2) NOT NULL COMMENT '总价',
  `order_status` enum('to_pay','paid','completed','cancelled') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'to_pay' COMMENT '订单状态：待支付、已支付、已完成、已取消',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人电话',
  `travelers` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '出行人信息（JSON格式）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`order_id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `route_id`(`route_id` ASC) USING BTREE,
  CONSTRAINT `t_travel_order_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `t_user` (`user_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `t_travel_order_ibfk_2` FOREIGN KEY (`route_id`) REFERENCES `t_travel_route` (`route_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '旅游订单表：存储用户预订旅游线路的订单信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_travel_route
-- ----------------------------
DROP TABLE IF EXISTS `t_travel_route`;
CREATE TABLE `t_travel_route`  (
  `route_id` int NOT NULL AUTO_INCREMENT COMMENT '线路ID',
  `route_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '线路名称',
  `route_desc` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '线路描述',
  `price` decimal(10, 2) NOT NULL COMMENT '原价',
  `duration` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '时长（如\"3日2晚\"）',
  `cover_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图',
  `detail_img` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '详情图',
  `start_place` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '出发地',
  `end_place` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目的地',
  `departure_time` datetime NULL DEFAULT NULL COMMENT '出发时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1上架，0下架',
  `seller_id` int NULL DEFAULT NULL COMMENT '关联商家（null为平台自营）',
  PRIMARY KEY (`route_id`) USING BTREE,
  INDEX `seller_id`(`seller_id` ASC) USING BTREE,
  CONSTRAINT `t_travel_route_ibfk_1` FOREIGN KEY (`seller_id`) REFERENCES `t_hotel_merchant` (`merchant_id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '旅游线路表：存储旅游产品线路信息，包括价格、时长、出发地目的地等' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for t_travel_tag
-- ----------------------------
DROP TABLE IF EXISTS `t_travel_tag`;
CREATE TABLE `t_travel_tag`  (
  `tag_id` int NOT NULL AUTO_INCREMENT COMMENT '标签ID',
  `tag_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签名称（如“亲子游”“海景房”“川菜”）',
  `tag_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标签分类（scenic：景点；hotel：酒店；food：美食）',
  `tag_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标签描述',
  PRIMARY KEY (`tag_id`) USING BTREE,
  UNIQUE INDEX `uk_tag_name_type`(`tag_name` ASC, `tag_type` ASC) USING BTREE COMMENT '同一分类下标签唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '旅游标签字典表：用于资源与用户偏好的匹配' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_user
-- ----------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user`  (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '加密密码',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '手机号',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role` enum('user','admin','hotel_merchant','route_merchant') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'user' COMMENT '角色：用户、管理员、酒店商家',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表：存储系统所有用户信息，包括普通用户、管理员和商家' ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
