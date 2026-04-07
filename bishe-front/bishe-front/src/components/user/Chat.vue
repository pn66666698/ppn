<template>
  <div class="chat-container">
    <!-- 顶部导航栏：返回 + 客服信息（适配nickName驼峰） -->
    <div class="chat-header">
      <el-button type="text" @click="$router.back()" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <div class="chat-target-info">
        <!-- 头像路径适配：处理avatar为null，修正nickName驼峰 -->
        <el-avatar
            :src="adminInfo.avatar ? `/file/${adminInfo.avatar}` : defaultAvatar"
            class="target-avatar"
        >
          {{ adminInfo.nickName ? adminInfo.nickName.charAt(0) : `客${toUserId.slice(-2)}` }}
        </el-avatar>
        <div class="target-meta">
          <!-- 客服昵称：优先用nickName，为null时显示“客服+ID” -->
          <h3 class="target-name">{{ adminInfo.nickName || `客服${toUserId}` }}</h3>
          <p class="online-status" :class="isAdminOnline ? 'online' : 'offline'">
            {{ isAdminOnline ? '在线' : '离线（消息将被保存）' }}
          </p>
        </div>
      </div>
    </div>

    <!-- 消息列表区域（优化历史消息显示） -->
    <div class="chat-content">
      <el-skeleton v-if="loadingHistory" :rows="6" animated class="history-skeleton" />

      <div v-else-if="messageList.length === 0 && !loadingHistory" class="empty-message">
        <el-icon class="empty-icon"><Message /></el-icon>
        <p class="empty-text">开始与客服对话吧～</p>
      </div>

      <!-- 历史消息渲染：适配messageContent字段，用messageId做key -->
      <div v-else class="message-list" ref="messageListRef">
        <div
            v-for="msg in messageList"
            :key="msg.messageId"
        :class="['message-item', msg.senderUserId == currentUserId ? 'send-message' : 'receive-message']"
        >
        <el-avatar
            :src="getAvatarUrl(msg.senderUserId)"
        class="message-avatar"
        >
        {{ getAvatarText(msg.senderUserId) }}
        </el-avatar>
        <div class="message-bubble">
          <!-- 关键：消息内容从content改为真实字段messageContent -->
          <p class="message-content">{{ msg.messageContent }}</p>
          <!-- 优化时间格式：处理ISO时区问题 -->
          <p class="message-time">{{ formatTime(msg.sendTime) }}</p>
        </div>
      </div>
    </div>
  </div>

  <!-- 消息输入区域：优化padding，避免被底部导航遮挡 -->
  <div class="chat-input-area">
    <el-input
        v-model="inputMessage"
        placeholder="请输入消息..."
        class="input-box"
        @keyup.enter.prevent="handleSendMessage"
        :disabled="!isWebSocketConnected && !allowOfflineSend"
    />
    <el-button
        type="primary"
        class="send-btn"
        @click="handleSendMessage"
        :loading="sending"
        :disabled="!inputMessage.trim() || (!isWebSocketConnected && !allowOfflineSend)"
    >
      发送
    </el-button>
  </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElSkeleton, ElAvatar, ElIcon } from 'element-plus';
import { ArrowLeft, Message, User } from '@element-plus/icons-vue';
import request from '@/utils/request.js';
import { useTokenStore } from '@/stores/TokenStore';
import { useUserInfoStore } from '@/stores/UserInfoStore';
import { chatSendService } from '@/api/chat.js';
import { getChatHistoryService } from '@/api/chat.js';
import { getUserDetail } from '@/api/user.js';

// 1. 基础数据初始化
const router = useRouter();
const route = useRoute();
const tokenStore = useTokenStore();
const userInfoStore = useUserInfoStore();

// 路由参数：客服ID（必传）
const toUserId = ref(route.query.toUserId || '');
// 当前登录用户ID（从Pinia获取，确保是字符串，避免类型对比错误）
const currentUserId = ref((userInfoStore.info.userId || '').toString());
// 默认头像（适配无头像场景）
const defaultAvatar = 'https://via.placeholder.com/40?text=客';

// 2. 聊天相关状态（新增allowOfflineSend，允许离线发送）
const messageList = ref([]);
const inputMessage = ref('');
const loadingHistory = ref(false);
const sending = ref(false);
const messageListRef = ref(null);
const webSocket = ref(null);
const isWebSocketConnected = ref(false);
const isAdminOnline = ref(false);
const adminInfo = ref({});
// 允许离线发送（即使WebSocket断开，也能调用接口存库）
const allowOfflineSend = ref(true);

