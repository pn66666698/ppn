import request from "@/utils/request.js";

/**
 * 新增美食（管理员）
 * @param {Object} food - 美食信息（需包含TFood实体的字段）
 * @returns {Promise} - 请求Promise对象
 */
export const addFoodService = (food) => {
    return request.post('/food/addFood', food);
};

/**
 * 分页查询美食列表（公开接口）
 * @param {Number} pageNum - 页码（默认1）
 * @param {Number} pageSize - 每页条数（默认10）
 * @param {String} key - 美食名称模糊查询（可选）
 * @returns {Promise} - 请求Promise对象
 */
export const getFoodListService = (pageNum = 1, pageSize = 10, key = '') => {
    return request.get('/food/list', {
        params: { pageNum, pageSize, key }
    });
};

/**
 * 查询美食详情（公开接口）
 * @param {Number} foodId - 美食ID
 * @returns {Promise} - 请求Promise对象
 */
export const getFoodDetailService = (foodId) => {
    return request.get(`/food/detail/${foodId}`);
};

/**
 * 更新美食信息（管理员）
 * @param {Object} food - 美食信息（需包含TFood实体的字段，至少包含foodId）
 * @returns {Promise} - 请求Promise对象
 */
export const updateFoodService = (food) => {
    return request.put('/food/update', food);
};

/**
 * 删除美食（管理员）
 * @param {Number} foodId - 美食ID
 * @returns {Promise} - 请求Promise对象
 */
export const deleteFoodService = (foodId) => {
    return request.delete(`/food/${foodId}`);
};

/**
 * 变更美食状态（可用/不可用，管理员）
 * @param {Number} foodId - 美食ID
 * @param {Number} status - 状态（1可用，0不可用）
 * @returns {Promise} - 请求Promise对象
 */
export const updateFoodStatusService = (foodId, status) => {
    return request.put('/food/updateStatus', null, {
        params: { foodId, status }
    });
};