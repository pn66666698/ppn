package com.ppn.bishe.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 订单参数校验工具类
 */
public class OrderValidationUtils {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$"; // 手机号正则（11位数字，以13-19开头）

    /**
     * 校验出行人JSON格式是否合法
     * @param travelersJson 出行人信息JSON字符串
     * @return 校验结果（true=合法）
     */
    public static boolean validateTravelers(String travelersJson) {
        if (travelersJson == null || travelersJson.isEmpty()) {
            return false;
        }
        try {
            // 解析为JSON数组
            JsonNode jsonNode = objectMapper.readTree(travelersJson);
            if (!jsonNode.isArray()) {
                return false; // 必须是数组格式
            }
            // 校验每个出行人是否包含必要字段
            for (JsonNode node : jsonNode) {
                if (!node.has("name") || !node.has("idCard")) {
                    return false; // 缺少姓名或身份证号
                }
                // 简单校验身份证号格式（18位）
                String idCard = node.get("idCard").asText();
                if (idCard.length() != 18) {
                    return false;
                }
            }
            return true;
        } catch (JsonProcessingException e) {
            return false; // JSON格式错误
        }
    }

    /**
     * 校验手机号格式
     * @param phone 手机号
     * @return 校验结果（true=合法）
     */
    public static boolean validatePhone(String phone) {
        return phone != null && phone.matches(PHONE_REGEX);
    }
}
