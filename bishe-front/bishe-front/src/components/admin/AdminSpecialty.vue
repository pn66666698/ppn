<template>
  <div class="admin-specialty">
    <el-card>
      <!-- 标题与新增按钮 -->
      <div class="header">
        <h2>特产管理</h2>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>新增特产
        </el-button>
      </div>

      <!-- 搜索区 -->
      <div class="search-bar">
        <el-input
            v-model="searchKey"
            placeholder="搜索特产名称/产地"
            prefix-icon="Search"
            clearable
            @keyup.enter="loadSpecialtyList"
            style="width: 300px"
        />
        <el-button type="primary" @click="loadSpecialtyList" style="margin-left: 10px">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch" style="margin-left: 10px">重置</el-button>
      </div>

      <!-- 特产列表 -->
      <el-table
          :data="specialtyList"
          border
          stripe
          :loading="listLoading"
          empty-text="暂无特产数据"
          style="width: 100%; margin-top: 20px"
      >
        <!-- 列表内容与之前一致 -->
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="specialtyId" label="ID" width="100" />
        <el-table-column label="封面图" width="120">
          <template #default="scope">
            <el-image
                :src="`/file/${scope.row.coverImg}`"
                alt="特产封面"
                width="60"
                height="60"
                fit="cover"
                v-if="scope.row.coverImg"
                preview-teleported
                :preview-src-list="[`/file/${scope.row.coverImg}`, `/file/${scope.row.detailImg}`]"
            />
            <div class="no-img" v-else>无图</div>
          </template>
        </el-table-column>
        <el-table-column prop="specialtyName" label="特产名称" width="180" />
        <el-table-column prop="address" label="产地" width="150" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">¥{{ scope.row.price.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-switch
                v-model="scope.row.status"
                :active-value="1"
                :inactive-value="0"
                @change="handleStatusChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row.specialtyId)">
              <el-icon><Eye /></el-icon>详情
            </el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row.specialtyId)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.specialtyId, scope.row.specialtyName)">
              <el-icon><Delete /></el-icon>删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog
        v-model="detailVisible"
        title="特产详情"
        :width="600"
        :before-close="closeDetailDialog"
    >
      <!-- 详情内容与之前一致 -->
      <div v-if="detailLoading" class="loading">加载中...</div>
      <el-descriptions column="1" border v-else>
        <el-descriptions-item label="ID">{{ currentSpecialty.specialtyId }}</el-descriptions-item>
        <el-descriptions-item label="名称">{{ currentSpecialty.specialtyName }}</el-descriptions-item>
        <el-descriptions-item label="产地">{{ currentSpecialty.address }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ currentSpecialty.price?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentSpecialty.status === 1 ? 'success' : 'danger'">
            {{ currentSpecialty.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(currentSpecialty.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(currentSpecialty.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="封面图">
          <el-image
              :src="`/file/${currentSpecialty.coverImg}`"
              alt="封面图"
              style="max-width: 100%; max-height: 200px"
              v-if="currentSpecialty.coverImg"
              preview-teleported
              :preview-src-list="[`/file/${currentSpecialty.coverImg}`, `/file/${currentSpecialty.detailImg}`]"
          />
          <div class="no-img" v-else>无图片</div>
        </el-descriptions-item>
        <el-descriptions-item label="详情图">
          <el-image
              :src="`/file/${currentSpecialty.detailImg}`"
              alt="详情图"
              style="max-width: 100%; max-height: 200px"
              v-if="currentSpecialty.detailImg"
              preview-teleported
              :preview-src-list="[`/file/${currentSpecialty.coverImg}`, `/file/${currentSpecialty.detailImg}`]"
          />
          <div class="no-img" v-else>无图片</div>
        </el-descriptions-item>
        <el-descriptions-item label="描述">
          <p>{{ currentSpecialty.specialtyDesc || '无描述' }}</p>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗（核心优化：文件上传） -->
    <el-dialog
        v-model="formVisible"
        :title="isEdit ? '编辑特产' : '新增特产'"
        :width="600"
        :before-close="closeFormDialog"
    >
      <el-form
          ref="specialtyFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-form-item label="特产名称" prop="specialtyName">
          <el-input v-model="formData.specialtyName" placeholder="请输入特产名称" />
        </el-form-item>
        <el-form-item label="产地" prop="address">
          <el-input v-model="formData.address" placeholder="请输入产地" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input
              v-model.number="formData.price"
              type="number"
              min="0"
              step="0.01"
              placeholder="0.00"
          />
        </el-form-item>

        <!-- 封面图上传（替换原输入框） -->
        <el-form-item label="封面图" prop="coverImg">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleCoverUpload"
              :show-file-list="false"
              accept="image/*"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>选择封面图
            </el-button>
          </el-upload>
          <!-- 上传状态与结果显示 -->
          <div v-if="coverUploading" class="upload-status">
            <el-spinner size="20" />
            <span>上传中...</span>
          </div>
          <div v-if="coverFileInfo" class="upload-success">
            <el-icon color="#10b981"><Check /></el-icon>
            <span>已上传：{{ coverFileInfo.originalName }}</span>
            <el-button
                type="text"
                size="small"
                @click="clearCoverUpload"
                class="clear-btn"
            >
              清除
            </el-button>
          </div>
          <div class="form-hint">支持JPG、PNG格式，建议尺寸800x600</div>
        </el-form-item>

        <!-- 详情图上传（替换原输入框） -->
        <el-form-item label="详情图" prop="detailImg">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleDetailUpload"
              :show-file-list="false"
              accept="image/*"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>选择详情图
            </el-button>
          </el-upload>
          <!-- 上传状态与结果显示 -->
          <div v-if="detailUploading" class="upload-status">
            <el-spinner size="20" />
            <span>上传中...</span>
          </div>
          <div v-if="detailFileInfo" class="upload-success">
            <el-icon color="#10b981"><Check /></el-icon>
            <span>已上传：{{ detailFileInfo.originalName }}</span>
            <el-button
                type="text"
                size="small"
                @click="clearDetailUpload"
                class="clear-btn"
            >
              清除
            </el-button>
          </div>
          <div class="form-hint">支持JPG、PNG格式，建议尺寸1200x800</div>
        </el-form-item>

        <el-form-item label="描述" prop="specialtyDesc">
          <el-input v-model="formData.specialtyDesc" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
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
import {ref, reactive, onMounted, watch} from "vue";
import {Plus, Search, Expand as Eye, Edit, Delete, Upload, Check} from "@element-plus/icons-vue";
import {ElMessage, ElMessageBox} from "element-plus";
// 导入特产接口和文件上传接口
import {
  getSpecialtyListService,
  getSpecialtyDetailService,
  addSpecialtyService,
  updateSpecialtyService,
  deleteSpecialtyService,
  updateSpecialtyStatusService
} from "@/api/specialty.js";
import {fileUploadService} from "@/api/file.js"; // 新增：文件上传接口

// 列表相关状态
const specialtyList = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKey = ref("");
const listLoading = ref(false);

// 操作相关状态
const detailVisible = ref(false);
const formVisible = ref(false);
const isEdit = ref(false);
const detailLoading = ref(false);
const currentSpecialty = ref({});
const specialtyFormRef = ref(null);

// 新增：文件上传相关状态
const coverUploading = ref(false); // 封面图上传中
const detailUploading = ref(false); // 详情图上传中
const coverFileInfo = ref(null); // 封面图上传结果
const detailFileInfo = ref(null); // 详情图上传结果

// 表单数据
const formData = reactive({
  specialtyId: null,
  specialtyName: "",
  address: "",
  price: 0,
  coverImg: "", // 存储上传后的文件名（后端返回的fileName）
  detailImg: "", // 存储上传后的文件名
  specialtyDesc: "",
  status: 1
});

// 自定义价格验证函数
const validatePriceDecimal = (rule, value, callback) => {
  if (value === null || value === undefined) return callback(new Error("请输入价格"));
  const decimalPart = value.toString().split(".")[1] || "";
  if (decimalPart.length > 2) {
    return callback(new Error("价格最多保留2位小数"));
  }
  callback();
};

// 表单验证规则（保持coverImg必填，通过上传填充）
const formRules = reactive({
  specialtyName: [{required: true, message: "请输入特产名称", trigger: "blur"}],
  address: [{required: true, message: "请输入产地", trigger: "blur"}],
  price: [
    {required: true, message: "请输入价格", trigger: "blur"},
    {type: "number", min: 0, message: "价格不能为负数", trigger: ["blur", "change"]},
    {validator: validatePriceDecimal, message: "价格最多保留2位小数", trigger: ["blur", "change"]}
  ],
  coverImg: [{required: true, message: "请上传封面图", trigger: "change"}] // 触发时机改为change
});

// 初始化加载列表
onMounted(() => {
  loadSpecialtyList();
});

// 加载特产列表
const loadSpecialtyList = async () => {
  listLoading.value = true;
  try {
    const res = await getSpecialtyListService(pageNum.value, pageSize.value, searchKey.value);
    if (res.flag && res.code === 200) {
      specialtyList.value = (res.data.data || []).map(item => ({
        ...item,
        status: Number(item.status),
        price: Number(item.price)
      }));
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "加载特产列表失败");
    }
  } catch (err) {
    console.error("加载特产列表错误:", err);
    ElMessage.error("网络错误，加载失败");
  } finally {
    listLoading.value = false;
  }
};

// 分页操作（与之前一致）
const handleSizeChange = (size) => {
  pageSize.value = size;
  pageNum.value = 1;
  loadSpecialtyList();
};
const handlePageChange = (page) => {
  pageNum.value = page;
  loadSpecialtyList();
};

// 搜索与重置（与之前一致）
const resetSearch = () => {
  searchKey.value = "";
  pageNum.value = 1;
  loadSpecialtyList();
};

// 日期格式化（与之前一致）
const formatDate = (dateStr) => {
  if (!dateStr) return "-";
  return new Date(dateStr).toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  });
};

// 查看详情（与之前一致）
const handleViewDetail = async (id) => {
  detailVisible.value = true;
  detailLoading.value = true;
  try {
    const res = await getSpecialtyDetailService(id);
    if (res.flag && res.code === 200) {
      currentSpecialty.value = {
        ...res.data,
        status: Number(res.data.status),
        price: Number(res.data.price)
      };
    } else {
      ElMessage.error(res.message || "获取详情失败");
    }
  } catch (err) {
    console.error("获取详情错误:", err);
    ElMessage.error("网络错误，获取失败");
  } finally {
    detailLoading.value = false;
  }
};
const closeDetailDialog = () => {
  currentSpecialty.value = {};
  detailVisible.value = false;
};

// 打开新增弹窗（重置上传状态）
const openAddDialog = () => {
  isEdit.value = false;
  // 重置表单和上传状态
  Object.keys(formData).forEach(key => {
    formData[key] = key === "status" ? 1 : (key === "price" ? 0 : "");
  });
  coverFileInfo.value = null;
  detailFileInfo.value = null;
  formVisible.value = true;
};

// 编辑操作（回显上传文件信息）
const handleEdit = async (id) => {
  isEdit.value = true;
  formVisible.value = true;
  // 重置上传状态
  coverFileInfo.value = null;
  detailFileInfo.value = null;

  try {
    const res = await getSpecialtyDetailService(id);
    if (res.flag && res.code === 200) {
      const data = res.data;
      formData.specialtyId = data.specialtyId;
      formData.specialtyName = data.specialtyName;
      formData.address = data.address;
      formData.price = Number(data.price);
      formData.coverImg = data.coverImg;
      formData.detailImg = data.detailImg;
      formData.specialtyDesc = data.specialtyDesc;
      formData.status = Number(data.status);

      // 回显已上传的文件信息（模拟，实际项目可通过文件名查询详情）
      if (data.coverImg) {
        coverFileInfo.value = {originalName: `已上传：${data.coverImg.substring(0, 10)}...`};
      }
      if (data.detailImg) {
        detailFileInfo.value = {originalName: `已上传：${data.detailImg.substring(0, 10)}...`};
      }
    } else {
      ElMessage.error(res.message || "获取编辑数据失败");
      formVisible.value = false;
    }
  } catch (err) {
    console.error("获取编辑数据错误:", err);
    ElMessage.error("网络错误，获取失败");
    formVisible.value = false;
  }
};

// 关闭表单弹窗
const closeFormDialog = () => {
  formVisible.value = false;
};

// 核心：封面图上传处理
const handleCoverUpload = async (uploadFile) => {
  coverUploading.value = true;
  try {
    // 调用文件上传接口（传递原生File对象）
    const res = await fileUploadService(uploadFile.raw);
    if (res.flag && res.code === 200) {
      // 上传成功：保存文件名到表单，记录上传信息
      formData.coverImg = res.data.fileName;
      coverFileInfo.value = res.data;
      ElMessage.success("封面图上传成功");
    } else {
      ElMessage.error(res.message || "封面图上传失败");
      clearCoverUpload(); // 上传失败清空状态
    }
  } catch (err) {
    console.error("封面图上传错误:", err);
    ElMessage.error("网络错误，封面图上传失败");
    clearCoverUpload();
  } finally {
    coverUploading.value = false;
  }
};

// 核心：详情图上传处理
const handleDetailUpload = async (uploadFile) => {
  detailUploading.value = true;
  try {
    const res = await fileUploadService(uploadFile.raw);
    if (res.flag && res.code === 200) {
      formData.detailImg = res.data.fileName;
      detailFileInfo.value = res.data;
      ElMessage.success("详情图上传成功");
    } else {
      ElMessage.error(res.message || "详情图上传失败");
      clearDetailUpload();
    }
  } catch (err) {
    console.error("详情图上传错误:", err);
    ElMessage.error("网络错误，详情图上传失败");
    clearDetailUpload();
  } finally {
    detailUploading.value = false;
  }
};

// 清除封面图上传状态
const clearCoverUpload = () => {
  formData.coverImg = "";
  coverFileInfo.value = null;
};

// 清除详情图上传状态
const clearDetailUpload = () => {
  formData.detailImg = "";
  detailFileInfo.value = null;
};

// 提交表单（与之前一致）
const submitForm = async () => {
  try {
    await specialtyFormRef.value.validate();
    let res;
    const submitData = {...formData};
    submitData.price = Number(submitData.price);

    if (isEdit.value) {
      res = await updateSpecialtyService(submitData);
    } else {
      res = await addSpecialtyService(submitData);
    }

    if (res.flag && res.code === 200) {
      ElMessage.success(isEdit.value ? "更新成功" : "新增成功");
      formVisible.value = false;
      loadSpecialtyList();
    } else {
      ElMessage.error(res.message || (isEdit.value ? "更新失败" : "新增失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return;
    console.error(isEdit.value ? "更新错误:" : "新增错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 状态变更、删除操作（与之前一致）
const handleStatusChange = async (row) => {
  try {
    const res = await updateSpecialtyStatusService(row.specialtyId, row.status);
    if (!res.flag || res.code !== 200) {
      row.status = row.status === 1 ? 0 : 1;
      ElMessage.error(res.message || "状态修改失败");
    } else {
      ElMessage.success(`已${row.status === 1 ? "上架" : "下架"}`);
    }
  } catch (err) {
    row.status = row.status === 1 ? 0 : 1;
    console.error("状态修改错误:", err);
    ElMessage.error("网络错误，修改失败");
  }
};

const handleDelete = async (id, name) => {
  try {
    await ElMessageBox.confirm(
        `确定删除特产【${name}】吗？此操作不可恢复！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteSpecialtyService(id);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadSpecialtyList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 监听价格变化（与之前一致）
watch(() => formData.price, (newVal) => {
  if (newVal !== null && newVal !== undefined) {
    formData.price = Number(newVal);
  }
});
</script>

<style scoped>
/* 原有样式保持不变 */
.admin-specialty {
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
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.no-img {
  width: 60px;
  height: 60px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 12px;
}

.loading {
  text-align: center;
  padding: 20px;
  color: #666;
}

.form-hint {
  margin-top: 5px;
  font-size: 12px;
  color: #999;
}

::v-deep .el-dialog__body {
  max-height: 600px;
  overflow-y: auto;
}

::v-deep .el-descriptions-item__content .el-tag {
  margin-left: 5px;
}

/* 新增：文件上传相关样式 */
.upload-status {
  margin-top: 8px;
  display: flex;
  align-items: center;
  color: #666;
  font-size: 13px;
}

.upload-status span {
  margin-left: 5px;
}

.upload-success {
  margin-top: 8px;
  display: flex;
  align-items: center;
  color: #10b981;
  font-size: 13px;
}

.upload-success span {
  margin-left: 5px;
  flex: 1;
}

.clear-btn {
  color: #f56c6c !important;
  padding: 0 !important;
  margin-left: 10px;
}

::v-deep .el-upload {
  margin-bottom: 8px;
}
</style>