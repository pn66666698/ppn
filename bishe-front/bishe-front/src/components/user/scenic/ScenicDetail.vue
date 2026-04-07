<template>
  <div class="scenic-detail-page">
    <!-- 顶部导航（与其他详情页统一：渐变背景+返回按钮） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">景点详情</h2>
    </div>

    <!-- 单图展示（优先coverImg，无图用占位图） -->
    <div class="scenic-img-container">
      <img
          :src="`/file/`+scenic.coverImg || defaultImg"
          class="scenic-img"
          :alt="scenic.spotName || '景点图片'"
          v-if="!loading"
      />
      <!-- 图片加载中 -->
      <div class="img-loading" v-if="loading">
        <div class="spinner"></div>
      </div>
    </div>

    <!-- 基本信息区（名称+状态+门票+地址+开放时间） -->
    <div class="basic-info" v-if="!loading && !error">
      <!-- 名称+关闭标签 -->
      <div class="name-status">
        <h3 class="scenic-name">{{ scenic.spotName || '未知景点' }}</h3>
        <span class="status-tag" v-if="scenic.status === 0">已关闭</span>
      </div>

      <!-- 门票价格（0元显示“免费”） -->
      <div class="ticket-price-area">
        <span class="price-label">门票：</span>
        <span class="ticket-price">
          {{ scenic.ticketPrice === 0 ? '免费' : '¥' + (scenic.ticketPrice || 0).toFixed(2) }}
        </span>
      </div>

      <!-- 地址+开放时间（两行布局） -->
      <div class="info-row">
        <div class="address-item">
          <i class="el-icon-location"></i>
          <span class="address-text">{{ scenic.address || '未知地址' }}</span>
        </div>
        <div class="time-item">
          <i class="el-icon-time"></i>
          <span class="time-text">{{ scenic.openTime || '暂无开放时间' }}</span>
        </div>
        <div class="time-item">
          <i class="el-icon-time"></i>
          <span class="time-text">预计游玩时间：{{ scenic.estimatedPlayTime || '暂无开放时间' }}分钟</span>
        </div>
      </div>
    </div>

    <!-- 详细描述区 -->
    <div class="detail-section" v-if="!loading && !error">
      <h4 class="section-title">景点介绍</h4>
      <p class="detail-content">
        {{ scenic.spotDesc || '暂无详细介绍' }}
      </p>
    </div>

    <!-- 底部操作栏（仅开放景点显示：导航+收藏） -->
    <div class="bottom-bar" v-if="scenic.status === 1 && !loading && !error">
      <button class="collect-btn" @click="handleCollect">
        <i class="el-icon-star-off"></i> 收藏景点
      </button>
      <button class="navigate-btn" @click="handleNavigate">
        <i class="el-icon-location"></i> 导航到景点
      </button>
    </div>

    <!-- 加载/错误状态（与其他详情页统一） -->
    <div class="loading" v-if="loading && !error">
      <div class="spinner"></div>
      <p>加载景点详情中...</p>
    </div>
    <div class="error-container" v-if="error">
      <p>获取景点详情失败</p>
      <button @click="retryFetch">重试</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getScenicDetailService } from '@/api/scenic.js';

const route = useRoute();
const router = useRouter();

// 1. 路由参数：获取景点ID
const spotId = route.params.id;

// 2. 状态管理：默认值避免undefined报错
const scenic = ref({
  status: 0,      // 默认关闭状态
  ticketPrice: 0  // 默认门票0元（避免toFixed报错）
});
const loading = ref(true);
const error = ref(false);
const defaultImg = 'https://picsum.photos/375/200?text=景点图片'; // 单图占位图

// 3. 请求景点详情数据
const fetchScenicDetail = async () => {
  loading.value = true;
  try {
    // 无ID时返回景点列表页
    if (!spotId) {
      router.push('/home/scenic');
      return;
    }

    const res = await getScenicDetailService(spotId);
    if (res.flag && res.data) {
      scenic.value = res.data;
    } else {
      error.value = true;
      console.error('获取失败：', res?.message || '未知错误');
    }
  } catch (err) {
    error.value = true;
    console.error('网络异常：', err);
  } finally {
    loading.value = false;
  }
};

