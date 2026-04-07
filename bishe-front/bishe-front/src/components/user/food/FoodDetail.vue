<template>
  <div class="food-detail-page">
    <!-- 顶部导航（与列表页统一：渐变背景+返回按钮） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">美食详情</h2>
    </div>

    <!-- 单图展示（与特产详情一致，优先用coverImg） -->
    <div class="food-img-container">
      <img
          :src="`/file/`+food.coverImg || defaultImg"
          class="food-img"
          :alt="food.foodName || '美食图片'"
          v-if="!loading"
      />
      <!-- 图片加载中 -->
      <div class="img-loading" v-if="loading">
        <div class="spinner"></div>
      </div>
    </div>

    <!-- 基本信息区（名称+推荐等级+价格+地址） -->
    <div class="basic-info">
      <!-- 名称+下架标签 -->
      <div class="name-status">
        <h3 class="food-name">{{ food.foodName || '加载中...' }}</h3>
        <span class="status-tag" v-if="food.status === 0">已下架</span>
      </div>

      <!-- 推荐等级（星星展示） -->
      <div class="recommend-level" v-if="!loading">
        <span class="level-text">推荐等级：</span>
        <i
            class="el-icon-star active"
            v-for="level in 5"
            :key="level"
            :class="{ 'inactive': level > food.recommendLevel }"
        ></i>
        <span class="level-num">{{ food.recommendLevel }}.0</span>
      </div>

      <!-- 价格+地址 -->
      <div class="price-address" v-if="!loading">
        <span class="food-price">¥{{ (food.price || 0).toFixed(2) }}</span>
        <div class="food-address">
          <i class="el-icon-location"></i>
          <span>{{ food.address || '未知地址' }}</span>
        </div>
      </div>
    </div>

    <!-- 详细描述区 -->
    <div class="detail-section" v-if="!loading">
      <h4 class="section-title">美食介绍</h4>
      <p class="detail-content">
        {{ food.detailDesc || '暂无详细介绍' }}
      </p>
    </div>

    <!-- 底部操作栏（仅可用状态显示） -->
    <div class="bottom-bar" v-if="food.status === 1 && !loading">
      <button class="collect-btn">
        <i class="el-icon-star-off"></i> 收藏
      </button>
      <button class="navigate-btn">
        <i class="el-icon-location"></i> 导航到店
      </button>
    </div>

    <!-- 错误状态 -->
    <div class="error-container" v-if="error">
      <p>获取美食详情失败</p>
      <button @click="retryFetch">重试</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getFoodDetailService } from '@/api/food.js';

const route = useRoute();
const router = useRouter();

// 1. 路由参数：获取美食ID
const foodId = route.params.id;

// 2. 状态管理：默认值避免undefined报错
const food = ref({
  status: 0,    // 默认下架
  price: 0,     // 默认价格0
  recommendLevel: 0 // 默认推荐等级0
});
const loading = ref(true);
const error = ref(false);
const defaultImg = 'https://picsum.photos/375/200?text=美食图片'; // 单图占位图

// 3. 请求美食详情数据
const fetchFoodDetail = async () => {
  loading.value = true;
  try {
    // 无ID时返回美食列表页
    if (!foodId) {
      router.push('/home/food');
      return;
    }

    const res = await getFoodDetailService(foodId);
    if (res.flag && res.data) {
      food.value = res.data;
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
  fetchFoodDetail();
};

// 页面挂载加载数据
onMounted(() => {
  fetchFoodDetail();
});
</script>

<style scoped>
/* 基础容器 */
.food-detail-page {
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

/* 2. 单图容器：与特产详情一致 */
.food-img-container {
  width: 100%;
  height: 200px;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.food-img {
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

/* 3. 基本信息区：优化排版 */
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

.food-name {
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

/* 推荐等级 */
.recommend-level {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  color: #666;
  font-size: 14px;
}

.level-text {
  margin-right: 8px;
}

.recommend-level .el-icon-star {
  color: #ffb800;
  margin-right: 2px;
  font-size: 14px;
}

.recommend-level .inactive {
  color: #ddd;
}

.level-num {
  margin-left: 8px;
  color: #ffb800;
  font-weight: 500;
}

/* 价格+地址 */
.price-address {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.food-price {
  font-size: 22px;
  color: #f5222d;
  font-weight: bold;
}

.food-address {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
  max-width: 60%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.food-address .el-icon-location {
  margin-right: 6px;
  color: #ff7d00;
}

/* 4. 详细描述区：与特产详情统一 */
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

/* 5. 底部操作栏：美食特有功能（收藏+导航） */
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

/* 6. 错误状态：全屏提示 */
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
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 响应式适配 */
@media (max-width: 375px) {
  .food-img-container {
    height: 180px;
  }

  .food-name {
    font-size: 16px;
  }

  .food-price {
    font-size: 20px;
  }

  .food-address {
    max-width: 50%;
    font-size: 13px;
  }
}
</style>