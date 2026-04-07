<template>
  <div class="admin-chat-detail-container">
    <!-- 顶部导航：返回 + 用户信息 -->
    <div class="chat-detail-header">
      <el-button type="text" @click="$router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>

      <!-- 用户详情 -->
      <div class="user-detail">
        <el-avatar :src="userInfo.avatar ? `/file/${userInfo.avatar}` : defaultAvatar" class="user-avatar">
          {{ userInfo.username?.charAt(0) || '用' }}
        </el-avatar>
        <div class="user-meta">
          <h3 class="user-name">{{ userInfo.username || `用户${userId}` }}</h3>
          <p class="user-id">用户ID：{{ userId }}</p>
          <p class="online-status" :class="isUserOnline ? 'online' : 'offline'">
            {{ isUserOnline ? '用户在线' : '用户离线（消息将保存）' }}
          </p>
        </div>
      </div>
    </div>

    <!-- 消息列表区域 -->
    <div class="chat-content" ref="chatContentRef">
      <!-- 加载历史消息骨架屏 -->
      <el-skeleton v-if="loadingHistory" :rows="6" animated class="history-skeleton" />

      <!-- 空状态 -->
      <div v-else-if="messageList.length === 0" class="empty-message">
        <el-icon class="empty-icon"><Message /></el-icon>
        <p>开始与用户对话吧～</p>
      </div>

      <!-- 消息列表 -->
      <div v-else class="message-list">
        <div
            v-for="msg in messageList"
            :key="msg.messageId || `msg_${Date.now()}_${index}`"
            :class="['message-item', msg.senderUserId == adminId ? 'admin-message' : 'user-message']"
        >
          <!-- 消息头像 -->
          <el-avatar
              :src="getAvatarUrl(msg.senderUserId)"
              class="message-avatar"
          >
            {{ getAvatarText(msg.senderUserId) }}
          </el-avatar>

          <!-- 消息气泡 -->
          <div class="message-bubble">
            <p class="message-content">{{ msg.messageContent }}</p>
            <p class="message-time">{{ formatTime(msg.sendTime) }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 消息输入区域 -->
    <div class="chat-input-area">
      <el-input
          v-model="inputMessage"
          placeholder="输入消息内容..."
          class="input-box"
          @keyup.enter.prevent="handleSendMessage"
          :disabled="sending || !tokenStore.token"
      />
      <el-button
          type="primary"
          class="send-btn"
          @click="handleSendMessage"
          :loading="sending"
          :disabled="!inputMessage.trim() || !tokenStore.token"
      >
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElSkeleton, ElAvatar, ElIcon } from 'element-plus';
import { ArrowLeft, Message, User } from '@element-plus/icons-vue';
import request from '@/utils/request.js';
// 导入管理员聊天API
import { getAdminChatHistoryWithUserService } from '@/api/adminChat.js';
import { chatSendService } from '@/api/chat.js';
// 导入Pinia Store
import { useTokenStore } from '@/stores/TokenStore';
import { useUserInfoStore } from '@/stores/UserInfoStore';
// 导入用户详情API（获取聊天用户的基本信息）
import { getUserDetail } from '@/api/user.js';

// 1. 基础数据初始化
const router = useRouter();
const route = useRoute();
const tokenStore = useTokenStore();
const userInfoStore = useUserInfoStore();

// 路由参数：当前聊天的用户ID（从路由 /admin/chat/history/:id 获取）
const userId = ref(route.params.id || '');
// 当前管理员ID（从Pinia获取）
const adminId = ref((userInfoStore.info.userId || '').toString());
// 默认头像
const defaultAvatar = 'https://via.placeholder.com/40?text=用';

// 2. 聊天状态管理
const messageList = ref([]); // 消息列表（历史+实时）
const inputMessage = ref(''); // 输入框内容
const loadingHistory = ref(false); // 加载历史消息中
const sending = ref(false); // 发送消息中
const chatContentRef = ref(null); // 消息区域DOM引用
const webSocket = ref(null); // WebSocket实例（实时接收消息）
const isUserOnline = ref(false); // 用户在线状态
const userInfo = ref({}); // 聊天用户的基本信息

