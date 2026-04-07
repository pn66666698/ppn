import request from "@/utils/request.js";

/**
 * 标签管理相关接口
 */

export const getAllTagService = () =>{
    return request.get('/travelTag/getAll')
}
// 1. 分页查询标签（支持类型筛选+关键词搜索）
export const queryTagPageService = (params) => {
    // params参数：{ pageNum, pageSize, tagType, keyword }
    return request.get('/travelTag/page', { params });
};

// 2. 新增标签
export const addTagService = (tagData) => {
    // tagData为标签对象，包含标签相关字段（如tagName、tagType等）
    return request.post('/travelTag/add', tagData);
};

// 3. 修改标签
export const updateTagService = (tagData) => {
    // tagData为包含更新信息的标签对象（需包含tagId）
    return request.put('/travelTag/update', tagData);
};

// 4. 删除标签
export const deleteTagService = (tagId) => {
    return request.delete(`/travelTag/${tagId}`);
};

// 5. 按照类型查找标签列表
export const getTagListByTypeService = (tagType) => {
    return request.get('/travelTag/list', {
        params: { tagType }
    });
};

// 6. 查询单个标签详情
export const getTagDetailService = (tagId) => {
    return request.get(`/travelTag/${tagId}`);
};

// 7. 绑定资源标签
export const bindResourceTagService = (resourceId, tagIds) => {
    // resourceId：资源ID（如旅游线路ID）
    // tagIds：标签ID数组（[1,2,3]）
    return request.post(`/travelTag/bindResourceTag/${resourceId}`, tagIds);
};

// 8. 解绑资源标签
export const unbindResourceTagService = (resourceId, tagIds) => {
    // resourceId：资源ID
    // tagIds：要解绑的标签ID数组
    return request.put(`/travelTag/unbindResourceTag/${resourceId}`, tagIds);
};