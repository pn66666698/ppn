

import axios from 'axios';
import { useTokenStore } from '@/stores/TokenStore.js';

const service = axios.create({
    baseURL: '/api', // 设置你的后端 API 基础 URL

});


service.interceptors.request.use(
    config => {
        const tokenStore = useTokenStore();
        if (tokenStore.token) {
            config.headers.Authorization = tokenStore.token
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

import router from "@/router/index.js";
import {ElMessage} from "element-plus";
service.interceptors.response.use(
    response => {
        // 1. 新增：检测响应头是否有新Token（X-Refresh-Token）
        const tokenStore = useTokenStore();
        // 处理响应头大小写问题（后端可能返回x-refresh-token或X-Refresh-Token）
        const newToken = response.headers['x-refresh-token'] || response.headers['X-Refresh-Token'];
        if (newToken) {
            // 更新Pinia中的Token（自动持久化，无需手动操作localStorage）
            tokenStore.setToken(newToken);
            // 可选：提示用户（非必需，建议隐藏，保持无感知体验）
            // ElMessage.success('会话已自动延长');
        }

        // 2. 原有逻辑：处理业务状态码
        if (response.data.code === 200) {
            return response.data;
        }
        // 非200状态码（如业务错误）， reject后交给页面处理
        return Promise.reject(response.data);

    },
    error => {
        // 3. 原有逻辑：处理HTTP错误（如401 Token过期）
        if (error.response?.status === 401) {
            const tokenStore = useTokenStore();
            // 清除失效Token，避免重复携带
            tokenStore.removeToken();
            ElMessage.error("登录已过期，请重新登录");
            // 跳转登录页，并携带当前路径（登录后可返回原页面，优化体验）
            router.push(`/login?redirect=${router.currentRoute.value.fullPath}`);
        } else if (error.message) {
            // 其他错误（如网络错误）提示
            ElMessage.error(error.message);
        }
        return Promise.reject(error);
    }
);

export default service;