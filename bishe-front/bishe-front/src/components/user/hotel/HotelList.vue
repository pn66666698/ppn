<template>
  <div class="hotel-page">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
    </div>

    <!-- 搜索框 -->
    <div class="search-box">
      <el-input
          v-model="searchKey"
          placeholder="请输入酒店名称/地址"
          prefix-icon="el-icon-search"
          @keyup.enter="searchHotels"
          clearable
      />
    </div>

    <!-- 酒店列表容器 -->
    <div class="hotels-container">
      <!-- 加载中状态 -->
      <div v-if="loading && allHotels.length === 0" class="loading">
        <div class="spinner"></div>
        <p>加载酒店信息中...</p>
      </div>

      <!-- 加载错误状态 -->
      <div v-else-if="error" class="error">
        <p>{{ errorMsg }}</p>
        <button @click="fetchHotels">重试</button>
      </div>

      <!-- 空状态（无搜索结果） -->
      <div v-else-if="filteredHotels.length === 0 && !loading" class="empty">
        <img src="https://via.placeholder.com/120x120?text=暂无数据" alt="无数据" class="empty-img" />
        <p>未找到符合条件的酒店</p>
        <button @click="resetSearch">清空搜索</button>
      </div>

      <!-- 酒店列表 -->
      <div v-else>
        <div
            v-for="hotel in filteredHotels"
            :key="hotel.hotelId"
            class="hotel-card"
            @click="goToDetail(hotel.hotelId)"
        >
          <!-- 酒店封面图 -->
          <div class="card-img">
            <img
                :src="`/file/`+hotel.coverImg"
                alt="酒店封面"
                v-if="hotel.coverImg"
                class="cover-img"
            />
          </div>

          <!-- 酒店信息 -->
          <div class="card-info">
            <!-- 酒店名称和星级 -->
            <div class="hotel-header">
              <h3 class="hotel-name">{{ hotel.hotelName }}</h3>
              <div class="star-level" v-if="hotel.starLevel > 0">
                <i
                    class="el-icon-star"
                    v-for="n in hotel.starLevel"
                    :key="n"
                    style="color: #FFD700; margin-right: 2px"
                ></i>
              </div>
            </div>

            <!-- 酒店地址 -->
            <p class="hotel-address">
              <i class="el-icon-location" style="color: #666; margin-right: 4px"></i>
              {{ hotel.address }}
            </p>

            <!-- 联系电话 -->
            <p class="hotel-phone">
              <i class="el-icon-phone" style="color: #666; margin-right: 4px"></i>
              {{ hotel.phone }}
            </p>

            <!-- 价格信息 -->
            <div class="price-info">
              <span class="current-price">¥{{ hotel.price.toFixed(2) }}</span>
              <span class="price-desc">起/晚</span>
            </div>
          </div>
        </div>

        <!-- 加载更多按钮 -->
        <button
            @click="loadMore"
            :disabled="loading || noMore"
            class="load-more"
            v-if="filteredHotels.length > 0"
        >
          <span v-if="loading">加载中...</span>
          <span v-else>{{ noMore ? "没有更多酒店" : "加载更多" }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import { queryHotelByPageService } from "@/api/hotel.js"; // 导入酒店API

// 路由实例
const router = useRouter();

// 状态管理
const searchKey = ref(""); // 搜索关键词
const allHotels = ref([]); // 所有酒店数据
const pageNum = ref(1); // 当前页码
const pageSize = ref(10); // 每页条数
const loading = ref(false); // 加载状态
const error = ref(false); // 错误状态
const errorMsg = ref(""); // 错误信息
const noMore = ref(false); // 是否无更多数据

// 前端搜索过滤：匹配酒店名称和地址
const filteredHotels = computed(() => {
  if (!searchKey.value.trim()) return allHotels.value;

  const key = searchKey.value.trim().toLowerCase();
  return allHotels.value.filter(hotel =>
      (hotel.hotelName && hotel.hotelName.toLowerCase().includes(key)) ||
      (hotel.address && hotel.address.toLowerCase().includes(key))
  );
});

// 获取酒店列表数据
const fetchHotels = async () => {
  if (noMore.value || loading.value) return;

  loading.value = true;
  error.value = false;
  try {
    // 确保分页参数正确传递给后端
    const res = await queryHotelByPageService(pageNum.value, pageSize.value, searchKey.value);

    if (res.flag && res.data?.data) {
      const newHotels = res.data.data;
      allHotels.value = [...allHotels.value, ...newHotels];

      // 优化：直接通过当前页返回的数量判断是否还有更多
      // 若当前页返回数量 < 每页条数 → 无更多；否则还有更多
      noMore.value = newHotels.length < pageSize.value;

      // 只有“还有更多”时，才递增页码
      if (!noMore.value) {
        pageNum.value++;
      }

      // 调试日志：方便排查分页逻辑
      console.log(`第${pageNum.value - 1}页加载完成，返回数据量${newHotels.length}，是否还有更多：${!noMore.value}`);
    } else {
      error.value = true;
      errorMsg.value = res.message || "加载酒店信息失败，请重试";
    }
  } catch (err) {
    error.value = true;
    errorMsg.value = "网络异常，请检查网络后重试";
    console.error("酒店数据请求失败：", err);
  } finally {
    loading.value = false;
  }
};

// 搜索酒店（重置分页）
const searchHotels = () => {
  if (loading.value) return;

  // 重置所有分页状态
  allHotels.value = [];
  pageNum.value = 1;
  noMore.value = false; // 重置为“有更多数据”
  fetchHotels();
};

// 重置搜索
const resetSearch = () => {
  searchKey.value = "";
  allHotels.value = [];
  pageNum.value = 1;
  noMore.value = false;
  fetchHotels();
};

// 加载更多
const loadMore = () => {
  fetchHotels();
};

// 跳转到酒店详情页
const goToDetail = (hotelId) => {
  router.push({ name: "HotelDetail", params: { id: hotelId } });
};

// 页面挂载时加载初始数据
onMounted(() => {
  fetchHotels();
});
</script>

<style scoped>
.hotel-page {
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

/* 搜索框 */
.search-box {
  padding: 10px 15px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.search-box .el-input {
  width: 100%;
}

/* 加载中样式 */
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

/* 错误提示 */
.error {
  text-align: center;
  padding: 40px 20px;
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
  transition: background 0.2s;
}

.error button:hover {
  background: #096dd9;
}

/* 空状态 */
.empty {
  text-align: center;
  padding: 40px 20px;
}

.empty-img {
  width: 120px;
  height: 120px;
  margin-bottom: 15px;
  opacity: 0.6;
}

.empty p {
  color: #666;
  margin-bottom: 15px;
}

.empty button {
  padding: 6px 12px;
  background: #f5f5f5;
  color: #666;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

/* 酒店卡片 */
.hotel-card {
  display: flex;
  margin: 0 15px 15px;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.hotel-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.card-img {
  width: 120px;
  height: 140px;
  flex-shrink: 0;
  overflow: hidden;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.hotel-card:hover .cover-img {
  transform: scale(1.05);
}

.card-info {
  padding: 12px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

/* 酒店名称和星级 */
.hotel-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 5px;
}

.hotel-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.star-level {
  display: flex;
  align-items: center;
  font-size: 12px;
}

/* 酒店地址 */
.hotel-address {
  font-size: 13px;
  color: #666;
  margin: 5px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

/* 联系电话 */
.hotel-phone {
  font-size: 13px;
  color: #666;
  margin: 5px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 价格信息 */
.price-info {
  display: flex;
  align-items: baseline;
  margin-top: 5px;
}

.current-price {
  font-size: 16px;
  color: #f5222d;
  font-weight: bold;
}

.price-desc {
  font-size: 12px;
  color: #999;
  margin-left: 5px;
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
  font-size: 14px;
}

.load-more:hover:not(:disabled) {
  background: #e6f7ff;
}

.load-more:disabled {
  background: #f5f5f5;
  color: #ccc;
  border-color: #eee;
  cursor: not-allowed;
}

/* 适配小屏幕 */
@media (max-width: 375px) {
  .card-img {
    width: 100px;
    height: 120px;
  }

  .hotel-name {
    font-size: 15px;
  }

  .hotel-address, .hotel-phone {
    font-size: 12px;
  }
}
</style>