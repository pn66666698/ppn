<template>
  <div class="specialty-page">
    <!-- 顶部导航（保持原风格） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">地方特产</h2>
    </div>

    <!-- 搜索框：移除enter事件，依赖输入变化触发搜索 -->
    <div class="search-box">
      <el-input
          v-model="searchKey"
          placeholder="请输入特产名称/产地搜索"
          prefix-icon="el-icon-search"
          clearable
          @input="handleInputChange"
      />
    </div>

    <!-- 特产列表容器（保持原结构） -->
    <div class="specialty-container">
      <!-- 加载中 -->
      <div v-if="loading && specialtyList.length === 0" class="loading">
        <div class="spinner"></div>
        <p>加载特产信息中...</p>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="error">
        <p>{{ errorMsg }}</p>
        <button @click="fetchSpecialtyList">重试</button>
      </div>

      <!-- 空状态 -->
      <div v-else-if="specialtyList.length === 0 && !loading" class="empty-state">
        <img src="https://picsum.photos/120/120?text=暂无特产" alt="暂无数据" class="empty-img" />
        <p>未找到符合条件的特产</p>
        <button @click="resetSearch">清空搜索</button>
      </div>

      <!-- 特产列表 -->
      <div v-else class="specialty-list">
        <div
            v-for="specialty in specialtyList"
            :key="specialty.specialtyId"
            class="specialty-card"
            @click="goToDetail(specialty.specialtyId)"
        >
          <div class="card-img">
            <img
                :src="`/file/`+specialty.coverImg || defaultImg"
                :alt="specialty.specialtyName"
                class="cover-img"
            />
            <span class="status-tag" v-if="specialty.status === 0">已下架</span>
          </div>
          <div class="card-info">
            <h3 class="specialty-name">{{ specialty.specialtyName }}</h3>
            <p class="specialty-location">
              <i class="el-icon-location"></i>
              {{ specialty.address || '未知产地' }}
            </p>
            <p class="specialty-desc">
              {{ specialty.specialtyDesc || '暂无描述' }}
            </p>
            <div class="price">¥{{ (specialty.price || 0).toFixed(2) }}</div>
          </div>
        </div>

        <!-- 加载更多 -->
        <button
            @click="loadMore"
            :disabled="loading || noMore"
            class="load-more"
        >
          <span v-if="loading">加载中...</span>
          <span v-else>{{ noMore ? "没有更多特产" : "加载更多" }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { getSpecialtyListService } from '@/api/specialty.js';

const router = useRouter();

// 状态管理（保持原结构）
const specialtyList = ref([]);
const searchKey = ref('');
const pageNum = ref(1);
const pageSize = ref(10);
const loading = ref(false);
const error = ref(false);
const errorMsg = ref('');
const noMore = ref(false);
const defaultImg = 'https://picsum.photos/120/90?text=特产';

// 防抖定时器：避免输入时频繁发请求（核心优化点）
let debounceTimer = null;

/**
 * 防抖函数：延迟300ms触发搜索，输入停顿后再请求
 * @param {Function} fn - 要执行的搜索函数
 * @param {Number} delay - 延迟时间（ms）
 * @returns 防抖后的函数
 */
const debounce = (fn, delay = 300) => {
  return (...args) => {
    // 清除之前的定时器，避免重复触发
    if (debounceTimer) clearTimeout(debounceTimer);
    // 新定时器：延迟后执行搜索
    debounceTimer = setTimeout(() => {
      fn.apply(this, args);
    }, delay);
  };
};

// 核心搜索逻辑（复用原逻辑，仅触发方式改变）
const handleSearch = async () => {
  // 重置分页：搜索时从第1页开始
  pageNum.value = 1;
  noMore.value = false;
  // 调用数据请求
  await fetchSpecialtyList();
};

// 防抖后的搜索函数（输入变化时调用）
const debouncedSearch = debounce(handleSearch);

// 输入变化触发：调用防抖搜索（实时搜索核心）
const handleInputChange = () => {
  // 输入为空时，也触发搜索（加载默认数据）
  debouncedSearch();
};

// 数据请求函数（保持原逻辑）
const fetchSpecialtyList = async () => {
  if (noMore.value) return;

  loading.value = true;
  error.value = false;
  try {
    const res = await getSpecialtyListService(pageNum.value, pageSize.value, searchKey.value);

    if (res.flag && res.data?.data) {
      const newData = res.data.data;
      // 搜索时重置列表，加载更多时追加列表
      specialtyList.value = pageNum.value === 1 ? newData : [...specialtyList.value, ...newData];
      noMore.value = newData.length < pageSize.value;
      if (!noMore.value) pageNum.value++;
    } else {
      error.value = true;
      errorMsg.value = res.message || '加载特产失败，请重试';
    }
  } catch (err) {
    error.value = true;
    errorMsg.value = '网络异常，请稍后重试';
    console.error('特产列表请求错误：', err);
  } finally {
    loading.value = false;
  }
};

// 加载更多（保持原逻辑）
const loadMore = () => {
  if (!loading.value && !noMore.value) {
    fetchSpecialtyList();
  }
};

// 重置搜索（保持原逻辑）
const resetSearch = () => {
  searchKey.value = '';
  // 清空时直接触发搜索（无需防抖）
  handleSearch();
};

// 跳转到详情页（保持原逻辑）
const goToDetail = (id) => {
  router.push({ name: 'SpecialtyDetail', params: { id } });
};

// 页面挂载时加载初始数据
onMounted(() => {
  fetchSpecialtyList();
});

// 页面卸载时清除定时器：避免内存泄漏
onUnmounted(() => {
  if (debounceTimer) clearTimeout(debounceTimer);
});
</script>

<style scoped>
/* 样式完全保持原风格，无修改 */
.specialty-page {
  background-color: #f5f7fa;
  min-height: 100vh;
  padding-bottom: 20px;
}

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
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
  flex: 1;
  text-align: center;
}

.search-box {
  padding: 10px 15px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-box .el-input {
  width: 100%;
}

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

.specialty-container {
  padding: 0 15px;
}

.specialty-list {
  margin-top: 15px;
}

.specialty-card {
  display: flex;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 15px;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.specialty-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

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

.specialty-card:hover .cover-img {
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

.card-info {
  flex: 1;
  padding: 10px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

.specialty-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 5px 0;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.specialty-location {
  font-size: 13px;
  color: #666;
  margin: 0 0 5px 0;
  display: flex;
  align-items: center;
}

.specialty-location .el-icon-location {
  font-size: 13px;
  margin-right: 4px;
  color: #ff7d00;
}

.specialty-desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 5px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  flex: 1;
}

.price {
  font-size: 16px;
  color: #f5222d;
  font-weight: bold;
}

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

@media (max-width: 375px) {
  .card-img {
    width: 100px;
    height: 80px;
  }

  .specialty-name {
    font-size: 15px;
  }

  .specialty-desc {
    font-size: 12px;
  }
}
</style>