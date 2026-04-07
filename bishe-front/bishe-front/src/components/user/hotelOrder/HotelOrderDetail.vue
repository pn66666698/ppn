<template>
  <div class="order-detail-mobile">
    <!-- 头部信息 -->
    <div class="detail-header">
      <div class="order-status">
        <el-tag :type="getOrderStatusType(orderDetail.orderStatus)" size="large">
          {{ orderDetail.orderStatusText || getOrderStatusText(orderDetail.orderStatus) }}
        </el-tag>
      </div>
      <div class="order-price">¥{{ orderDetail.totalPrice }}</div>
    </div>

    <!-- 酒店信息 -->
    <div class="detail-section">
      <h3 class="section-title">酒店信息</h3>
      <div class="hotel-card">
        <div class="hotel-image">
          <img
              :src="getImageUrl(orderDetail.hotelCoverImage)"
              :alt="orderDetail.hotelName"
              @error="handleImageError"
          />
        </div>
        <div class="hotel-content">
          <h4 class="hotel-name">{{ orderDetail.hotelName }}</h4>
          <div class="hotel-address">
            <el-icon><Location /></el-icon>
            <span>{{ orderDetail.hotelAddress }}</span>
          </div>
          <div class="hotel-phone">
            <el-icon><Phone /></el-icon>
            <span>{{ orderDetail.hotelPhone }}</span>
          </div>
          <div class="hotel-desc" v-if="orderDetail.hotelDesc">
            {{ orderDetail.hotelDesc }}
          </div>
        </div>
      </div>
    </div>

    <!-- 房型信息 -->
    <div class="detail-section" v-if="orderDetail.roomName">
      <h3 class="section-title">房型信息</h3>
      <div class="room-info">
        <div class="room-basic">
          <h4 class="room-name">{{ orderDetail.roomName }}</h4>
          <div class="room-price">¥{{ orderDetail.roomPrice }}/晚</div>
        </div>
        <div class="room-details">
          <div class="room-item" v-if="orderDetail.roomArea">
            <span class="label">面积</span>
            <span class="value">{{ orderDetail.roomArea }}㎡</span>
          </div>
          <div class="room-item" v-if="orderDetail.bedType">
            <span class="label">床型</span>
            <span class="value">{{ orderDetail.bedType }}</span>
          </div>
          <div class="room-item" v-if="orderDetail.roomFacilities">
            <span class="label">设施</span>
            <span class="value">{{ orderDetail.roomFacilities }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 订单信息 -->
    <div class="detail-section">
      <h3 class="section-title">订单信息</h3>
      <div class="order-info-grid">
        <div class="info-item">
          <span class="label">订单号</span>
          <span class="value">{{ orderDetail.orderNo }}</span> <!-- 确保订单号显示，后端需返回该字段 -->
        </div>
        <div class="info-item">
          <span class="label">入住时间</span>
          <span class="value">{{ formatDate(orderDetail.checkInTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">离店时间</span>
          <span class="value">{{ formatDate(orderDetail.checkOutTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">房间数</span>
          <span class="value">{{ orderDetail.roomNum }}间</span>
        </div>
        <div class="info-item">
          <span class="label">联系人</span>
          <span class="value">{{ orderDetail.contactName }}</span>
        </div>
        <div class="info-item">
          <span class="label">联系电话</span>
          <span class="value">{{ orderDetail.contactPhone }}</span>
        </div>
        <div class="info-item" v-if="orderDetail.createTime">
          <span class="label">创建时间</span>
          <span class="value">{{ formatTime(orderDetail.createTime) }}</span>
        </div>
        <div class="info-item" v-if="orderDetail.payTime">
          <span class="label">支付时间</span>
          <span class="value">{{ formatTime(orderDetail.payTime) }}</span>
        </div>
      </div>
    </div>

    <!-- 操作按钮：支付按钮绑定loading，逻辑统一 -->
    <div class="detail-actions" v-if="orderDetail.orderStatus === 'to_pay'">
      <el-button
          type="primary"
          class="pay-btn"
          @click="handlePay(orderDetail)"
          :loading="payLoading"
      >
        立即支付
      </el-button>
      <el-button @click="$emit('close')">关闭</el-button>
    </div>
    <div class="detail-actions" v-else>
      <el-button @click="$emit('close')">关闭</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Location, Phone } from '@element-plus/icons-vue'

// 1. 导入统一的支付宝支付工具（替换原request直接调用）
import { alipayCommonPay } from '@/utils/payUtil.js'

// 接收父组件传递的订单详情（确保包含支付所需的orderNo）
const props = defineProps({
  orderDetail: {
    type: Object,
    required: true,
    default: () => ({
      orderNo: '', // 订单号（酒店订单前缀HT，后端自动识别）
      totalPrice: 0,
      orderStatus: '',
      hotelName: '',
      checkInTime: '',
      roomName: ''
    })
  }
})

// 2. 定义emit事件：close（关闭弹窗）、refresh（通知父组件刷新订单）
const emit = defineEmits(['close', 'refresh'])

// 支付加载状态（控制按钮loading）
const payLoading = ref(false)

// 订单状态类型映射（原有逻辑不变）
const getOrderStatusType = (status) => {
  const typeMap = {
    'to_pay': 'warning',
    'paid': 'success',
    'completed': 'info',
    'cancelled': 'danger'
  }
  return typeMap[status] || 'info'
}

// 订单状态文本映射（原有逻辑不变）
const getOrderStatusText = (status) => {
  const textMap = {
    'to_pay': '待支付',
    'paid': '已支付',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return textMap[status] || status
}

// 格式化日期（原有逻辑不变）
const formatDate = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleDateString('zh-CN')
}

// 格式化时间（原有逻辑不变）
const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return `${date.toLocaleDateString('zh-CN')} ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
}

// 获取图片URL（原有逻辑不变）
const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-hotel.jpg'
  if (imgPath.startsWith('http')) return imgPath
  return `/file/${imgPath}`
}

// 图片加载失败处理（原有逻辑不变）
const handleImageError = (event) => {
  event.target.src = '/default-hotel.jpg'
}

// 3. 核心修改：调用统一支付工具，打开新窗口支付
const handlePay = async (order) => {
  // 防御：订单号缺失时提示
  if (!order.orderNo) {
    ElMessage.error('订单号缺失，无法发起支付')
    return
  }

  // 调用支付工具：传入订单号、加载状态、刷新回调
  await alipayCommonPay({
    orderNo: order.orderNo, // 酒店订单号（HT前缀，后端自动识别）
    setPayLoading: (loading) => payLoading.value = loading, // 同步按钮loading状态
    refreshOrderList: () => emit('refresh') // 支付后通知父组件刷新订单列表
  })

  // 支付发起后关闭详情弹窗（用户在新窗口操作）
  emit('close')
}
</script>

<style scoped>
/* 样式部分完全不变，无需修改 */
.order-detail-mobile {
  padding-bottom: 20px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;
}

.order-price {
  font-size: 24px;
  font-weight: 600;
}

.detail-section {
  margin-bottom: 20px;
  padding: 0 8px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-left: 8px;
  border-left: 4px solid #409eff;
}

.hotel-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.hotel-image {
  height: 160px;
}

.hotel-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hotel-content {
  padding: 16px;
}

.hotel-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.hotel-address,
.hotel-phone {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 14px;
  color: #606266;
  margin-bottom: 6px;
  line-height: 1.4;
}

.hotel-address .el-icon,
.hotel-phone .el-icon {
  font-size: 14px;
  flex-shrink: 0;
  margin-top: 2px;
}

.hotel-desc {
  font-size: 13px;
  color: #909399;
  margin-top: 8px;
  line-height: 1.4;
}

.room-info {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.room-basic {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.room-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.room-price {
  font-size: 16px;
  font-weight: 600;
  color: #e6a23c;
}

.room-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.room-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.room-item .label {
  color: #909399;
}

.room-item .value {
  color: #303133;
  font-weight: 500;
}

.order-info-grid {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #909399;
  font-size: 14px;
}

.info-item .value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  text-align: right;
  word-break: break-all;
  max-width: 60%;
}

.detail-actions {
  display: flex;
  gap: 12px;
  padding: 0 8px;
  margin-top: 24px;
}

.pay-btn {
  flex: 1;
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  border: none;
  padding: 12px;
  font-size: 16px;
}

/* 移动端适配 */
@media (max-width: 480px) {
  .detail-header {
    padding: 12px;
  }

  .order-price {
    font-size: 20px;
  }

  .detail-section {
    padding: 0 4px;
  }

  .section-title {
    font-size: 15px;
    padding-left: 6px;
  }

  .hotel-content {
    padding: 12px;
  }

  .hotel-name {
    font-size: 16px;
  }

  .room-info {
    padding: 12px;
  }

  .room-name {
    font-size: 15px;
  }

  .room-price {
    font-size: 15px;
  }

  .info-item {
    padding: 10px 12px;
  }

  .info-item .label,
  .info-item .value {
    font-size: 13px;
  }

  .detail-actions {
    padding: 0 4px;
  }
}
</style>