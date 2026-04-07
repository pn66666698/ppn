import request from '@/utils/request'

/**
 * 用户旅游订单API
 */

// 创建旅游订单
export const addTravelOrderService = (orderData) => {
    return request({
        url: '/userTravelRoute/add',
        method: 'post',
        data: orderData
    })
}

// 分页查询待支付旅游订单
export const queryToPayPageService = (params) => {
    return request({
        url: '/userTravelRoute/queryToPayPage',
        method: 'get',
        params: {
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10,
            key: params.key || undefined
        }
    })
}

// 分页查询已支付旅游订单
export const queryPaidPageService = (params) => {
    return request({
        url: '/userTravelRoute/queryPaidPage',
        method: 'get',
        params: {
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10,
            key: params.key || undefined
        }
    })
}

// 分页查询全部旅游订单
export const queryAllPageService = (params) => {
    return request({
        url: '/userTravelRoute/queryAllPage',
        method: 'get',
        params: {
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10,
            key: params.key || undefined
        }
    })
}

// 删除旅游订单（仅"已完成"或"已取消"状态可删除）
export const deleteTravelOrderService = (orderId) => {
    return request({
        url: `/userTravelRoute/delete/${orderId}`,
        method: 'delete'
    })
}

// 取消旅游订单（仅"待支付"订单可取消）
export const cancelTravelOrderService = (orderId) => {
    return request({
        url: `/userTravelRoute/cancel/${orderId}`,
        method: 'put'
    })
}

// 查询旅游订单详情（含旅游线路完整信息）
export const getTravelOrderDetailService = (orderId) => {
    return request({
        url: `/userTravelRoute/detail/${orderId}`,
        method: 'get'
    })
}