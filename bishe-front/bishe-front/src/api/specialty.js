import request from "@/utils/request.js";

/**
 * 新增特产（管理员）
 * @param {Object} specialty - 特产信息（需包含TSpecialty实体的字段）
 * @returns {Promise} - 请求Promise对象
 */
export const addSpecialtyService = (specialty) => {
    return request.post('/specialty/addSpecialty', specialty);
};

/**
 * 分页查询特产列表（公开接口）
 * @param {Number} pageNum - 页码（默认1）
 * @param {Number} pageSize - 每页条数（默认10）
 * @param {String} key - 搜索关键字（可选）
 * @returns {Promise} - 请求Promise对象
 */
export const getSpecialtyListService = (pageNum = 1, pageSize = 10, key = '') => {
    return request.get('/specialty/list', {
        params: { pageNum, pageSize, key }
    });
};

/**
 * 查询特产详情（公开接口）
 * @param {Number} specialtyId - 特产ID
 * @returns {Promise} - 请求Promise对象
 */
export const getSpecialtyDetailService = (specialtyId) => {
    return request.get(`/specialty/detail/${specialtyId}`);
};

/**
 * 更新特产信息（管理员）
 * @param {Object} specialty - 特产信息（需包含TSpecialty实体的字段，至少包含specialtyId）
 * @returns {Promise} - 请求Promise对象
 */
export const updateSpecialtyService = (specialty) => {
    return request.put('/specialty/update', specialty);
};

/**
 * 删除特产（管理员）
 * @param {Number} specialtyId - 特产ID
 * @returns {Promise} - 请求Promise对象
 */
export const deleteSpecialtyService = (specialtyId) => {
    return request.delete(`/specialty/${specialtyId}`);
};

/**
 * 变更特产状态（上架/下架，管理员）
 * @param {Number} specialtyId - 特产ID
 * @param {Number} status - 状态（1上架，0下架）
 * @returns {Promise} - 请求Promise对象
 */
export const updateSpecialtyStatusService = (specialtyId, status) => {
    return request.put('/specialty/updateStatus', null, {
        params: { specialtyId, status }
    });
};
