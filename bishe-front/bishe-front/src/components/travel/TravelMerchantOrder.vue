<template>
  <div class="order-management">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="搜索">
          <el-input
              v-model="queryParams.key"
              placeholder="请输入订单号、联系人姓名或手机号"
              clearable
              style="width: 300px"
              @keyup.enter="handleSearch"
              @clear="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch" icon="Search">搜索</el-button>
            </template>
          </el-input>
        </el-form-item>

      </el-form>
    </div>

    <!-- 订单列表 -->
    <div class="order-list">
      <el-table
          :data="orderList"
          v-loading="loading"
          stripe
          style="width: 100%"
      >
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="totalPrice" label="总价" width="120" align="right">
          <template #default="scope">
            ¥{{ scope.row.totalPrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.orderStatus)">
              {{ getStatusText(scope.row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderTime" label="下单时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.orderTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.payTime) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button
                size="small"
                type="primary"
                link
                @click="handleViewDetail(scope.row.orderId)"
            >
              详情
            </el-button>
            <el-button
                size="small"
                type="success"
                link
                @click="handleCompleteOrder(scope.row.orderId)"
                :disabled="scope.row.orderStatus !== 'paid'"
            >
              完成订单
            </el-button>
            <el-button
                size="small"
                type="danger"
                link
                @click="handleDeleteOrder(scope.row.orderId)"
                :disabled="!canDelete(scope.row.orderStatus)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
        v-model="detailVisible"
        title="订单详情"
        width="800px"
        :close-on-click-modal="false"
    >
      <div v-if="orderDetail" class="order-detail">
        <el-tabs v-model="activeTab">
          <!-- 订单基本信息 -->
          <el-tab-pane label="订单信息" name="order">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="订单号" :span="2">
                <span class="detail-value">{{ orderDetail.orderNo }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="订单状态">
                <el-tag :type="getStatusType(orderDetail.orderStatus)">
                  {{ getStatusText(orderDetail.orderStatus) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="订单总价">
                <span class="detail-value price">¥{{ orderDetail.totalPrice?.toFixed(2) || '0.00' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="联系人">
                <span class="detail-value">{{ orderDetail.contactName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">
                <span class="detail-value">{{ orderDetail.contactPhone }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="下单时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.orderTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="支付时间" v-if="orderDetail.payTime">
                <span class="detail-value">{{ formatDateTime(orderDetail.payTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.createTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="出行人信息" :span="2" v-if="orderDetail.travelers">
                <div class="travelers-info">
                  <div v-for="(traveler, index) in parseTravelers(orderDetail.travelers)" :key="index" class="traveler-item">
                    {{ traveler.name }} - {{ traveler.idCard }}
                  </div>
                </div>
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <!-- 路线信息 -->
          <el-tab-pane label="路线信息" name="route">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="路线名称">
                <span class="detail-value">{{ orderDetail.routeName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="路线描述">
                <span class="detail-value">{{ orderDetail.routeDesc }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="行程时长">
                <span class="detail-value">{{ orderDetail.duration }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="出发地">
                <span class="detail-value">{{ orderDetail.startPlace }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="目的地">
                <span class="detail-value">{{ orderDetail.endPlace }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="出发时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.departureTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="封面图片" v-if="orderDetail.coverImg">
                <el-image
                    :src="`/file/`+orderDetail.coverImg"
                    style="width: 200px; height: 120px; border-radius: 4px"
                    :preview-src-list="[orderDetail.coverImg]"
                    fit="cover"
                />
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <!-- 用户信息 -->
          <el-tab-pane label="用户信息" name="user">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="用户手机">
                <span class="detail-value">{{ orderDetail.userPhone }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="用户昵称">
                <span class="detail-value">{{ orderDetail.userNickname || '未设置' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="用户邮箱">
                <span class="detail-value">{{ orderDetail.userEmail || '未设置' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="用户头像" v-if="orderDetail.userAvatar">
                <el-image
                    :src="orderDetail.userAvatar"
                    style="width: 80px; height: 80px; border-radius: 50%"
                    :preview-src-list="[orderDetail.userAvatar]"
                />
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <!-- 商家信息 -->
          <el-tab-pane label="商家信息" name="merchant">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="商家名称">
                <span class="detail-value">{{ orderDetail.merchantName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="联系人">
                <span class="detail-value">{{ orderDetail.merchantContactPerson }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">
                <span class="detail-value">{{ orderDetail.merchantContactPhone }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
            type="primary"
            @click="handleCompleteOrder(orderDetail.orderId)"
            :disabled="orderDetail.orderStatus !== 'paid'"
        >
          完成订单
        </el-button>
        <el-button
            type="danger"
            @click="handleDeleteOrder(orderDetail.orderId)"
            :disabled="!canDelete(orderDetail.orderStatus)"
        >
          删除订单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  queryTravelMerchantOrderByPageService,
  getTravelMerchantOrderDetailService,
  updateTravelOrderStatusService,
  deleteTravelOrderService
} from '@/api/travelMerchantOrder'

// 响应式数据
const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const orderDetail = ref(null)
const activeTab = ref('order')

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  key: '',
  status: ''
})

// 生命周期
onMounted(() => {
  loadOrderList()
})

// 加载订单列表
const loadOrderList = async () => {
  try {
    loading.value = true
    const response = await queryTravelMerchantOrderByPageService(queryParams)
    if (response.code === 200) {
      // 适配新的数据结构
      orderList.value = response.data.data || []
      total.value = response.data.total
    } else {
      ElMessage.error(response.message || '获取订单列表失败')
    }
  } catch (error) {
    console.error('加载订单列表失败:', error)
    ElMessage.error('网络错误，请重试')
  } finally {
    loading.value = false
  }
}

// 查看订单详情
const handleViewDetail = async (orderId) => {
  try {
    const response = await getTravelMerchantOrderDetailService(orderId)
    if (response.code === 200) {
      orderDetail.value = response.data
      detailVisible.value = true
      activeTab.value = 'order' // 重置到订单信息标签
    } else {
      ElMessage.error(response.message || '获取订单详情失败')
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('网络错误，请重试')
  }
}

// 完成订单
const handleCompleteOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定要将此订单标记为已完成吗？', '确认操作', {
      type: 'warning'
    })

    const response = await updateTravelOrderStatusService(orderId)
    if (response.code === 200) {
      ElMessage.success('订单已完成')
      // 如果详情对话框打开着，刷新详情数据
      if (detailVisible.value) {
        handleViewDetail(orderId)
      }
      loadOrderList() // 刷新列表
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成订单失败:', error)
      ElMessage.error('网络错误，请重试')
    }
  }
}

// 删除订单
const handleDeleteOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定要删除此订单吗？此操作不可恢复！', '警告', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    })

    const response = await deleteTravelOrderService(orderId)
    if (response.code === 200) {
      ElMessage.success('订单删除成功')
      // 如果详情对话框打开着，关闭对话框
      if (detailVisible.value) {
        detailVisible.value = false
      }
      loadOrderList() // 刷新列表
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除订单失败:', error)
      ElMessage.error('网络错误，请重试')
    }
  }
}

// 检查是否可以删除
const canDelete = (status) => {
  return status === 'completed' || status === 'cancelled'
}

// 解析出行人信息
const parseTravelers = (travelersStr) => {
  if (!travelersStr) return []

  try {
    return JSON.parse(travelersStr)
  } catch (error) {
    console.error('解析出行人信息失败:', error)
    return []
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadOrderList()
}

// 分页处理
const handlePageChange = (page) => {
  queryParams.pageNum = page
  loadOrderList()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadOrderList()
}

// 状态标签类型
const getStatusType = (status) => {
  const statusMap = {
    'to_pay': 'warning',
    'paid': 'primary',
    'completed': 'success',
    'cancelled': 'danger'
  }
  return statusMap[status] || 'info'
}

// 状态文本显示
const getStatusText = (status) => {
  const statusTextMap = {
    'to_pay': '待支付',
    'paid': '已支付',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return statusTextMap[status] || status
}

// 格式化日期时间
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '-'
  try {
    const date = new Date(dateTimeStr)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
      hour12: false
    })
  } catch (error) {
    return dateTimeStr
  }
}
</script>

<style scoped>
.order-management {
  padding: 20px;
  background: #fff;
  border-radius: 4px;
}

.search-area {
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.order-detail {
  padding: 10px;
}

.detail-value {
  font-weight: 500;
}

.detail-value.price {
  color: #f56c6c;
  font-size: 16px;
}

.travelers-info {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
}

.traveler-item {
  padding: 4px 0;
  border-bottom: 1px solid #e4e7ed;
}

.traveler-item:last-child {
  border-bottom: none;
}

:deep(.el-descriptions) {
  margin-top: 10px;
}

:deep(.el-tag) {
  margin: 2px;
}

:deep(.el-tabs__content) {
  padding: 0 10px;
}

:deep(.el-button.is-disabled) {
  color: #c0c4cc !important;
  cursor: not-allowed !important;
}
</style>