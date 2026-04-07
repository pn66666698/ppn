<template>
  <div class="specialty-detail-page">
    <!-- 顶部导航（保持原风格） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">特产详情</h2>
    </div>

    <!-- 单图展示（核心优化：仅显示一张图，优先用coverImg，无图用占位图） -->
    <div class="specialty-img-container">
      <img
          :src="`/file/`+specialty.coverImg || defaultImg"
          class="specialty-img"
          :alt="specialty.specialtyName || '特产图片'"
          v-if="!loading"
      />
      <!-- 图片加载中状态 -->
      <div class="img-loading" v-if="loading">
        <div class="spinner"></div>
      </div>
    </div>

    <!-- 基本信息区（保留原结构，优化排版） -->
    <div class="basic-info">
      <div class="name-status">
        <h3 class="specialty-name">{{ specialty.specialtyName || '加载中...' }}</h3>
        <!-- 下架标签（仅status=0显示） -->
        <span class="status-tag" v-if="specialty.status === 0">已下架</span>
      </div>

      <div class="price-location">
        <span class="price">¥{{ (specialty.price || 0).toFixed(2) }}</span>
        <div class="location">
          <i class="el-icon-location"></i>
          <span>{{ specialty.address || '未知产地' }}</span>
        </div>
      </div>
    </div>

    <!-- 详情描述区（优化间距，提升可读性） -->
    <div class="detail-section">
      <h4 class="section-title">特产介绍</h4>
      <p class="detail-content">
        {{ specialty.specialtyDesc || '暂无详细介绍' }}
      </p>
    </div>

    <!-- 底部操作栏（仅上架商品显示） -->
    <div class="bottom-bar" v-if="specialty.status === 1 && !loading">
      <button class="cart-btn">
        <i class="el-icon-shopping-cart"></i> 加入购物车
      </button>
      <button class="buy-btn">立即购买</button>
    </div>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {getSpecialtyDetailService} from '@/api/specialty.js';

const route = useRoute();
const router = useRouter();
// 1. 路由参数：获取特产ID（需确保路由已配置动态参数）
const specialtyId = route.params.id;

// 2. 状态管理：默认值避免undefined报错
const specialty = ref({
  status: 0, // 默认下架
  price: 0   // 默认价格0
});
const loading = ref(true); // 控制图片/数据加载状态
const error = ref(false);
const defaultImg = 'https://picsum.photos/375/200?text=特产图片'; // 单图占位图

// 3. 请求详情数据
const fetchSpecialtyDetail = async () => {
  loading.value = true;
  try {
    // 若未获取到ID，返回列表页
    if (!specialtyId) {
      router.push('/home/special');
      return;
    }

    const res = await getSpecialtyDetailService(specialtyId);
    if (res.flag && res.data) {
      specialty.value = res.data;
    } else {
      error.value = true;
      console.error('获取特产详情失败：', res?.message || '未知错误');
    }
  } catch (err) {
    error.value = true;
    console.error('网络异常：', err);
  } finally {
    loading.value = false;
  }
};

// 4. 错误重试（新增：错误状态下重新请求）
const retryFetch = () => {
  error.value = false;
  fetchSpecialtyDetail();
};

// 页面挂载加载数据
onMounted(() => {
  fetchSpecialtyDetail();
});
</script>

<style scoped>
/* 基础容器 */
.specialty-detail-page {
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 1. 顶部导航：与列表页完全一致 */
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

/* 2. 单图容器：核心优化，去掉轮播，仅单图 */
.specialty-img-container {
  width: 100%;
  height: 200px; /* 保持原轮播图高度，避免布局错乱 */
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.specialty-img {
  width: 100%;
  height: 100%;
  object-fit: cover; /* 图片自适应容器，不拉伸 */
}

/* 图片加载中：小动画提示 */
.img-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

/* 3. 基本信息区：优化排版，更紧凑 */
.basic-info {
  padding: 15px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
}

.name-status {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.specialty-name {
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

.price-location {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  font-size: 22px;
  color: #f5222d;
  font-weight: bold;
}

.location {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
}

.location .el-icon-location {
  margin-right: 6px;
  color: #ff7d00;
}

/* 4. 详情描述区：保持原风格 */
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
  white-space: pre-line; /* 保留换行符，提升可读性 */
}

/* 5. 底部操作栏：与列表页风格统一 */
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

.cart-btn, .buy-btn {
  flex: 1;
  border: none;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cart-btn {
  background-color: #f5f7fa;
  color: #1989fa;
  border-right: 1px solid #eee;
}

.cart-btn .el-icon-shopping-cart {
  margin-right: 6px;
}

.buy-btn {
  background-color: #1989fa;
  color: #fff;
}

/* 6. 错误状态：新增全屏错误提示 */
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

/* 通用加载动画：与列表页一致 */
.spinner {
  width: 30px;
  height: 30px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #1989fa;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* 响应式适配：小屏幕优化 */
@media (max-width: 375px) {
  .specialty-img-container {
    height: 180px; /* 小屏幕适当降低图片高度 */
  }

  .specialty-name {
    font-size: 16px;
  }

  .price {
    font-size: 20px;
  }
}
</style>