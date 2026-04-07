<template>
  <div class="mine-page">
    <!-- 顶部用户信息栏 -->
    <div class="user-header">
      <img
          :src="`/file/`+userInfo.info.avatar || defaultAvatar"
          alt="用户头像"
          class="user-avatar"
      />
      <div class="user-meta">
        <h3 class="user-name">{{ userInfo.info.username || '清风落叶' }}</h3>
        <p class="user-phone">{{ userInfo.info.phone || '13111113333' }}</p>
      </div>
      <el-button type="text" @click="goToSetting" class="setting-btn">
        <el-icon><Setting /></el-icon>
      </el-button>
    </div>

    <!-- 订单模块 -->
    <div class="module-section">
      <h4 class="section-title">我的订单</h4>
      <div class="order-grid">
        <!-- 酒店订单分类 -->
        <div class="order-category" @click="goToHotelOrder('pending')">
          <el-icon class="order-icon"><Wallet /></el-icon>
          <p>酒店待支付</p>
        </div>
        <div class="order-category" @click="goToHotelOrder('paid')">
          <el-icon class="order-icon"><Ticket /></el-icon>
          <p>酒店待出行</p>
        </div>
        <div class="order-category" @click="goToHotelOrder('all')">
          <el-icon class="order-icon"><Document /></el-icon>
          <p>酒店全部订单</p>
        </div>
        <!-- 旅游订单分类 -->
        <div class="order-category" @click="goToTravelOrder('pending')">
          <el-icon class="order-icon"><Wallet /></el-icon>
          <p>旅游待支付</p>
        </div>
        <div class="order-category" @click="goToTravelOrder('paid')">
          <el-icon class="order-icon"><Ticket /></el-icon>
          <p>旅游待出行</p>
        </div>
        <div class="order-category" @click="goToTravelOrder('all')">
          <el-icon class="order-icon"><Document /></el-icon>
          <p>旅游全部订单</p>
        </div>
      </div>
    </div>

    <!-- 服务模块 -->
    <div class="module-section">
      <h4 class="section-title">我的服务</h4>
      <div class="service-grid">
        <div class="service-item" @click="goToCustom">
          <el-icon class="service-icon"><Star /></el-icon>
          <p>我的定制</p>
        </div>
        <div class="service-item" @click="goToContact">
          <el-icon class="service-icon"><Message /></el-icon>
          <p>联系客服</p>
        </div>
        <div class="service-item" @click="goToFeedback">
          <el-icon class="service-icon"><ChatDotRound /></el-icon>
          <p>意见反馈</p>
        </div>
      </div>
    </div>

    <!-- 路由出口，用于显示子页面 -->
    <router-view></router-view>

    <!-- 退出登录按钮 -->
    <el-button type="primary" @click="handleLogout" class="logout-btn">
      退出登录
    </el-button>

    <!-- 客服选择弹窗 -->
    <el-dialog
        v-model="showAdminDialog"
        title="选择客服"
        width="80%"
        max-width="400px"
        :before-close="handleDialogClose"
    >
      <!-- 加载状态 -->
      <el-skeleton v-if="loadingAdmin" :rows="3" animated class="skeleton-admin" />

      <!-- 无客服提示 -->
      <div v-else-if="adminList.length === 0" class="no-admin">
        <el-icon class="no-admin-icon"><User /></el-icon>
        <p class="no-admin-text">暂无在线客服，可稍后尝试</p>
      </div>

      <!-- 客服列表 -->
      <el-list v-else class="admin-list" border>
        <el-list-item
            v-for="admin in adminList"
            :key="admin.userId"
            class="admin-item"
            @click="selectAdmin(admin)"
        >
          <el-avatar slot="avatar" :src="`/file/${admin.avatar || ''}` || defaultAvatar">
            {{ admin.nickname?.charAt(0) || '客' }}
          </el-avatar>
          <div class="admin-info">
            <h5 class="admin-name">{{ admin.nickname || `客服${admin.userId}` }}</h5>
            <p class="admin-id">客服ID：{{ admin.userId }}</p>
          </div>
        </el-list-item>
      </el-list>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElIcon, ElDialog, ElSkeleton, ElAlert as ElList, ElAffix as ElListItem, ElAvatar, ElTag } from 'element-plus';
import { Setting, Wallet, Ticket, Document, Star, Message, ChatDotRound, User } from '@element-plus/icons-vue';
// 导入Pinia Store
import { useTokenStore } from '@/stores/TokenStore';
import { useUserInfoStore } from '@/stores/UserInfoStore';
// 导入客服列表接口
import { getAllAdminService } from '@/api/user.js'; // 确保此路径与你封装的接口路径一致

const router = useRouter();
const tokenStore = useTokenStore();
const userInfoStore = useUserInfoStore();
const defaultAvatar = 'https://via.placeholder.com/40?text=客';

// 模拟用户信息（实际从store或接口获取）
const userInfo = useUserInfoStore();

// 客服选择弹窗相关响应式数据
const showAdminDialog = ref(false); // 弹窗显示状态
const loadingAdmin = ref(false);    // 客服列表加载状态
const adminList = ref([]);         // 客服列表数据

