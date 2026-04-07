<template>
  <div class="hotel-order-all">
    <!-- 顶部标题 -->
    <div class="page-header">
      <h1 class="page-title">全部订单</h1>
      <div class="order-count" v-if="total > 0">共{{ total }}个订单</div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-input
          v-model="searchKeyword"
          placeholder="搜索酒店名称、订单号"
          size="small"
          clearable
          @clear="handleSearch"
          @input="handleSearch"
          class="search-input"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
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
                {{ getOrderStatusText(order.orderStatus) }}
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
            <span class="price-amount" :class="getPriceColor(order.orderStatus)">
              ¥{{ order.totalPrice }}
            </span>
          </div>
          <div class="order-actions">
            <!-- 待支付订单操作：新增loading状态 -->
            <template v-if="order.orderStatus === 'to_pay'">
              <el-button
                  type="primary"
                  size="small"
                  class="pay-btn"
                  @click.stop="handlePay(order)"
                  :loading="payLoading"
              >
              立即支付
              </el-button>
              <el-button
                  size="small"
                  class="cancel-btn"
                  @click.stop="handleCancel(order.orderId)"
              >
                取消订单
              </el-button>
            </template>

            <!-- 待入住订单操作 -->
            <template v-else-if="order.orderStatus === 'paid'">
              <el-button
                  size="small"
                  class="detail-btn"
                  @click.stop="handleViewDetail(order.orderId)"
              >
                查看详情
              </el-button>
            </template>

            <!-- 已入住订单操作 -->
            <template v-else-if="order.orderStatus === 'checked_in'">
              <el-button
                  size="small"
                  class="detail-btn"
                  @click.stop="handleViewDetail(order.orderId)"
              >
                订单详情
              </el-button>
              <el-button
                  size="small"
                  class="contact-btn"
                  @click.stop="handleContactHotel(order)"
              >
                联系酒店
              </el-button>
            </template>

            <!-- 已完成/已取消订单操作 -->
            <template v-else>
              <el-button
                  size="small"
                  class="detail-btn"
                  @click.stop="handleViewDetail(order.orderId)"
              >
                订单详情
              </el-button>
              <el-button
                  v-if="order.orderStatus === 'completed' || order.orderStatus === 'cancelled'"
                  size="small"
                  class="delete-btn"
                  @click.stop="handleDelete(order.orderId)"
              >
                删除订单
              </el-button>
            </template>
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
        <div class="empty-text">暂无订单</div>
        <div class="empty-desc">您还没有酒店订单</div>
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
          @pay="handlePayFromDetail"
      />
    </el-dialog>

    <!-- 支付确认对话框 -->
    <el-dialog
        v-model="showPayDialog"
        title="确认支付"
        width="90%"
        class="mobile-dialog"
        :close-on-click-modal="false"
    >
      <div class="pay-confirm">
        <div class="pay-amount">
          <div class="amount-label">支付金额</div>
          <div class="amount-value">¥{{ currentPayOrder?.totalPrice }}</div>
        </div>
        <div class="pay-info">
          <div class="info-item">
            <span class="label">酒店名称</span>
            <span class="value">{{ currentPayOrder?.hotelName }}</span>
          </div>
          <div class="info-item">
            <span class="label">入住时间</span>
            <span class="value">{{ formatDate(currentPayOrder?.checkInTime) }}</span>
          </div>
          <div class="info-item">
            <span class="label">房型</span>
            <span class="value">{{ currentPayOrder?.roomType }}</span>
          </div>
        </div>
        <div class="pay-actions">
          <el-button
              type="primary"
              @click="confirmPay"
              :loading="payLoading"
              class="confirm-pay-btn"
          >
            确认支付
          </el-button>
          <el-button @click="showPayDialog = false">取消</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Clock, Document, Search } from '@element-plus/icons-vue'

// 1. 导入优化后的支付宝支付工具（替换原request直接调用）
import { alipayCommonPay } from '@/utils/payUtil.js'

// 导入组件和API（原有逻辑不变）
import OrderDetail from '@/components/user/hotelOrder/HotelOrderDetail.vue'
import {
  queryAllPageService,
  cancelHotelOrderService,
  getHotelOrderDetailService,
  deleteHotelOrderService
} from '@/api/userHotelOrder'

const router = useRouter()

// 响应式数据（原有逻辑不变）
const orderList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showDetailDialog = ref(false)
const showPayDialog = ref(false)
const currentOrderDetail = ref(null)
const currentPayOrder = ref(null)
const payLoading = ref(false) // 控制所有支付按钮的加载状态
const filterStatus = ref('all')
const searchKeyword = ref('')

// 订单状态类型映射（原有逻辑不变）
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

// 订单状态文本映射（原有逻辑不变）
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

