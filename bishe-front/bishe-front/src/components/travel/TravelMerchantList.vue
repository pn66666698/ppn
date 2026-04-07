<template>
  <div class="admin-travel-route">
    <el-card>
      <!-- 标题与新增按钮 -->
      <div class="header">
        <h2>旅游线路管理</h2>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>新增旅游线路
        </el-button>
      </div>

      <!-- 搜索区 -->
      <div class="search-bar">
        <el-input
            v-model="searchKey"
            placeholder="搜索线路名称/出发地/目的地"
            prefix-icon="Search"
            clearable
            @keyup.enter="loadRouteList"
            style="width: 300px"
        />
        <el-button type="primary" @click="loadRouteList" style="margin-left: 10px">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch" style="margin-left: 10px">重置</el-button>
      </div>

      <!-- 旅游线路列表 -->
      <el-table
          :data="routeList"
          border
          stripe
          :loading="listLoading"
          empty-text="暂无旅游线路数据"
          style="width: 100%; margin-top: 20px"
      >
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="routeId" label="ID" width="100" />
        <el-table-column label="封面图" width="120">
          <template #default="scope">
            <el-image
                :src="`/file/${scope.row.coverImg}`"
                alt="线路封面"
                width="60"
                height="60"
                fit="cover"
                v-if="scope.row.coverImg"
                preview-teleported
                :preview-src-list="getPreviewImages(scope.row)"
            />
            <div class="no-img" v-else>无图</div>
          </template>
        </el-table-column>
        <el-table-column prop="routeName" label="线路名称" width="180" />
        <el-table-column prop="startPlace" label="出发地" width="140" />
        <el-table-column prop="endPlace" label="目的地" width="140" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">¥{{ scope.row.price.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="120" />
        <el-table-column prop="departureTime" label="出发时间" width="180" />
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
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row.routeId)">
              <el-icon><Eye /></el-icon>详情
            </el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row.routeId)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.routeId, scope.row.routeName)">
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
        title="线路详情"
        :width="700"
        :before-close="closeDetailDialog"
    >
      <div v-if="detailLoading" class="loading">加载中...</div>
      <el-descriptions column="1" border v-else>
        <el-descriptions-item label="ID">{{ currentRoute.routeId }}</el-descriptions-item>
        <el-descriptions-item label="线路名称">{{ currentRoute.routeName }}</el-descriptions-item>
        <el-descriptions-item label="出发地">{{ currentRoute.startPlace }}</el-descriptions-item>
        <el-descriptions-item label="目的地">{{ currentRoute.endPlace }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ currentRoute.price?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="时长">{{ currentRoute.duration }}</el-descriptions-item>
        <el-descriptions-item label="出发时间">{{ formatDateTime(currentRoute.departureTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentRoute.status === 1 ? 'success' : 'danger'">
            {{ currentRoute.status === 1 ? '已上架' : '已下架' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentRoute.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(currentRoute.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="封面图">
          <el-image
              :src="`/file/${currentRoute.coverImg}`"
              alt="封面图"
              style="max-width: 100%; max-height: 200px"
              v-if="currentRoute.coverImg"
              preview-teleported
          />
          <div class="no-img" v-else>无图片</div>
        </el-descriptions-item>
        <el-descriptions-item label="详情图片">
          <div class="detail-images" v-if="currentRoute.detailImg">
            <el-image
                v-for="(img, index) in currentRoute.detailImg.split(',')"
                :key="index"
                :src="`/file/${img}`"
                alt="详情图"
                style="width: 120px; height: 80px; margin-right: 10px; margin-bottom: 10px"
                fit="cover"
                preview-teleported
                :preview-src-list="currentRoute.detailImg.split(',').map(item => `/file/${item}`)"
            />
          </div>
          <div class="no-img" v-else>无详情图片</div>
        </el-descriptions-item>
        <el-descriptions-item label="线路描述">{{ currentRoute.routeDesc || '无描述' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
        v-model="formVisible"
        :title="isEdit ? '编辑旅游线路' : '新增旅游线路'"
        :width="700"
        :before-close="closeFormDialog"
    >
      <el-form
          ref="routeFormRef"
          :model="formData"
          :rules="formRules"
          label-width="120px"
      >
        <el-form-item label="线路名称" prop="routeName">
          <el-input v-model="formData.routeName" placeholder="请输入旅游线路名称" />
        </el-form-item>
        <el-form-item label="出发地" prop="startPlace">
          <el-input v-model="formData.startPlace" placeholder="请输入出发地" />
        </el-form-item>
        <el-form-item label="目的地" prop="endPlace">
          <el-input v-model="formData.endPlace" placeholder="请输入目的地" />
        </el-form-item>
        <el-form-item label="线路价格" prop="price">
          <el-input
              v-model.number="formData.price"
              type="number"
              min="0"
              step="0.01"
              placeholder="0.00"
          />
        </el-form-item>
        <el-form-item label="线路时长" prop="duration">
          <el-input v-model="formData.duration" placeholder="例如：5日4晚" />
        </el-form-item>
        <el-form-item label="出发时间" prop="departureTime">
          <el-date-picker
              v-model="formData.departureTime"
              type="datetime"
              placeholder="选择出发时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>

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
          <div class="form-hint">支持JPG、PNG格式</div>
        </el-form-item>

        <el-form-item label="详情图片" prop="detailImg">
          <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleDetailUpload"
              :show-file-list="true"
              accept="image/*"
              multiple
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>选择详情图片（可多选）
            </el-button>
          </el-upload>
          <div v-if="detailUploading" class="upload-status">
            <el-spinner size="20" />
            <span>上传中...</span>
          </div>
          <div v-if="detailFileList.length > 0" class="detail-files">
            <el-tag
                v-for="(file, index) in detailFileList"
                :key="index"
                closable
                @close="removeDetailFile(index)"
                style="margin-right: 5px; margin-top: 5px"
            >
              {{ file.originalName }}
            </el-tag>
          </div>
          <div class="form-hint">支持JPG、PNG格式，可上传多张</div>
        </el-form-item>

        <el-form-item label="线路描述" prop="routeDesc">
          <el-input v-model="formData.routeDesc" type="textarea" rows="4" placeholder="请输入线路详细描述" />
        </el-form-item>

        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">已上架</el-radio>
            <el-radio :label="0">已下架</el-radio>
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
import { ref, reactive, onMounted, watch, onUnmounted, nextTick } from "vue";
import { Plus, Search, Expand as Eye, Edit, Delete, Upload, Check } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
// 旅游线路相关API
import {
  addTravelRouteService,
  queryTravelRoutePageService,
  queryMerchantTravelRoutePageService,
  deleteTravelRouteService,
  updateTravelRouteService,
  // 新增状态更新API
  updateTravelRouteStatusService
} from "@/api/travelRoute.js";
import { fileUploadService } from "@/api/file.js";

// 列表状态
const routeList = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKey = ref("");
const listLoading = ref(false);

// 操作状态
const detailVisible = ref(false);
const formVisible = ref(false);
const isEdit = ref(false);
const detailLoading = ref(false);
const currentRoute = ref({});
const routeFormRef = ref(null);

// 上传状态
const coverUploading = ref(false);
const coverFileInfo = ref(null);
const detailUploading = ref(false);
const detailFileList = ref([]); // 存储详情图片列表

// 表单数据
const formData = reactive({
  routeId: null,
  routeName: "",
  routeDesc: "",
  price: 0,
  duration: "",
  startPlace: "",
  endPlace: "",
  departureTime: "",
  status: 1,
  coverImg: "",
  detailImg: ""
});

// 表单验证规则
const validatePrice = (rule, value, callback) => {
  if (value === null || value === undefined || value === "") {
    return callback(new Error("请输入线路价格"));
  }
  if (value < 0) {
    return callback(new Error("价格不能为负数"));
  }
  const decimalPart = value.toString().split(".")[1] || "";
  if (decimalPart.length > 2) {
    return callback(new Error("价格最多保留2位小数"));
  }
  callback();
};

const validateDuration = (rule, value, callback) => {
  if (!value) {
    return callback(new Error("请输入线路时长"));
  }
  if (!/^\d+日\d+晚$/.test(value)) {
    return callback(new Error("请按照格式输入，例如：5日4晚"));
  }
  callback();
};

const formRules = reactive({
  routeName: [{ required: true, message: "请输入线路名称", trigger: "blur" }],
  startPlace: [{ required: true, message: "请输入出发地", trigger: "blur" }],
  endPlace: [{ required: true, message: "请输入目的地", trigger: "blur" }],
  price: [
    { required: true, message: "请输入线路价格", trigger: "blur" },
    { validator: validatePrice, trigger: ["blur", "change"] }
  ],
  duration: [
    { required: true, message: "请输入线路时长", trigger: "blur" },
    { validator: validateDuration, trigger: "blur" }
  ],
  departureTime: [{ required: true, message: "请选择出发时间", trigger: "change" }],
  coverImg: [{ required: true, message: "请上传封面图", trigger: "change" }],
  routeDesc: [{ required: true, message: "请输入线路描述", trigger: "blur" }]
});

// 加载旅游线路列表
const loadRouteList = async () => {
  listLoading.value = true;
  try {
    // 根据用户角色选择不同的API
    const isMerchant = false; // 实际项目中根据登录用户角色判断
    const res = await queryMerchantTravelRoutePageService({
          pageNum: pageNum.value,
          pageSize: pageSize.value,
          key: searchKey.value
        })

    if (res.flag && res.code === 200) {
      routeList.value = (res.data.data || []).map(item => ({
        ...item,
        status: Number(item.status),
        price: Number(item.price)
      }));
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "加载旅游线路列表失败");
    }
  } catch (err) {
    console.error("加载列表错误:", err);
    ElMessage.error("网络错误，加载失败");
  } finally {
    listLoading.value = false;
  }
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  pageNum.value = 1;
  loadRouteList();
};

const handlePageChange = (page) => {
  pageNum.value = page;
  loadRouteList();
};

// 搜索重置
const resetSearch = () => {
  searchKey.value = "";
  pageNum.value = 1;
  loadRouteList();
};

// 日期时间格式化
const formatDateTime = (dateStr) => {
  if (!dateStr) return "-";
  const date = new Date(dateStr);
  return date.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit"
  });
};

// 获取预览图片列表
const getPreviewImages = (row) => {
  const images = [];
  if (row.coverImg) images.push(`/file/${row.coverImg}`);
  if (row.detailImg) {
    row.detailImg.split(',').forEach(img => {
      images.push(`/file/${img}`);
    });
  }
  return images;
};

// 查看详情
const handleViewDetail = async (id) => {
  detailVisible.value = true;
  detailLoading.value = true;
  try {
    // 实际项目中应调用专门的详情API
    const route = routeList.value.find(item => item.routeId === id);
    if (route) {
      currentRoute.value = { ...route };
    } else {
      ElMessage.warning("未找到线路详情");
    }
  } catch (err) {
    console.error("详情错误:", err);
    ElMessage.error("网络错误，获取失败");
  } finally {
    detailLoading.value = false;
  }
};

// 关闭详情弹窗
const closeDetailDialog = () => {
  currentRoute.value = {};
  detailVisible.value = false;
};

// 打开新增弹窗
const openAddDialog = () => {
  isEdit.value = false;
  Object.keys(formData).forEach(key => {
    if (key === "status") formData[key] = 1;
    else if (key === "price") formData[key] = 0;
    else formData[key] = "";
  });
  coverFileInfo.value = null;
  detailFileList.value = [];
  formVisible.value = true;
  nextTick(() => {
    routeFormRef.value?.resetFields();
  });
};

// 编辑处理
const handleEdit = async (id) => {
  isEdit.value = true;
  formVisible.value = true;
  coverFileInfo.value = null;
  detailFileList.value = [];

  try {
    // 实际项目中应调用详情API
    const route = routeList.value.find(item => item.routeId === id);
    if (route) {
      formData.routeId = route.routeId;
      formData.routeName = route.routeName;
      formData.routeDesc = route.routeDesc;
      formData.price = Number(route.price);
      formData.duration = route.duration;
      formData.startPlace = route.startPlace;
      formData.endPlace = route.endPlace;
      formData.departureTime = route.departureTime;
      formData.status = Number(route.status);
      formData.coverImg = route.coverImg;
      formData.detailImg = route.detailImg || "";

      // 处理封面图
      if (route.coverImg) {
        coverFileInfo.value = { originalName: `已上传：${route.coverImg.substring(0, 10)}...` };
      }

      // 处理详情图
      if (route.detailImg) {
        formData.detailImg.split(',').forEach(img => {
          detailFileList.value.push({ originalName: img });
        });
      }
    } else {
      ElMessage.error("未找到线路数据");
      formVisible.value = false;
    }
  } catch (err) {
    console.error("编辑错误:", err);
    ElMessage.error("网络错误，获取失败");
    formVisible.value = false;
  }
};

// 关闭表单弹窗
const closeFormDialog = () => {
  formVisible.value = false;
};

// 封面上传
const handleCoverUpload = async (uploadFile) => {
  coverUploading.value = true;
  try {
    const res = await fileUploadService(uploadFile.raw);
    if (res.flag && res.code === 200) {
      formData.coverImg = res.data.fileName;
      coverFileInfo.value = res.data;
      ElMessage.success("封面图上传成功");
    } else {
      ElMessage.error(res.message || "封面图上传失败");
      clearCoverUpload();
    }
  } catch (err) {
    console.error("上传错误:", err);
    ElMessage.error("网络错误，上传失败");
    clearCoverUpload();
  } finally {
    coverUploading.value = false;
  }
};

// 清除封面上传
const clearCoverUpload = () => {
  formData.coverImg = "";
  coverFileInfo.value = null;
};

// 详情图片上传
const handleDetailUpload = async (uploadFile, uploadFiles) => {
  detailUploading.value = true;
  try {
    // 处理多文件上传
    const uploadPromises = uploadFiles.map(file => fileUploadService(file.raw));
    const results = await Promise.all(uploadPromises);

    // 收集上传成功的文件
    const successFiles = [];
    results.forEach((res, index) => {
      if (res.flag && res.code === 200) {
        successFiles.push(res.data);
      } else {
        ElMessage.error(`第${index+1}张图片上传失败: ${res.message || '未知错误'}`);
      }
    });

    // 更新详情图列表
    detailFileList.value = successFiles;
    formData.detailImg = successFiles.map(file => file.fileName).join(',');

    if (successFiles.length > 0) {
      ElMessage.success(`成功上传${successFiles.length}张图片`);
    }
  } catch (err) {
    console.error("上传错误:", err);
    ElMessage.error("网络错误，上传失败");
  } finally {
    detailUploading.value = false;
  }
};

// 移除详情图片
const removeDetailFile = (index) => {
  detailFileList.value.splice(index, 1);
  formData.detailImg = detailFileList.value.map(file => file.fileName).join(',');
};

// 提交表单
const submitForm = async () => {
  try {
    await routeFormRef.value.validate();
    let res;
    const submitData = { ...formData };
    submitData.price = Number(submitData.price);
    submitData.status = Number(submitData.status);

    if (isEdit.value) {
      res = await updateTravelRouteService(submitData);
    } else {
      res = await addTravelRouteService(submitData);
    }

    if (res.flag && res.code === 200) {
      ElMessage.success(isEdit.value ? "更新成功" : "新增成功");
      formVisible.value = false;
      loadRouteList();
    } else {
      ElMessage.error(res.message || (isEdit.value ? "更新失败" : "新增失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return;
    console.error("提交错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 状态变更 - 使用新的状态更新接口
const handleStatusChange = async (row) => {
  try {
    // 调用新的状态更新接口
    const res = await updateTravelRouteStatusService(row.routeId, row.status);

    if (!res.flag || res.code !== 200) {
      row.status = row.status === 1 ? 0 : 1; // 回滚状态
      ElMessage.error(res.message || "状态修改失败");
    } else {
      ElMessage.success(`已${row.status === 1 ? "上架" : "下架"}`);
    }
  } catch (err) {
    row.status = row.status === 1 ? 0 : 1; // 回滚状态
    console.error("状态错误:", err);
    ElMessage.error("网络错误，修改失败");
  }
};

// 删除处理
const handleDelete = async (id, name) => {
  try {
    await ElMessageBox.confirm(
        `确定删除旅游线路【${name}】吗？此操作不可恢复！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteTravelRouteService(id);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadRouteList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 初始化加载
onMounted(() => {
  loadRouteList();
});
</script>

<style scoped>
.admin-travel-route {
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

.detail-images {
  display: flex;
  flex-wrap: wrap;
  margin-top: 10px;
}

.detail-files {
  margin-top: 8px;
}

/* 上传样式 */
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

:deep(.el-upload) {
  margin-bottom: 8px;
}

/* 深度样式穿透 */
:deep(.el-descriptions-item__content p) {
  margin: 0;
  line-height: 1.6;
}

:deep(.el-dialog__body) {
  max-height: 600px;
  overflow-y: auto;
  padding: 20px;
}

:deep(.el-descriptions-item__content .el-tag) {
  margin-left: 5px;
}
</style>