// 跳转到设置页
const goToSetting = () => {
  router.push('/user/profile'); // 可替换为实际设置页路径
};

// 酒店订单跳转
const goToHotelOrder = (status) => {
  switch (status) {
    case 'pending':
      router.push('/orderToPay');
      break;
    case 'paid':
      router.push('/orderPaid');
      break;
    case 'all':
      router.push('/orderAll');
      break;
    default:
      router.push('/orderAll');
  }
};

// 旅游订单跳转
const goToTravelOrder = (status) => {
  switch (status) {
    case 'pending':
      router.push('/travelToPay');
      break;
    case 'paid':
      router.push('/travelPaid');
      break;
    case 'all':
      router.push('/travelAll');
      break;
    default:
      router.push('/travelAll');
  }
};

// 跳转到定制页
const goToCustom = () => {
  router.push('/custom');
};

// 核心：联系客服（获取客服列表+显示弹窗）
const goToContact = async () => {
  loadingAdmin.value = true;
  try {
    // 调用接口获取所有客服（管理员）列表
    const res = await getAllAdminService();
    // 假设接口返回格式：{ code:200, data: [{userId:1, nickname:'客服1', avatar:'xxx'}, ...] }
    if (res.code === 200 && res.data) {
      adminList.value = res.data;
      showAdminDialog.value = true; // 显示客服选择弹窗
    } else {
      ElMessage.error('获取客服列表失败，请稍后重试');
    }
  } catch (error) {
    console.error('获取客服列表异常：', error);
    ElMessage.error('网络异常，无法获取客服列表');
  } finally {
    loadingAdmin.value = false; // 关闭加载状态
  }
};

// 选择客服：跳转至聊天页面
const selectAdmin = (admin) => {
  if (!admin?.userId) {
    ElMessage.warning('客服信息异常，请重新选择');
    return;
  }
  showAdminDialog.value = false; // 关闭弹窗
  // 跳转到聊天页面，并携带客服ID（toUserId）作为路由参数
  router.push({
    path: '/user/chat', // 之前写的聊天页面路径
    query: {
      toUserId: admin.userId.toString() // 传递客服ID给聊天页面
    }
  });
};

// 关闭客服弹窗时清空列表（可选，避免缓存旧数据）
const handleDialogClose = (done) => {
  adminList.value = []; // 清空列表（可选，根据需求保留）
  done(); // 关键：调用 done() 触发弹窗关闭
};

// 跳转到意见反馈
const goToFeedback = () => {
  ElMessage.info('功能待完善'); // 可替换为实际反馈页跳转：router.push('/feedback')
};

// 退出登录
const handleLogout = () => {
  tokenStore.removeToken();
  userInfoStore.removeInfo();
  ElMessage.success('退出登录成功');
  router.push('/');
};

// 未登录拦截
if (!tokenStore.token) {
  ElMessage.warning('请先登录');
  router.push('/login');
}
</script>

<style scoped>
.mine-page {
  min-height: 100vh;
  background-color: #f7f8fa;
  padding: 15px;
  box-sizing: border-box;
  position: relative;
}

/* 用户信息栏 */
.user-header {
  display: flex;
  align-items: center;
  padding: 15px;
  background: linear-gradient(135deg, #25c481, #25a581);
  border-radius: 12px;
  color: #fff;
  margin-bottom: 15px;
}

.user-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 12px;
}

.user-meta {
  flex: 1;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 4px;
}

.user-phone {
  font-size: 14px;
  opacity: 0.9;
  margin: 0 0 8px;
}

.setting-btn {
  color: #fff !important;
}

/* 模块通用样式 */
.module-section {
  background-color: #fff;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

/* 订单网格 & 服务网格 */
.order-grid, .service-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.order-category, .service-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10px 0;
  border-radius: 6px;
  background-color: #f7f8fa;
  cursor: pointer;
  transition: all 0.3s;
}

.order-category:hover, .service-item:hover {
  background-color: #e6f7ef;
}

.order-icon, .service-icon {
  font-size: 22px;
  margin-bottom: 6px;
  color: #25c481;
}

.order-category p, .service-item p {
  font-size: 12px;
  color: #666;
  margin: 0;
}

/* 退出登录按钮 */
.logout-btn {
  width: 100%;
  background-color: #f56c6c;
  border-color: #f56c6c;
  margin-top: 10px;
}

/* 客服选择弹窗样式 */
.skeleton-admin {
  margin: 10px 0;
}

.no-admin {
  text-align: center;
  padding: 30px 0;
  color: #999;
}

.no-admin-icon {
  font-size: 40px;
  margin-bottom: 10px;
}

.admin-list {
  max-height: 300px;
  overflow-y: auto;
}

.admin-item {
  cursor: pointer;
  transition: background-color 0.2s;
}

.admin-item:hover {
  background-color: #f7f8fa;
}

.admin-info {
  margin-left: 10px;
}

.admin-name {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 2px;
}

.admin-id {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.online-tag {
  margin-left: auto;
}
</style>