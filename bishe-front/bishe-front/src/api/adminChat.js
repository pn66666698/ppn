// 导入请求工具（与已有格式保持一致）
import request from "@/utils/request.js";

/**
 * 管理员查询所有聊天用户列表（包含最后一条消息、未读数量等汇总信息）
 * @returns {Promise} - 请求Promise对象（返回AdminChatDTO列表，结构见后端Result.data）
 */
export const getAdminAllChatUsersService = () => {
    // 对应后端接口：GET /admin/chat/getAllHistory
    return request.get('/admin/chat/getAllHistory');
};

/**
 * 管理员查询与指定用户的历史消息（自动标记未读消息为已读）
 * @param {Number} userId - 目标用户ID（查询与该用户的历史聊天记录）
 * @returns {Promise} - 请求Promise对象（返回TMessage列表，结构见后端Result.data）
 */
export const getAdminChatHistoryWithUserService = (userId) => {
    // 对应后端接口：GET /admin/chat/getAllHistory/{userId}
    // 路径中通过PathVariable传递userId，与后端@GetMapping("/getAllHistory/{userId}")对应
    return request.get(`/admin/chat/getAllHistory/${userId}`);
};