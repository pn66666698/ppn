import request from "@/utils/request.js";

export const queryTravelMerchantOrderByPageService = (params) => {
    return request({
        method: 'GET',
        url: '/travelMerchantOrder/queryByPage',
        params
    });
};

export const getTravelMerchantOrderDetailService = (orderId) => {
    return request({
        method: 'GET',
        url: `/travelMerchantOrder/getDetail/${orderId}`
    });
};

export const updateTravelOrderStatusService = (orderId) => {
    return request({
        method: 'PUT',
        url: `/travelMerchantOrder/updateOrderStatus/${orderId}`
    });
};

export const deleteTravelOrderService = (orderId) => {
    return request({
        method: 'DELETE',
        url: `/travelMerchantOrder/${orderId}`
    });
};