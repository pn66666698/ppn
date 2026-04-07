<template>
  <div class="admin-require-detail-container">
    <!-- 顶部操作栏 -->
    <div class="detail-header">
      <el-button
          type="primary"
          icon="ArrowLeft"
          @click="handleBack"
          class="back-btn"
          :class="{ 'hover-scale': true }"
      >
        返回列表
      </el-button>
      <div class="title">定制需求详情</div>
    </div>

    <!-- 加载状态 -->
    <el-skeleton
        loading="detailLoading"
        :rows="6"
        class="skeleton-container"
        v-if="detailLoading"
    >
      <template #template>
        <el-card shadow="hover" style="margin-bottom: 16px">
          <div style="height: 200px;"></div>
        </el-card>
      </template>
    </el-skeleton>

    <!-- 详情内容 -->
    <div v-else class="detail-content">
      <!-- 1. 需求基本信息 -->
      <el-card
          shadow="hover"
          class="mb-4 card-custom"
          :class="{ 'fade-in': !detailLoading }"
      >
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><Document /></el-icon>
            需求基本信息
          </div>
        </template>
        <el-descriptions :column="3" border class="descriptions-custom">
          <el-descriptions-item label="需求ID">{{ detailData.require.requireId }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ detailData.require.userId }}</el-descriptions-item>
          <el-descriptions-item label="需求内容">{{ detailData.require.requireContent }}</el-descriptions-item>
          <el-descriptions-item label="需求描述">{{ detailData.require.requireDesc || '无' }}</el-descriptions-item>
          <el-descriptions-item label="预算（元）">{{ detailData.require.budget.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="出行人数">{{ detailData.require.travelPeople }}</el-descriptions-item>
          <el-descriptions-item label="期望天数">{{ detailData.require.expectDays || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="偏好类型">{{ detailData.require.preferType || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detailData.require.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="需求状态">
            <el-tag :type="getStatusTagType(detailData.require.status)" class="tag-custom">
              {{ getStatusText(detailData.require.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detailData.require.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ detailData.require.updateTime }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 2. 定制方案信息 -->
      <el-card
          shadow="hover"
          class="mb-4 card-custom"
          v-if="detailData.canViewPlan && detailData.plan"
          :class="{ 'fade-in': !detailLoading }"
      >
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><Grid /></el-icon>
            定制方案信息
          </div>
        </template>
        <el-descriptions :column="3" border class="descriptions-custom">
          <el-descriptions-item label="方案ID">{{ detailData.plan.planId }}</el-descriptions-item>
          <el-descriptions-item label="方案名称">{{ detailData.plan.planName }}</el-descriptions-item>
          <el-descriptions-item label="方案总预算（元）">{{ detailData.plan.totalBudget.toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="行程总天数">{{ detailData.plan.totalDays }}天</el-descriptions-item>
          <el-descriptions-item label="建议出发日期">{{ detailData.plan.startDate || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="方案状态">
            <el-tag
                type="success"
                v-if="detailData.plan.planStatus === 'published'"
                class="tag-custom"
            >
              已发布
            </el-tag>
            <el-tag
                type="info"
                v-else
                class="tag-custom"
            >
              未发布
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="方案生成时间" :span="3">
            {{ formatDateTime(detailData.plan.createTime) }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 3. 行程明细（核心区域） -->
      <el-card
          shadow="hover"
          class="mb-4 card-custom"
          v-if="detailData.canViewPlan && Object.keys(groupedPlanDetails).length > 0"
          :class="{ 'fade-in': !detailLoading }"
      >
        <template #header>
          <div class="card-header">
            <el-icon class="header-icon"><Timer /></el-icon>
            行程明细
          </div>
        </template>
        <div class="itinerary-detail">
          <!-- 按天数分组渲染 -->
          <div
              v-for="(dayDetails, day) in groupedPlanDetails"
              :key="day"
              class="day-itinerary"
          >
            <div class="day-title">
              <el-icon class="day-icon"><Calendar /></el-icon>
              第 {{ day }} 天
            </div>
            <el-timeline class="timeline-custom">
              <!-- 按时间段排序渲染明细 -->
              <el-timeline-item
                  v-for="detail in dayDetails"
                  :key="detail.detailId"
                  :timestamp="detail.timePeriod"
                  placement="top"
                  :type="getTimelineType(detail)"
                  :color="getTimelineColor(detail)"
              >
                <el-card class="detail-card">
                  <div class="detail-header-row">
                    <div class="detail-title">{{ detail.content }}</div>
                    <div class="detail-cost">¥{{ detail.cost.toFixed(2) }}</div>
                  </div>
                  <div class="detail-type">
                    <el-tag
                        :type="getDetailTagType(detail)"
                        class="detail-tag"
                    >
                      {{ getDetailTagText(detail) }}
                    </el-tag>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </el-card>

      <!-- 无方案/明细提示 -->
      <el-empty
          description="当前需求暂无关联方案"
          v-if="detailData.canViewPlan && !detailData.plan"
          class="empty-custom"
      />
      <el-empty
          description="当前方案暂无行程明细"
          v-if="detailData.canViewPlan && detailData.plan && Object.keys(groupedPlanDetails).length === 0"
          class="empty-custom"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getRequireDetailService,
} from '@/api/adminRequire.js'
import {Calendar, Document, Grid, Timer} from "@element-plus/icons-vue"; // 按需导入图标

// 路由实例
const route = useRoute()
const router = useRouter()

// 详情状态
const detailLoading = ref(true)
const detailData = ref({})
const groupedPlanDetails = ref({}) // 按天数分组的对象，键为天数，值为该天的明细数组

// 页面加载时获取详情
onMounted(() => {
  const requireId = route.params.id
  if (requireId) {
    getDetailData(requireId)
  } else {
    ElMessage.error('需求ID不存在')
    router.push('/admin/require') // 跳回列表页
  }
})

// 获取详情数据
const getDetailData = async (requireId) => {
  detailLoading.value = true
  try {
    const res = await getRequireDetailService(requireId)
    if (res.flag) {
      detailData.value = res.data // 直接绑定接口返回的data
      // 处理行程明细分组：返回按天数分组的对象
      groupedPlanDetails.value = formatPlanDetails(detailData.value.planDetails || [])
    } else {
      ElMessage.error(res.message || '获取详情失败')
      router.push('/admin/require')
    }
  } catch (err) {
    console.error('获取需求详情异常：', err)
    ElMessage.error('系统异常，获取详情失败')
    router.push('/admin/require')
  } finally {
    detailLoading.value = false
  }
}

// 格式化行程明细：按天数分组 + 按时间段排序
const formatPlanDetails = (details) => {
  // 时间段优先级：上午 > 午餐 > 下午 > 晚餐 > 晚上
  const timeOrder = ['上午', '午餐', '下午', '晚餐', '晚上']
  // 1. 按天数分组
  const grouped = details.reduce((acc, item) => {
    const day = item.dayNum
    if (!acc[day]) acc[day] = []
    acc[day].push(item)
    return acc
  }, {})
  // 2. 每个天数内按时间段排序
  Object.keys(grouped).forEach(day => {
    grouped[day].sort((a, b) => {
      return timeOrder.indexOf(a.timePeriod) - timeOrder.indexOf(b.timePeriod)
    })
  })
  return grouped
}

// 状态文本转换
const getStatusText = (status) => {
  const statusMap = {
    to_handle: '待处理',
    handling: '处理中',
    completed: '已完成',
    match_failed: '资源匹配失败',
    generate_error: '生成异常'
  }
  return statusMap[status] || '未知状态'
}

// 状态标签类型
const getStatusTagType = (status) => {
  const typeMap = {
    to_handle: 'info',
    handling: 'warning',
    completed: 'success',
    match_failed: 'danger',
    generate_error: 'danger'
  }
  return typeMap[status] || 'default'
}

// 格式化UTC时间
const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 返回列表页
const handleBack = () => {
  router.push('/admin/custom')
}

// 行程明细：时间线类型（根据明细类型区分）
const getTimelineType = (detail) => {
  if (detail.scenicId) return 'primary'
  if (detail.hotelId) return 'warning'
  if (detail.foodId) return 'success'
  return 'default'
}

// 行程明细：时间线颜色（根据明细类型区分）
const getTimelineColor = (detail) => {
  if (detail.scenicId) return '#409EFF'
  if (detail.hotelId) return '#E6A23C'
  if (detail.foodId) return '#67C23A'
  return '#C0C4CC'
}

// 行程明细：标签类型（根据明细类型区分）
const getDetailTagType = (detail) => {
  if (detail.scenicId) return 'info'
  if (detail.hotelId) return 'warning'
  if (detail.foodId) return 'success'
  return 'default'
}

// 行程明细：标签文本（根据明细类型区分）
const getDetailTagText = (detail) => {
  if (detail.scenicId) return '景点'
  if (detail.hotelId) return '酒店'
  if (detail.foodId) return '美食'
  return '未知'
}
</script>

<style scoped>
/* 全局容器样式 */
.admin-require-detail-container {
  padding: 28px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
  transition: all 0.3s ease;
}

/* 头部操作栏 */
.detail-header {
  display: flex;
  align-items: center;
  margin-bottom: 32px;
}

.back-btn {
  margin-right: 20px;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.hover-scale:hover {
  transform: scale(1.03);
}

.title {
  font-size: 22px;
  font-weight: 600;
  color: #1d2129;
  position: relative;
  padding-left: 12px;
  border-left: 4px solid #409EFF;
}

/* 卡片通用样式 */
.card-custom {
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.card-custom:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

/* 卡片头部样式 */
.card-header {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-icon {
  font-size: 18px;
  color: #409EFF;
}

/* 描述列表样式 */
.descriptions-custom {
  font-size: 14px;
  color: #4e5969;
}

.descriptions-custom .el-descriptions-item__label {
  background-color: #f5f7fa;
  font-weight: 500;
}

/* 标签通用样式 */
.tag-custom {
  border-radius: 4px;
  font-size: 13px;
}

/* 行程明细区域 */
.itinerary-detail {
  margin-top: 20px;
}

.day-itinerary {
  margin-bottom: 36px;
}

.day-title {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 16px;
  color: #409EFF;
  display: flex;
  align-items: center;
  gap: 8px;
}

.day-icon {
  font-size: 18px;
}

.timeline-custom {
  margin-left: 0;
}

.timeline-custom .el-timeline-item__node {
  width: 16px;
  height: 16px;
}

.detail-card {
  border-radius: 6px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.detail-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.detail-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.detail-title {
  font-weight: 500;
  color: #1f2937;
  font-size: 15px;
}

.detail-cost {
  color: #ff4d4f;
  font-size: 14px;
  font-weight: 500;
}

.detail-type {
  margin-top: 4px;
}

.detail-tag {
  border-radius: 4px;
  font-size: 12px;
  padding: 2px 8px;
}

/* 空状态样式 */
.empty-custom {
  margin: 40px 0;
}

/* 加载动画与过渡 */
.skeleton-container {
  margin-bottom: 24px;
}

.fade-in {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 响应式调整 */
@media (max-width: 1200px) {
  .descriptions-custom {
    column-count: 2 !important;
  }
}

@media (max-width: 768px) {
  .admin-require-detail-container {
    padding: 16px;
  }
  .descriptions-custom {
    column-count: 1 !important;
  }
  .day-itinerary {
    margin-bottom: 24px;
  }
}
</style>