// 3. 页面挂载：初始化流程优化（增加错误拦截）
onMounted(async () => {
  // 校验前置条件：未登录/无客服ID → 跳转回个人中心
  if (!tokenStore.token) {
    ElMessage.warning('请先登录');
    router.push('/mine');
    return;
  }
  if (!toUserId.value) {
    ElMessage.error('未选择客服，请重新进入');
    router.push('/mine');
    return;
  }

  // 并行执行：获取客服信息 + 初始化WebSocket + 加载历史消息
  try {
    await Promise.all([
      getAdminInfo(), // 获取客服详情
      initWebSocket() // 初始化WebSocket
    ]);
    await loadChatHistory(); // 加载历史消息（依赖客服ID，需后置）
  } catch (error) {
    console.error('页面初始化失败：', error);
  }

  // 监听WebSocket连接状态，更新客服在线状态
  watch(isWebSocketConnected, (isConnected) => {
    isAdminOnline.value = isConnected; // 简化：WebSocket连接成功则视为客服在线
  });
});

// 4. 页面卸载：安全关闭WebSocket
onUnmounted(() => {
  if (webSocket.value && webSocket.value.readyState === WebSocket.OPEN) {
    webSocket.value.close(1000, '页面关闭');
    console.log('WebSocket连接已安全关闭');
  }
});

// 5. 核心优化：获取客服信息（适配真实返回格式：flag+nickName）
const getAdminInfo = async () => {
  try {
    const res = await getUserDetail(toUserId.value);
    // 适配后端返回格式：flag为true才获取数据
    if (res.flag && res.data) {
      adminInfo.value = res.data;
      // 处理nickName为null的情况
      if (!adminInfo.value.nickName) {
        adminInfo.value.nickName = `客服${toUserId.value}`;
      }
    } else {
      ElMessage.error(res.message || '获取客服信息失败');
      adminInfo.value.nickName = `客服${toUserId.value}`; // 兜底
    }
  } catch (error) {
    console.error('获取客服信息异常：', error);
    ElMessage.error('网络异常，无法获取客服信息');
    adminInfo.value.nickName = `客服${toUserId.value}`; // 兜底
  }
};

// 6. WebSocket初始化（保留原有逻辑，增强错误提示）
const initWebSocket = () => {
  return new Promise((resolve, reject) => {
    try {
      if (!tokenStore.token) {
        reject('Token为空，无法建立WebSocket连接');
        return;
      }
      const wsUrl = `ws://localhost:10010/websocket/${tokenStore.token}`;
      webSocket.value = new WebSocket(wsUrl);

      webSocket.value.onopen = () => {
        console.log('WebSocket连接成功');
        isWebSocketConnected.value = true;
        ElMessage.success('已连接客服，可实时对话');
        resolve();
      };

      // 接收实时消息：适配messageContent字段
      webSocket.value.onmessage = (event) => {
        try {
          const receiveMsg = {
            senderUserId: toUserId.value,
            receiverUserId: currentUserId.value,
            messageContent: event.data, // 实时消息内容直接用event.data
            sendTime: new Date().getTime(),
            messageType: 'text',
            messageId: `live_${Date.now()}` // 生成临时唯一ID
          };
          messageList.value.push(receiveMsg);
          scrollToBottom();
        } catch (error) {
          console.error('解析实时消息失败：', error);
          ElMessage.warning('收到未知消息');
        }
      };

      webSocket.value.onclose = (event) => {
        console.log(`WebSocket关闭：${event.code} - ${event.reason}`);
        isWebSocketConnected.value = false;
        isAdminOnline.value = false;
        if (event.code !== 1000) {
          ElMessage.warning('聊天连接已断开，仍可发送离线消息');
        }
        resolve(); // 即使关闭，也resolve避免阻塞其他流程
      };

      webSocket.value.onerror = (error) => {
        console.error('WebSocket连接错误：', error);
        isWebSocketConnected.value = false;
        ElMessage.error('聊天实时连接失败，仍可发送离线消息');
        resolve(); // 错误时也resolve，允许离线发送
      };
    } catch (error) {
      console.error('初始化WebSocket异常：', error);
      ElMessage.error('聊天服务初始化失败，仍可发送离线消息');
      resolve();
    }
  });
};

