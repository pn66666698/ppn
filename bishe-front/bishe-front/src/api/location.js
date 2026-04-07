// 替换原来的 import axios from 'axios'
import request from '@/utils/request'


/**
 * 根据经纬度获取具体地址信息
 * @param {Object} params - 请求参数对象
 * @param {number} params.latitude - 纬度
 * @param {number} params.longitude - 经度
 * @returns {Promise} - 返回包含地址信息的Promise
 */
export const getAddressByLocationService = (params) => {
    // 调用后端接口，参数作为查询字符串传递
    return request.get('/api/location/resolve', { params })
}