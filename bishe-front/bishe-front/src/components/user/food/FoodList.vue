<template>
  <div class="food-page">
    <!-- 顶部导航（保持统一风格：渐变背景+返回按钮） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">地方美食</h2>
    </div>

    <!-- 搜索框（实时搜索，与特产列表一致） -->
    <div class="search-box">
      <el-input
          v-model="searchKey"
          placeholder="请输入美食名称/地址搜索"
          prefix-icon="el-icon-search"
          clearable
          @input="handleInputChange"
      />
    </div>

    <!-- 美食列表容器 -->
    <div class="food-container">
      <!-- 加载中状态 -->
      <div v-if="loading && foodList.length === 0" class="loading">
        <div class="spinner"></div>
        <p>加载美食信息中...</p>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error">
        <p>{{ errorMsg }}</p>
        <button @click="fetchFoodList">重试</button>
      </div>

      <!-- 空状态 -->
      <div v-else-if="foodList.length === 0 && !loading" class="empty-state">
        <img src="https://picsum.photos/120/120?text=暂无美食" alt="暂无数据" class="empty-img" />
        <p>未找到符合条件的美食</p>
        <button @click="resetSearch" class="reset-btn">清空搜索</button>
      </div>

      <!-- 美食列表 -->
      <div v-else class="food-list">
        <div
            v-for="food in foodList"
            :key="food.foodId"
            class="food-card"
            @click="goToDetail(food.foodId)"
        >
          <!-- 美食图片 -->
          <div class="card-img">
            <img
                :src="`/file/`+food.coverImg || defaultImg"
                :alt="food.foodName"
                class="cover-img"
            />
            <span class="status-tag" v-if="food.status === 0">已下架</span>
          </div>

          <!-- 美食信息 -->
          <div class="card-info">
            <h3 class="food-name">{{ food.foodName }}</h3>

            <!-- 推荐等级（星星展示） -->
            <div class="recommend-level">
              <i
                  class="el-icon-star"
                  v-for="level in 5"
                  :key="level"
                  :class="{ 'active': level <= food.recommendLevel }"
              ></i>
            </div>

            <p class="food-desc">{{ food.foodDesc || '暂无描述' }}</p>

            <!-- 地址和价格 -->
            <div class="info-row">
              <p class="food-address">
                <i class="el-icon-location"></i>
                {{ food.address || '未知地址' }}
              </p>
              <span class="food-price">¥{{ (food.price || 0).toFixed(2) }}</span>
            </div>
          </div>
        </div>

        <!-- 加载更多 -->
        <button
            @click="loadMore"
            :disabled="loading || noMore"
            class="load-more"
        >
          <span v-if="loading">加载中...</span>
          <span v-else>{{ noMore ? "没有更多美食" : "加载更多" }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { getFoodListService } from '@/api/food.js';

const router = useRouter();

// 状态管理（与特产列表结构一致）
const foodList = ref([]);
const searchKey = ref('');
const pageNum = ref(1);
const pageSize = ref(10);
const loading = ref(false);
const error = ref(false);
const errorMsg = ref('');
const noMore = ref(false);
const defaultImg = 'https://picsum.photos/120/90?text=美食'; // 默认图片

// 防抖定时器
let debounceTimer = null;

/**
 * 防抖函数：避免频繁请求
 */
const debounce = (fn, delay = 300) => {
  return (...args) => {
    if (debounceTimer) clearTimeout(debounceTimer);
    debounceTimer = setTimeout(() => {
      fn.apply(this, args);
    }, delay);
  };
};

// 搜索逻辑
const handleSearch = async () => {
  pageNum.value = 1;
  noMore.value = false;
  await fetchFoodList();
};

// 防抖处理后的搜索
const debouncedSearch = debounce(handleSearch);

// 输入变化触发搜索
const handleInputChange = () => {
  debouncedSearch();
};

// 获取美食列表数据
const fetchFoodList = async () => {
  if (noMore.value) return;

  loading.value = true;
  error.value = false;
  try {
    const res = await getFoodListService(pageNum.value, pageSize.value, searchKey.value);

    if (res.flag && res.data?.data) {
      const newData = res.data.data;
      // 首次加载或搜索时重置列表
      foodList.value = pageNum.value === 1 ? newData : [...foodList.value, ...newData];
      // 判断是否还有更多数据
      noMore.value = newData.length < pageSize.value;
      if (!noMore.value) pageNum.value++;
    } else {
      error.value = true;
      errorMsg.value = res.message || '加载美食失败，请重试';
    }
  } catch (err) {
    error.value = true;
    errorMsg.value = '网络异常，请稍后重试';
    console.error('美食列表请求错误：', err);
  } finally {
    loading.value = false;
  }
};

// 加载更多
const loadMore = () => {
  if (!loading.value && !noMore.value) {
    fetchFoodList();
  }
};

// 重置搜索
const resetSearch = () => {
  searchKey.value = '';
  handleSearch();
};

// 跳转到详情页
const goToDetail = (id) => {
  router.push({ name: 'FoodDetail', params: { id } });
};

// 页面挂载时加载数据
onMounted(() => {
  fetchFoodList();
});

// 页面卸载清除定时器
onUnmounted(() => {
  if (debounceTimer) clearTimeout(debounceTimer);
});
</script>

<style scoped>
/* 基础样式保持与特产列表一致 */
.food-page {
  background-color: #f5f7fa;
  min-height: 100vh;
  padding-bottom: 20px;
}

/* 顶部导航（复用特产列表样式） */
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

/* 搜索框（与特产列表样式统一） */
.search-box {
  padding: 10px 15px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-box .el-input {
  width: 100%;
}

/* 加载状态（复用特产列表样式） */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 0;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #1989fa;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误状态 */
.error {
  text-align: center;
  padding: 60px 20px;
  color: #f5222d;
}

.error button {
  padding: 6px 12px;
  background: #1989fa;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px 20px;
}

.empty-img {
  width: 120px;
  height: 120px;
  margin-bottom: 15px;
  opacity: 0.6;
}

.empty-state p {
  color: #666;
  margin-bottom: 15px;
}

.reset-btn {
  padding: 6px 12px;
  background: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

/* 美食列表容器 */
.food-container {
  padding: 0 15px;
}

.food-list {
  margin-top: 15px;
}

/* 美食卡片（与特产卡片样式统一） */
.food-card {
  display: flex;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 15px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.food-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

/* 卡片图片 */
.card-img {
  width: 120px;
  height: 90px;
  position: relative;
  flex-shrink: 0;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.food-card:hover .cover-img {
  transform: scale(1.05);
}

.status-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  background-color: #f5222d;
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

/* 卡片信息区 */
.card-info {
  flex: 1;
  padding: 10px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

.food-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 5px 0;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 推荐等级星星 */
.recommend-level {
  color: #ddd;
  font-size: 12px;
  margin-bottom: 3px;
}

.recommend-level .active {
  color: #ffb800; /* 金色星星表示已推荐 */
}

.food-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 5px 0;
  display: -webkit-box;
  -webkit-line-clamp: 1; /* 美食描述只显示一行 */
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

/* 地址和价格行 */
.info-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.food-address {
  font-size: 13px;
  color: #666;
  margin: 0;
  display: flex;
  align-items: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

.food-address .el-icon-location {
  font-size: 13px;
  margin-right: 4px;
  color: #ff7d00;
}

.food-price {
  font-size: 16px;
  color: #f5222d;
  font-weight: bold;
  white-space: nowrap;
}

/* 加载更多按钮 */
.load-more {
  display: block;
  margin: 20px auto;
  padding: 8px 24px;
  background: #fff;
  color: #1989fa;
  border: 1px solid #1989fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.load-more:hover {
  background: #e6f7ff;
}

.load-more:disabled {
  background: #f5f5f5;
  color: #ccc;
  border-color: #eee;
  cursor: not-allowed;
}

/* 响应式适配 */
@media (max-width: 375px) {
  .card-img {
    width: 100px;
    height: 80px;
  }

  .food-name {
    font-size: 15px;
  }

  .food-desc {
    font-size: 12px;
  }
}
</style>