<template>
  <div class="order-management">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :model="queryParams" :inline="true">
        <el-form-item label="搜索">
          <el-input
              v-model="queryParams.key"
              placeholder="请输入订单号、客户姓名或酒店名称"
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
        <el-table-column prop="hotelName" label="酒店名称" min-width="150" />
        <el-table-column prop="merchantName" label="商家名称" min-width="150" />
        <el-table-column prop="contactName" label="联系人" width="120" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="roomType" label="房型" width="120" />
        <el-table-column prop="roomNum" label="房间数" width="80" align="center" />
        <el-table-column prop="totalPrice" label="总价" width="120" align="right">
          <template #default="scope">
            ¥{{ scope.row.totalPrice.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="orderStatus" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.orderStatus)">
              {{ getStatusText(scope.row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkInTime" label="入住时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.checkInTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkOutTime" label="离店时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.checkOutTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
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
                @click="handleUpdateStatus(scope.row.orderId)"
                :disabled="scope.row.orderStatus !== 'paid'"
            >
              更新状态
            </el-button>
            <el-button
                size="small"
                type="danger"
                link
                @click="handleDelete(scope.row.orderId)"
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
          <!-- 基本信息 -->
          <el-tab-pane label="基本信息" name="basic">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="订单号" :span="2">
                <span class="detail-value">{{ orderDetail.orderNo }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="订单状态">
                <el-tag :type="getStatusType(orderDetail.orderStatus)">
                  {{ getStatusText(orderDetail.orderStatus) }}
                </el-tag>
                <span v-if="orderDetail.orderStatus !== 'paid'" class="status-hint">
                  (只有已支付订单可以更新状态)
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="总价格">
                <span class="detail-value price">¥{{ orderDetail.totalPrice.toFixed(2) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="联系人">
                <span class="detail-value">{{ orderDetail.contactName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="联系电话">
                <span class="detail-value">{{ orderDetail.contactPhone }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="房型">
                <span class="detail-value">{{ orderDetail.roomType }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="房间数">
                <span class="detail-value">{{ orderDetail.roomNum }} 间</span>
              </el-descriptions-item>
              <el-descriptions-item label="入住时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.checkInTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="离店时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.checkOutTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.createTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="支付时间" v-if="orderDetail.payTime">
                <span class="detail-value">{{ formatDateTime(orderDetail.payTime) }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="更新时间">
                <span class="detail-value">{{ formatDateTime(orderDetail.updateTime) }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <!-- 酒店信息 -->
          <el-tab-pane label="酒店信息" name="hotel">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="酒店名称">
                <span class="detail-value">{{ orderDetail.hotelName }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="酒店地址">
                <span class="detail-value">{{ orderDetail.hotelAddress }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="酒店电话">
                <span class="detail-value">{{ orderDetail.hotelPhone }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="酒店星级">
                <span class="detail-value">
                  <el-rate
                      v-model="orderDetail.hotelStarLevel"
                      disabled
                      show-score
                      text-color="#ff9900"
                      score-template="{value} 星"
                  />
                </span>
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

          <!-- 用户信息 -->
          <el-tab-pane label="用户信息" name="user">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="用户昵称">
                <span class="detail-value">{{ orderDetail.userNickname || '未设置' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="用户手机">
                <span class="detail-value">{{ orderDetail.userPhone }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
        </el-tabs>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button
            type="primary"
            @click="handleUpdateStatus(orderDetail.orderId)"
            :disabled="orderDetail.orderStatus !== 'paid'"
        >
          更新状态
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {
  getOrderPage as hotelOrderQueryByPageService,
  getOrderDetail as hotelOrderGetDetailService,
  updateOrderStatus as hotelOrderUpdateStatusService,
  deleteOrder as hotelOrderDeleteService
} from '@/api/hotelMerchantOrder'

// 响应式数据
const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const orderDetail = ref(null)
const activeTab = ref('basic')

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  key: ''
})

// 生命周期
onMounted(() => {
  loadOrderList()
})

// 加载订单列表
const loadOrderList = async () => {
  try {
    loading.value = true
    const response = await hotelOrderQueryByPageService(queryParams)
    if (response.code === 200) {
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
    const response = await hotelOrderGetDetailService(orderId)
    if (response.code === 200) {
      orderDetail.value = response.data
      detailVisible.value = true
      activeTab.value = 'basic' // 重置到基本信息标签
    } else {
      ElMessage.error(response.message || '获取订单详情失败')
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('网络错误，请重试')
  }
}

// 更新订单状态
const handleUpdateStatus = async (orderId) => {
  try {
    // 获取当前订单状态
    let currentStatus = ''
    if (orderDetail.value && orderDetail.value.orderId === orderId) {
      currentStatus = orderDetail.value.orderStatus
    } else {
      // 如果不在详情中，从列表中查找
      const order = orderList.value.find(item => item.orderId === orderId)
      currentStatus = order ? order.orderStatus : ''
    }

    // 检查订单状态是否为已支付
    if (currentStatus !== 'paid') {
      ElMessage.warning('只有已支付的订单才能更新状态')
      return
    }

    await ElMessageBox.confirm('确定要更新此订单状态吗？', '提示', {
      type: 'warning'
    })

    const response = await hotelOrderUpdateStatusService(orderId)
    if (response.code === 200) {
      ElMessage.success('订单状态更新成功')
      // 如果详情对话框打开着，刷新详情数据
      if (detailVisible.value) {
        handleViewDetail(orderId)
      }
      loadOrderList() // 刷新列表
    } else {
      ElMessage.error(response.message || '更新订单状态失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新订单状态失败:', error)
      ElMessage.error('网络错误，请重试')
    }
  }
}

// 删除订单
const handleDelete = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定要删除此订单吗？此操作不可恢复！', '警告', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      confirmButtonClass: 'el-button--danger'
    })

    const response = await hotelOrderDeleteService(orderId)
    if (response.code === 200) {
      ElMessage.success('订单删除成功')
      loadOrderList() // 刷新列表
    } else {
      ElMessage.error(response.message || '删除订单失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除订单失败:', error)
      ElMessage.error('网络错误，请重试')
    }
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
    'confirmed': 'info',
    'checked_in': 'success',
    'checked_out': '',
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
    'confirmed': '已确认',
    'checked_in': '已入住',
    'checked_out': '已离店',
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

.status-hint {
  color: #e6a23c;
  font-size: 12px;
  margin-left: 8px;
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