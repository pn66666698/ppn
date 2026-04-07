// src/api/hotelMerchantOrder.js
import request from '@/utils/request'

// 商家酒店订单管理API

export function getOrderPage(params) {
    return request({
        url: '/api/merchant/hotel/order/page',
        method: 'get',
        params
    })
}

export function getOrderDetail(id) {
    return request({
        url: `/api/merchant/hotel/order/detail/${id}`,
        method: 'get'
    })
}

export function updateOrderStatus(orderId) {
    return request({
        url: `/api/merchant/hotel/order/update-status/${orderId}`,
        method: 'post'
    })
}

export function deleteOrder(orderId) {
    return request({
        url: `/api/merchant/hotel/order/${orderId}`,
        method: 'delete'
    })
}