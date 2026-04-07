<template>
  <div id="app">
    <router-view />
    <!-- 非登录/注册/管理员页显示底部导航 -->
    <div v-if="!isHiddenNav" class="bottom-nav">
      <router-link to="/home" class="nav-item" active-class="active">首页</router-link>
      <router-link to="/custom" class="nav-item" active-class="active">定制</router-link>
      <router-link to="/mine" class="nav-item" active-class="active">我的</router-link>
    </div>
  </div>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()

// 计算属性：判断是否需要隐藏底部导航（登录/注册/管理员页均隐藏）
const isHiddenNav = computed(() => {
  const hiddenRoutes = ['Login', 'Register', 'Admin','AdminFood','AdminSpecialty','AdminUser','AdminHotel',
  'AdminTravelRoute','AdminTag','AdminScenicSpot','HotelMerchant','HotelA','Order','AdminCustom','AdminHotelOrder'
  ,'AdminTravelOrder','HotelProfile','TravelMerchant','TravelMerchantList','TravelMerchantOrder'
  ,'AdminChat','AdminChatDetail','AdminCustomDetail'] // 需要隐藏导航的路由名称
  return hiddenRoutes.includes(route.name)
})
</script>

<style scoped>
.bottom-nav {
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 50px;
  border-top: 1px solid #eee;
  background: #fff;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 10;
}
.nav-item {
  text-decoration: none;
  color: #666;
  font-size: 14px;
}
.nav-item.active {
  color: #1989fa;
}
</style>