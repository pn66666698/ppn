<template>
  <div class="admin-require-list-container">
    <!-- 页面标题：增加下划线分隔，提升层次感 -->
    <div class="page-title">
      <span>定制需求管理</span>
      <div class="title-underline"></div>
    </div>

    <!-- 搜索栏：优化输入框与按钮样式，增加圆角与间距 -->
    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form" size="medium">
        <el-form-item label="搜索关键词" class="search-item">
          <el-input
              v-model="searchForm.key"
              placeholder="输入需求内容/联系电话"
              clearable
              class="search-input"
              :prefix-icon="Search"
              @clear="getRequireList"
          />
        </el-form-item>
        <el-form-item class="search-btn-item">
          <el-button
              type="primary"
              @click="getRequireList"
              class="search-btn"
              :icon="Search"
          >
            搜索
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 需求列表：优化行高、字体、hover效果，表头加背景色 -->
    <div class="table-container">
      <el-table
          v-loading="listLoading"
          :data="requireList"
          border
          stripe
          :row-class-name="tableRowClassName"
      :header-cell-style="tableHeaderStyle"
      :cell-style="tableCellStyle"
      style="width: 100%"
      size="medium"
      :loading-text="listLoading ? '加载中...' : ''"
      >
      <el-table-column label="需求ID" prop="requireId" width="80" align="center" />
      <el-table-column label="用户ID" prop="userId" width="80" align="center" />
      <el-table-column label="需求内容" prop="requireContent" width="220">
        <!-- 需求内容过长时省略，hover显示完整内容 -->
        <template #default="scope">
          <el-tooltip
              :content="scope.row.requireContent"
              placement="top"
              effect="light"
              :disabled="scope.row.requireContent.length <= 20"
          >
            <div class="text-ellipsis">{{ scope.row.requireContent }}</div>
          </el-tooltip>
        </template>
      </el-table-column>
      <el-table-column label="预算（元）" prop="budget" width="120" align="center">
        <template #default="scope">{{ scope.row.budget.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="出行人数" prop="travelPeople" width="100" align="center" />
      <el-table-column label="期望天数" prop="expectDays" width="100" align="center">
        <template #default="scope">{{ scope.row.expectDays || '-' }}</template>
      </el-table-column>
      <el-table-column label="联系电话" prop="contactPhone" width="140" align="center" />
      <el-table-column label="需求状态" prop="status" width="130" align="center">
        <template #default="scope">
          <el-tag
              :type="getStatusTagType(scope.row.status)"
              class="status-tag"
          >
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="190" align="center" />
      <el-table-column label="操作" width="200" align="center" fixed="right"> <!-- 操作列固定右侧 -->
        <template #default="scope">
          <div class="operate-btn-group">
            <el-button
                type="text"
                size="small"
                class="operate-btn view-btn"
                @click="handleViewDetail(scope.row.requireId)"
                :icon="Eye"
            >
              详情
            </el-button>
            <el-button
                type="text"
                size="small"
                class="operate-btn delete-btn"
                @click="handleDelete(scope.row.requireId)"
                :icon="Delete"
            >
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
      </el-table>

      <!-- 空列表状态：优化空提示样式 -->
      <div class="empty-container" v-if="!listLoading && requireList.length === 0">
        <el-empty
            description="暂无定制需求数据"
            class="empty-content"
        >
          <el-button type="primary" size="small" @click="getRequireList">
            刷新列表
          </el-button>
        </el-empty>
      </div>
    </div>

    <!-- 分页：优化间距与选中状态颜色 -->
    <div class="pagination-container">
      <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="totalCount"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 50, 100]"
          class="pagination"
          popper-class="pagination-popper"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
// 导入Element Plus组件与图标
import { ElMessage, ElMessageBox, ElEmpty, ElTooltip } from 'element-plus'
import { Search, Expand as Eye, Edit, Delete } from '@element-plus/icons-vue'
// 导入接口服务
import {
  queryRequirePageService,
  deleteRequireService
} from '@/api/adminRequire.js'

// 路由实例
const router = useRouter()

// 列表状态
const pageNum = ref(1)
const pageSize = ref(10)
const totalCount = ref(0)
const requireList = ref([])
const listLoading = ref(false)
const searchForm = reactive({ key: '' })

// 页面加载时获取列表
onMounted(() => {
  getRequireList()
})

// 获取需求列表
const getRequireList = async () => {
  listLoading.value = true
  try {
    const res = await queryRequirePageService(pageNum.value, pageSize.value, searchForm.key)
    if (res.flag) {
      requireList.value = res.data.data
      totalCount.value = res.data.total
    } else {
      ElMessage.error(res.message || '获取需求列表失败')
      requireList.value = []
      totalCount.value = 0
    }
  } catch (err) {
    console.error('获取需求列表异常：', err)
    ElMessage.error('系统异常，获取列表失败')
    requireList.value = []
    totalCount.value = 0
  } finally {
    listLoading.value = false
  }
}

// 分页切换
const handleSizeChange = (val) => {
  pageSize.value = val
  getRequireList()
}
const handleCurrentChange = (val) => {
  pageNum.value = val
  getRequireList()
}

// 表格行类名：给偶数行加浅背景（增强条纹感）
const tableRowClassName = ({ rowIndex }) => {
  return rowIndex % 2 === 0 ? 'table-row-even' : 'table-row-odd'
}

// 表头样式：浅蓝背景+加粗字体
const tableHeaderStyle = () => {
  return {
    'background-color': '#f5f7fa',
    'font-weight': '500',
    'font-size': '14px',
    'color': '#1f2937',
    'border-bottom': '1px solid #e4e7ed'
  }
}

