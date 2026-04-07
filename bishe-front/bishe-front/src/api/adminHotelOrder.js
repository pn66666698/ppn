import request from "@/utils/request.js";

export const hotelOrderQueryByPageService = (params) => {
    return request.get('/admin/hotelOrder/queryByPage', { params });
};

export const hotelOrderGetDetailService = (orderId) => {
    return request.get(`/admin/hotelOrder/getDetail/${orderId}`);
};

export const hotelOrderUpdateStatusService = (orderId) => {
    return request.put(`/admin/hotelOrder/updateOrderStatus/${orderId}`);
};

export const hotelOrderDeleteService = (orderId) => {
    return request.delete(`/admin/hotelOrder/${orderId}`);
};