// 7. 核心优化：加载历史消息（适配真实返回格式）
const loadChatHistory = async () => {
  loadingHistory.value = true;
  try {
    const res = await getChatHistoryService(Number(toUserId.value));
    // 适配后端返回格式：flag为true才处理数据
    if (res.flag && Array.isArray(res.data)) {
      // 处理历史消息：转换senderUserId为字符串，避免类型对比错误
      messageList.value = res.data.map(msg => ({
        ...msg,
        senderUserId: msg.senderUserId.toString(),
        receiverUserId: msg.receiverUserId.toString()
      }));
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

// 8. 发送消息（保留原有逻辑，适配后端返回格式）
const handleSendMessage = async () => {
  const msg = inputMessage.value.trim();
  if (!msg) {
    ElMessage.warning('请输入消息内容');
    return;
  }

  sending.value = true;
  try {
    const res = await chatSendService(
        toUserId.value,
        msg
    );

    // 适配后端返回格式：flag为true表示发送成功
    if (res.flag) {
      messageList.value.push({
        senderUserId: currentUserId.value,
        receiverUserId: toUserId.value,
        messageContent: msg,
        sendTime: new Date().getTime(),
        messageType: 'text',
        messageId: `send_${Date.now()}` // 临时唯一ID
      });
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

// 9. 工具函数：获取头像URL（简化模板代码）
const getAvatarUrl = (senderUserId) => {
  // 自己的消息：用当前用户头像
  if (senderUserId === currentUserId.value) {
    return userInfoStore.info.avatar
        ? `/file/${userInfoStore.info.avatar}`
        : defaultAvatar;
  }
  // 客服的消息：用客服头像
  return adminInfo.value.avatar
      ? `/file/${adminInfo.value.avatar}`
      : defaultAvatar;
};

// 工具函数：获取头像文字（简化模板代码）
const getAvatarText = (senderUserId) => {
  if (senderUserId === currentUserId.value) {
    return userInfoStore.info.nickName?.charAt(0) || '我';
  }
  return adminInfo.value.nickName?.charAt(0) || '客';
};

// 10. 核心优化：格式化时间（处理ISO格式+时区问题）
const formatTime = (time) => {
  if (!time) return '';
  // 处理ISO时间格式（2025-10-26T11:40:32.000+00:00），转换为本地时间
  const date = new Date(time);
  // 适配时区：用toLocaleTimeString获取本地时间（如 19:40）
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false // 24小时制
  });
};

// 工具函数：滚动到消息底部
const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight;
  }
};
</script>

<style scoped>
/* 核心优化：给聊天容器加margin-bottom，避开底部50px高的导航 */
.chat-container {
  width: 100%;
  height: 100vh;
  max-width: 600px;
  margin: 0 auto;
  margin-bottom: 50px; /* 关键：预留底部导航高度（50px），避免遮挡 */
  background-color: #f7f8fa;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  overflow: hidden; /* 防止内部元素溢出 */
}

/* 顶部导航栏（不变，微调间距） */
.chat-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  z-index: 1; /* 确保头部不被覆盖 */
}

.back-btn {
  color: #606266;
  margin-right: 12px;
}

.chat-target-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.target-avatar {
  width: 40px;
  height: 40px;
  margin-right: 10px;
}

.target-name {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 2px;
  color: #333;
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

/* 消息列表区域（优化滚动体验） */
.chat-content {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  box-sizing: border-box;
  /* 优化滚动条样式（可选） */

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background-color: #eee;
    border-radius: 3px;
  }
}

.history-skeleton {
  margin-bottom: 12px;
}

.empty-message {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.empty-text {
  font-size: 14px;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-bottom: 8px; /* 预留底部间距 */
}

.message-item {
  display: flex;
  max-width: 75%; /* 限制消息宽度，避免长文本溢出 */
  word-break: break-all; /* 长文本换行 */
}

.send-message {
  flex-direction: row-reverse;
  margin-left: auto;
}

.message-avatar {
  width: 36px;
  height: 36px;
  margin: 0 8px;
  flex-shrink: 0; /* 防止头像被压缩 */
}

/* 优化消息气泡样式：防溢出、加圆角 */
.message-bubble {
  padding: 10px 14px;
  border-radius: 8px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  max-width: 100%; /* 继承父容器最大宽度 */
}

.send-message .message-bubble {
  background-color: #409eff;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.receive-message .message-bubble {
  background-color: #fff;
  color: #333;
  border-bottom-left-radius: 4px;
}

.message-content {
  font-size: 14px;
  margin: 0 0 4px;
  line-height: 1.5; /* 优化行高，提升可读性 */
}

.message-time {
  font-size: 12px;
  text-align: right;
  margin: 0;
}

.send-message .message-time {
  color: rgba(255, 255, 255, 0.8);
}

.receive-message .message-time {
  color: #909399;
}

/* 消息输入区域（优化padding，确保不被遮挡） */
.chat-input-area {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  background-color: #fff;
  border-top: 1px solid #eee;
  box-sizing: border-box;
  z-index: 1; /* 确保输入区域不被覆盖 */
}

.input-box {
  flex: 1;
  border-radius: 20px !important;
  height: 40px !important;
  padding: 0 16px !important;
}

.send-btn {
  width: 80px;
  height: 40px;
  border-radius: 20px !important;
}

/* 适配小屏幕（可选，增强兼容性） */
@media (max-width: 375px) {
  .chat-header {
    padding: 10px 12px;
  }

  .chat-content {
    padding: 12px;
  }

  .chat-input-area {
    padding: 10px 12px;
  }

  .message-item {
    max-width: 80%;
  }
}
</style>