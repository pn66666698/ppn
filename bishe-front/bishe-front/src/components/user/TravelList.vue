<template>
  <div class="travel-page">
    <!-- 顶部导航（返回 + 标题） -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h1 class="page-title">旅游路线</h1>
    </div>

    <!-- 搜索框 -->
    <div class="search-box">
      <el-input
          v-model="searchKey"
          placeholder="请输入目的地/关键字"
          prefix-icon="el-icon-search"
          @keyup.enter="searchRoutes"
      />
    </div>

    <!-- 旅游路线列表 -->
    <div class="routes-container">
      <!-- 加载中 -->
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
        <p>加载旅游线路中...</p>
      </div>

      <!-- 加载错误 -->
      <div v-else-if="error" class="error">
        <p>{{ errorMsg }}</p>
        <button @click="fetchTravelRoutes">重试</button>
      </div>

      <!-- 路线列表 -->
      <div v-else>
        <div
            v-for="route in filteredRoutes"
            :key="route.routeId"
            class="route-card"
            @click="goToDetail(route.routeId)"
        >
          <!-- 封面图（后端有则用，无则显示默认图） -->
          <div class="card-img">
            <img
                :src="getImageUrl(route.coverImg)"
                alt="线路封面"
                @error="handleImageError"
            />
          </div>

          <!-- 路线信息 -->
          <div class="card-info">
            <h3 class="route-name">{{ route.routeName }}</h3>
            <p class="route-desc">{{ route.routeDesc }}</p>
            <div class="route-meta">
              <span class="duration">
                <el-icon><Clock /></el-icon>
                {{ route.duration }}
              </span>
              <span class="route-route">
                <el-icon><Location /></el-icon>
                {{ route.startPlace }} → {{ route.endPlace }}
              </span>
            </div>
            <div class="price">¥{{ route.price }}</div>
          </div>
        </div>

        <!-- 加载更多 -->
        <button
            @click="loadMore"
            :disabled="loading || noMore"
            class="load-more"
        >
          {{ noMore ? "没有更多线路" : "加载更多" }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Clock, Location } from "@element-plus/icons-vue";
import { queryTravelRoutePageService } from "@/api/travelRoute.js"; // 旅游路线API

const router = useRouter();

// 搜索关键词
const searchKey = ref("");
// 所有旅游路线（后端原始数据）
const allRoutes = ref([]);
// 分页与加载状态
const pageNum = ref(1);
const pageSize = ref(10);
const loading = ref(false);
const error = ref(false);
const errorMsg = ref("");
const noMore = ref(false);

// 获取图片URL
const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-travel.jpg';
  if (imgPath.startsWith('http')) return imgPath;
  return `/file/${imgPath}`;
};

// 图片加载失败处理
const handleImageError = (event) => {
  event.target.src = '/default-travel.jpg';
};

// 前端搜索过滤：匹配路线名、描述、出发地、目的地
const filteredRoutes = computed(() => {
  if (!searchKey.value) return allRoutes.value;
  const keyword = searchKey.value.toLowerCase();
  return allRoutes.value.filter((route) =>
      [route.routeName, route.routeDesc, route.startPlace, route.endPlace].some(
          (field) => field && field.toLowerCase().includes(keyword)
      )
  );
});

// 获取旅游线路（仅查 status=1 上架路线）
const fetchTravelRoutes = async () => {
  if (noMore.value) return;

  loading.value = true;
  error.value = false;
  try {
    const res = await queryTravelRoutePageService({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: 1, // 筛选"上架"路线
    });

    if (res.flag && res.data?.data) {
      const newRoutes = res.data.data;
      // 如果是第一页，直接替换；否则追加
      if (pageNum.value === 1) {
        allRoutes.value = newRoutes;
      } else {
        allRoutes.value = [...allRoutes.value, ...newRoutes];
      }
      // 判断是否还有下一页
      noMore.value = newRoutes.length < pageSize.value;
      if (!noMore.value) pageNum.value++;
    } else {
      error.value = true;
      errorMsg.value = res.message || "加载旅游线路失败，请重试";
    }
  } catch (err) {
    error.value = true;
    errorMsg.value = "网络异常，请稍后重试";
    console.error("旅游线路查询错误：", err);
  } finally {
    loading.value = false;
  }
};

// 搜索触发（前端过滤，若需后端搜索可扩展）
const searchRoutes = () => {
  console.log("搜索关键词：", searchKey.value);
  // 重置分页并重新请求
  allRoutes.value = [];
  pageNum.value = 1;
  noMore.value = false;
  fetchTravelRoutes();
};

// 跳转到详情页面
const goToDetail = (routeId) => {
  router.push(`/home/travel/detail/${routeId}`);
};

// 加载更多
const loadMore = () => {
  fetchTravelRoutes();
};

// 页面挂载时加载首屏数据
onMounted(() => {
  fetchTravelRoutes();
});
</script>

<style scoped>
.travel-page {
  padding-bottom: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 44px);
}

/* 顶部导航 */
.top-nav {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  background: linear-gradient(90deg, #4cd964, #5ac8fa);
  color: #fff;
}

.back-btn {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  margin-right: 10px;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
}

/* 搜索框 */
.search-box {
  padding: 10px 15px;
}

.search-box .el-input {
  width: 100%;
}

/* 加载中 */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 0;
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

/* 错误提示 */
.error {
  text-align: center;
  padding: 20px;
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
  transition: background-color 0.2s;
}

.error button:hover {
  background: #0070cc;
}

/* 路线卡片 */
.route-card {
  display: flex;
  margin: 0 15px 15px 15px;
  background-color: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
}

.route-card:active {
  transform: scale(0.98);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12);
}

.route-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-img {
  width: 120px;
  height: 120px;
  overflow: hidden;
  flex-shrink: 0;
}

.card-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-info {
  padding: 12px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-width: 0;
}

.route-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.route-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.route-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.duration, .route-route {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.duration .el-icon, .route-route .el-icon {
  font-size: 12px;
}

.price {
  font-size: 18px;
  color: #f5222d;
  font-weight: 600;
}

/* 加载更多按钮 */
.load-more {
  display: block;
  margin: 20px auto;
  padding: 10px 24px;
  background: #fff;
  color: #1989fa;
  border: 1px solid #1989fa;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 14px;
}

.load-more:hover {
  background: #e6f7ff;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(24, 144, 255, 0.2);
}

.load-more:disabled {
  background: #f5f5f5;
  color: #ccc;
  border-color: #eee;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-state .el-icon {
  font-size: 64px;
  margin-bottom: 16px;
  color: #c0c4cc;
}

.empty-text {
  font-size: 16px;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  margin-bottom: 20px;
}

/* 移动端适配 */
@media (max-width: 480px) {
  .travel-page {
    padding-bottom: 10px;
  }

  .top-nav {
    padding: 8px 12px;
  }

  .page-title {
    font-size: 16px;
  }

  .search-box {
    padding: 8px 12px;
  }

  .route-card {
    margin: 0 12px 12px 12px;
    flex-direction: column;
  }

  .card-img {
    width: 100%;
    height: 160px;
  }

  .card-info {
    padding: 10px;
  }

  .route-name {
    font-size: 15px;
  }

  .route-desc {
    font-size: 13px;
  }

  .price {
    font-size: 16px;
  }

  .load-more {
    margin: 15px auto;
    padding: 8px 20px;
    font-size: 13px;
  }
}
</style>