import request from '@/utils/request.js';

export const queryRequirePageService = (pageNum = 1, pageSize = 10, key = '') => {
    return request.get('/admin/require/queryPage', {
        params: { pageNum, pageSize, key },
    });
};

export const getRequireDetailService = (id) => {
    return request.get(`/admin/require/detail/${id}`);
};

export const deleteRequireService = (id) => {
    return request.delete(`/admin/require/${id}`);
};

export const updateRequireService = (require) => {
    return request.put('/admin/require/updateRequire', require);
};

export const updateRequirePlanService = (plan) => {
    return request.put('/admin/require/updatePlan', plan);
};