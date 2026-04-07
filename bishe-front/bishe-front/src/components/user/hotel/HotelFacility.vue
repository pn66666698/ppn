<template>
  <div class="facility-page">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <i class="el-icon-back"></i>
      </button>
      <h2 class="page-title">酒店设施</h2>
    </div>

    <!-- 设施列表 -->
    <div class="facility-list">
      <div
          v-for="(facility, idx) in facilities"
          :key="idx"
          class="facility-item"
      >
        <img :src="`/file/`+ facility.facilityImg" class="facility-img" alt="设施图" />
        <h3>{{ facility.name }}</h3>
        <p>{{ facility.desc }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
// 假设的API：需替换为实际封装的后端接口
import { getHotelFacilityService } from '@/api/hotel.js';

const route = useRoute();
const hotelId = route.params.id; // 接收酒店ID

const facilities = ref([]); // 设施列表

// 页面挂载时请求设施数据
onMounted(async () => {
  try {
    const res = await getHotelFacilityService(hotelId);
    facilities.value = res.data || [];
  } catch (err) {
    console.error('获取酒店设施失败：', err);
  }
});
</script>

<style scoped>
.facility-page {
  padding: 15px;
  background-color: #fff;
}
.facility-item {
  margin-bottom: 20px;
}
.facility-img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
  margin-bottom: 10px;
}
</style>