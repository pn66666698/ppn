<template>
  <div class="hotel-order-paid">
    <!-- 顶部标题 -->
    <div class="page-header">
      <h1 class="page-title">待入住订单</h1>
      <div class="order-count" v-if="total > 0">共{{ total }}个订单</div>
    </div>

    <!-- 订单列表 -->
    <div class="order-list">
      <div
          v-for="order in orderList"
          :key="order.orderId"
          class="order-card"
          @click="handleViewDetail(order.orderId)"
      >
        <!-- 酒店图片和基本信息 -->
        <div class="hotel-basic">
          <div class="hotel-image">
            <img
                :src="getImageUrl(order.coverImg)"
                :alt="order.hotelName"
                @error="handleImageError"
            />
          </div>
          <div class="hotel-info">
            <h3 class="hotel-name">{{ order.hotelName }}</h3>
            <div class="hotel-address">
              <el-icon><Location /></el-icon>
              <span>{{ order.hotelAddress }}</span>
            </div>
            <div class="order-status">
              <el-tag :type="getOrderStatusType(order.orderStatus)" size="small">
                {{ order.orderStatusText || getOrderStatusText(order.orderStatus) }}
              </el-tag>
            </div>
          </div>
        </div>

        <!-- 订单详情 -->
        <div class="order-details">
          <div class="detail-row">
            <div class="detail-item">
              <span class="label">入住</span>
              <span class="value">{{ formatDate(order.checkInTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">离店</span>
              <span class="value">{{ formatDate(order.checkOutTime) }}</span>
            </div>
          </div>

          <div class="detail-row">
            <div class="detail-item">
              <span class="label">房型</span>
              <span class="value">{{ order.roomType }}</span>
            </div>
            <div class="detail-item">
              <span class="label">房间</span>
              <span class="value">{{ order.roomNum }}间</span>
            </div>
          </div>

          <div class="detail-row">
            <div class="detail-item full-width">
              <span class="label">联系人</span>
              <span class="value">{{ order.contactName }} {{ order.contactPhone }}</span>
            </div>
          </div>
        </div>

        <!-- 价格和操作 -->
        <div class="order-footer">
          <div class="order-price">
            <span class="price-label">总价</span>
            <span class="price-amount">¥{{ order.totalPrice }}</span>
          </div>
          <div class="order-actions">
            <el-button
                size="small"
                class="detail-btn"
                @click.stop="handleViewDetail(order.orderId)"
            >
              查看详情
            </el-button>
          </div>
        </div>

        <!-- 订单创建时间 -->
        <div class="order-meta">
          <el-icon><Clock /></el-icon>
          <span>创建时间：{{ formatTime(order.createTime) }}</span>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="orderList.length === 0 && !loading" class="empty-state">
        <div class="empty-image">
          <el-icon><Document /></el-icon>
        </div>
        <div class="empty-text">暂无待入住订单</div>
        <div class="empty-desc">您还没有待入住的酒店订单</div>
        <el-button type="primary" @click="goToHotelList" class="empty-btn">
          去预订酒店
        </el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <div class="loading-item" v-for="n in 3" :key="n">
        <el-skeleton animated :rows="2" />
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-container" v-if="total > pageSize">
      <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          small
          @current-change="handlePageChange"
      />
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        title="订单详情"
        width="95%"
        class="mobile-dialog"
        :close-on-click-modal="false"
    >
      <order-detail
          v-if="showDetailDialog && currentOrderDetail"
          :order-detail="currentOrderDetail"
          @close="showDetailDialog = false"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Location,
  Clock,
  Document
} from '@element-plus/icons-vue'

// 导入组件和API
import OrderDetail from '@/components/user/hotelOrder/HotelOrderDetail.vue'
import {
  queryToGoPageService as queryPaidPageService,
  cancelHotelOrderService,
  getHotelOrderDetailService
} from '@/api/userHotelOrder'

const router = useRouter()

// 响应式数据
const orderList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showDetailDialog = ref(false)
const currentOrderDetail = ref(null)

// 订单状态类型映射
const getOrderStatusType = (status) => {
  const typeMap = {
    'to_pay': 'warning',
    'paid': 'success',
    'checked_in': 'primary',
    'completed': 'info',
    'cancelled': 'danger'
  }
  return typeMap[status] || 'info'
}

// 订单状态文本映射
const getOrderStatusText = (status) => {
  const textMap = {
    'to_pay': '待支付',
    'paid': '待入住',
    'checked_in': '已入住',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return textMap[status] || status
}

// 格式化日期（只显示日期）
const formatDate = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleDateString('zh-CN')
}

// 格式化时间（完整时间）
const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleDateString('zh-CN') + ' ' +
      date.toLocaleTimeString('zh-CN', {hour: '2-digit', minute:'2-digit'})
}

// 获取图片URL
const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-hotel.jpg'
  if (imgPath.startsWith('http')) return imgPath
  return `/file/${imgPath}`
}

