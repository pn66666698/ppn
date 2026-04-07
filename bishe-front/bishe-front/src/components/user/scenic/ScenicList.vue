<template>
  <div class="scenic-page">
    <!-- 顶部导航（保持统一渐变风格） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">旅游景点</h2>
    </div>

    <!-- 搜索框（实时搜索，与其他列表一致） -->
    <div class="search-box">
      <el-input
          v-model="searchKey"
          placeholder="请输入景点名称/地址搜索"
          prefix-icon="el-icon-search"
          clearable
          @input="handleInputChange"
      />
    </div>

    <!-- 景点列表容器 -->
    <div class="scenic-container">
      <!-- 加载中状态 -->
      <div v-if="loading && scenicList.length === 0" class="loading">
        <div class="spinner"></div>
        <p>加载景点信息中...</p>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error">
        <p>{{ errorMsg }}</p>
        <button @click="fetchScenicList">重试</button>
      </div>

      <!-- 空状态 -->
      <div v-else-if="scenicList.length === 0 && !loading" class="empty-state">
        <img src="https://picsum.photos/120/120?text=暂无景点" alt="暂无数据" class="empty-img" />
        <p>未找到符合条件的景点</p>
        <button @click="resetSearch" class="reset-btn">清空搜索</button>
      </div>

      <!-- 景点列表 -->
      <div v-else class="scenic-list">
        <div
            v-for="scenic in scenicList"
            :key="scenic.spotId"
            class="scenic-card"
            @click="goToDetail(scenic.spotId)"
        >
          <!-- 景点图片 -->
          <div class="card-img">
            <img
                :src="`/file/`+scenic.coverImg || defaultImg"
                :alt="scenic.spotName"
                class="cover-img"
            />
            <span class="status-tag" v-if="scenic.status === 0">已关闭</span>
          </div>

          <!-- 景点信息 -->
          <div class="card-info">
            <h3 class="scenic-name">{{ scenic.spotName }}</h3>

            <p class="scenic-desc">{{ scenic.spotDesc || '暂无描述' }}</p>

            <!-- 地址信息 -->
            <p class="scenic-address">
              <i class="el-icon-location"></i>
              {{ scenic.address || '未知地址' }}
            </p>

            <!-- 门票价格+开放时间 -->
            <div class="info-row">
              <span class="ticket-price">
                {{ scenic.ticketPrice === 0 ? '免费' : '¥' + (scenic.ticketPrice || 0).toFixed(2) }}
              </span>
              <span class="open-time">
                <i class="el-icon-time"></i>
                {{ scenic.openTime || '暂无开放时间' }}
              </span>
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
          <span v-else>{{ noMore ? "没有更多景点" : "加载更多" }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { getScenicListService } from '@/api/scenic.js';

const router = useRouter();

// 状态管理（与其他列表页结构一致）
const scenicList = ref([]);
const searchKey = ref('');
const pageNum = ref(1);
const pageSize = ref(10);
const loading = ref(false);
const error = ref(false);
const errorMsg = ref('');
const noMore = ref(false);
const defaultImg = 'https://picsum.photos/120/90?text=景点'; // 默认图片

// 防抖定时器
let debounceTimer = null;

/**
 * 防抖函数：避免输入时频繁请求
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
  await fetchScenicList();
};

// 防抖处理后的搜索
const debouncedSearch = debounce(handleSearch);

// 输入变化触发搜索
const handleInputChange = () => {
  debouncedSearch();
};

// 获取景点列表数据
const fetchScenicList = async () => {
  if (noMore.value) return;

  loading.value = true;
  error.value = false;
  try {
    const res = await getScenicListService(pageNum.value, pageSize.value, searchKey.value);

    if (res.flag && res.data?.data) {
      const newData = res.data.data;
      // 首次加载或搜索时重置列表
      scenicList.value = pageNum.value === 1 ? newData : [...scenicList.value, ...newData];
      // 判断是否还有更多数据
      noMore.value = newData.length < pageSize.value;
      if (!noMore.value) pageNum.value++;
    } else {
      error.value = true;
      errorMsg.value = res.message || '加载景点失败，请重试';
    }
  } catch (err) {
    error.value = true;
    errorMsg.value = '网络异常，请稍后重试';
    console.error('景点列表请求错误：', err);
  } finally {
    loading.value = false;
  }
};

// 加载更多
const loadMore = () => {
  if (!loading.value && !noMore.value) {
    fetchScenicList();
  }
};

// 重置搜索
const resetSearch = () => {
  searchKey.value = '';
  handleSearch();
};

// 跳转到详情页
const goToDetail = (id) => {
  router.push({ name: 'ScenicDetail', params: { id } });
};

// 页面挂载时加载数据
onMounted(() => {
  fetchScenicList();
});

// 页面卸载清除定时器
onUnmounted(() => {
  if (debounceTimer) clearTimeout(debounceTimer);
});
</script>

<style scoped>
/* 基础样式保持与其他列表页一致 */
.scenic-page {
  background-color: #f5f7fa;
  min-height: 100vh;
  padding-bottom: 20px;
}

/* 顶部导航（复用统一样式） */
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

/* 搜索框（与其他列表统一） */
.search-box {
  padding: 10px 15px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-box .el-input {
  width: 100%;
}

/* 加载状态（复用统一样式） */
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

/* 景点列表容器 */
.scenic-container {
  padding: 0 15px;
}

.scenic-list {
  margin-top: 15px;
}

/* 景点卡片（与其他卡片风格统一） */
.scenic-card {
  display: flex;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 15px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.scenic-card:hover {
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

.scenic-card:hover .cover-img {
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

.scenic-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 5px 0;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.scenic-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 5px 0;
  display: -webkit-box;
  -webkit-line-clamp: 1; /* 景点描述只显示一行 */
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.scenic-address {
  font-size: 13px;
  color: #666;
  margin: 0 0 5px 0;
  display: flex;
  align-items: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.scenic-address .el-icon-location {
  font-size: 13px;
  margin-right: 4px;
  color: #ff7d00;
}

/* 门票价格+开放时间行 */
.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ticket-price {
  font-size: 16px;
  color: #f5222d;
  font-weight: bold;
  white-space: nowrap;
}

.open-time {
  font-size: 13px;
  color: #666;
  display: flex;
  align-items: center;
  white-space: nowrap;
}

.open-time .el-icon-time {
  font-size: 13px;
  margin-right: 4px;
  color: #1989fa;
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

  .scenic-name {
    font-size: 15px;
  }

  .scenic-desc, .open-time {
    font-size: 12px;
  }

  .ticket-price {
    font-size: 15px;
  }
}
</style>