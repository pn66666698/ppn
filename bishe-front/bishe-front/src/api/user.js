import request from "@/utils/request.js";

export const getAllUsers = () => {
    return request({
        method: 'GET',
        url: '/user/findAll'
    });
};

export const getCurrentUser = () => {
    return request({
        method: 'GET',
        url: '/user/myself'
    });
};
export const getUserByPage = (params) => {
    return request({
        method: 'GET',
        url: '/user/findByPage',
        params
    });
};


export const updateUserAvatar = (avatar) => {
    return request({
        method: 'PUT',
        url: '/user/updateAvatar',
        params: { avatar }
    });
};

export const updateUserPwd = (data) => {
    return request({
        method: 'PUT',
        url: '/user/updatePwd',
        data
    });
};

export const editUserInfo = (data) => {
    return request({
        method: 'PUT',
        url: '/user/edit',
        data
    });
};

export const getUserDetail = (id) => {
    return request({
        method: 'GET',
        url: `/user/getDetail/${id}` // 路径参数拼接
    });
};

export const updateUserStatus = (id, status) => {
    return request({
        method: 'PUT',
        url: '/user/updateStatus',
        params: { id, status }
    });
};

export const deleteUser = (id) => {
    return request({
        method: 'DELETE',
        url: '/user/delete',
        params: { id }
    });
};


export const resetUserPwd = (id) => {
    return request({
        method: 'POST',
        url: '/user/resetPwd',
        params: { id }
    });
};

export const getAllAdminService = () => {
    return request({
        method: 'GET',
        url: '/user/getAllAdmin'
    });
};