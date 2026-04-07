import request from "@/utils/request.js";

/**
 * 发送聊天消息（供前端调用）
 * @param {String} toUserId - 接收者ID（客服ID）
 * @param {String} message - 消息内容
 * @returns {Promise} - 发送结果
 */
export const chatSendService = (toUserId, message) => {
    return request.get('/chat/send', {
        params: {
            toUserId: toUserId.toString(), // 确保传递字符串类型，避免格式问题
            message: message
        }
    });
};

/**
 * 查询历史聊天记录
 * @param {Number} userId - 对方用户ID（查询与该用户的历史聊天记录）
 * @returns {Promise} - 请求Promise对象（返回历史消息列表，结构见后端Result.data）
 */
export const getChatHistoryService = (userId) => {
    // 路径中通过PathVariable传递userId，与后端@GetMapping("/getHistory/{userId}")对应
    return request.get(`/chat/getHistory/${userId}`);
};