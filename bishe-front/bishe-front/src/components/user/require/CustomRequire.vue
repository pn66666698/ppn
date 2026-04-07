<template>
  <div class="travel-page">
    <!-- 顶部操作栏 -->
    <div class="action-bar">
      <el-button type="primary" @click="showAddDialog = true" class="add-btn">
        <el-icon><Plus /></el-icon>
        添加需求
      </el-button>

      <!-- 搜索框 -->
      <el-input
          v-model="searchKey"
          placeholder="搜索需求..."
          class="search-input"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch" class="search-btn">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <!-- 需求列表 -->
    <div class="require-list">
      <div
          v-for="item in requireList"
          :key="item.requireId"
          class="require-card"
          :class="{ 'completed-card': item.status === 'completed' }"
      >
        <div class="card-header">
          <div class="require-title">
            <h3 class="title-text">{{ item.requireContent }}</h3>
            <el-tag
                :type="getStatusType(item.status)"
                size="small"
                class="status-tag"
            >
              {{ getStatusText(item.status) }}
            </el-tag>
          </div>
        </div>

        <div class="require-info">
          <div class="info-row">
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span>{{ item.travelPeople }}人</span>
            </div>
            <div class="info-item" v-if="item.budget">
              <el-icon><Money /></el-icon>
              <span>¥{{ item.budget }}</span>
            </div>
            <div class="info-item" v-if="item.expectDays">
              <el-icon><Calendar /></el-icon>
              <span>{{ item.expectDays }}天</span>
            </div>
          </div>

          <div class="info-row" v-if="item.preferType">
            <div class="info-item full-width">
              <el-icon><Star /></el-icon>
              <span>{{ item.preferType }}</span>
            </div>
          </div>

          <div class="info-row">
            <div class="info-item full-width">
              <el-icon><Clock /></el-icon>
              <span>{{ formatTime(item.createTime) }}</span>
            </div>
          </div>
        </div>

        <div class="card-actions">
          <el-button
              size="small"
              @click="handleViewDetail(item.requireId)"
              class="action-btn"
          >
            查看详情
          </el-button>
          <el-button
              size="small"
              @click="handleEditRequire(item)"
              :disabled="!canEdit(item)"
              class="action-btn"
          >
            编辑
          </el-button>
          <el-button
              size="small"
              type="danger"
              @click="handleDeleteRequire(item.requireId)"
              :disabled="!canDelete(item)"
              class="action-btn"
          >
            删除
          </el-button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="requireList.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无定制需求">
          <el-button type="primary" @click="showAddDialog = true">
            添加第一个需求
          </el-button>
        </el-empty>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 分页 -->
    <div class="pagination-container" v-if="total > 0">
      <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          :total="total"
          layout="total, prev, pager, next"
          small
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <!-- 添加需求对话框 -->
    <el-dialog
        v-model="showAddDialog"
        title="添加定制需求"
        width="90%"
        :close-on-click-modal="false"
        class="mobile-dialog"
    >
      <add-require-form
          v-if="showAddDialog"
          :tag-list="tagList"
          @success="handleAddSuccess"
          @cancel="showAddDialog = false"
      />
    </el-dialog>

    <!-- 编辑需求对话框 -->
    <el-dialog
        v-model="showEditDialog"
        title="编辑定制需求"
        width="90%"
        :close-on-click-modal="false"
        class="mobile-dialog"
    >
      <edit-require-form
          v-if="showEditDialog"
          :require-data="currentRequire"
          :tag-list="tagList"
          @success="handleEditSuccess"
          @cancel="showEditDialog = false"
      />
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="`需求详情`"
        width="95%"
        :close-on-click-modal="false"
        class="mobile-dialog detail-dialog"
        fullscreen
    >
      <require-detail
          v-if="showDetailDialog"
          :detail-data="detailData"
          @close="showDetailDialog = false"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, computed} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {
  Plus,
  Search,
  User,
  Money,
  Calendar,
  Star,
  Clock
} from '@element-plus/icons-vue'

// 导入组件和API
import AddRequireForm from '@/components/user/require/AddRequireForm.vue'
import EditRequireForm from '@/components/user/require/EditRequireForm.vue'
import RequireDetail from '@/components/user/require/RequireDetail.vue'
import {
  queryCustomRequirePageService,
  deleteCustomRequireService,
  queryCustomRequireByIdService
} from '@/api/costomRequire'
import {getAllTagService} from '@/api/tag.js'
// 响应式数据
const requireList = ref([])
const tagList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKey = ref('')
const loading = ref(false)

// 对话框控制
const showAddDialog = ref(false)
const showEditDialog = ref(false)
const showDetailDialog = ref(false)
const currentRequire = ref(null)
const detailData = ref(null)

// 计算属性：是否可以编辑
const canEdit = computed(() => (require) => {
  return require.status !== 'completed' && require.status !== 'cancelled'
})

// 计算属性：是否可以删除
const canDelete = computed(() => (require) => {
  return require.status === 'completed' || require.status === 'cancelled' || require.status === 'generate_error'
})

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

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', {hour: '2-digit', minute: '2-digit'})
}

