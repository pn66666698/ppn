<template>
  <div class="travel-order-all">
    <!-- 顶部标题 -->
    <div class="page-header">
      <h1 class="page-title">全部旅游订单</h1>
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
            >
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

          <div class="detail-row" v-if="order.departureTime">
            <div class="detail-item">
              <span class="label">出行时间</span>
              <span class="value">{{ formatDate(order.departureTime) }}</span>
            </div>
            <div class="detail-item" v-if="order.payTime">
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
            <span class="price-label">订单金额</span>
            <span class="price-amount" :class="getPriceColor(order.orderStatus)">
              ¥{{ order.totalPrice }}
            </span>
          </div>
          <div class="order-actions">
            <!-- 待支付订单操作：绑定支付加载状态 -->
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
                  @click.stop="handleCancel(order)"
              >
                取消订单
              </el-button>
            </template>

            <!-- 待出行订单操作 -->
            <template v-else-if="order.orderStatus === 'paid'">
              <el-button
                  size="small"
                  class="detail-btn"
                  @click.stop="handleViewDetail(order.orderId)"
              >
                查看详情
              </el-button>
            </template>

            <!-- 已出行订单操作 -->
            <template v-else-if="order.orderStatus === 'checked'">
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
        <div class="empty-desc">您还没有旅游订单</div>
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

    <!-- 订单详情对话框（确保闭合） -->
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
              <el-tag :type="getOrderStatusType(currentOrderDetail.orderStatus)" size="small">
                {{ getOrderStatusText(currentOrderDetail.orderStatus) }}
              </el-tag>
            </div>
            <div class="detail-item">
              <span class="label">创建时间</span>
              <span class="value">{{ formatTime(currentOrderDetail.createTime) }}</span>
            </div>
            <div class="detail-item" v-if="currentOrderDetail.payTime">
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
              >
            </div>
            <div class="route-content">
              <h4 class="route-name">{{ currentOrderDetail.routeName }}</h4>
              <p class="route-desc">{{ currentOrderDetail.routeDesc || '暂无线路描述' }}</p>
              <div class="route-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ currentOrderDetail.startPlace }} → {{ currentOrderDetail.endPlace }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ currentOrderDetail.duration || '暂无时长信息' }}
                </span>
                <span class="meta-item" v-if="currentOrderDetail.departureTime">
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
              <span class="value">{{ currentOrderDetail.contactName || '暂无' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系电话</span>
              <span class="value">{{ currentOrderDetail.contactPhone || '暂无' }}</span>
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
              <span class="traveler-name">{{ traveler.name || '未填写' }}</span>
              <span class="traveler-idCard">{{ traveler.idCard || '未填写' }}</span>
            </div>
          </div>
        </div>

        <!-- 价格信息 -->
        <div class="detail-section">
          <h3 class="section-title">价格信息</h3>
          <div class="price-info">
            <div class="price-item">
              <span class="label">线路价格</span>
              <span class="value">¥{{ currentOrderDetail.routePrice || 0 }}</span>
            </div>
            <div class="price-item total">
              <span class="label">订单总价</span>
              <span class="value">¥{{ currentOrderDetail.totalPrice || 0 }}</span>
            </div>
          </div>
        </div>

        <!-- 操作按钮：详情页支付按钮绑定加载状态 -->
        <div class="detail-actions">
          <el-button
              v-if="currentOrderDetail.orderStatus === 'to_pay'"
              type="primary"
              @click="handlePayFromDetail(currentOrderDetail)"
              :loading="payLoading"
          >
            立即支付
          </el-button>
          <el-button
              v-if="currentOrderDetail.orderStatus === 'to_pay' || currentOrderDetail.orderStatus === 'paid'"
              type="warning"
              @click="handleCancel(currentOrderDetail)"
          >
            取消订单
          </el-button>
          <el-button
              v-if="currentOrderDetail.orderStatus === 'completed' || currentOrderDetail.orderStatus === 'cancelled'"
              type="danger"
              @click="handleDelete(currentOrderDetail.orderId)"
          >
            删除订单
          </el-button>
          <el-button @click="handleContactService(currentOrderDetail)">
            联系客服
          </el-button>
          <el-button type="primary" @click="showDetailDialog = false">
            关闭
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 支付确认对话框（确保闭合） -->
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
          <div class="amount-value">¥{{ currentPayOrder?.totalPrice || 0 }}</div>
        </div>
        <div class="pay-info">
          <div class="info-item">
            <span class="label">旅游线路</span>
            <span class="value">{{ currentPayOrder?.routeName || '暂无' }}</span>
          </div>
          <div class="info-item">
            <span class="label">出发时间</span>
            <span class="value">{{ currentPayOrder?.departureTime ? formatDateTime(currentPayOrder.departureTime) : '暂无' }}</span>
          </div>
          <div class="info-item">
            <span class="label">行程</span>
            <span class="value">{{ currentPayOrder?.startPlace || '暂无' }} → {{ currentPayOrder?.endPlace || '暂无' }}</span>
          </div>
        </div>
        <div class="pay-actions">
          <el-button type="primary" @click="confirmPay" :loading="payLoading" class="confirm-pay-btn">
            确认支付
          </el-button>
          <el-button @click="showPayDialog = false">取消</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 取消订单确认对话框（确保闭合） -->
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
        <div class="cancel-info" v-if="currentCancelOrder">
          <div class="info-item">
            <span class="label">旅游线路</span>
            <span class="value">{{ currentCancelOrder.routeName || '暂无' }}</span>
          </div>
          <div class="info-item">
            <span class="label">出发时间</span>
            <span class="value">{{ currentCancelOrder.departureTime ? formatDateTime(currentCancelOrder.departureTime) : '暂无' }}</span>
          </div>
          <div class="info-item">
            <span class="label">订单金额</span>
            <span class="value">¥{{ currentCancelOrder.totalPrice || 0 }}</span>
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
import {ref, onMounted} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage, ElMessageBox} from 'element-plus'
import {
  Location,
  Clock,
  Document,
  Calendar,
  Search,
  Warning
} from '@element-plus/icons-vue'

// 1. 导入通用支付宝支付工具（统一传参格式）
import {alipayCommonPay} from '@/utils/payUtil.js'

// 导入旅游订单API
import {
  queryAllPageService,
  cancelTravelOrderService,
  getTravelOrderDetailService,
  deleteTravelOrderService
} from '@/api/userTravelOrder'

const router = useRouter()

// 响应式数据（补充空值默认值）
const orderList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showDetailDialog = ref(false)
const showPayDialog = ref(false)
const showCancelDialog = ref(false)
const currentOrderDetail = ref(null)
const currentPayOrder = ref(null)
const currentCancelOrder = ref(null)
const payLoading = ref(false)
const cancelLoading = ref(false)
const searchKeyword = ref('')

// 订单状态类型映射（统一复用，避免冗余）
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

// 订单状态文本映射（统一复用）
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

// 根据订单状态获取价格颜色（补充默认值）
const getPriceColor = (status) => {
  const colorMap = {
    'to_pay': 'price-warning',
    'paid': 'price-success',
    'checked': 'price-primary',
    'completed': 'price-info',
    'cancelled': 'price-danger'
  }
  return colorMap[status] || 'price-info'
}

// 格式化日期时间（带时分）- 增强空值防御
const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return `${date.toLocaleDateString('zh-CN')} ${date.toLocaleTimeString('zh-CN', {hour: '2-digit', minute: '2-digit'})}`
}