// 3. 页面挂载：初始化流程
onMounted(async () => {
  // 校验登录状态
  if (!tokenStore.token) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }

  // 校验用户ID
  if (!userId.value) {
    ElMessage.error('未指定聊天用户');
    router.push('/admin/chat');
    return;
  }

  // 并行执行：获取用户详情 + 加载历史消息 + 初始化WebSocket
  try {
    await Promise.all([
      loadUserDetail(),
      initWebSocket(),
      loadChatHistory()
    ]);
  } catch (error) {
    console.error('聊天页面初始化失败：', error);
  }

  // 监听WebSocket连接状态，更新用户在线状态
  watch(() => webSocket.value?.readyState, (state) => {
    isUserOnline.value = state === WebSocket.OPEN;
  });
});

// 4. 页面卸载：清理资源
onUnmounted(() => {
  // 关闭WebSocket连接
  if (webSocket.value && webSocket.value.readyState === WebSocket.OPEN) {
    webSocket.value.close(1000, '页面关闭');
    console.log('WebSocket连接已关闭');
  }
});

// 5. 加载聊天用户的基本信息
const loadUserDetail = async () => {
  try {
    const res = await getUserDetail(userId.value);
    if (res.flag && res.data) {
      userInfo.value = res.data;
    } else {
      ElMessage.warning(res.message || '获取用户信息失败，使用默认名称');
      userInfo.value.username = `用户${userId.value}`;
    }
  } catch (error) {
    console.error('获取用户详情异常：', error);
    userInfo.value.username = `用户${userId.value}`;
  }
};

// 6. 加载与当前用户的历史消息（自动标记未读为已读）
const loadChatHistory = async () => {
  loadingHistory.value = true;
  try {
    const res = await getAdminChatHistoryWithUserService(Number(userId.value));
    if (res.flag && Array.isArray(res.data)) {
      // 转换用户ID为字符串，避免类型对比错误
      messageList.value = res.data.map(msg => ({
        ...msg,
        senderUserId: msg.senderUserId.toString(),
        receiverUserId: msg.receiverUserId.toString()
      }));
      // 滚动到最新消息
      nextTick(() => scrollToBottom());
    } else {
      ElMessage.error(res.message || '加载历史消息失败');
      messageList.value = [];
    }
  } catch (error) {
    console.error('加载历史消息异常：', error);
    ElMessage.error('网络异常，无法加载历史消息');
    messageList.value = [];
  } finally {
    loadingHistory.value = false;
  }
};

// 7. 初始化WebSocket（实时接收用户消息）
const initWebSocket = () => {
  return new Promise((resolve) => {
    try {
      const wsUrl = `ws://localhost:10010/websocket/${tokenStore.token}`;
      webSocket.value = new WebSocket(wsUrl);

      // 连接成功
      webSocket.value.onopen = () => {
        console.log('WebSocket连接成功（管理员）');
        isUserOnline.value = true;
        ElMessage.success('已连接，可接收用户实时消息');
        resolve();
      };

      // 接收用户发送的实时消息
      webSocket.value.onmessage = (event) => {
        try {
          // 解析消息（用户发送的消息，sender是用户ID，receiver是管理员ID）
          const receiveMsg = {
            senderUserId: userId.value, // 消息来自当前聊天的用户
            receiverUserId: adminId.value, // 消息发给管理员
            messageContent: event.data,
            sendTime: new Date().getTime(),
            messageType: 'text'
          };
          // 添加到消息列表并滚动到底部
          messageList.value.push(receiveMsg);
          nextTick(() => scrollToBottom());
        } catch (error) {
          console.error('解析实时消息失败：', error);
          ElMessage.warning('收到未知消息');
        }
      };

      // 连接关闭
      webSocket.value.onclose = (event) => {
        console.log(`WebSocket关闭：${event.code} - ${event.reason}`);
        isUserOnline.value = false;
        if (event.code !== 1000) {
          ElMessage.warning('聊天连接已断开，仍可发送离线消息');
        }
        resolve();
      };

      // 连接错误
      webSocket.value.onerror = (error) => {
        console.error('WebSocket连接错误：', error);
        isUserOnline.value = false;
        ElMessage.error('实时连接失败，仍可发送离线消息');
        resolve();
      };
    } catch (error) {
      console.error('初始化WebSocket异常：', error);
      ElMessage.error('实时聊天服务初始化失败');
      resolve();
    }
  });
};

