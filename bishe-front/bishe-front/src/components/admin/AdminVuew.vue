<template>
  <div class="visual-container">
    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="酒店订单可视化" name="hotel"></el-tab-pane>
      <el-tab-pane label="旅游订单可视化" name="travel"></el-tab-pane>
    </el-tabs>

    <!-- 选择器区域 -->
    <div class="selector-container">
      <el-select
          v-model="selectedId"
          placeholder="请选择"
          clearable
          @change="handleSelectChange"
          style="width: 300px"
      >
        <el-option
            v-for="item in optionList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
        ></el-option>
      </el-select>
    </div>

    <!-- 加载状态 -->
    <el-loading v-loading="loading" target=".chart-container" text="正在加载数据...">
      <div class="chart-container">
        <!-- 状态统计图表 -->
        <div class="chart-item">
          <h3>{{ activeTab === 'hotel' ? '酒店订单状态统计' : '旅游订单状态统计' }}</h3>
          <div ref="statusChartRef" class="chart-wrapper"></div>
        </div>

        <!-- 折线图 -->
        <div class="chart-item">
          <h3>{{ activeTab === 'hotel' ? '酒店每日有效订单趋势' : '旅游每日有效订单趋势' }}</h3>
          <div ref="lineChartRef" class="chart-wrapper"></div>
        </div>
      </div>
    </el-loading>
  </div>
</template>

<script setup>
import {ref, onMounted, watch, nextTick, onUnmounted} from 'vue'
import * as echarts from 'echarts'
import {
  queryHotelPageService,
  queryHotelOrderStatsService,
  queryHotelOrderLineChartService,
  queryTravelPageService,
  queryTravelOrderStatsService,
  queryTravelOrderLineChartService
} from '@/api/adminView.js'

// 状态变量
const activeTab = ref('hotel') // 当前激活的标签页
const selectedId = ref('') // 选中的酒店/路线ID
const optionList = ref([]) // 下拉选择列表数据
const loading = ref(false) // 加载状态

// 图表实例
const statusChartRef = ref(null)
const lineChartRef = ref(null)
let statusChart = null
let lineChart = null

// 初始化图表
const initCharts = () => {
  // 状态统计图表
  statusChart = echarts.init(statusChartRef.value)
  // 折线图
  lineChart = echarts.init(lineChartRef.value)
}

// 加载酒店/旅游路线列表
const loadOptionList = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'hotel') {
      const res = await queryHotelPageService({ pageSize: 100 }) // 加载全部酒店
      optionList.value = res.data.data.map(item => ({
        id: item.hotelId,
        name: item.hotelName
      }))
    } else {
      const res = await queryTravelPageService({ pageSize: 100 }) // 加载全部旅游路线
      optionList.value = res.data.data.map(item => ({
        id: item.routeId,
        name: item.routeName
      }))
    }
    selectedId.value = optionList.value.length > 0 ? optionList.value[0].id : ''
  } catch (err) {
    console.error('加载列表失败:', err)
  } finally {
    loading.value = false
  }
}

// 处理标签页切换
const handleTabChange = () => {
  selectedId.value = ''
  clearCharts()
  loadOptionList()
}

// 处理选择器变化
const handleSelectChange = async (id) => {
  if (!id) {
    clearCharts()
    return
  }
  loading.value = true
  try {
    // 并行请求统计数据和折线图数据
    // 修正后的 handleSelectChange 核心逻辑
    if (activeTab.value === 'hotel') {
      const [statsRes, lineRes] = await Promise.all([
        queryHotelOrderStatsService(id),
        queryHotelOrderLineChartService(id)
      ])
      // 兜底：若统计信息不存在，传空对象
      const statsData = statsRes.data?.['统计信息'] || {}
      const lineChartData = lineRes.data || { dates: [], orderCounts: [], totalAmounts: [] }
      renderStatusChart(statsData)
      renderLineChart(lineChartData)
    } else {
      const [statsRes, lineRes] = await Promise.all([
        queryTravelOrderStatsService(id),
        queryTravelOrderLineChartService(id)
      ])
      const statsData = statsRes.data?.['统计信息'] || {}
      const lineChartData = lineRes.data || { dates: [], orderCounts: [], totalAmounts: [] }
      renderStatusChart(statsData)
      renderLineChart(lineChartData)
    }
  } catch (err) {
    console.error('加载数据失败:', err)
  } finally {
    loading.value = false
  }
}

// 渲染状态统计图表
const renderStatusChart = (statsData) => {
  const statusMap = {
    'paid': '已支付',
    'completed': '已完成',
    'to_pay': '待支付',
    'cancelled': '已取消'
  }

  const labels = Object.keys(statsData).map(key => statusMap[key] || key)
  const counts = Object.values(statsData).map(item => item.count)
  const amounts = Object.values(statsData).map(item => item.totalAmount)

  statusChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    legend: {
      data: ['订单数量', '订单金额(元)']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: { type: 'category', data: labels },
    yAxis: [
      { type: 'value', name: '数量' },
      { type: 'value', name: '金额', position: 'right' }
    ],
    series: [
      {
        name: '订单数量',
        type: 'bar',
        data: counts,
        yAxisIndex: 0
      },
      {
        name: '订单金额(元)',
        type: 'line',
        data: amounts,
        yAxisIndex: 1,
        lineStyle: { width: 3 }
      }
    ]
  })
}

// 渲染折线图
const renderLineChart = (lineData) => {
  lineChart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['每日订单数', '每日总金额(元)']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: lineData.dates
    },
    yAxis: [
      { type: 'value', name: '订单数' },
      { type: 'value', name: '金额', position: 'right' }
    ],
    series: [
      {
        name: '每日订单数',
        type: 'line',
        stack: 'Total',
        data: lineData.orderCounts,
        yAxisIndex: 0,
        smooth: true
      },
      {
        name: '每日总金额(元)',
        type: 'line',
        stack: 'Total',
        data: lineData.totalAmounts,
        yAxisIndex: 1,
        smooth: true,
        lineStyle: { color: '#ff4d4f' }
      }
    ]
  })
}

// 清空图表
const clearCharts = () => {
  if (statusChart) statusChart.clear()
  if (lineChart) lineChart.clear()
}

// 监听窗口大小变化，重绘图表
const handleResize = () => {
  if (statusChart) statusChart.resize()
  if (lineChart) lineChart.resize()
}

// 初始化
onMounted(() => {
  initCharts()
  loadOptionList()
  window.addEventListener('resize', handleResize)
})

// 清理
watch(
    () => activeTab.value,
    () => {
      nextTick(() => {
        handleResize()
      })
    }
)

// 组件卸载时销毁图表
onUnmounted(() => {
  if (statusChart) statusChart.dispose()
  if (lineChart) lineChart.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.visual-container {
  padding: 20px;
}

.selector-container {
  margin: 20px 0;
}

.chart-container {
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.chart-item {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.chart-wrapper {
  width: 100%;
  height: 400px;
  margin-top: 15px;
}

h3 {
  margin: 0;
  color: #333;
  font-size: 16px;
  font-weight: 500;
}
</style>