// 单元格样式：统一字体大小与行高
const tableCellStyle = () => {
  return {
    'font-size': '13px',
    'color': '#4e5969',
    'height': '52px', // 增加行高，提升可读性
    'transition': 'background-color 0.2s ease' // 行背景过渡
  }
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

// 状态标签类型：优化颜色（更柔和的色调）
const getStatusTagType = (status) => {
  const typeMap = {
    to_handle: 'info',    // 浅蓝色
    handling: 'warning', // 浅橙色
    completed: 'success',// 浅绿色
    match_failed: 'danger', // 浅红色
    generate_error: 'danger'
  }
  return typeMap[status] || 'default'
}


// 删除需求
const handleDelete = async (requireId) => {
  ElMessageBox.confirm(
      `确定要删除ID为 ${requireId} 的需求吗？<br/>删除后将同时删除关联的方案和明细，且无法恢复！`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: true, // 允许HTML格式提示
        center: true, // 弹窗居中
        confirmButtonClass: 'delete-confirm-btn',
        cancelButtonClass: 'delete-cancel-btn'
      }
  )
      .then(async () => {
        try {
          const res = await deleteRequireService(requireId)
          if (res.flag) {
            ElMessage.success({
              message: '删除成功',
              duration: 1500,
              type: 'success'
            })
            getRequireList() // 重新获取列表
          } else {
            ElMessage.error({
              message: res.message || '删除失败',
              duration: 1500
            })
          }
        } catch (err) {
          console.error('删除需求异常：', err)
          ElMessage.error({
            message: '系统异常，删除失败',
            duration: 1500
          })
        }
      })
      .catch(() => {
        ElMessage.info({
          message: '已取消删除操作',
          duration: 1200
        })
      })
}

// 跳转修改页
const handleEdit = (requireId) => {
  router.push(`/admin/require/edit/${requireId}`)
}
const handleViewDetail = (requireId) => {
  // 方式1：命名路由 + params 传参（推荐，路径变化不影响）
  router.push({
    name: 'AdminCustomDetail', // 与路由配置的name一致
    params: {id: requireId} // 传递需求ID，对应路由的 :id
  })
}
</script>

<style scoped>
/* 全局容器：柔和背景，避免刺眼 */
.admin-require-list-container {
  padding: 24px;
  background-color: #fafbfc;
  min-height: calc(100vh - 60px);
}

/* 页面标题：加粗+下划线分隔 */
.page-title {
  margin-bottom: 28px;
}
.page-title span {
  font-size: 19px;
  font-weight: 600;
  color: #1d2129;
}
.title-underline {
  width: 60px;
  height: 3px;
  background-color: #409eff;
  margin-top: 8px;
  border-radius: 2px;
}

/* 搜索栏：优化间距与输入框样式 */
.search-bar {
  margin-bottom: 24px;
}
.search-form {
  gap: 12px; /* 表单项间距 */
}
.search-item .el-form-item__label {
  color: #4e5969;
  font-size: 14px;
  padding-right: 8px;
}
.search-input {
  width: 280px !important;
  border-radius: 6px !important;
  border-color: #e4e7ed !important;
  transition: all 0.2s ease;
}
.search-input:focus {
  border-color: #409eff !important;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1) !important;
}
.search-btn {
  border-radius: 6px !important;
  padding: 0 20px;
  transition: all 0.2s ease;
}
.search-btn:hover {
  background-color: #3388ee;
}

/* 表格容器：加阴影，提升层次感 */
.table-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 12px;
  margin-bottom: 24px;
  overflow: hidden;
}

/* 表格行样式：偶数行浅背景，hover柔和高亮 */
.el-table .table-row-even {
  background-color: #fafbfc;
}
.el-table .table-row-odd {
  background-color: #fff;
}
.el-table__body tr:hover > td {
  background-color: #f0f7ff !important;
}

/* 状态标签：优化大小与间距 */
.status-tag {
  padding: 4px 10px;
  font-size: 12px;
  border-radius: 4px;
}

/* 操作按钮组：统一间距与hover效果 */
.operate-btn-group {
  display: flex;
  align-items: center;
  gap: 8px;
}
.operate-btn {
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s ease;
}
/* 详情按钮：浅蓝 hover */
.view-btn:hover {
  color: #409eff !important;
  background-color: #f0f7ff;
}
/* 修改按钮：浅绿 hover */
.edit-btn:hover {
  color: #52c41a !important;
  background-color: #f6ffed;
}
/* 删除按钮：浅红 hover */
.delete-btn:hover {
  color: #ff4d4f !important;
  background-color: #fff2f0;
}

/* 空列表状态：居中+增加间距 */
.empty-container {
  padding: 60px 0;
  text-align: center;
}
.empty-content .el-empty__description {
  color: #86909c;
  margin-bottom: 20px;
}

/* 分页容器：右对齐+间距 */
.pagination-container {
  text-align: right;
  padding: 12px 0;
}
.pagination {
  margin-top: 0;
}
/* 分页下拉框样式优化 */
.pagination-popper .el-popper__content {
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
/* 分页选中按钮颜色 */
.el-pagination.is-background .el-pager li.active {
  background-color: #409eff;
}

/* 文本省略样式 */
.text-ellipsis {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

/* 适配小屏幕：表格横向滚动 */
@media (max-width: 1440px) {
  .table-container {
    overflow-x: auto;
  }
  .search-input {
    width: 240px !important;
  }
}
</style>