// 图片加载失败处理
const handleImageError = (event) => {
  event.target.src = '/default-hotel.jpg'
}

// 加载待入住订单列表
const loadPaidOrders = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }

    const response = await queryPaidPageService(params)
    if (response.flag) {
      orderList.value = response.data.data || []
      total.value = response.data.total || 0
    } else {
      ElMessage.error(response.message || '加载订单失败')
    }
  } catch (error) {
    console.error('加载待入住订单失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

// 查看订单详情
const handleViewDetail = async (orderId) => {
  try {
    const response = await getHotelOrderDetailService(orderId)
    if (response.flag) {
      currentOrderDetail.value = response.data
      showDetailDialog.value = true
    } else {
      ElMessage.error(response.message || '获取订单详情失败')
    }
  } catch (error) {
    console.error('查看订单详情失败:', error)
    ElMessage.error('查看订单详情失败')
  }
}

// 联系酒店
const handleContactHotel = (order) => {
  ElMessage.info(`联系酒店: ${order.hotelName}`)
  // 在实际项目中，这里可以弹出联系方式或直接拨打电话
}

// 取消订单
const handleCancel = async (orderId) => {
  try {
    await ElMessageBox.confirm(
        '确定要取消这个订单吗？取消后不可恢复。',
        '确认取消',
        {
          confirmButtonText: '确定取消',
          cancelButtonText: '再想想',
          type: 'warning'
        }
    )

    const response = await cancelHotelOrderService(orderId)
    if (response.flag) {
      ElMessage.success('取消订单成功')
      // 从列表中移除已取消的订单
      const index = orderList.value.findIndex(item => item.orderId === orderId)
      if (index !== -1) {
        orderList.value.splice(index, 1)
        total.value -= 1
      }
    } else {
      ElMessage.error(response.message || '取消订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

// 分页处理
const handlePageChange = (newPage) => {
  pageNum.value = newPage
  loadPaidOrders()
}

// 跳转到酒店列表
const goToHotelList = () => {
  router.push('/home/hotel')
}

// 生命周期
onMounted(() => {
  loadPaidOrders()
})
</script>

<style scoped>
.hotel-order-paid {
  padding: 12px;
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  margin-bottom: 16px;
  padding: 0 8px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.order-count {
  font-size: 14px;
  color: #909399;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.order-card:active {
  transform: scale(0.98);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12);
}

.hotel-basic {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.hotel-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.hotel-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hotel-info {
  flex: 1;
  min-width: 0;
}

.hotel-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.hotel-address {
  display: flex;
  align-items: flex-start;
  gap: 4px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  line-height: 1.3;
}

.hotel-address .el-icon {
  font-size: 14px;
  flex-shrink: 0;
  margin-top: 1px;
}

.order-status {
  margin-top: 4px;
}

.order-details {
  margin-bottom: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.detail-row {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.detail-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.detail-item.full-width {
  flex: none;
  width: 100%;
}

.detail-item .label {
  color: #909399;
  flex-shrink: 0;
}

.detail-item .value {
  color: #303133;
  word-break: break-all;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.order-price {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.price-label {
  font-size: 13px;
  color: #909399;
}

.price-amount {
  font-size: 18px;
  font-weight: 600;
  color: #67c23a; /* 已支付订单使用绿色 */
}

.order-actions {
  display: flex;
  gap: 6px;
}

.order-actions .el-button {
  padding: 6px 12px;
  font-size: 12px;
  border-radius: 6px;
}

.detail-btn {
  border-color: #409eff;
  color: #409eff;
}

.contact-btn {
  border-color: #67c23a;
  color: #67c23a;
}

.cancel-btn {
  border-color: #e6a23c;
  color: #e6a23c;
}

.order-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.order-meta .el-icon {
  font-size: 12px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 12px;
}

.empty-image {
  font-size: 64px;
  color: #c0c4cc;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: #303133;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 20px;
}

.empty-btn {
  padding: 10px 24px;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.loading-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

/* 移动端适配 */
@media (max-width: 480px) {
  .hotel-order-paid {
    padding: 8px;
  }

  .order-card {
    padding: 12px;
  }

  .hotel-image {
    width: 70px;
    height: 70px;
  }

  .hotel-name {
    font-size: 15px;
  }

  .detail-item {
    font-size: 13px;
  }

  .price-amount {
    font-size: 16px;
  }

  .order-actions {
    flex-direction: column;
    gap: 4px;
  }

  .order-actions .el-button {
    width: 80px;
    padding: 4px 8px;
    font-size: 11px;
  }
}

/* 对话框移动端适配 */
:deep(.mobile-dialog .el-dialog) {
  margin: 0 !important;
  width: 100% !important;
  max-width: 100%;
  border-radius: 0;
}

:deep(.mobile-dialog .el-dialog__header) {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

:deep(.mobile-dialog .el-dialog__body) {
  padding: 16px;
}
</style>