// 加载标签列表
const loadTagList = async () => {
  try {
    const response = await getAllTagService()
    if (response.flag) {
      tagList.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载标签列表失败')
    }
  } catch (error) {
    console.error('加载标签列表失败:', error)
    ElMessage.error('加载标签列表失败')
  }
}

// 加载需求列表
const loadRequireList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      key: searchKey.value
    }

    const response = await queryCustomRequirePageService(params)
    if (response.flag) {
      requireList.value = response.data.data || []
      total.value = response.data.total || 0
    } else {
      ElMessage.error(response.message || '加载失败')
    }
  } catch (error) {
    console.error('加载需求列表失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

// 查看详情
const handleViewDetail = async (requireId) => {
  try {
    const response = await queryCustomRequireByIdService(requireId)
    if (response.flag) {
      detailData.value = response.data
      showDetailDialog.value = true
    } else {
      ElMessage.error(response.message || '获取详情失败')
    }
  } catch (error) {
    console.error('查看详情失败:', error)
    ElMessage.error('查看详情失败')
  }
}

// 编辑需求
const handleEditRequire = (require) => {
  if (!canEdit.value(require)) {
    ElMessage.warning('只有已完成或已取消的需求才能编辑')
    return
  }
  currentRequire.value = {...require}
  showEditDialog.value = true
}

// 删除需求
const handleDeleteRequire = async (requireId) => {
  try {
    const require = requireList.value.find(item => item.requireId === requireId)
    if (!require) return

    if (!canDelete.value(require)) {
      ElMessage.warning('只有已完成或已取消的需求才能删除')
      return
    }

    await ElMessageBox.confirm(
        '确定要删除这个定制需求吗？删除后无法恢复。',
        '确认删除',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    const response = await deleteCustomRequireService(requireId)
    if (response.flag) {
      ElMessage.success('删除成功')
      loadRequireList()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除需求失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 搜索处理
const handleSearch = () => {
  pageNum.value = 1
  loadRequireList()
}

// 分页处理
const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  pageNum.value = 1
  loadRequireList()
}

const handleCurrentChange = (newPage) => {
  pageNum.value = newPage
  loadRequireList()
}

// 添加成功回调
const handleAddSuccess = () => {
  showAddDialog.value = false
  ElMessage.success('添加成功，正在生成方案...')
  loadRequireList()
}

// 编辑成功回调
const handleEditSuccess = () => {
  showEditDialog.value = false
  ElMessage.success('修改成功')
  loadRequireList()
}

// 生命周期
onMounted(() => {
  loadTagList()
  loadRequireList()
})
</script>

<style scoped>
.travel-page {
  padding: 12px;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.action-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.add-btn {
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  min-width: 0;
}

.require-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.require-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.require-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.completed-card {
  border-left: 4px solid #67c23a;
}

.card-header {
  margin-bottom: 12px;
}

.require-title {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.title-text {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  line-height: 1.4;
  word-break: break-word;
}

.status-tag {
  align-self: flex-start;
}

.require-info {
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
  padding: 4px 8px;
  background: #f8f9fa;
  border-radius: 6px;
  flex-shrink: 0;
}

.info-item.full-width {
  flex: 1;
  min-width: 100%;
}

.info-item .el-icon {
  color: #909399;
  font-size: 14px;
}

.card-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.action-btn {
  flex: 1;
  min-width: 80px;
  max-width: 120px;
}

.empty-state {
  background: #fff;
  border-radius: 12px;
  padding: 40px 20px;
  text-align: center;
}

.loading-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 移动端适配 */
@media (max-width: 768px) {
  .travel-page {
    padding: 8px;
  }

  .action-bar {
    flex-direction: column;
    gap: 12px;
    padding: 12px;
  }

  .search-input {
    width: 100%;
  }

  .require-card {
    padding: 12px;
  }

  .title-text {
    font-size: 15px;
  }

  .info-item {
    font-size: 13px;
    padding: 3px 6px;
  }

  .card-actions {
    justify-content: space-between;
  }

  .action-btn {
    flex: 1;
    min-width: 70px;
    font-size: 12px;
    padding: 8px 4px;
  }

  .pagination-container {
    padding: 12px;
  }
}

@media (max-width: 480px) {
  .travel-page {
    padding: 6px;
  }

  .require-card {
    padding: 10px;
  }

  .info-row {
    gap: 8px;
  }

  .info-item {
    font-size: 12px;
  }

  .card-actions {
    gap: 6px;
  }

  .action-btn {
    min-width: 60px;
    font-size: 11px;
    padding: 6px 3px;
  }
}

/* 对话框移动端适配 */
:deep(.mobile-dialog) {
  max-width: 100vw;
}

:deep(.mobile-dialog .el-dialog) {
  margin: 0 !important;
  width: 100% !important;
  max-width: 100%;
  border-radius: 0;
}

:deep(.detail-dialog .el-dialog) {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

:deep(.detail-dialog .el-dialog__body) {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}
</style>