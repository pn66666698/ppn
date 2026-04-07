<template>
  <div class="admin-chat-container">
    <!-- 页面头部：标题 + 搜索 -->
    <div class="chat-header">
      <h2>客服消息管理</h2>

    </div>

    <!-- 聊天用户列表 -->
    <div class="chat-user-list">
      <!-- 加载状态 -->
      <el-skeleton v-if="loading" :rows="8" animated class="skeleton" />

      <!-- 空状态 -->
      <div v-else-if="filteredUserList.length === 0" class="empty-list">
        <el-icon class="empty-icon"><User /></el-icon>
        <p>暂无用户聊天记录</p>
      </div>

      <!-- 用户列表 -->
      <el-card
          v-else
          shadow="hover"
          class="user-card"
          v-for="user in filteredUserList"
          :key="user.userId"
          @click="goToChatDetail(user.userId)"
      >
        <div class="user-info">
          <!-- 用户头像 -->
          <el-avatar :src="user.avatar ? `/file/${user.avatar}` : defaultAvatar" class="user-avatar">
            {{ user.username?.charAt(0) || '用' }}
          </el-avatar>

          <!-- 用户基本信息 + 最后消息 -->
          <div class="user-meta">
            <div class="user-base">
              <span class="user-name">{{ user.username || `用户${user.userId}` }}</span>
              <el-badge v-if="user.unreadCount > 0" :value="user.unreadCount" type="danger" class="unread-badge" />
            </div>
            <p class="last-message">
              {{ user.latestMessage || '暂无消息' }}
            </p>
          </div>
        </div>

        <!-- 最后消息时间 -->
        <div class="last-time">
          {{ formatTime(user.lastMessageTime) }}
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElSkeleton, ElCard, ElAvatar, ElBadge, ElIcon, ElInput } from 'element-plus';
import { User, Search } from '@element-plus/icons-vue';
import request from '@/utils/request.js';
// 导入管理员聊天API
import { getAdminAllChatUsersService } from '@/api/adminChat.js';
// 导入Pinia Store
import { useTokenStore } from '@/stores/TokenStore';
import { useUserInfoStore } from '@/stores/UserInfoStore';

// 基础状态
const router = useRouter();
const tokenStore = useTokenStore();
const userInfoStore = useUserInfoStore();
const defaultAvatar = 'https://via.placeholder.com/40?text=用';

// 数据状态
const loading = ref(false);
const allUserList = ref([]); // 所有用户列表
const searchKeyword = ref(''); // 搜索关键词

// 过滤后的用户列表（支持搜索）
const filteredUserList = computed(() => {
  if (!searchKeyword.value.trim()) return allUserList.value;
  const keyword = searchKeyword.value.toLowerCase().trim();
  return allUserList.value.filter(user =>
      // 搜索用户ID或昵称
      user.userId.toString().includes(keyword) ||
      (user.username && user.username.toLowerCase().includes(keyword))
  );
});

// 页面挂载：加载所有聊天用户
onMounted(async () => {
  if (!tokenStore.token) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  await loadChatUserList();
});

// 加载管理员所有聊天用户列表
const loadChatUserList = async () => {
  loading.value = true;
  try {
    const res = await getAdminAllChatUsersService();
    if (res.flag && Array.isArray(res.data)) {
      allUserList.value = res.data;
    } else {
      ElMessage.error(res.message || '获取聊天用户列表失败');
    }
  } catch (error) {
    console.error('加载聊天用户异常：', error);
    ElMessage.error('网络异常，无法加载用户列表');
  } finally {
    loading.value = false;
  }
};

// 搜索用户
const handleSearch = () => {
  // 依赖computed自动过滤，无需额外逻辑
};

// 跳转到与指定用户的聊天详情页
// AdminChat.vue 中 goToChatDetail 方法
const goToChatDetail = (userId) => {
  router.push({
    name: 'AdminChatDetail',  // 使用路由的name
    params: { id: userId }    // 通过params传递参数
  });
};

// 格式化最后消息时间
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};
</script>

<style scoped>
.admin-chat-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
  box-sizing: border-box;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.chat-header h2 {
  font-size: 18px;
  color: #303133;
  margin: 0;
}

.search-bar {
  width: 320px;
}

.chat-user-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.skeleton {
  grid-column: 1 / -1;
  padding: 20px;
}

.empty-list {
  grid-column: 1 / -1;
  text-align: center;
  padding: 80px 0;
  color: #909399;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.user-card {
  cursor: pointer;
  transition: all 0.3s;
}

.user-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.user-info {
  display: flex;
  align-items: flex-start;
  margin-bottom: 8px;
}

.user-avatar {
  width: 48px;
  height: 48px;
  margin-right: 12px;
}

.user-meta {
  flex: 1;
  min-width: 0;
}

.user-base {
  display: flex;
  align-items: center;
  margin-bottom: 4px;
}

.user-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  margin-left: 8px;
}

.last-message {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin: 0;
}

.last-time {
  font-size: 12px;
  color: #909399;
  text-align: right;
}
</style>