// 格式化日期（仅日期）- 增强空值防御
const formatDate = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleDateString('zh-CN')
}

// 格式化日期时间（完整显示）- 增强空值防御
const formatDateTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  return date.toLocaleString('zh-CN', {hour: '2-digit', minute: '2-digit'})
}

// 获取图片URL - 增强空值防御
const getImageUrl = (imgPath) => {
  if (!imgPath || imgPath.trim() === '') return '/default-travel.jpg'
  if (imgPath.startsWith('http')) return imgPath
  return `/file/${imgPath}`
}

// 图片加载失败处理
const handleImageError = (event) => {
  event.target.src = '/default-travel.jpg'
}

// 解析出行人信息 - 增强错误处理
const parseTravelers = (travelersStr) => {
  try {
    if (!travelersStr || travelersStr.trim() === '') return [] // 处理空字符串
    return JSON.parse(travelersStr)
  } catch (error) {
    console.error('解析出行人信息失败:', error)
    ElMessage.warning('出行人信息格式异常，无法正常显示')
    return []
  }
}

// 加载全部订单列表（保持不变）
const loadAllOrders = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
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

// 查看订单详情 - 增强空值防御
const handleViewDetail = async (orderId) => {
  if (!orderId) return // 防御：订单ID为空不发起请求
  try {
    const response = await getTravelOrderDetailService(orderId)
    if (response.flag) {
      currentOrderDetail.value = response.data || {} // 避免null
      showDetailDialog.value = true
    } else {
      ElMessage.error(response.message || '获取订单详情失败')
    }
  } catch (error) {
    console.error('查看订单详情失败:', error)
    ElMessage.error('查看订单详情失败')
  }
}

// 列表页触发支付 - 增强空值防御
const handlePay = (order) => {
  if (!order || !order.orderNo) { // 防御：订单/订单号为空
    ElMessage.warning('订单信息不完整，无法发起支付')
    return
  }
  currentPayOrder.value = order
  showPayDialog.value = true
}

