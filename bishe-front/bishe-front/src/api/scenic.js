import request from "@/utils/request.js";

/**
 * 新增景点（管理员）
 * @param {Object} scenicSpot - 景点信息（需包含TScenicSpot实体的字段，如景点名称、地址、封面图等）
 * @returns {Promise} - 请求Promise对象
 */
export const addScenicSpotService = (scenicSpot) => {
    return request.post('/scenic/addScenicSpot', scenicSpot);
};

/**
 * 分页查询景点列表（公开接口）
 * @param {Number} pageNum - 页码（默认1）
 * @param {Number} pageSize - 每页条数（默认10）
 * @param {String} key - 景点关键字（模糊查询，可选，如景点名称、地址）
 * @returns {Promise} - 请求Promise对象
 */
export const getScenicListService = (pageNum = 1, pageSize = 10, key = '') => {
    return request.get('/scenic/list', {
        params: { pageNum, pageSize, key }
    });
};

/**
 * 查询景点详情（公开接口）
 * @param {Number} spotId - 景点ID
 * @returns {Promise} - 请求Promise对象
 */
export const getScenicDetailService = (spotId) => {
    return request.get(`/scenic/detail/${spotId}`);
};

/**
 * 更新景点信息（管理员）
 * @param {Object} scenicSpot - 景点信息（需包含TScenicSpot实体的字段，至少包含spotId）
 * @returns {Promise} - 请求Promise对象
 */
export const updateScenicSpotService = (scenicSpot) => {
    return request.put('/scenic/update', scenicSpot);
};

/**
 * 删除景点（管理员）
 * @param {Number} spotId - 景点ID
 * @returns {Promise} - 请求Promise对象
 */
export const deleteScenicSpotService = (spotId) => {
    return request.delete(`/scenic/${spotId}`);
};

/**
 * 变更景点状态（开放/关闭，管理员）
 * @param {Number} spotId - 景点ID
 * @param {Number} status - 状态（1开放，0关闭）
 * @returns {Promise} - 请求Promise对象
 */
export const updateScenicStatusService = (spotId, status) => {
    return request.put('/scenic/updateStatus', null, {
        params: { spotId, status }
    });
};
export const getScenicTagsService = (spotId) => {
    return request.get(`/travelTag/tags/${spotId}`);
};