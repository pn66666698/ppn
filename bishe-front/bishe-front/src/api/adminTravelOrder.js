import request from '@/utils/request';

// 分页查询旅游订单
export const getTravelOrderListService = (params) => {
    return request({
        url: '/admin/travelOrder/queryPage',
        method: 'get',
        params
    });
};

// 获取订单详情
export const getTravelOrderDetailService = (orderId) => {
    return request({
        url: `/admin/travelOrder/detail/${orderId}`,
        method: 'get'
    });
};

// 更新订单状态
export const updateTravelOrderStatusService = (orderId) => {
    return request({
        url: `/admin/travelOrder/updateOrderStatus/${orderId}`,
        method: 'put'
    });
};

// 删除订单
export const deleteTravelOrderService = (orderId) => {
    return request({
        url: `/admin/travelOrder/${orderId}`,
        method: 'delete'
    });
};