import request from '@/utils/request.js';

// ===================== HotelController（酒店管理） =====================
/**
 * 获取所有酒店信息
 */
export const getAllHotelService = () => {
    return request.get('/hotel/getAllHotel');
};

/**
 * 获取所有商户信息
 */
export const getAllMerchantService = () => {
    return request.get('/hotel/getAllMerchant');
};

/**
 * 新增酒店
 * @param {Object} hotelVO - 酒店信息（需匹配后端 HotelVO 结构）
 */
export const addHotelService = (hotelVO) => {
    return request.post('/hotel/addHotel', hotelVO);
};

/**
 * 编辑酒店
 * @param {Object} tHotel - 酒店信息（需匹配后端 THotel 结构）
 */
export const editHotelService = (tHotel) => {
    return request.put('/hotel/editHotel', tHotel);
};


/**
 * 分页查询酒店
 * @param {Number} pageNum - 页码（默认 1）
 * @param {Number} pageSize - 页大小（默认 10）
 * @param {String} key - 搜索关键字（可选）
 */
export const queryHotelByPageService = (pageNum = 1, pageSize = 10, key = '') => {
    return request.get('/hotel/queryByPage', {
        params: { pageNum, pageSize, key },
    });
};

/**
 * 删除酒店
 * @param {Number} id - 酒店ID
 */
export const deleteHotelService = (id) => {
    return request.delete(`/hotel/${id}`);
};

/**
 * 获取酒店设施
 * @param {Number} id - 酒店ID
 */
export const getHotelFacilityService = (id) => {
    return request.get(`/hotel/getHotelFacility/${id}`);
};

/**
 * 添加酒店设施
 * @param {Object} hotelFacilityVO - 设施信息（需匹配后端 HotelFacilityVO 结构）
 */
export const addHotelFacilityService = (hotelFacilityVO) => {
    return request.post('/hotel/addHotelFacility', hotelFacilityVO);
};

/**
 * 删除酒店设施
 * @param {Number} id - 设施ID
 */
export const deleteHotelFacilityService = (id) => {
    return request.delete(`/hotel/deleteHotelFacility/${id}`);
};

/**
 * 编辑酒店设施
 * @param {Object} hotelFacilityVO - 设施信息（需包含 facilityId 和 hotelId）
 */
export const editHotelFacilityService = (hotelFacilityVO) => {
    return request.put('/hotel/editHotelFacility', hotelFacilityVO);
};


// ===================== HotelImageController（酒店图片管理） =====================
/**
 * 添加酒店轮播图
 * @param {Number} hotelId - 酒店ID
 * @param {String} url - 图片URL
 */
export const addHotelImageService = (hotelId, url) => {
    return request.post(`/hotelImage/addImage/${hotelId}`, null, {
        params: { url },
    });
};

/**
 * 删除单张轮播图（自动调整排序）
 * @param {Number} imageId - 轮播图ID
 */
export const deleteCarouselService = (imageId) => {
    return request.delete(`/hotelImage/deleteCarousel/${imageId}`);
};

/**
 * 批量删除轮播图
 * @param {Array<Number>} imageIdList - 轮播图ID列表（若后端不支持 DELETE 传请求体，需改为 query 参数）
 */
export const batchDeleteCarouselService = (imageIdList) => {
    return request.delete('/hotelImage/batchDelete', {
        data: imageIdList, // 若后端不支持 DELETE 带 body，需改为 params: { imageIds: imageIdList.join(',') }
    });
};

/**
 * 获取酒店轮播图
 * @param {Number} hotelId - 酒店ID
 */
export const getCarouselService = (hotelId) => {
    return request.get(`/hotelImage/getCarousel/${hotelId}`);
};

export const getHotelDetailService = (hotelId) => {
    return request.get("/hotel/getDetail", {
        params: { hotelId }, // 必须包含 hotelId 参数
    });
};
// ===================== HotelRoomController（酒店房型管理） =====================
/**
 * 添加酒店房型
 * @param {Object} tHotelRoom - 房型信息（需匹配后端 THotelRoom 结构）
 */
export const addHotelRoomService = (tHotelRoom) => {
    return request.post('/hotelRoom/addHotelRoom', tHotelRoom);
};

/**
 * 修改酒店房型
 * @param {Object} tHotelRoom - 房型信息（需匹配后端 THotelRoom 结构）
 */
export const updateHotelRoomService = (tHotelRoom) => {
    return request.put('/hotelRoom/updateHotelRoom', tHotelRoom);
};

/**
 * 删除酒店房型
 * @param {Number} roomId - 房型ID
 */
export const deleteHotelRoomService = (roomId) => {
    return request.delete(`/hotelRoom/${roomId}`);
};

/**
 * 分页查询房型
 * @param {Number} hotelId - 酒店ID
 * @param {Number} pageNum - 页码（默认 1）
 * @param {Number} pageSize - 页大小（默认 10）
 * @param {String} key - 搜索关键字（可选）
 */
export const queryHotelRoomPageService = (hotelId, pageNum = 1, pageSize = 10, key = '') => {
    return request.get(`/hotelRoom/page/${hotelId}`, {
        params: { pageNum, pageSize, key },
    });
};


// ===================== HotelCommentController（酒店点评管理） =====================
/**
 * 分页查询酒店点评
 * @param {Number} hotelId - 酒店ID
 * @param {Number} pageNum - 页码（默认 1）
 * @param {Number} pageSize - 页大小（默认 10）
 * @param {Number} score - 评分筛选（可选，1-5）
 */
export const queryHotelCommentPageService = (hotelId, pageNum = 1, pageSize = 10, score) => {
    return request.get(`/hotelComment/page/${hotelId}`, {
        params: { pageNum, pageSize, score },
    });
};

/**
 * 删除酒店点评
 * @param {Number} commentId - 点评ID
 */
export const deleteHotelCommentService = (commentId) => {
    return request.delete(`/hotelComment/${commentId}`);
};

/**
 * 添加酒店点评
 * @param {Number} hotelId - 酒店ID
 * @param {Object} hotelCommentVO - 点评信息（需匹配后端 HotelCommentVO 结构）
 */
export const addHotelCommentService = (hotelId, hotelCommentVO) => {
    return request.post(`/hotelComment/add/${hotelId}`, hotelCommentVO);
};

// 新增：分页查询商户酒店信息
export const queryMerchantHotelPageService = (pageNum = 1, pageSize = 10, key = '') => {
    return request.get('/hotel/queryMerchantHotelPage', null, {
        params: { pageNum, pageSize, key },
    });
};