// 8. 发送消息（管理员 → 用户）
const handleSendMessage = async () => {
  const msgContent = inputMessage.value.trim();
  if (!msgContent) {
    ElMessage.warning('请输入消息内容');
    return;
  }

  sending.value = true;
  try {
    // 调用发送消息API：toUserId是当前聊天的用户ID
    const res = await chatSendService(userId.value, msgContent);
    if (res.flag) {
      // 发送成功：添加到本地消息列表
      messageList.value.push({
        senderUserId: adminId.value, // 发送者是管理员
        receiverUserId: userId.value, // 接收者是当前用户
        messageContent: msgContent,
        sendTime: new Date().getTime(),
        messageType: 'text'
      });
      // 清空输入框 + 滚动到底部
      inputMessage.value = '';
      nextTick(() => scrollToBottom());
      ElMessage.success(res.message || '消息发送成功');
    } else {
      ElMessage.error(res.message || '消息发送失败');
    }
  } catch (error) {
    console.error('发送消息异常：', error);
    ElMessage.error('网络异常，消息发送失败');
  } finally {
    sending.value = false;
  }
};

// 9. 工具函数：获取消息头像URL
const getAvatarUrl = (senderUserId) => {
  // 管理员发送的消息 → 用管理员头像
  if (senderUserId === adminId.value) {
    return userInfoStore.info.avatar
        ? `/file/${userInfoStore.info.avatar}`
        : defaultAvatar;
  }
  // 用户发送的消息 → 用当前聊天用户的头像
  return userInfo.value.avatar
      ? `/file/${userInfo.value.avatar}`
      : defaultAvatar;
};

// 10. 工具函数：获取头像文字
const getAvatarText = (senderUserId) => {
  if (senderUserId === adminId.value) {
    return userInfoStore.info.username?.charAt(0) || '管';
  }
  return userInfo.value.username?.charAt(0) || '用';
};

// 11. 工具函数：格式化消息时间（处理ISO格式）
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  });
};

// 12. 工具函数：滚动到最新消息
const scrollToBottom = () => {
  if (chatContentRef.value) {
    chatContentRef.value.scrollTop = chatContentRef.value.scrollHeight;
  }
};
</script>

<style scoped>
.admin-chat-detail-container {
  width: 100%;
  height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  padding-bottom: 20px;
}

/* 顶部导航 */
.chat-detail-header {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.back-btn {
  color: #606266;
  margin-right: 24px;
}

.user-detail {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 48px;
  height: 48px;
  margin-right: 16px;
}

.user-meta {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 18px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 4px;
}

.user-id {
  font-size: 14px;
  color: #606266;
  margin: 0 0 4px;
}

.online-status {
  font-size: 12px;
  margin: 0;
}

.online-status.online {
  color: #25c481;
}

.online-status.offline {
  color: #909399;
}

/* 消息列表区域 */
.chat-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  box-sizing: border-box;
  /* 滚动条样式优化 */
  &::-webkit-scrollbar {
    width: 6px;
  }
  &::-webkit-scrollbar-thumb {
    background-color: #eee;
    border-radius: 3px;
  }
}

.history-skeleton {
  margin-bottom: 16px;
}

.empty-message {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  display: flex;
  max-width: 75%;
  word-break: break-all;
}

/* 管理员消息：靠右 */
.admin-message {
  flex-direction: row-reverse;
  margin-left: auto;
}

/* 用户消息：靠左 */
.user-message {
  margin-right: auto;
}

.message-avatar {
  width: 36px;
  height: 36px;
  margin: 0 12px;
  flex-shrink: 0;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  max-width: 100%;
}

/* 管理员消息气泡：蓝色 */
.admin-message .message-bubble {
  background-color: #409eff;
  color: #fff;
  border-bottom-right-radius: 4px;
}

/* 用户消息气泡：白色 */
.user-message .message-bubble {
  background-color: #fff;
  color: #303133;
  border-bottom-left-radius: 4px;
}

.message-content {
  font-size: 14px;
  margin: 0 0 6px;
  line-height: 1.5;
}

.message-time {
  font-size: 12px;
  text-align: right;
  margin: 0;
}

.admin-message .message-time {
  color: rgba(255, 255, 255, 0.8);
}

.user-message .message-time {
  color: #909399;
}

/* 输入区域 */
.chat-input-area {
  display: flex;
  gap: 12px;
  padding: 0 20px;
}

.input-box {
  flex: 1;
  border-radius: 24px !important;
  height: 48px !important;
  padding: 0 24px !important;
}

.send-btn {
  width: 100px;
  height: 48px;
  border-radius: 24px !important;
  font-size: 14px;
}
</style>