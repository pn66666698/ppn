<template>
  <div class="travel-detail">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </button>
      <h1 class="page-title">路线详情</h1>
    </div>

    <!-- 详情内容 -->
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="error" class="error">
      <p>{{ errorMsg }}</p>
      <button @click="fetchRouteDetail">重试</button>
    </div>

    <div v-else-if="routeDetail" class="detail-content">
      <!-- 封面图 -->
      <div class="cover-image">
        <img :src="getImageUrl(routeDetail.coverImg)" :alt="routeDetail.routeName" @error="handleImageError" />
      </div>

      <!-- 基本信息 -->
      <div class="basic-info">
        <h2 class="route-name">{{ routeDetail.routeName }}</h2>
        <p class="route-desc">{{ routeDetail.routeDesc }}</p>
        <div class="price-section">
          <span class="price-label">价格</span>
          <span class="price-amount">¥{{ routeDetail.price }}</span>
        </div>
      </div>

      <!-- 行程信息 -->
      <div class="trip-info">
        <h3 class="section-title">行程信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <el-icon><Clock /></el-icon>
            <span class="label">行程时长</span>
            <span class="value">{{ routeDetail.duration }}</span>
          </div>
          <div class="info-item">
            <el-icon><Location /></el-icon>
            <span class="label">出发地</span>
            <span class="value">{{ routeDetail.startPlace }}</span>
          </div>
          <div class="info-item">
            <el-icon><Location /></el-icon>
            <span class="label">目的地</span>
            <span class="value">{{ routeDetail.endPlace }}</span>
          </div>
        </div>
      </div>

      <!-- 详情图片 -->
      <div v-if="routeDetail.detailImg" class="detail-image">
        <h3 class="section-title">详情图片</h3>
        <img :src="getImageUrl(routeDetail.detailImg)" alt="详情图片" @error="handleImageError" />
      </div>

      <!-- 立即下单按钮 -->
      <div class="booking-actions">
        <el-button type="primary" size="large" class="book-btn" @click="showOrderDialog = true">
          立即下单
        </el-button>
      </div>
    </div>

    <!-- 下单对话框 -->
    <el-dialog
        v-model="showOrderDialog"
        title="填写订单信息"
        width="95%"
        class="mobile-dialog"
        :close-on-click-modal="false"
    >
      <div class="order-form">
        <!-- 联系人信息 -->
        <div class="form-section">
          <h3 class="section-title">联系人信息</h3>
          <el-form
              ref="orderFormRef"
              :model="orderForm"
              :rules="orderRules"
              label-width="80px"
          >
            <el-form-item label="联系人" prop="contactName">
              <el-input
                  v-model="orderForm.contactName"
                  placeholder="请输入联系人姓名"
                  maxlength="20"
              />
            </el-form-item>

            <el-form-item label="联系电话" prop="contactPhone">
              <el-input
                  v-model="orderForm.contactPhone"
                  placeholder="请输入联系人手机号"
                  maxlength="11"
              />
            </el-form-item>
          </el-form>
        </div>

        <!-- 出行人信息 -->
        <div class="form-section">
          <div class="section-header">
            <h3 class="section-title">出行人信息</h3>
            <el-button
                type="primary"
                size="small"
                @click="addTraveler"
                class="add-traveler-btn"
            >
              <el-icon><Plus /></el-icon>
              添加出行人
            </el-button>
          </div>

          <div
              v-for="(traveler, index) in orderForm.travelers"
              :key="index"
              class="traveler-item"
          >
            <div class="traveler-header">
              <span class="traveler-title">出行人 {{ index + 1 }}</span>
              <el-button
                  v-if="orderForm.travelers.length > 1"
                  type="danger"
                  size="small"
                  text
                  @click="removeTraveler(index)"
              >
                <el-icon><Close /></el-icon>
                删除
              </el-button>
            </div>

            <div class="traveler-form">
              <el-form
                  :ref="el => travelerFormRefs[index] = el"
                  :model="traveler"
                  :rules="travelerRules"
                  class="traveler-form-inner"
              >
                <div class="form-row">
                  <el-form-item prop="name" class="form-item">
                    <el-input
                        v-model="traveler.name"
                        placeholder="姓名"
                        maxlength="20"
                    />
                  </el-form-item>

                  <el-form-item prop="idCard" class="form-item">
                    <el-input
                        v-model="traveler.idCard"
                        placeholder="身份证号"
                        maxlength="18"
                    />
                  </el-form-item>
                </div>
              </el-form>
            </div>
          </div>

          <!-- 空状态提示 -->
          <div v-if="orderForm.travelers.length === 0" class="empty-travelers">
            <el-icon><User /></el-icon>
            <p>请至少添加一个出行人</p>
          </div>
        </div>

        <!-- 订单信息确认 -->
        <div class="order-summary">
          <h3 class="section-title">订单信息</h3>
          <div class="summary-item">
            <span class="label">旅游线路</span>
            <span class="value">{{ routeDetail?.routeName }}</span>
          </div>
          <div class="summary-item">
            <span class="label">行程</span>
            <span class="value">{{ routeDetail?.startPlace }} → {{ routeDetail?.endPlace }}</span>
          </div>
          <div class="summary-item">
            <span class="label">出行时间</span>
            <span class="value">{{ formatDateTime(routeDetail?.departureTime) }}</span>
          </div>
          <div class="summary-item total">
            <span class="label">订单金额</span>
            <span class="value">¥{{ routeDetail?.price }}</span>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="dialog-actions">
          <el-button @click="showOrderDialog = false" :disabled="orderLoading">
            取消
          </el-button>
          <el-button
              type="primary"
              @click="handleCreateOrder"
              :loading="orderLoading"
              class="confirm-order-btn"
          >
            {{ orderLoading ? '提交中...' : '确认下单' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 下单成功对话框 -->
    <el-dialog
        v-model="showSuccessDialog"
        title="下单成功"
        width="90%"
        class="mobile-dialog success-dialog"
        :show-close="false"
        :close-on-click-modal="false"
    >
      <div class="success-content">
        <div class="success-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <h3 class="success-title">订单创建成功！</h3>
        <p class="success-order-no">订单号：{{ currentOrderNo }}</p>
        <p class="success-tip">请在15分钟内完成支付，超时订单将自动取消</p>

        <div class="success-actions">
          <el-button @click="goToOrderList">查看订单</el-button>
<!--          <el-button type="primary" @click="goToPay">立即支付</el-button>-->
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Clock,
  Location,
  Calendar,
  Plus,
  Close,
  User,
  CircleCheck
} from '@element-plus/icons-vue'

// 导入API
import { addTravelOrderService } from '@/api/userTravelOrder'
import { getTravelRouteDetailService } from "@/api/travelRoute.js"

const route = useRoute()
const router = useRouter()

const routeDetail = ref(null)
const loading = ref(false)
const error = ref(false)
const errorMsg = ref('')

// 订单相关
const showOrderDialog = ref(false)
const showSuccessDialog = ref(false)
const orderLoading = ref(false)
const currentOrderNo = ref('')
const orderFormRef = ref()
const travelerFormRefs = ref([])

// 订单表单
const orderForm = ref({
  contactName: '',
  contactPhone: '',
  travelers: [
    {
      name: '',
      idCard: ''
    }
  ]
})

// 表单验证规则
const orderRules = {
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系人手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

const travelerRules = {
  name: [
    { required: true, message: '请输入出行人姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的18位身份证号码', trigger: 'blur' }
  ]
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

// 格式化日期时间
const formatDateTime = (timeStr) => {
  if (!timeStr) return '-'
  return new Date(timeStr).toLocaleString('zh-CN')
}

// 获取路线详情
const fetchRouteDetail = async () => {
  const routeId = route.params.id
  if (!routeId) {
    error.value = true
    errorMsg.value = '路线ID不存在'
    return
  }

  loading.value = true
  error.value = false
  try {
    const response = await getTravelRouteDetailService(routeId)
    if (response.flag) {
      routeDetail.value = response.data
    } else {
      error.value = true
      errorMsg.value = response.message || '加载路线详情失败'
    }
  } catch (err) {
    error.value = true
    errorMsg.value = '加载路线详情失败'
    console.error('获取路线详情失败:', err)
  } finally {
    loading.value = false
  }
}

// 添加出行人
const addTraveler = () => {
  orderForm.value.travelers.push({
    name: '',
    idCard: ''
  })

  // 确保表单引用数组同步更新
  nextTick(() => {
    travelerFormRefs.value = [...travelerFormRefs.value]
  })
}

// 移除出行人
const removeTraveler = (index) => {
  if (orderForm.value.travelers.length > 1) {
    orderForm.value.travelers.splice(index, 1)
    travelerFormRefs.value.splice(index, 1)
  } else {
    ElMessage.warning('至少需要保留一个出行人')
  }
}

// 验证所有出行人表单
const validateAllTravelers = async () => {
  if (!travelerFormRefs.value.length) return false

  const results = await Promise.all(
      travelerFormRefs.value.map(formRef =>
          formRef ? formRef.validate().then(() => true).catch(() => false) : Promise.resolve(true)
      )
  )
  return results.every(result => result)
}

// 创建订单
const handleCreateOrder = async () => {
  try {
    // 验证主表单
    if (!orderFormRef.value) {
      ElMessage.error('表单初始化失败，请刷新页面重试')
      return
    }

    const valid = await orderFormRef.value.validate()
    if (!valid) return

    // 验证所有出行人表单
    const travelersValid = await validateAllTravelers()
    if (!travelersValid) {
      ElMessage.error('请正确填写所有出行人信息')
      return
    }

    // 检查是否至少有一个出行人
    if (orderForm.value.travelers.length === 0) {
      ElMessage.error('请至少添加一个出行人')
      return
    }

    // 验证出行人信息是否填写完整
    const hasEmptyTraveler = orderForm.value.travelers.some(traveler =>
        !traveler.name || !traveler.idCard
    )
    if (hasEmptyTraveler) {
      ElMessage.error('请填写完整的出行人信息')
      return
    }

    orderLoading.value = true

    // 准备订单数据
    const orderData = {
      routeId: routeDetail.value.routeId,
      contactName: orderForm.value.contactName,
      contactPhone: orderForm.value.contactPhone,
      travelers: JSON.stringify(orderForm.value.travelers)
    }

    // 调用API创建订单
    const response = await addTravelOrderService(orderData)

    if (response.flag) {
      currentOrderNo.value = response.data
      showOrderDialog.value = false
      showSuccessDialog.value = true

      // 重置表单
      resetOrderForm()

      ElMessage.success('订单创建成功')
    } else {
      ElMessage.error(response.message || '创建订单失败')
    }
  } catch (error) {
    console.error('创建订单失败:', error)
    ElMessage.error('创建订单失败，请重试')
  } finally {
    orderLoading.value = false
  }
}

// 重置订单表单
const resetOrderForm = () => {
  orderForm.value = {
    contactName: '',
    contactPhone: '',
    travelers: [
      {
        name: '',
        idCard: ''
      }
    ]
  }
  travelerFormRefs.value = []
}

// 跳转到订单列表
const goToOrderList = () => {
  showSuccessDialog.value = false
  router.push('/travelAll')
}

// 跳转到支付页面
const goToPay = () => {
  showSuccessDialog.value = false
  ElMessage.info('跳转到支付页面')
  // 这里可以跳转到支付页面
  // router.push(`/mine/travelToPay?orderNo=${currentOrderNo.value}`)
}

onMounted(() => {
  fetchRouteDetail()
})
</script>

<style scoped>
.travel-detail {
  background: #f5f7fa;
  min-height: 100vh;
  padding-bottom: 80px; /* 为底部按钮预留空间 */
}

.top-nav {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  background: linear-gradient(90deg, #4cd964, #5ac8fa);
  color: #fff;
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-btn {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  margin-right: 10px;
  padding: 4px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
}

.loading, .error {
  text-align: center;
  padding: 40px 20px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #1989fa;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error button {
  padding: 6px 12px;
  background: #1989fa;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
  transition: background-color 0.2s;
}

.error button:hover {
  background: #0070cc;
}

.detail-content {
  padding-bottom: 20px;
}

.cover-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.cover-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.basic-info {
  padding: 16px;
  background: #fff;
  margin-bottom: 12px;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.route-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.3;
}

.route-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 16px;
}

.price-section {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price-label {
  font-size: 14px;
  color: #909399;
}

.price-amount {
  font-size: 24px;
  font-weight: 600;
  color: #f5222d;
}

.trip-info, .detail-image {
  padding: 16px;
  background: #fff;
  margin-bottom: 12px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item .el-icon {
  font-size: 16px;
  color: #409eff;
}

.info-item .label {
  font-size: 14px;
  color: #606266;
  width: 80px;
}

.info-item .value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.detail-image img {
  width: 100%;
  border-radius: 8px;
  margin-top: 8px;
}

/* 立即下单按钮样式 */
.booking-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 12px 16px;
  background: #fff;
  border-top: 1px solid #f0f0f0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
  z-index: 99;
}

.book-btn {
  width: 100%;
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  border: none;
  padding: 12px;
  font-size: 16px;
  font-weight: 600;
  height: 48px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.book-btn:hover {
  background: linear-gradient(135deg, #ff5252, #e53935);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
}

.book-btn:active {
  transform: translateY(0);
}

/* 订单表单样式 */
.order-form {
  padding: 8px 0;
}

.form-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.add-traveler-btn {
  padding: 6px 12px;
  border-radius: 6px;
}

.traveler-item {
  background: #fff;
  border-radius: 6px;
  padding: 12px;
  margin-bottom: 12px;
  border: 1px solid #e0e0e0;
  transition: box-shadow 0.2s;
}

.traveler-item:hover {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.traveler-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.traveler-title {
  font-weight: 500;
  color: #303133;
}

.traveler-form {
  margin-top: 8px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.form-item {
  margin-bottom: 0;
}

.empty-travelers {
  text-align: center;
  padding: 20px;
  color: #909399;
  background: #fff;
  border-radius: 6px;
  border: 1px dashed #e0e0e0;
}

.empty-travelers .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
  color: #c0c4cc;
}

.order-summary {
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.summary-item:last-child {
  border-bottom: none;
}

.summary-item.total {
  border-top: 1px solid #e0e0e0;
  padding-top: 12px;
  margin-top: 4px;
  font-weight: 600;
}

.summary-item.total .value {
  color: #f5222d;
  font-size: 18px;
}

.dialog-actions {
  display: flex;
  gap: 12px;
}

.confirm-order-btn {
  flex: 1;
  background: linear-gradient(135deg, #ff6b6b, #ee5a52);
  border: none;
  padding: 12px;
  font-size: 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.confirm-order-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #ff5252, #e53935);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
}

/* 成功对话框样式 */
.success-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.success-content {
  padding: 24px;
  text-align: center;
}

.success-icon {
  font-size: 64px;
  color: #67c23a;
  margin-bottom: 16px;
}

.success-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.success-order-no {
  font-size: 14px;
  color: #606266;
  margin: 0 0 8px 0;
  word-break: break-all;
  background: #f8f9fa;
  padding: 8px 12px;
  border-radius: 4px;
}

.success-tip {
  font-size: 13px;
  color: #909399;
  margin: 0 0 20px 0;
}

.success-actions {
  display: flex;
  gap: 12px;
}

.success-actions .el-button {
  flex: 1;
  border-radius: 6px;
}

/* 移动端适配 */
@media (max-width: 480px) {
  .travel-detail {
    padding-bottom: 70px;
  }

  .cover-image {
    height: 180px;
  }

  .basic-info, .trip-info, .detail-image {
    padding: 12px;
    margin: 0 12px 12px 12px;
  }

  .route-name {
    font-size: 18px;
  }

  .price-amount {
    font-size: 22px;
  }

  .booking-actions {
    padding: 10px 12px;
  }

  .book-btn {
    height: 44px;
    font-size: 15px;
  }

  .form-row {
    grid-template-columns: 1fr;
    gap: 0;
  }

  .traveler-item {
    padding: 8px;
  }

  .success-content {
    padding: 16px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .add-traveler-btn {
    align-self: flex-end;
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

:deep(.mobile-dialog .el-dialog__footer) {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>