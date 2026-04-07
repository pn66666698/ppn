<template>
  <div class="tag-management">
    <el-card>
      <!-- 标题与新增按钮 -->
      <div class="header">
        <h2>标签管理</h2>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>新增标签
        </el-button>
      </div>

      <!-- 搜索与筛选区 -->
      <div class="search-bar">
        <el-select
            v-model="searchParams.tagType"
            placeholder="选择标签类型"
            clearable
            style="width: 200px; margin-right: 10px"
        >
          <el-option label="旅游线路" value="route" />
          <el-option label="美食" value="food" />
          <el-option label="景点" value="scenic" />
          <!-- 按实际返回的tagType扩展 -->
        </el-select>
        <el-input
            v-model="searchParams.keyword"
            placeholder="搜索标签名称"
            prefix-icon="Search"
            clearable
            @keyup.enter="loadTagList"
            style="width: 300px; margin-right: 10px"
        />
        <el-button type="primary" @click="loadTagList">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>

      <!-- 标签列表（适配返回数据结构） -->
      <el-table
          :data="tagList"
          border
          stripe
          :loading="listLoading"
          empty-text="暂无标签数据"
          style="width: 100%; margin-top: 20px"
      >
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="tagId" label="标签ID" width="100" />
        <el-table-column prop="tagName" label="标签名称" width="180" />
        <el-table-column prop="tagType" label="标签类型" width="150">
          <template #default="scope">
            <el-tag :type="getTagTypeColor(scope.row.tagType)">
              {{ formatTagType(scope.row.tagType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tagDesc" label="标签描述" /> <!-- 替换原remark为tagDesc -->
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="warning" size="small" @click="handleEdit(scope.row)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.tagId, scope.row.tagName)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑标签弹窗（适配tagDesc字段） -->
    <el-dialog
        v-model="formVisible"
        :title="isEdit ? '编辑标签' : '新增标签'"
        :width="500"
        :before-close="closeFormDialog"
    >
      <el-form
          ref="tagFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-form-item label="标签名称" prop="tagName">
          <el-input v-model="formData.tagName" placeholder="请输入标签名称" />
        </el-form-item>
        <el-form-item label="标签类型" prop="tagType">
          <el-select v-model="formData.tagType" placeholder="请选择标签类型">
            <el-option label="旅游线路" value="route" />
            <el-option label="美食" value="food" />
            <el-option label="景点" value="scenic" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签描述" prop="tagDesc"> <!-- 替换原remark为tagDesc -->
          <el-input
              v-model="formData.tagDesc"
              placeholder="请输入标签描述（可选）"
              type="textarea"
              rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">{{ isEdit ? '更新' : '保存' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from "vue";
import { Plus, Search, Edit, Delete } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
// 导入标签管理接口
import {
  queryTagPageService,
  addTagService,
  updateTagService,
  deleteTagService,
  getTagDetailService
} from "@/api/tag.js";

// 列表状态
const tagList = ref([]);
const listLoading = ref(false);

// 分页参数
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
});

// 搜索参数
const searchParams = reactive({
  tagType: "", // 标签类型筛选
  keyword: ""  // 关键词搜索
});

// 弹窗状态
const formVisible = ref(false);
const isEdit = ref(false);
const tagFormRef = ref(null);

// 表单数据（使用tagDesc字段，与后端一致）
const formData = reactive({
  tagId: null,
  tagName: "",
  tagType: "",
  tagDesc: "" // 替换原remark为tagDesc
});

// 表单验证规则（适配tagDesc）
const formRules = reactive({
  tagName: [
    { required: true, message: "请输入标签名称", trigger: "blur" },
    { min: 1, max: 20, message: "标签名称长度在1-20之间", trigger: "blur" }
  ],
  tagType: [
    { required: true, message: "请选择标签类型", trigger: "change" }
  ],
  tagDesc: [ // 原remark规则改为tagDesc
    { max: 200, message: "标签描述最多200个字符", trigger: "blur" }
  ]
});

// 加载标签列表（适配返回数据结构）
const loadTagList = async () => {
  listLoading.value = true;
  try {
    const res = await queryTagPageService({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      tagType: searchParams.tagType,
      keyword: searchParams.keyword
    });
    if (res.code === 200 && res.flag) {
      tagList.value = res.data.data || []; // 直接使用返回的data数组
      pagination.total = res.data.total || 0; // 总条数取自data.total
    } else {
      ElMessage.error(res.message || "加载标签列表失败");
    }
  } catch (err) {
    console.error("加载标签列表错误:", err);
    ElMessage.error("网络错误，加载失败");
  } finally {
    listLoading.value = false;
  }
};

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size;
  pagination.pageNum = 1;
  loadTagList();
};

