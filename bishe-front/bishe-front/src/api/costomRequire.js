import request from "@/utils/request.js";

// 添加定制需求
export const addCustomRequireService = (data) => {
    return request.post('/customRequire/addCustomRequire', data)
}

// 修改定制需求
export const editCustomRequireService = (data) => {
    return request.put('/customRequire/editCustomRequire', data)
}

// 删除定制需求
export const deleteCustomRequireService = (id) => {
    return request.delete(`/customRequire/${id}`)
}

// 分页查询定制需求列表
export const queryCustomRequirePageService = (params) => {
    return request.get('/customRequire/queryPage', { params })
}

// 查询定制需求详情
export const queryCustomRequireByIdService = (id) => {
    return request.get(`/customRequire/queryById/${id}`)
}