import request from "@/utils/request.js";

// 分页查询用户酒店待支付订单
export const queryToPayPageService = (params) => {
    return request.get('/userHotelOrder/queryToPayPage', { params });
};

// 分页查询用户酒店待出行订单
export const queryToGoPageService = (params) => {
    return request.get('/userHotelOrder/queryToGoPage', { params });
};

// 分页查询用户酒店所有订单
export const queryAllPageService = (params) => {
    return request.get('/userHotelOrder/queryAllPage', { params });
};

// 删除用户酒店订单
export const deleteHotelOrderService = (orderId) => {
    return request.delete(`/userHotelOrder/delete/${orderId}`);
};

// 取消订单（仅待支付订单可取消）
export const cancelHotelOrderService = (orderId) => {
    return request.put(`/userHotelOrder/cancel/${orderId}`);
};

// 查询订单详情（含酒店图片）
export const getHotelOrderDetailService = (orderId) => {
    return request.get(`/userHotelOrder/detail/${orderId}`);
};
export const userHotelOrderAdd = (data) => {
    return request.post('/userHotelOrder/add', data);
};