const handlePageChange = (page) => {
  pagination.pageNum = page;
  loadTagList();
};

// 重置搜索
const resetSearch = () => {
  searchParams.tagType = "";
  searchParams.keyword = "";
  pagination.pageNum = 1;
  loadTagList();
};

// 格式化标签类型显示（根据实际业务扩展）
const formatTagType = (type) => {
  const typeMap = {
    "route": "旅游线路",
    "food": "美食",
    "scenic": "景点" // 匹配返回数据中的scenic类型
  };
  return typeMap[type] || type;
};

// 标签类型颜色映射
const getTagTypeColor = (type) => {
  const colorMap = {
    "route": "primary",
    "food": "success",
    "scenic": "warning" // 景点类型用warning色
  };
  return colorMap[type] || "info";
};

// 打开新增弹窗
const openAddDialog = () => {
  isEdit.value = false;
  // 重置表单（使用tagDesc）
  Object.keys(formData).forEach(key => {
    formData[key] = "";
  });
  formVisible.value = true;
  // 重置表单验证状态
  nextTick(() => {
    tagFormRef.value?.resetFields();
  });
};

// 编辑标签（适配tagDesc字段）
const handleEdit = async (row) => {
  isEdit.value = true;
  formVisible.value = true;
  try {
    // 从接口获取详情（或直接使用row数据）
    const res = await getTagDetailService(row.tagId);
    if (res.code === 200 && res.flag) {
      const tag = res.data;
      formData.tagId = tag.tagId;
      formData.tagName = tag.tagName;
      formData.tagType = tag.tagType;
      formData.tagDesc = tag.tagDesc || ""; // 赋值tagDesc
    } else {
      ElMessage.error(res.message || "获取标签详情失败");
      formVisible.value = false;
    }
  } catch (err) {
    console.error("获取标签详情错误:", err);
    ElMessage.error("网络错误，获取失败");
    formVisible.value = false;
  }
};

// 关闭表单弹窗
const closeFormDialog = () => {
  formVisible.value = false;
  tagFormRef.value?.resetFields();
};

// 提交表单（传递tagDesc字段）
const submitForm = async () => {
  try {
    await tagFormRef.value.validate();
    let res;
    if (isEdit.value) {
      // 编辑标签：传递tagDesc
      res = await updateTagService(formData);
    } else {
      // 新增标签：传递tagDesc
      res = await addTagService(formData);
    }
    if (res.code === 200 && res.flag) {
      ElMessage.success(isEdit.value ? "标签更新成功" : "标签新增成功");
      formVisible.value = false;
      loadTagList(); // 重新加载列表
    } else {
      ElMessage.error(res.message || (isEdit.value ? "更新失败" : "新增失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return; // 表单验证失败不处理
    console.error("提交标签错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 删除标签
const handleDelete = async (tagId, tagName) => {
  try {
    await ElMessageBox.confirm(
        `确定删除标签【${tagName}】吗？此操作不可恢复！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteTagService(tagId);
    if (res.code === 200 && res.flag) {
      ElMessage.success("标签删除成功");
      loadTagList(); // 重新加载列表
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return; // 取消删除不处理
    console.error("删除标签错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 初始化加载
onMounted(() => {
  loadTagList();
});
</script>

<style scoped>
.tag-management {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.search-bar {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

/* 适配小屏幕 */
@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
    align-items: flex-start;
  }

  .el-select, .el-input {
    width: 100% !important;
    margin-right: 0 !important;
  }
}
</style>