// 4. 错误重试
const retryFetch = () => {
  error.value = false;
  fetchScenicDetail();
};

// 5. 景点特有操作：收藏（预留逻辑）
const handleCollect = () => {
  // 后续可对接收藏接口，此处先加提示
  alert(`已收藏【${scenic.value.spotName}】`);
};

// 6. 景点特有操作：导航（预留地图对接入口）
const handleNavigate = () => {
  const { latitude, longitude, spotName } = scenic.value;
  // 经纬度存在时可跳转地图（示例逻辑）
  if (latitude && longitude) {
    alert(`即将导航到【${spotName}】，经纬度：(${latitude}, ${longitude})`);
    // 实际项目可对接高德/百度地图API：window.open(`https://uri.amap.com/marker?position=${longitude},${latitude}&name=${spotName}`)
  } else {
    alert('暂无该景点的导航数据');
  }
};

// 页面挂载加载数据
onMounted(() => {
  fetchScenicDetail();
});
</script>

<style scoped>
/* 基础容器 */
.scenic-detail-page {
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 1. 顶部导航：与其他详情页完全一致 */
.top-nav {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  background: linear-gradient(90deg, #4cd964, #5ac8fa);
  color: #fff;
  position: sticky;
  top: 0;
  z-index: 10;
}

.back-btn {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  margin-right: 10px;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
  flex: 1;
  text-align: center;
}

/* 2. 单图容器：与特产/美食详情统一 */
.scenic-img-container {
  width: 100%;
  height: 200px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.scenic-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 图片加载中 */
.img-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

/* 3. 基本信息区：优化景点特有信息排版 */
.basic-info {
  padding: 15px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
}

.name-status {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.scenic-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
  flex: 1;
}

.status-tag {
  background-color: #f5222d;
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

/* 门票价格 */
.ticket-price-area {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.price-label {
  font-size: 14px;
  color: #666;
  margin-right: 8px;
}

.ticket-price {
  font-size: 22px;
  color: #f5222d;
  font-weight: bold;
}

/* 地址+开放时间（两行布局） */
.info-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.address-item, .time-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
}

.address-item .el-icon-location,
.time-item .el-icon-time {
  margin-right: 6px;
  color: #ff7d00;
}

.address-text, .time-text {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

/* 4. 详细描述区：与其他详情页统一 */
.detail-section {
  padding: 15px;
  margin-top: 10px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
  padding-left: 6px;
  border-left: 3px solid #1989fa;
}

.detail-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0;
  white-space: pre-line; /* 保留换行符 */
}

/* 5. 底部操作栏：景点特有功能（收藏+导航） */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  height: 50px;
  background-color: #fff;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.05);
}

.collect-btn, .navigate-btn {
  flex: 1;
  border: none;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.collect-btn {
  background-color: #f5f7fa;
  color: #1989fa;
  border-right: 1px solid #eee;
}

.collect-btn .el-icon-star-off {
  margin-right: 6px;
}

.navigate-btn {
  background-color: #1989fa;
  color: #fff;
}

.navigate-btn .el-icon-location {
  margin-right: 6px;
}

/* 6. 加载/错误状态：与其他详情页统一 */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px;
  color: #666;
}

.error-container {
  text-align: center;
  padding: 60px 20px;
  color: #f5222d;
}

.error-container button {
  padding: 6px 12px;
  background: #1989fa;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
}

/* 通用加载动画 */
.spinner {
  width: 30px;
  height: 30px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #1989fa;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 响应式适配 */
@media (max-width: 375px) {
  .scenic-img-container {
    height: 180px;
  }

  .scenic-name {
    font-size: 16px;
  }

  .ticket-price {
    font-size: 20px;
  }

  .address-item, .time-item {
    font-size: 13px;
  }
}
</style>