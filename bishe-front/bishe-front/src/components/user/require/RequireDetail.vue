<template>
  <div class="require-detail">
    <!-- 头部操作栏 -->
    <div class="detail-header">
      <el-button text @click="$emit('close')" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 需求基本信息 -->
    <div class="detail-section">
      <div class="section-header">
        <h2 class="section-title">需求信息</h2>
        <el-tag :type="getStatusType(detailData.require.status)" size="small">
          {{ getStatusText(detailData.require.status) }}
        </el-tag>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <label class="info-label">需求标题</label>
          <div class="info-value">{{ detailData.require.requireContent }}</div>
        </div>

        <div class="info-item">
          <label class="info-label">出行人数</label>
          <div class="info-value">{{ detailData.require.travelPeople }}人</div>
        </div>

        <div class="info-item" v-if="detailData.require.budget">
          <label class="info-label">预算</label>
          <div class="info-value">¥{{ detailData.require.budget }}</div>
        </div>

        <div class="info-item" v-if="detailData.require.expectDays">
          <label class="info-label">期望天数</label>
          <div class="info-value">{{ detailData.require.expectDays }}天</div>
        </div>

        <div class="info-item" v-if="detailData.require.preferType">
          <label class="info-label">偏好类型</label>
          <div class="info-value">{{ detailData.require.preferType }}</div>
        </div>

        <div class="info-item">
          <label class="info-label">联系电话</label>
          <div class="info-value">{{ detailData.require.contactPhone }}</div>
        </div>

        <div class="info-item full-width">
          <label class="info-label">创建时间</label>
          <div class="info-value">{{ formatTime(detailData.require.createTime) }}</div>
        </div>

        <div class="info-item full-width" v-if="detailData.require.requireDesc">
          <label class="info-label">详细描述</label>
          <div class="info-value desc-text">{{ detailData.require.requireDesc }}</div>
        </div>
      </div>
    </div>

    <!-- 定制方案（只有canViewPlan为true时显示） -->
    <div v-if="detailData.canViewPlan" class="detail-section">
      <div class="section-header">
        <h2 class="section-title">定制方案</h2>
      </div>

      <div v-if="detailData.plan" class="plan-content">
        <!-- 方案概览 -->
        <div class="plan-overview">
          <div class="overview-grid">
            <div class="overview-item">
              <label class="overview-label">方案名称</label>
              <div class="overview-value">{{ detailData.plan.planName }}</div>
            </div>
            <div class="overview-item">
              <label class="overview-label">总预算</label>
              <div class="overview-value price">¥{{ detailData.plan.totalBudget }}</div>
            </div>
            <div class="overview-item">
              <label class="overview-label">行程天数</label>
              <div class="overview-value">{{ detailData.plan.totalDays }}天</div>
            </div>
          </div>
        </div>

        <!-- 行程明细 -->
        <div class="plan-details" v-if="detailData.planDetails && detailData.planDetails.length">
          <div
              v-for="day in getGroupedPlanDetails()"
              :key="day.dayNum"
              class="day-plan"
          >
            <h3 class="day-title">第{{ day.dayNum }}天</h3>

            <div class="timeline">
              <div
                  v-for="detail in day.details"
                  :key="detail.detailId"
                  class="timeline-item"
                  :class="getTimePeriodClass(detail.timePeriod)"
              >
                <div class="timeline-marker">
                  <div class="marker-dot"></div>
                </div>
                <div class="timeline-content">
                  <div class="time-period">{{ detail.timePeriod }}</div>
                  <div class="content-main">{{ detail.content }}</div>
                  <div class="content-cost" v-if="detail.cost">￥{{ detail.cost }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="empty-plan">
          <el-empty description="暂无行程明细" :image-size="80" />
        </div>
      </div>

      <div v-else class="empty-plan">
        <el-empty description="暂无定制方案" :image-size="80" />
      </div>
    </div>

    <!-- 状态提示（canViewPlan为false时显示） -->
    <div v-else class="status-alert">
      <el-alert
          :title="getStatusTip(detailData.require.status)"
          :type="getStatusType(detailData.require.status)"
          :closable="false"
          show-icon
      />
    </div>
  </div>
</template>

<script setup>
import { ArrowLeft } from '@element-plus/icons-vue'

const props = defineProps({
  detailData: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['close'])

// 状态类型映射
const getStatusType = (status) => {
  const typeMap = {
    'to_handle': 'info',
    'handling': 'warning',
    'completed': 'success',
    'cancelled': 'danger',
    'match_failed': 'danger',
    'generate_error': 'danger'
  }
  return typeMap[status] || 'info'
}

// 状态文本映射
const getStatusText = (status) => {
  const textMap = {
    'to_handle': '待处理',
    'handling': '处理中',
    'completed': '已完成',
    'cancelled': '已取消',
    'match_failed': '匹配失败',
    'generate_error': '生成异常'
  }
  return textMap[status] || status
}

// 状态提示信息
const getStatusTip = (status) => {
  const tipMap = {
    'to_handle': '需求已提交，等待系统处理',
    'handling': '系统正在为您生成定制方案',
    'completed': '定制方案已生成，请查看详情',
    'cancelled': '需求已被取消',
    'match_failed': '未能找到符合您需求的资源',
    'generate_error': '方案生成过程中出现异常，请稍后重试'
  }
  return tipMap[status] || ''
}

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', {hour: '2-digit', minute:'2-digit'})
}

// 按天分组计划明细
const getGroupedPlanDetails = () => {
  if (!props.detailData.planDetails) return []

  const grouped = {}
  props.detailData.planDetails.forEach(detail => {
    if (!grouped[detail.dayNum]) {
      grouped[detail.dayNum] = []
    }
    grouped[detail.dayNum].push(detail)
  })

  return Object.keys(grouped).map(dayNum => ({
    dayNum: parseInt(dayNum),
    details: grouped[dayNum].sort((a, b) => {
      const order = { '上午': 1, '午餐': 2, '下午': 3, '晚餐': 4, '晚上': 5 }
      return (order[a.timePeriod] || 6) - (order[b.timePeriod] || 6)
    })
  })).sort((a, b) => a.dayNum - b.dayNum)
}

// 时间段样式类
const getTimePeriodClass = (timePeriod) => {
  const classMap = {
    '上午': 'morning',
    '下午': 'afternoon',
    '晚上': 'evening',
    '午餐': 'lunch',
    '晚餐': 'dinner'
  }
  return classMap[timePeriod] || ''
}
</script>

<style scoped>
.require-detail {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 20px;
}

.detail-header {
  background: #fff;
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
  position: sticky;
  top: 0;
  z-index: 10;
}

.back-btn {
  padding: 0;
  color: #606266;
}

.detail-section {
  background: #fff;
  margin: 12px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.info-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.full-width {
  width: 100%;
}

.info-label {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.info-value {
  font-size: 15px;
  color: #303133;
  word-break: break-word;
}

.desc-text {
  line-height: 1.5;
  padding: 8px;
  background: #f8f9fa;
  border-radius: 6px;
}

.plan-content {
  margin-top: 16px;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.overview-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.overview-label {
  font-size: 13px;
  color: #909399;
}

.overview-value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.overview-value.price {
  color: #e6a23c;
  font-weight: 600;
}

.plan-details {
  margin-top: 20px;
}

.day-plan {
  margin-bottom: 24px;
}

.day-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  padding: 8px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 8px;
}

.timeline {
  position: relative;
  padding-left: 20px;
}

.timeline::before {
  content: '';
  position: absolute;
  left: 6px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: #e4e7ed;
}

.timeline-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16px;
  position: relative;
}

.timeline-marker {
  position: absolute;
  left: -20px;
  top: 8px;
  z-index: 2;
}

.marker-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #409eff;
  border: 2px solid #fff;
  box-shadow: 0 0 0 2px #409eff;
}

.timeline-item.morning .marker-dot { background: #67c23a; box-shadow: 0 0 0 2px #67c23a; }
.timeline-item.afternoon .marker-dot { background: #e6a23c; box-shadow: 0 0 0 2px #e6a23c; }
.timeline-item.evening .marker-dot { background: #f56c6c; box-shadow: 0 0 0 2px #f56c6c; }
.timeline-item.lunch .marker-dot { background: #909399; box-shadow: 0 0 0 2px #909399; }
.timeline-item.dinner .marker-dot { background: #f56c6c; box-shadow: 0 0 0 2px #f56c6c; }

.timeline-content {
  flex: 1;
  background: #f8f9fa;
  padding: 12px;
  border-radius: 8px;
  margin-left: 8px;
}

.time-period {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
  font-weight: 500;
}

.content-main {
  font-size: 15px;
  color: #303133;
  margin-bottom: 4px;
  line-height: 1.4;
}

.content-cost {
  font-size: 14px;
  color: #e6a23c;
  font-weight: 600;
}

.empty-plan {
  padding: 40px 20px;
  text-align: center;
}

.status-alert {
  margin: 12px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .detail-section {
    margin: 8px;
    padding: 12px;
  }

  .section-title {
    font-size: 16px;
  }

  .info-label {
    font-size: 13px;
  }

  .info-value {
    font-size: 14px;
  }

  .overview-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .overview-item {
    padding: 10px;
  }

  .overview-label {
    font-size: 12px;
  }

  .overview-value {
    font-size: 14px;
  }

  .day-title {
    font-size: 15px;
    padding: 6px 10px;
  }

  .timeline-content {
    padding: 10px;
  }

  .time-period {
    font-size: 12px;
  }

  .content-main {
    font-size: 14px;
  }

  .content-cost {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .detail-section {
    margin: 6px;
    padding: 10px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .info-grid {
    gap: 10px;
  }

  .timeline {
    padding-left: 16px;
  }

  .timeline-marker {
    left: -16px;
  }

  .marker-dot {
    width: 10px;
    height: 10px;
  }
}
</style>