import request from "@/utils/request.js";

// 酒店相关可视化接口

/**
 * 分页查询酒店列表（用于可视化选择）
 * @param {Object} params - 分页参数
 * @param {number} params.pageNum - 页码（默认1）
 * @param {number} params.pageSize - 每页条数（默认10）
 * @returns {Promise}
 */
export const queryHotelPageService = (params) => {
    return request.get('/view/order/hotel/page', { params })
}

/**
 * 查询酒店订单状态统计（各状态数量和金额）
 * @param {number} hotelId - 酒店ID
 * @returns {Promise}
 */
export const queryHotelOrderStatsService = (hotelId) => {
    return request.get(`/view/order/${hotelId}`)
}

/**
 * 查询酒店每日有效订单折线图数据（数量+金额）
 * @param {number} hotelId - 酒店ID
 * @returns {Promise}
 */
export const queryHotelOrderLineChartService = (hotelId) => {
    return request.get(`/view/order/hotel/${hotelId}`)
}


// 旅游路线相关可视化接口

/**
 * 分页查询旅游路线列表（用于可视化选择）
 * @param {Object} params - 分页参数
 * @param {number} params.pageNum - 页码（默认1）
 * @param {number} params.pageSize - 每页条数（默认10）
 * @returns {Promise}
 */
export const queryTravelPageService = (params) => {
    return request.get('/view/order/travel/page', { params })
}

/**
 * 查询旅游路线订单状态统计（各状态数量和金额）
 * @param {number} routeId - 旅游路线ID
 * @returns {Promise}
 */
export const queryTravelOrderStatsService = (routeId) => {
    return request.get(`/view/order/travel/${routeId}`)
}

/**
 * 查询旅游路线每日有效订单折线图数据（数量+金额）
 * @param {number} routeId - 旅游路线ID
 * @returns {Promise}
 */
export const queryTravelOrderLineChartService = (routeId) => {
    return request.get(`/view/order/travel/line/${routeId}`)
}