// 详情页触发支付 - 增强空值防御
const handlePayFromDetail = (order) => {
  if (!order || !order.orderNo) {
    ElMessage.warning('订单信息不完整，无法发起支付')
    return
  }
  showDetailDialog.value = false
  currentPayOrder.value = order
  showPayDialog.value = true
}

// 2. 核心优化：统一支付工具调用格式（传对象参数）
const confirmPay = async () => {
  // 防御：支付订单/订单号为空
  if (!currentPayOrder.value || !currentPayOrder.value.orderNo) {
    ElMessage.error('支付订单信息缺失，请重试')
    showPayDialog.value = false
    return
  }

  // 调用通用支付工具：传递orderNo、setPayLoading、refreshOrderList
  await alipayCommonPay({
    orderNo: currentPayOrder.value.orderNo, // 旅游订单号（后端通过前缀识别）
    setPayLoading: (loading) => payLoading.value = loading, // 同步支付按钮loading
    refreshOrderList: loadAllOrders // 支付后自动刷新订单列表
  })

  // 支付后清理状态（无论成功/失败）
  showPayDialog.value = false
  currentPayOrder.value = null
}

// 联系客服 - 增强空值防御
const handleContactService = (order) => {
  if (!order) return
  ElMessage.info(`联系客服咨询订单: ${order.orderNo || '未知订单号'}`)
}

// 触发取消订单 - 增强空值防御
const handleCancel = (order) => {
  if (!order) return // 防御：订单为空
  currentCancelOrder.value = order
  showCancelDialog.value = true
}

// 确认取消订单 - 增强空值防御
const confirmCancel = async () => {
  // 防御：取消订单/订单ID为空
  if (!currentCancelOrder.value || !currentCancelOrder.value.orderId) {
    ElMessage.error('取消订单信息缺失，请重试')
    showCancelDialog.value = false
    return
  }

  cancelLoading.value = true
  try {
    const response = await cancelTravelOrderService(currentCancelOrder.value.orderId)
    if (response.flag) {
      ElMessage.success('取消订单成功')
      showCancelDialog.value = false
      loadAllOrders() // 刷新订单列表
    } else {
      ElMessage.error(response.message || '取消订单失败')
    }
  } catch (error) {
    console.error('取消订单失败:', error)
    ElMessage.error('取消订单失败')
  } finally {
    // 无论成功/失败，清空取消订单数据
    currentCancelOrder.value = null
    cancelLoading.value = false
  }
}

// 删除订单 - 优化用户体验
const handleDelete = async (orderId) => {
  if (!orderId) return // 防御：订单ID为空
  try {
    const confirmResult = await ElMessageBox.confirm(
        '确定要删除这个订单吗？删除后将无法查看订单详情。',
        '确认删除',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '再想想',
          type: 'warning'
        }
    )
    if (confirmResult !== 'confirm') return

    const response = await deleteTravelOrderService(orderId)
    if (response.flag) {
      ElMessage.success('删除订单成功')
      // 即时移除列表项，无需等待刷新
      const index = orderList.value.findIndex(item => item.orderId === orderId)
      if (index !== -1) {
        orderList.value.splice(index, 1)
        total.value -= 1
      }
    } else {
      ElMessage.error(response.message || '删除订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') { // 忽略用户主动取消
      console.error('删除订单失败:', error)
      ElMessage.error('删除订单失败')
    }
  }
}

// 搜索 - 保持不变
const handleSearch = () => {
  pageNum.value = 1
  loadAllOrders()
}

// 分页处理 - 保持不变
const handlePageChange = (newPage) => {
  pageNum.value = newPage
  loadAllOrders()
}

// 跳转到旅游列表 - 保持不变
const goToTravelList = () => {
  router.push('/home/travel')
}

// 生命周期 - 保持不变
onMounted(() => {
  loadAllOrders()
})
</script>

<style scoped>
/* 样式部分完全不变，保持原有旅游订单样式 */
.travel-order-all {
  padding: 12px;
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 80px; /* 添加底部内边距，防止被底部导航栏遮挡 */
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
  margin-bottom: 16px;
  padding: 12px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.search-input {
  width: 100%;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px; /* 添加底部间距 */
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

.price-warning {
  color: #e6a23c; /* 待支付 - 橙色 */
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
  position: sticky;
  bottom: 20px;
  z-index: 10;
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
  .travel-order-all {
    padding: 8px;
    padding-bottom: 60px; /* 移动端底部内边距调整 */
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

  .pay-amount {
    padding: 16px;
  }

  .amount-value {
    font-size: 28px;
  }

  .pagination-container {
    margin-top: 10px;
    padding: 12px;
    bottom: 10px;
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