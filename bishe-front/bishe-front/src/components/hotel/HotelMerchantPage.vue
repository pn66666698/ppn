<template>
  <el-container class="merchant-container">
    <!-- 侧边栏导航 -->
    <el-aside width="220px" class="merchant-sidebar">
      <div class="merchant-logo">
        <el-icon class="logo-icon"><Home /></el-icon>
        <span class="logo-text">酒店商家后台</span>
      </div>

      <el-menu
          default-active="hotel"
          class="merchant-menu"
          router
          mode="vertical"
          background-color="#0f172a"
          text-color="#e2e8f0"
          active-text-color="#fff"
          :collapse-transition="false"
      >
        <!-- 酒店管理 -->
        <el-menu-item index="/hotelMerchant/hotel">
          <el-icon><Building /></el-icon>
          <span>酒店管理</span>
        </el-menu-item>

        <!-- 酒店订单管理 -->
        <el-menu-item index="/hotelMerchant/order">
          <el-icon><Ticket /></el-icon>
          <span>订单管理</span>
        </el-menu-item>


      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="merchant-header">
        <div class="header-right">
          <el-dropdown>
            <span class="merchant-user">
              <el-icon><UserFilled /></el-icon>
              <span>{{userInfoStore.info.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区域 -->
      <el-main class="merchant-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import {
  HomeFilled as Home,Box as  Building, Ticket, House, Star,
  UserFilled
} from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useTokenStore } from '@/stores/TokenStore.js'


const router = useRouter()
const tokenStore = useTokenStore()
import {useUserInfoStore} from "@/stores/UserInfoStore.js";
const userInfoStore = useUserInfoStore()
// 退出登录
const handleLogout = () => {
  tokenStore.removeToken()
  router.push('/login')
  ElMessage.success('退出登录成功')
}


</script>

<style scoped>
.merchant-container {
  height: 100vh;
  overflow: hidden;
}

/* 侧边栏样式 */
.merchant-sidebar {
  background-color: #0f172a;
  color: #fff;
  border-right: 1px solid #1e293b;
}

.merchant-logo {
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 60px;
  border-bottom: 1px solid #1e293b;
}

.logo-icon {
  font-size: 22px;
  margin-right: 10px;
  color: #38bdf8;
}

.logo-text {
  font-size: 16px;
  font-weight: 500;
}

.merchant-menu {
  margin-top: 10px;
}

/* 顶部导航 */
.merchant-header {
  background-color: #fff;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 0 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.merchant-user {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.merchant-user:hover {
  background-color: #f1f5f9;
}

.merchant-user .el-icon {
  margin-right: 5px;
  font-size: 18px;
}

/* 主内容区 */
.merchant-main {
  padding: 20px;
  background-color: #f8fafc;
  overflow-y: auto;
}
</style>