// 根据订单状态获取价格颜色（原有逻辑不变）
const getPriceColor = (status) => {
  const colorMap = {
    'to_pay': 'price-warning',
    'paid': 'price-success',
    'checked_in': 'price-primary',
    'completed': 'price-info',
    'cancelled': 'price-danger'
  }
  return colorMap[status] || 'price-info'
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

// 加载全部订单列表（原有逻辑不变，作为支付后刷新回调）
const loadAllOrders = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: filterStatus.value !== 'all' ? filterStatus.value : undefined,
      keyword: searchKeyword.value || undefined
    }
    const response = await queryAllPageService(params)
    if (response.flag) {
      orderList.value = response.data.data || []
      total.value = response.data.total || 0
    } else {
      ElMessage.error(response.message || '加载订单失败')
    }
  } catch (error) {
    console.error('加载全部订单失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

// 查看订单详情（原有逻辑不变）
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

// 打开支付确认弹窗（原有逻辑不变）
const handlePay = (order) => {
  currentPayOrder.value = order
  showPayDialog.value = true
}

// 从详情页打开支付弹窗（原有逻辑不变）
const handlePayFromDetail = (order) => {
  showDetailDialog.value = false
  currentPayOrder.value = order
  showPayDialog.value = true
}

// 2. 核心修改：确认支付（新窗口方案，替换原表单提交）
const confirmPay = async () => {
  if (!currentPayOrder.value) return

  // 调用支付工具：传入订单号、加载状态控制、订单刷新回调
  await alipayCommonPay({
    orderNo: currentPayOrder.value.orderNo, // 酒店订单号（HT前缀，后端自动识别）
    setPayLoading: (loading) => payLoading.value = loading, // 同步支付按钮loading
    refreshOrderList: loadAllOrders // 支付窗口关闭后，自动刷新全部订单列表
  })

  // 支付发起后关闭弹窗（用户在新窗口操作）
  showPayDialog.value = false
  currentPayOrder.value = null
}

// 联系酒店（原有逻辑不变）
const handleContactHotel = (order) => {
  ElMessage.info(`联系酒店: ${order.hotelName}`)
}

// 取消订单（原有逻辑不变）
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
      loadAllOrders()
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

// 删除订单（原有逻辑不变）
const handleDelete = async (orderId) => {
  try {
    await ElMessageBox.confirm(
        '确定要删除这个订单吗？删除后将无法查看订单详情。',
        '确认删除',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '再想想',
          type: 'warning'
        }
    )
    const response = await deleteHotelOrderService(orderId)
    if (response.flag) {
      ElMessage.success('删除订单成功')
      const index = orderList.value.findIndex(item => item.orderId === orderId)
      if (index !== -1) {
        orderList.value.splice(index, 1)
        total.value -= 1
      }
    } else {
      ElMessage.error(response.message || '删除订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除订单失败:', error)
      ElMessage.error('删除订单失败')
    }
  }
}

// 搜索（原有逻辑不变）
const handleSearch = () => {
  pageNum.value = 1
  loadAllOrders()
}

// 分页处理（原有逻辑不变）
const handlePageChange = (newPage) => {
  pageNum.value = newPage
  loadAllOrders()
}

// 跳转到酒店列表（原有逻辑不变）
const goToHotelList = () => {
  router.push('/home/hotel')
}

// 生命周期（原有逻辑不变）
onMounted(() => {
  loadAllOrders()
})
</script>

<style scoped>
/* 样式部分完全不变，无需修改 */
.hotel-order-all {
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

.filter-section {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.status-filter {
  width: 120px;
}

.search-input {
  flex: 1;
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
}

.price-warning {
  color: #e6a23c; /* 待支付 - 橙色 */
}

.price-success {
  color: #67c23a; /* 待入住 - 绿色 */
}

.price-primary {
  color: #409eff; /* 已入住 - 蓝色 */
}

.price-info {
  color: #909399; /* 已完成 - 灰色 */
}

.price-danger {
  color: #f56c6c; /* 已取消 - 红色 */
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

.pay-btn {
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  border: none;
}

.cancel-btn {
  border-color: #dcdfe6;
  color: #606266;
}

.detail-btn {
  border-color: #409eff;
  color: #409eff;
}

.contact-btn {
  border-color: #67c23a;
  color: #67c23a;
}

.delete-btn {
  border-color: #f56c6c;
  color: #f56c6c;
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

/* 支付确认 */
.pay-confirm {
  padding: 8px 0;
}

.pay-amount {
  text-align: center;
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;
}

.amount-label {
  font-size: 14px;
  margin-bottom: 8px;
  opacity: 0.9;
}

.amount-value {
  font-size: 32px;
  font-weight: 600;
}

.pay-info {
  margin-bottom: 24px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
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
}

.pay-actions {
  display: flex;
  gap: 12px;
}

.confirm-pay-btn {
  flex: 1;
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  border: none;
  padding: 12px;
  font-size: 16px;
}

/* 移动端适配 */
@media (max-width: 480px) {
  .hotel-order-all {
    padding: 8px;
  }

  .filter-section {
    flex-direction: column;
    padding: 8px;
  }

  .status-filter {
    width: 100%;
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

  .pay-amount {
    padding: 16px;
  }

  .amount-value {
    font-size: 28px;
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