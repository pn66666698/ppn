<template>
  <el-container class="admin-container">
    <!-- 侧边栏导航 -->
    <el-aside width="220px" class="admin-sidebar">
      <div class="admin-logo">
        <el-icon class="logo-icon"><Management /></el-icon>
        <span class="logo-text">系统管理后台</span>
      </div>

      <el-menu
          default-active="user"
          class="admin-menu"
          router
          mode="vertical"
          background-color="#0f172a"
          text-color="#e2e8f0"
          active-text-color="#fff"
          :collapse-transition="false"
      >
        <!-- 用户管理 -->
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <!-- 用户定制管理 -->
        <el-menu-item index="/admin/view">
          <el-icon><Document /></el-icon>
          <span>视图信息</span>
        </el-menu-item>
        <!-- 订单管理 -->
        <el-menu-item index="/admin/hotelOrder">
          <el-icon><ShoppingCart /></el-icon>
          <span>酒店订单管理</span>
        </el-menu-item>

        <!-- 订单管理 -->
        <el-menu-item index="/admin/travelOrder">
          <el-icon><ShoppingCart /></el-icon>
          <span>旅游订单管理</span>
        </el-menu-item>
        <!-- 酒店管理 -->
        <el-menu-item index="/admin/hotel">
          <el-icon><Home /></el-icon>
          <span>酒店管理</span>
        </el-menu-item>

        <!-- 特产管理 -->
        <el-menu-item index="/admin/specialty">
          <el-icon><Box /></el-icon>
          <span>特产管理</span>
        </el-menu-item>

        <!-- 美食管理 -->
        <el-menu-item index="/admin/food">
          <el-icon><TakeawayBox /></el-icon>
          <span>美食管理</span>
        </el-menu-item>

        <!-- 旅游管理 -->
        <el-menu-item index="/admin/travel">
          <el-icon><Map /></el-icon>
          <span>旅游管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/tag">
          <el-icon><CollectionTag /></el-icon>
          <span>标签管理</span>
        </el-menu-item>

        <el-menu-item index="/admin/spot">
          <el-icon><Sunrise /></el-icon>
          <span>景点管理</span>
        </el-menu-item>

        <!-- 用户定制管理 -->
        <el-menu-item index="/admin/custom">
          <el-icon><Document /></el-icon>
          <span>定制管理</span>
        </el-menu-item>

        <!-- 用户定制管理 -->
        <el-menu-item index="/admin/chat">
          <el-icon><Document /></el-icon>
          <span>客服信息</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="admin-header">
        <div class="header-right">
          <el-dropdown>
            <span class="admin-user">
              <el-icon><UserFilled /></el-icon>
              <span>{{userInfoStore.info.username}}</span>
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
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import {
  Management, User, ShoppingCart, HomeFilled as Home, Box,
  TakeawayBox, MapLocation as Map, Document, UserFilled, CollectionTag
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
.admin-container {
  height: 100vh;
  overflow: hidden;
}

/* 侧边栏样式 */
.admin-sidebar {
  background-color: #0f172a;
  color: #fff;
  border-right: 1px solid #1e293b;
}

.admin-logo {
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

.admin-menu {
  margin-top: 10px;
}

/* 顶部导航 */
.admin-header {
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

.admin-user {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.admin-user:hover {
  background-color: #f1f5f9;
}

.admin-user .el-icon {
  margin-right: 5px;
  font-size: 18px;
}

/* 主内容区 */
.admin-main {
  padding: 20px;
  background-color: #f8fafc;
  overflow-y: auto;
}
</style>