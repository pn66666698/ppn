<template>
  <div class="admin-user-management">
    <el-card>
      <div class="card-header">
        <h2>用户全量数据管理</h2>
      </div>

      <!-- 筛选查询区 -->
      <div class="filter-container">
        <el-row :gutter="15">
          <!-- 关键词搜索 -->
          <el-col :span="5">
            <el-input
                v-model="queryParams.key"
                placeholder="用户名/手机号/邮箱"
                prefix-icon="Search"
                clearable
                @keyup.enter="handleSearch"
            />
          </el-col>

          <!-- 角色筛选 -->
          <el-col :span="4">
            <el-select
                v-model="queryParams.role"
                placeholder="选择角色"
                clearable
                @change="handleSearch"
            >
              <el-option label="普通用户" value="user" />
              <el-option label="管理员" value="admin" />
              <el-option label="酒店商家" value="hotel_merchant" />
              <el-option label="旅游商家" value="route_merchant" />
            </el-select>
          </el-col>

          <!-- 状态筛选 -->
          <el-col :span="4">
            <el-select
                v-model="queryParams.status"
                placeholder="选择状态"
                clearable
                @change="handleSearch"
            >
              <el-option label="启用" value="1" />
              <el-option label="禁用" value="0" />
            </el-select>
          </el-col>

          <!-- 排序方式 -->
          <el-col :span="5">
            <el-select
                v-model="queryParams.sortType"
                placeholder="排序方式"
                @change="handleSearch"
            >
              <el-option label="默认排序" value="" />
              <el-option label="创建时间正序" value="time_asc" />
              <el-option label="创建时间倒序" value="time_desc" />
              <el-option label="ID正序" value="id_asc" />
              <el-option label="ID倒序" value="id_desc" />
            </el-select>
          </el-col>

          <!-- 操作按钮 -->
          <el-col :span="6">
            <el-button type="primary" @click="handleSearch" :loading="loading">
              <el-icon><Search /></el-icon>查询
            </el-button>
            <el-button @click="resetQuery" style="margin-left: 8px">重置</el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 数据表格 -->
      <el-table
          :data="userList"
          border
          stripe
          style="width: 100%; margin-top: 20px"
          :loading="loading"
          empty-text="暂无符合条件的数据"
          v-loading="loading"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userId" label="用户ID" width="90" align="center" />
        <el-table-column label="头像" width="80" align="center">
          <template #default="scope">
            <el-avatar
                :size="40"
                :src="getAvatarUrl(scope.row.avatar)"
                class="avatar"
                @click="handleViewAvatar(scope.row.avatar)"
            >
              {{ getAvatarText(scope.row.username) }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="nickname" label="昵称" min-width="120" show-overflow-tooltip>
          <template #default="scope">
            <span :class="{ 'text-muted': !scope.row.nickname }">
              {{ scope.row.nickname || '未设置' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" align="center" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="scope">
            <span :class="{ 'text-muted': !scope.row.email }">
              {{ scope.row.email || '未设置' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="role" label="角色" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getRoleTagType(scope.row.role)" size="small">
              {{ formatRole(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-switch
                v-model="scope.row.status"
                :active-value="1"
                :inactive-value="0"
                @change="handleStatusChange(scope.row)"
                :loading="statusLoading[scope.row.userId]"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button
                type="primary"
                link
                size="small"
                @click="handleViewDetail(scope.row)"
                icon="View"
            >
              详情
            </el-button>
            <el-button
                type="warning"
                link
                size="small"
                @click="handleResetPassword(scope.row)"
                :disabled="scope.row.role === 'admin'"
                icon="Refresh"
            >
              重置密码
            </el-button>
            <el-button
                type="danger"
                link
                size="small"
                @click="handleDelete(scope.row)"
                :disabled="scope.row.role === 'admin'"
                :loading="deleteLoading[scope.row.userId]"
                icon="Delete"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页控件 -->
      <div class="pagination-box">
        <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="totalCount"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 用户详情弹窗 -->
    <el-dialog
        v-model="detailVisible"
        title="用户详情"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-descriptions v-if="currentUser.userId" :column="1" border>
        <el-descriptions-item label="用户ID">
          {{ currentUser.userId }}
        </el-descriptions-item>
        <el-descriptions-item label="用户名">
          {{ currentUser.username }}
        </el-descriptions-item>
        <el-descriptions-item label="昵称">
          <span :class="{ 'text-muted': !currentUser.nickname }">
            {{ currentUser.nickname || '未设置' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ currentUser.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="邮箱">
          <span :class="{ 'text-muted': !currentUser.email }">
            {{ currentUser.email || '未设置' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentUser.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(currentUser.createTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDateTime(currentUser.updateTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="头像">
          <el-avatar :size="60" :src="getAvatarUrl(currentUser.avatar)">
            {{ getAvatarText(currentUser.username) }}
          </el-avatar>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted} from "vue";
import {Search, View, Delete, Download, Refresh} from "@element-plus/icons-vue";
import {ElMessage, ElMessageBox} from "element-plus";
import {
  getUserByPage,
  getUserDetail,
  deleteUser,
  updateUserStatus,
  resetUserPwd
} from "@/api/user.js";

// 状态管理
const loading = ref(false);
const exportLoading = ref(false);
const userList = ref([]);
const totalCount = ref(0);
const detailVisible = ref(false);
const currentUser = ref({});
const deleteLoading = ref({});
const statusLoading = ref({});

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  key: "",
  role: "",
  status: "",
  sortType: ""
});

// 初始化
onMounted(() => {
  getUserList();
});

// 获取用户列表
const getUserList = async () => {
  try {
    loading.value = true;

    // 构建请求参数
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      key: queryParams.key,
      role: queryParams.role,
      status: queryParams.status
    };

    // 处理排序参数
    if (queryParams.sortType) {
      if (queryParams.sortType.includes('time')) {
        params.time = queryParams.sortType.includes('asc') ? 'asc' : 'desc';
      }
      if (queryParams.sortType.includes('id')) {
        params.id = queryParams.sortType.includes('asc') ? 'asc' : 'desc';
      }
    }

    console.log("请求参数:", params);

    const res = await getUserByPage(params);
    if (res.flag && res.code === 200) {
      userList.value = res.data.data || [];
      totalCount.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "获取用户列表失败");
    }
  } catch (error) {
    console.error("获取用户列表失败:", error);
    if (error.response) {
      ElMessage.error(`请求失败: ${error.response.status} - ${error.response.data?.message || '参数错误'}`);
    } else {
      ElMessage.error("网络错误，请检查网络连接");
    }
  } finally {
    loading.value = false;
  }
};

// 搜索处理
const handleSearch = () => {
  queryParams.pageNum = 1;
  getUserList();
};

// 重置查询
const resetQuery = () => {
  Object.assign(queryParams, {
    pageNum: 1,
    key: "",
    role: "",
    status: "",
    sortType: ""
  });
  getUserList();
};

// 分页处理
const handleSizeChange = (size) => {
  queryParams.pageSize = size;
  queryParams.pageNum = 1;
  getUserList();
};

const handleCurrentChange = (page) => {
  queryParams.pageNum = page;
  getUserList();
};

// 角色格式化
const formatRole = (role) => {
  const roleMap = {
    user: "普通用户",
    admin: "管理员",
    hotel_merchant: "酒店商家",
    route_merchant: "旅游商家"
  };
  return roleMap[role] || role;
};

// 角色标签类型
const getRoleTagType = (role) => {
  const typeMap = {
    user: "",
    admin: "danger",
    hotel_merchant: "warning",
    route_merchant: "success"
  };
  return typeMap[role] || "info";
};

// 日期时间格式化
const formatDateTime = (dateStr) => {
  if (!dateStr) return '-';
  try {
    const date = new Date(dateStr);
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    }).replace(/\//g, '-');
  } catch {
    return dateStr;
  }
};

// 头像处理
const getAvatarUrl = (avatar) => {
  if (!avatar) return '';
  if (avatar.startsWith('http')) return avatar;
  return `/file/${avatar}`;
};

const getAvatarText = (username) => {
  return username ? username.charAt(0).toUpperCase() : 'U';
};

const handleViewAvatar = (avatarUrl) => {
  if (avatarUrl) {
    window.open(getAvatarUrl(avatarUrl), '_blank');
  }
};

// 查看用户详情
const handleViewDetail = async (user) => {
  try {
    const res = await getUserDetail(user.userId);
    if (res.flag && res.code === 200) {
      currentUser.value = res.data;
      detailVisible.value = true;
    } else {
      ElMessage.error(res.message || "获取用户详情失败");
    }
  } catch (error) {
    console.error("获取用户详情失败:", error);
    ElMessage.error("获取用户详情失败");
  }
};

// 状态变更
const handleStatusChange = async (user) => {
  try {
    statusLoading.value[user.userId] = true;
    const res = await updateUserStatus(user.userId, user.status);
    if (res.flag && res.code === 200) {
      ElMessage.success(`用户已${user.status === 1 ? '启用' : '禁用'}`);
    } else {
      // 操作失败，恢复原状态
      user.status = user.status === 1 ? 0 : 1;
      ElMessage.error(res.message || "状态更新失败");
    }
  } catch (error) {
    // 操作失败，恢复原状态
    user.status = user.status === 1 ? 0 : 1;
    console.error("状态更新失败:", error);
    ElMessage.error("状态更新失败");
  } finally {
    statusLoading.value[user.userId] = false;
  }
};

// 重置密码
const handleResetPassword = async (user) => {
  if (user.role === 'admin') {
    ElMessage.warning("管理员账号不允许重置密码");
    return;
  }

  try {
    await ElMessageBox.confirm(
        `确定要重置用户【${user.username}】的密码吗？重置后密码将恢复为默认值。`,
        "确认重置密码",
        {
          confirmButtonText: "确认重置",
          cancelButtonText: "取消",
          type: "warning"
        }
    );

    const res = await resetUserPwd(user.userId);
    if (res.flag && res.code === 200) {
      ElMessage.success("密码重置成功");
    } else {
      ElMessage.error(res.message || "密码重置失败");
    }
  } catch (error) {
    if (error === 'cancel') return;
    console.error("重置密码失败:", error);
    ElMessage.error("重置密码失败");
  }
};

// 删除用户
const handleDelete = async (user) => {
  if (user.role === 'admin') {
    ElMessage.warning("管理员账号不允许删除");
    return;
  }

  try {
    await ElMessageBox.confirm(
        `确定要删除用户【${user.username}】吗？此操作不可恢复！`,
        "确认删除",
        {
          confirmButtonText: "确认删除",
          cancelButtonText: "取消",
          type: "warning"
        }
    );

    deleteLoading.value[user.userId] = true;
    const res = await deleteUser(user.userId);
    if (res.flag && res.code === 200) {
      ElMessage.success("用户删除成功");
      getUserList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (error) {
    if (error === 'cancel') return;
    console.error("删除用户失败:", error);
    ElMessage.error("删除用户失败");
  } finally {
    deleteLoading.value[user.userId] = false;
  }
};

// 导出功能
const handleExport = async () => {
  try {
    exportLoading.value = true;
    ElMessage.info("导出功能开发中...");
  } catch (error) {
    console.error("导出失败:", error);
    ElMessage.error("导出失败");
  } finally {
    exportLoading.value = false;
  }
};
</script>

<style scoped>
.admin-user-management {
  padding: 20px;
}

.card-header {
  margin-bottom: 20px;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.filter-container {
  padding: 10px 0;
}

.pagination-box {
  margin-top: 20px;
  text-align: right;
}

.avatar {
  cursor: pointer;
  transition: all 0.3s;
}

.avatar:hover {
  transform: scale(1.1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.text-muted {
  color: #909399;
}

:deep(.el-table .cell) {
  word-break: break-word;
}

:deep(.el-descriptions__label) {
  width: 100px;
  font-weight: 500;
}

:deep(.el-button--link) {
  margin: 0 2px;
}
</style>