<template>
  <div class="travel-order-paid">
    <!-- 顶部标题 -->
    <div class="page-header">
      <h1 class="page-title">已支付旅游订单</h1>
      <div class="order-count" v-if="total > 0">共{{ total }}个订单</div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">

      <el-input
          v-model="searchKeyword"
          placeholder="搜索旅游线路、订单号"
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
        <!-- 旅游线路图片和基本信息 -->
        <div class="travel-basic">
          <div class="travel-image">
            <img
                :src="getImageUrl(order.coverImg)"
                :alt="order.routeName"
                @error="handleImageError"
            />
          </div>
          <div class="travel-info">
            <h3 class="route-name">{{ order.routeName }}</h3>
            <div class="route-desc">
              <span class="route-route">{{ order.startPlace }} → {{ order.endPlace }}</span>
              <span class="route-duration">{{ order.duration }}</span>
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
              <span class="label">订单号</span>
              <span class="value">{{ order.orderNo }}</span>
            </div>
            <div class="detail-item">
              <span class="label">下单时间</span>
              <span class="value">{{ formatTime(order.orderTime) }}</span>
            </div>
          </div>

          <div class="detail-row">
            <div class="detail-item">
              <span class="label">出行时间</span>
              <span class="value">{{ formatDate(order.departureTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">支付时间</span>
              <span class="value">{{ formatTime(order.payTime) }}</span>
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
            <span class="price-label">实付金额</span>
            <span class="price-amount" :class="getPriceColor(order.orderStatus)">
              ¥{{ order.totalPrice }}
            </span>
          </div>
          <div class="order-actions">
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
                @click.stop="handleContactService(order)"
            >
              联系客服
            </el-button>
            <el-button
                v-if="order.orderStatus === 'completed' || order.orderStatus === 'cancelled'"
                type="danger"
                size="small"
                class="delete-btn"
                @click.stop="handleDelete(order.orderId)"
            >
              删除订单
            </el-button>
          </div>
        </div>

        <!-- 倒计时提示（仅待出行订单显示） -->
        <div v-if="order.orderStatus === 'paid' && getDaysUntilDeparture(order.departureTime) > 0"
             class="countdown-tip">
          <el-icon><Clock /></el-icon>
          <span>距离出行还有 {{ getDaysUntilDeparture(order.departureTime) }} 天</span>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="orderList.length === 0 && !loading" class="empty-state">
        <div class="empty-image">
          <el-icon><Document /></el-icon>
        </div>
        <div class="empty-text">暂无已支付订单</div>
        <div class="empty-desc">您还没有已支付的旅游订单</div>
        <el-button type="primary" @click="goToTravelList" class="empty-btn">
          去预订旅游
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
        title="旅游订单详情"
        width="95%"
        class="mobile-dialog"
        :close-on-click-modal="false"
    >
      <div v-if="currentOrderDetail" class="travel-order-detail">
        <!-- 订单基本信息 -->
        <div class="detail-section">
          <h3 class="section-title">订单信息</h3>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">订单号</span>
              <span class="value">{{ currentOrderDetail.orderNo }}</span>
            </div>
            <div class="detail-item">
              <span class="label">订单状态</span>
              <el-tag :type="getStatusType(currentOrderDetail.orderStatus)" size="small">
                {{ getStatusText(currentOrderDetail.orderStatus) }}
              </el-tag>
            </div>
            <div class="detail-item">
              <span class="label">创建时间</span>
              <span class="value">{{ formatTime(currentOrderDetail.createTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">支付时间</span>
              <span class="value">{{ formatTime(currentOrderDetail.payTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">更新时间</span>
              <span class="value">{{ formatTime(currentOrderDetail.updateTime) }}</span>
            </div>
          </div>
        </div>

        <!-- 旅游线路信息 -->
        <div class="detail-section">
          <h3 class="section-title">旅游线路</h3>
          <div class="route-info">
            <div class="route-image">
              <img
                  :src="getImageUrl(currentOrderDetail.coverImg)"
                  :alt="currentOrderDetail.routeName"
                  @error="handleImageError"
              />
            </div>
            <div class="route-content">
              <h4 class="route-name">{{ currentOrderDetail.routeName }}</h4>
              <p class="route-desc">{{ currentOrderDetail.routeDesc }}</p>
              <div class="route-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ currentOrderDetail.startPlace }} → {{ currentOrderDetail.endPlace }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ currentOrderDetail.duration }}
                </span>
                <span class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  出发时间：{{ formatDateTime(currentOrderDetail.departureTime) }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <!-- 联系人信息 -->
        <div class="detail-section">
          <h3 class="section-title">联系人信息</h3>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">联系人</span>
              <span class="value">{{ currentOrderDetail.contactName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系电话</span>
              <span class="value">{{ currentOrderDetail.contactPhone }}</span>
            </div>
          </div>
        </div>

        <!-- 出行人信息 -->
        <div class="detail-section" v-if="currentOrderDetail.travelers">
          <h3 class="section-title">出行人信息</h3>
          <div class="travelers-list">
            <div
                v-for="(traveler, index) in parseTravelers(currentOrderDetail.travelers)"
                :key="index"
                class="traveler-item"
            >
              <span class="traveler-name">{{ traveler.name }}</span>
              <span class="traveler-idCard">{{ traveler.idcard }}</span>
            </div>
          </div>
        </div>

        <!-- 价格信息 -->
        <div class="detail-section">
          <h3 class="section-title">价格信息</h3>
          <div class="price-info">
            <div class="price-item">
              <span class="label">线路价格</span>
              <span class="value">¥{{ currentOrderDetail.routePrice }}</span>
            </div>
            <div class="price-item total">
              <span class="label">实付金额</span>
              <span class="value">¥{{ currentOrderDetail.totalPrice }}</span>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="detail-actions">

          <el-button @click="handleContactService(currentOrderDetail)">
            联系客服
          </el-button>
          <el-button type="primary" @click="showDetailDialog = false">
            关闭
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 取消订单确认对话框 -->
    <el-dialog
        v-model="showCancelDialog"
        title="取消订单"
        width="90%"
        class="mobile-dialog"
        :close-on-click-modal="false"
    >
      <div class="cancel-confirm">
        <div class="cancel-warning">
          <el-icon><Warning /></el-icon>
          <span>取消订单后，将无法恢复</span>
        </div>
        <div class="cancel-info">
          <div class="info-item">
            <span class="label">旅游线路</span>
            <span class="value">{{ currentCancelOrder?.routeName }}</span>
          </div>
          <div class="info-item">
            <span class="label">出发时间</span>
            <span class="value">{{ formatDateTime(currentCancelOrder?.departureTime) }}</span>
          </div>
          <div class="info-item">
            <span class="label">实付金额</span>
            <span class="value">¥{{ currentCancelOrder?.totalPrice }}</span>
          </div>
        </div>
        <div class="cancel-tips">
          <p>取消说明：</p>
          <ul>
            <li>出行前7天以上取消，退款100%</li>
            <li>出行前3-7天取消，退款70%</li>
            <li>出行前1-3天取消，退款50%</li>
            <li>出行当天取消，不予退款</li>
          </ul>
        </div>
        <div class="cancel-actions">
          <el-button type="primary" @click="confirmCancel" :loading="cancelLoading" class="confirm-cancel-btn">
            确认取消
          </el-button>
          <el-button @click="showCancelDialog = false">再想想</el-button>
        </div>
      </div>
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
  Document,
  Calendar,
  Search,
  Warning
} from '@element-plus/icons-vue'

// 导入API
import {
  queryPaidPageService,
  cancelTravelOrderService,
  getTravelOrderDetailService,
  deleteTravelOrderService
} from '@/api/userTravelOrder'

const router = useRouter()

// 响应式数据
const orderList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showDetailDialog = ref(false)
const showCancelDialog = ref(false)
const currentOrderDetail = ref(null)
const currentCancelOrder = ref(null)
const cancelLoading = ref(false)
const filterStatus = ref('all')
const searchKeyword = ref('')

// 订单状态类型映射
const getOrderStatusType = (status) => {
  const typeMap = {
    'to_pay': 'warning',
    'paid': 'success',
    'checked': 'primary',
    'completed': 'info',
    'cancelled': 'danger'
  }
  return typeMap[status] || 'info'
}

// 订单状态文本映射
const getOrderStatusText = (status) => {
  const textMap = {
    'to_pay': '待支付',
    'paid': '待出行',
    'checked': '已出行',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return textMap[status] || status
}

// 详情对话框状态映射
const getStatusType = (status) => {
  return getOrderStatusType(status)
}

const getStatusText = (status) => {
  return getOrderStatusText(status)
}

// 根据订单状态获取价格颜色
const getPriceColor = (status) => {
  const colorMap = {
    'paid': 'price-success',
    'checked': 'price-primary',
    'completed': 'price-info',
    'cancelled': 'price-danger'
  }
  return colorMap[status] || 'price-info'
}

// 格式化日期时间
const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleDateString('zh-CN') + ' ' +
      date.toLocaleTimeString('zh-CN', {hour: '2-digit', minute:'2-digit'})
}

// 格式化日期时间（不显示时间）
const formatDate = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleDateString('zh-CN')
}

// 格式化日期时间（完整显示）
const formatDateTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN')
}

// 获取图片URL
const getImageUrl = (imgPath) => {
  if (!imgPath) return '/default-travel.jpg'
  if (imgPath.startsWith('http')) return imgPath
  return `/file/${imgPath}`
}

// 图片加载失败处理
const handleImageError = (event) => {
  event.target.src = '/default-travel.jpg'
}

// 解析出行人信息
const parseTravelers = (travelersStr) => {
  try {
    return JSON.parse(travelersStr)
  } catch (error) {
    console.error('解析出行人信息失败:', error)
    return []
  }
}

// 计算距离出行的天数
const getDaysUntilDeparture = (departureTime) => {
  if (!departureTime) return 0
  const now = new Date()
  const departure = new Date(departureTime)
  const diffTime = departure.getTime() - now.getTime()
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return diffDays > 0 ? diffDays : 0
}

// 加载已支付订单列表
const loadPaidOrders = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: filterStatus.value !== 'all' ? filterStatus.value : undefined,
      key: searchKeyword.value || undefined
    }

    const response = await queryPaidPageService(params)
    if (response.flag) {
      orderList.value = response.data.data || []
      total.value = response.data.total || 0
    } else {
      ElMessage.error(response.message || '加载订单失败')
    }
  } catch (error) {
    console.error('加载已支付订单失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

// 查看订单详情
const handleViewDetail = async (orderId) => {
  try {
    const response = await getTravelOrderDetailService(orderId)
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

// 联系客服
const handleContactService = (order) => {
  ElMessage.info(`联系客服咨询订单: ${order.orderNo}`)
  // 在实际项目中，这里可以弹出客服联系方式或直接拨打客服电话
}

// 取消订单
const handleCancel = (order) => {
  currentCancelOrder.value = order
  showCancelDialog.value = true
}

// 确认取消订单
const confirmCancel = async () => {
  if (!currentCancelOrder.value) return

  cancelLoading.value = true
  try {
    const response = await cancelTravelOrderService(currentCancelOrder.value.orderId)
    if (response.flag) {
      ElMessage.success('取消订单成功')
      showCancelDialog.value = false
      currentCancelOrder.value = null

      // 重新加载订单列表
      loadPaidOrders()
    } else {
      ElMessage.error(response.message || '取消订单失败')
    }
  } catch (error) {
    console.error('取消订单失败:', error)
    ElMessage.error('取消订单失败')
  } finally {
    cancelLoading.value = false
  }
}

// 删除订单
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

    const response = await deleteTravelOrderService(orderId)
    if (response.flag) {
      ElMessage.success('删除订单成功')
      // 从列表中移除已删除的订单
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

// 筛选条件变化
const handleFilterChange = () => {
  pageNum.value = 1
  loadPaidOrders()
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadPaidOrders()
}

// 分页处理
const handlePageChange = (newPage) => {
  pageNum.value = newPage
  loadPaidOrders()
}

// 跳转到旅游列表
const goToTravelList = () => {
  router.push('/home/travel')
}

// 生命周期
onMounted(() => {
  loadPaidOrders()
})
</script>

<style scoped>
.travel-order-paid {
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
  position: relative;
}

.order-card:active {
  transform: scale(0.98);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.12);
}

.travel-basic {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.travel-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.travel-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.travel-info {
  flex: 1;
  min-width: 0;
}

.route-name {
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

.route-desc {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.route-route {
  font-size: 14px;
  color: #606266;
}

.route-duration {
  font-size: 13px;
  color: #909399;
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

.price-success {
  color: #67c23a; /* 待出行 - 绿色 */
}

.price-primary {
  color: #409eff; /* 已出行 - 蓝色 */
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

.delete-btn {
  border-color: #f56c6c;
  color: #f56c6c;
}

.countdown-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #e6a23c;
  padding: 6px 8px;
  background: #fdf6ec;
  border-radius: 4px;
  margin-top: 8px;
}

.countdown-tip .el-icon {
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

/* 订单详情样式 */
.travel-order-detail {
  padding: 8px 0;
}

.detail-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #e0e0e0;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.route-info {
  display: flex;
  gap: 16px;
}

.route-image {
  width: 100px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.route-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.route-content {
  flex: 1;
}

.route-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.route-desc {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
  line-height: 1.4;
}

.route-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.travelers-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.traveler-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #fff;
  border-radius: 6px;
  border: 1px solid #e0e0e0;
}

.traveler-name {
  font-weight: 500;
  color: #303133;
}

.traveler-idCard {
  font-size: 13px;
  color: #909399;
}

.price-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.price-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.price-item.total {
  border-top: 1px solid #e0e0e0;
  padding-top: 12px;
  margin-top: 4px;
}

.price-item .label {
  color: #606266;
}

.price-item .value {
  font-weight: 500;
  color: #303133;
}

.price-item.total .value {
  font-size: 18px;
  font-weight: 600;
  color: #67c23a;
}

.detail-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #e0e0e0;
}

/* 取消订单确认样式 */
.cancel-confirm {
  padding: 8px 0;
}

.cancel-warning {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  background: #fef0f0;
  border-radius: 8px;
  margin-bottom: 20px;
  color: #f56c6c;
}

.cancel-warning .el-icon {
  font-size: 20px;
}

.cancel-info {
  margin-bottom: 20px;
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

.cancel-tips {
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.cancel-tips p {
  font-weight: 500;
  color: #303133;
  margin: 0 0 8px 0;
}

.cancel-tips ul {
  margin: 0;
  padding-left: 20px;
  color: #606266;
}

.cancel-tips li {
  margin-bottom: 4px;
}

.cancel-actions {
  display: flex;
  gap: 12px;
}

.confirm-cancel-btn {
  flex: 1;
  background: linear-gradient(135deg, #e6a23c, #d48806);
  border: none;
  padding: 12px;
  font-size: 16px;
}

/* 移动端适配 */
@media (max-width: 480px) {
  .travel-order-paid {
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

  .travel-image {
    width: 70px;
    height: 70px;
  }

  .route-name {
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

  .route-info {
    flex-direction: column;
  }

  .route-image {
    width: 100%;
    height: 120px;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-actions {
    flex-direction: column;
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
  max-height: 80vh;
  overflow-y: auto;
}
</style>