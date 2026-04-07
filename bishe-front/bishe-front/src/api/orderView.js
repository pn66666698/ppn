import request from "@/utils/request.js";

/**
 * 获取酒店订单可视化数据
 * @param {Number} hotelId - 酒店ID
 * @returns {Promise} - 请求Promise对象
 */
export const getHotelOrderVisualService = (hotelId) => {
    return request.get(`/view/order/${hotelId}`);
};