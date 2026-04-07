<template>
  <div class="scenic-management">
    <!-- 操作栏 -->
    <div class="operation-bar">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon>新增景点
      </el-button>
      <el-input
          v-model="searchKey"
          placeholder="搜索景点名称/地址"
          prefix-icon="Search"
          clearable
          @keyup.enter="loadScenicList"
          class="search-input"
      ></el-input>
      <el-button type="primary" @click="loadScenicList">搜索</el-button>
    </div>

    <!-- 景点列表 -->
    <el-table
        :data="scenicList"
        border
        stripe
        :loading="loading"
        empty-text="暂无景点数据"
        @row-click="handleRowClick"
    >
      <el-table-column type="index" label="序号" width="80"></el-table-column>
      <el-table-column prop="spotName" label="景点名称" width="180"></el-table-column>
      <!-- 封面图预览列 -->
      <el-table-column label="封面图" width="120">
        <template #default="scope">
          <el-image
              :src="getImageUrl(scope.row.coverImg)"
              :preview-src-list="[getImageUrl(scope.row.coverImg)]"
              class="list-cover-img"
              fit="cover"
              placeholder="暂无图片"
          ></el-image>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" width="250"></el-table-column>
      <el-table-column prop="ticketPrice" label="门票价格" width="120">
        <template #default="scope">
          ¥{{ scope.row.ticketPrice.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="openTime" label="开放时间" width="160"></el-table-column>
      <el-table-column label="标签" width="200">
        <template #default="scope">
          <el-tag
              v-for="tag in scope.row.tags"
              :key="tag.tagId"
              type="info"
              size="small"
              class="tag-item"
          >
            {{ tag.tagName }}
          </el-tag>
          <span v-if="scope.row.tags.length === 0" class="no-tag">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-dropdown size="small" @command="handleOperation(scope.row, $event)">
            <el-button type="text" size="small" class="operation-btn">
              <el-icon><More /></el-icon>操作
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="edit">
                  <el-icon><Edit /></el-icon>编辑
                </el-dropdown-item>
                <el-dropdown-item command="tag">
                  <el-icon><CollectionTag /></el-icon>标签
                </el-dropdown-item>
                <el-dropdown-item command="delete" danger>
                  <el-icon><Delete /></el-icon>删除
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑景点弹窗 -->
    <el-dialog
        v-model="scenicDialogVisible"
        :title="isEdit ? '编辑景点' : '新增景点'"
        :width="900"
    >
      <el-form
          ref="scenicFormRef"
          :model="scenicForm"
          :rules="scenicRules"
          label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="景点名称" prop="spotName">
              <el-input v-model="scenicForm.spotName" placeholder="请输入景点名称"></el-input>
            </el-form-item>
            <el-form-item label="景点地址" prop="address">
              <el-input v-model="scenicForm.address" placeholder="请输入景点地址"></el-input>
            </el-form-item>
            <el-form-item label="门票价格" prop="ticketPrice">
              <el-input
                  v-model.number="scenicForm.ticketPrice"
                  type="number"
                  min="0"
                  step="0.01"
                  placeholder="0.00"
              ></el-input>
            </el-form-item>
            <el-form-item label="开放时间" prop="openTime">
              <el-input v-model="scenicForm.openTime" placeholder="例如：08:30-17:00"></el-input>
            </el-form-item>
            <el-form-item label="纬度" prop="latitude">
              <el-input
                  v-model.number="scenicForm.latitude"
                  type="number"
                  step="0.000001"
                  placeholder="例如：39.916500"
              ></el-input>
            </el-form-item>
            <el-form-item label="经度" prop="longitude">
              <el-input
                  v-model.number="scenicForm.longitude"
                  type="number"
                  step="0.000001"
                  placeholder="例如：116.390800"
              ></el-input>
            </el-form-item>
            <el-form-item label="景点介绍" prop="spotDesc">
              <el-input
                  v-model="scenicForm.spotDesc"
                  type="textarea"
                  rows="4"
                  placeholder="请输入景点详细介绍"
              ></el-input>
            </el-form-item>
          </el-col>
          <!-- 图片展示区域 -->
          <el-col :span="12">
            <el-form-item label="封面图片" prop="coverImg" class="image-upload-item">
              <el-upload
                  class="upload-demo"
                  action="#"
                  :auto-upload="false"
                  :on-change="handleCoverUpload"
                  :show-file-list="false"
                  accept="image/*"
              >
                <el-button type="primary" class="upload-btn">
                  <el-icon><Upload /></el-icon>选择封面图
                </el-button>
              </el-upload>

              <div v-if="coverUploading" class="upload-status">
                <el-spinner size="20"></el-spinner>
                <span>上传中...</span>
              </div>
              <div v-if="coverFileInfo" class="image-preview-container">
                <el-image
                    :src="getImageUrl(coverFileInfo)"
                    :preview-src-list="[getImageUrl(coverFileInfo)]"
                    class="preview-img"
                    fit="contain"
                ></el-image>
                <el-button
                    type="text"
                    size="small"
                    @click="clearCoverUpload"
                    class="clear-btn"
                >
                  清除
                </el-button>
              </div>
            </el-form-item>

            <el-form-item label="详情图片" prop="detailImg" class="image-upload-item">
              <el-upload
                  class="upload-demo"
                  action="#"
                  :auto-upload="false"
                  :on-change="handleDetailUpload"
                  :show-file-list="false"
                  accept="image/*"
              >
                <el-button type="primary" class="upload-btn">
                  <el-icon><Upload /></el-icon>选择详情图
                </el-button>
              </el-upload>

              <div v-if="detailUploading" class="upload-status">
                <el-spinner size="20"></el-spinner>
                <span>上传中...</span>
              </div>
              <div v-if="detailFileInfo" class="image-preview-container">
                <el-image
                    :src="getImageUrl(detailFileInfo)"
                    :preview-src-list="[getImageUrl(detailFileInfo)]"
                    class="preview-img"
                    fit="contain"
                ></el-image>
                <el-button
                    type="text"
                    size="small"
                    @click="clearDetailUpload"
                    class="clear-btn"
                >
                  清除
                </el-button>
              </div>
            </el-form-item>

            <el-form-item label="状态" prop="status" style="margin-top: 20px;">
              <el-radio-group v-model="scenicForm.status">
                <el-radio :label="1">开放</el-radio>
                <el-radio :label="0">关闭</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="scenicDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitScenicForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 标签绑定弹窗 -->
    <el-dialog
        v-model="tagDialogVisible"
        title="标签管理"
        :width="500"
    >
      <div class="tag-bind-container">
        <div class="tag-select-area">
          <el-select
              v-model="selectedTagIds"
              multiple
              filterable
              remote
              reserve-keyword
              placeholder="搜索并选择标签"
              :remote-method="remoteSearchTags"
              :loading="tagLoading"
              style="width: 100%"
          >
            <el-option
                v-for="tag in allTags"
                :key="tag.tagId"
                :label="tag.tagName"
                :value="tag.tagId"
            ></el-option>
          </el-select>
          <div class="tag-hint">提示：选择标签后点击确定完成绑定</div>
        </div>

        <div class="tag-bound-area">
          <div class="bound-title">已绑定标签</div>
          <div class="bound-tags">
            <el-tag
                v-for="tag in boundTags"
                :key="tag.tagId"
                type="info"
                closable
                @close="handleUnbindTag(tag.tagId)"
            >
              {{ tag.tagName }}
            </el-tag>
            <div v-if="boundTags.length === 0" class="no-tag">暂无绑定标签</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="tagDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBindTags">确定绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from "vue";
import { Plus, Edit, Delete, Upload, CollectionTag, Search, More } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox, ElNotification } from "element-plus";
import {
  addScenicSpotService,
  getScenicListService,
  getScenicDetailService,
  updateScenicSpotService,
  deleteScenicSpotService,
  updateScenicStatusService,
  getScenicTagsService
} from "@/api/scenic.js";
import {
  getTagListByTypeService,
  bindResourceTagService,
  unbindResourceTagService
} from "@/api/tag.js";
import { fileUploadService } from "@/api/file.js";

// 状态管理
const scenicList = ref([]);
const loading = ref(false);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKey = ref("");

// 弹窗状态
const scenicDialogVisible = ref(false);
const tagDialogVisible = ref(false);
const isEdit = ref(false);

// 表单数据
const scenicForm = reactive({
  spotId: null,
  spotName: "",
  spotDesc: "",
  address: "",
  latitude: null,
  longitude: null,
  coverImg: "",
  detailImg: "",
  ticketPrice: 0,
  openTime: "",
  createTime: "",
  updateTime: "",
  status: 1,
  merchantId: null
});

// 标签相关
const currentScenicId = ref(null);
const boundTags = ref([]);
const allTags = ref([]);
const selectedTagIds = ref([]);
const tagLoading = ref(false);

// 上传相关
const coverUploading = ref(false);
const coverFileInfo = ref(null);
const detailUploading = ref(false);
const detailFileInfo = ref(null);

// 表单引用
const scenicFormRef = ref(null);

// 图片URL处理（统一添加/file/前缀）
const getImageUrl = computed(() => {
  return (fileInfo) => {
    // 1. 处理本地上传的临时文件（不需要加前缀）
    if (fileInfo?.raw) {
      return URL.createObjectURL(fileInfo.raw);
    }

    // 2. 处理服务器存储的图片路径（添加/file/前缀）
    const imgPath = typeof fileInfo === 'string' ? fileInfo : fileInfo?.name;
    if (!imgPath) {
      // 3. 空路径显示默认图片（项目内资源，无需加前缀）
      return require('@/assets/images/default-img.png');
    }

    // 确保前缀正确添加，避免重复
    const prefix = '/file/';
    return imgPath.startsWith(prefix)
        ? imgPath
        : `${prefix}${imgPath}`;
  };
});

// 表单验证规则
const scenicRules = reactive({
  spotName: [{ required: true, message: "请输入景点名称", trigger: "blur" }],
  address: [{ required: true, message: "请输入景点地址", trigger: "blur" }],
  ticketPrice: [
    { required: true, message: "请输入门票价格", trigger: "blur" },
    { type: "number", min: 0, message: "价格不能为负数", trigger: "blur" }
  ],
  openTime: [{ required: true, message: "请输入开放时间", trigger: "blur" }],
  latitude: [
    { required: true, message: "请输入纬度", trigger: "blur" },
    { type: "number", min: -90, max: 90, message: "纬度范围为-90至90", trigger: "blur" }
  ],
  longitude: [
    { required: true, message: "请输入经度", trigger: "blur" },
    { type: "number", min: -180, max: 180, message: "经度范围为-180至180", trigger: "blur" }
  ],
  spotDesc: [{ required: true, message: "请输入景点介绍", trigger: "blur" }],
  coverImg: [{ required: true, message: "请上传封面图片", trigger: "change" }],
  detailImg: [{ required: true, message: "请上传详情图片", trigger: "change" }]
});

// 初始化加载
onMounted(() => {
  loadScenicList();
  getTagListByTypeService("scenic").then(res => {
    if (res.flag && res.code === 200) {
      allTags.value = res.data || [];
    }
  });
});

// 加载景点列表
const loadScenicList = async () => {
  loading.value = true;
  try {
    const res = await getScenicListService(pageNum.value, pageSize.value, searchKey.value);
    if (res.flag && res.code === 200) {
      const list = res.data.data || [];
      for (const item of list) {
        item.tags = [];
        await loadScenicTags(item);
      }
      scenicList.value = list;
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "获取景点列表失败");
    }
  } catch (err) {
    console.error("加载景点列表错误:", err);
    ElMessage.error("网络错误，加载失败");
  } finally {
    loading.value = false;
  }
};

// 加载单个景点的标签
const loadScenicTags = async (item) => {
  try {
    const res = await getScenicTagsService(item.spotId);
    if (res.flag && res.code === 200) {
      item.tags = res.data || [];
    }
  } catch (err) {
    console.error(`加载景点[${item.spotId}]标签错误:`, err);
  }
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  pageNum.value = 1;
  loadScenicList();
};

const handlePageChange = (page) => {
  pageNum.value = page;
  loadScenicList();
};

// 行点击事件
const handleRowClick = (row) => {
  // 可扩展：点击行查看详情
};

// 打开新增弹窗
const openAddDialog = () => {
  isEdit.value = false;
  Object.assign(scenicForm, {
    spotId: null,
    spotName: "",
    spotDesc: "",
    address: "",
    latitude: null,
    longitude: null,
    coverImg: "",
    detailImg: "",
    ticketPrice: 0,
    openTime: "",
    status: 1,
    merchantId: null
  });
  coverFileInfo.value = null;
  detailFileInfo.value = null;
  scenicDialogVisible.value = true;
  nextTick(() => {
    scenicFormRef.value?.resetFields();
  });
};

// 打开编辑弹窗
const openEditDialog = async (row) => {
  isEdit.value = true;
  try {
    const res = await getScenicDetailService(row.spotId);
    if (res.flag && res.code === 200) {
      const data = res.data;
      Object.assign(scenicForm, {
        spotId: data.spotId,
        spotName: data.spotName,
        spotDesc: data.spotDesc || "",
        address: data.address,
        latitude: data.latitude,
        longitude: data.longitude,
        coverImg: data.coverImg || "",
        detailImg: data.detailImg || "",
        ticketPrice: data.ticketPrice || 0,
        openTime: data.openTime || "",
        createTime: data.createTime || "",
        updateTime: data.updateTime || "",
        status: data.status || 1,
        merchantId: data.merchantId
      });
      coverFileInfo.value = data.coverImg ? { name: data.coverImg } : null;
      detailFileInfo.value = data.detailImg ? { name: data.detailImg } : null;
      scenicDialogVisible.value = true;
    } else {
      ElMessage.error(res.message || "获取景点详情失败");
    }
  } catch (err) {
    console.error("获取景点详情错误:", err);
    ElMessage.error("网络错误，加载失败");
  }
};

// 提交表单
const submitScenicForm = async () => {
  try {
    await scenicFormRef.value.validate();
    let res;
    if (isEdit.value) {
      res = await updateScenicSpotService(scenicForm);
    } else {
      res = await addScenicSpotService(scenicForm);
    }
    if (res.flag && res.code === 200) {
      ElMessage.success(isEdit.value ? "更新成功" : "新增成功");
      scenicDialogVisible.value = false;
      loadScenicList();
    } else {
      ElMessage.error(res.message || (isEdit.value ? "更新失败" : "新增失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return;
    console.error("提交景点信息错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 封面图片上传
const handleCoverUpload = async (file) => {
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error("图片大小不能超过5MB");
    return;
  }

  coverUploading.value = true;
  try {
    const res = await fileUploadService(file.raw);
    if (res.flag && res.code === 200) {
      scenicForm.coverImg = res.data.fileName;
      coverFileInfo.value = file;
      ElMessage.success("封面图上传成功");
    } else {
      ElMessage.error(res.message || "封面图上传失败");
    }
  } catch (err) {
    console.error("上传封面图错误:", err);
    ElMessage.error("网络错误，上传失败");
  } finally {
    coverUploading.value = false;
  }
};

// 详情图片上传
const handleDetailUpload = async (file) => {
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error("图片大小不能超过5MB");
    return;
  }

  detailUploading.value = true;
  try {
    const res = await fileUploadService(file.raw);
    if (res.flag && res.code === 200) {
      scenicForm.detailImg = res.data.fileName;
      detailFileInfo.value = file;
      ElMessage.success("详情图上传成功");
    } else {
      ElMessage.error(res.message || "详情图上传失败");
    }
  } catch (err) {
    console.error("上传详情图错误:", err);
    ElMessage.error("网络错误，上传失败");
  } finally {
    detailUploading.value = false;
  }
};

// 清除上传文件
const clearCoverUpload = () => {
  scenicForm.coverImg = "";
  coverFileInfo.value = null;
};

const clearDetailUpload = () => {
  scenicForm.detailImg = "";
  detailFileInfo.value = null;
};

// 状态变更
const handleStatusChange = async (row) => {
  try {
    const res = await updateScenicStatusService(row.spotId, row.status);
    if (!res.flag || res.code !== 200) {
      row.status = row.status === 1 ? 0 : 1;
      ElMessage.error(res.message || "状态更新失败");
    } else {
      ElNotification({
        title: "操作成功",
        message: `景点【${row.spotName}】已${row.status === 1 ? '开放' : '关闭'}`,
        type: "success"
      });
    }
  } catch (err) {
    row.status = row.status === 1 ? 0 : 1;
    console.error("更新状态错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 操作列下拉菜单处理
const handleOperation = (row, command) => {
  switch (command) {
    case 'edit':
      openEditDialog(row);
      break;
    case 'tag':
      openTagDialog(row);
      break;
    case 'delete':
      handleDelete(row);
      break;
  }
};

// 删除景点
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除景点【${row.spotName}】吗？此操作不可恢复！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "确认删除",
          cancelButtonText: "取消"
        }
    );

    const res = await deleteScenicSpotService(row.spotId);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadScenicList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除景点错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 打开标签绑定弹窗
const openTagDialog = async (row) => {
  currentScenicId.value = row.spotId;
  try {
    const res = await getScenicTagsService(row.spotId);
    if (res.flag && res.code === 200) {
      boundTags.value = res.data || [];
      selectedTagIds.value = boundTags.value.map(tag => tag.tagId);
      tagDialogVisible.value = true;
    } else {
      ElMessage.error(res.message || "获取标签失败");
    }
  } catch (err) {
    console.error("获取景点标签错误:", err);
    ElMessage.error("网络错误，加载失败");
  }
};

// 远程搜索标签
const remoteSearchTags = async (query) => {
  if (!query) {
    const res = await getTagListByTypeService("scenic");
    if (res.flag && res.code === 200) {
      allTags.value = res.data || [];
    }
    return;
  }

  tagLoading.value = true;
  try {
    const res = await getTagListByTypeService("scenic");
    if (res.flag && res.code === 200) {
      allTags.value = res.data.filter(tag =>
          tag.tagName.toLowerCase().includes(query.toLowerCase())
      );
    }
  } catch (err) {
    console.error("搜索标签错误:", err);
  } finally {
    tagLoading.value = false;
  }
};

// 绑定标签
const handleBindTags = async () => {
  if (!currentScenicId.value) return;

  try {
    const res = await bindResourceTagService(currentScenicId.value, selectedTagIds.value);
    if (res.flag && res.code === 200) {
      ElMessage.success("标签绑定成功");
      const tagRes = await getScenicTagsService(currentScenicId.value);
      if (tagRes.flag && tagRes.code === 200) {
        boundTags.value = tagRes.data || [];
        const target = scenicList.value.find(item => item.spotId === currentScenicId.value);
        if (target) target.tags = boundTags.value;
      }
    } else {
      ElMessage.error(res.message || "标签绑定失败");
    }
  } catch (err) {
    console.error("绑定标签错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 解绑标签
const handleUnbindTag = async (tagId) => {
  try {
    await ElMessageBox.confirm("确定要解绑该标签吗？", "确认解绑", {
      type: "warning"
    });

    const res = await unbindResourceTagService(currentScenicId.value, [tagId]);
    if (res.flag && res.code === 200) {
      ElMessage.success("标签解绑成功");
      boundTags.value = boundTags.value.filter(tag => tag.tagId !== tagId);
      selectedTagIds.value = selectedTagIds.value.filter(id => id !== tagId);
      const target = scenicList.value.find(item => item.spotId === currentScenicId.value);
      if (target) {
        target.tags = target.tags.filter(tag => tag.tagId !== tagId);
      }
    } else {
      ElMessage.error(res.message || "标签解绑失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("解绑标签错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};
</script>

<style scoped>
/* 样式与之前保持一致，此处省略 */
.scenic-management {
  padding: 20px;
  background-color: #fff;
  border-radius: 4px;
  min-height: calc(100vh - 100px);
}

.operation-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  gap: 10px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.list-cover-img {
  width: 80px;
  height: 60px;
  border-radius: 4px;
  cursor: pointer;
}

.tag-item {
  margin-right: 5px;
  margin-bottom: 5px;
}

.no-tag {
  color: #999;
  font-size: 13px;
}

.operation-btn {
  padding: 0 8px !important;
  color: #666 !important;
}

:deep(.el-dropdown-menu__item) {
  display: flex !important;
  align-items: center !important;
  gap: 6px !important;
}

:deep(.el-dropdown-menu__item--danger) {
  color: #f56c6c !important;
}

.image-upload-item {
  margin-bottom: 25px;
}

.upload-btn {
  margin-bottom: 10px;
}

.upload-status {
  display: flex;
  align-items: center;
  color: #666;
  font-size: 13px;
  padding: 10px 0;
}

.upload-status span {
  margin-left: 5px;
}

.image-preview-container {
  position: relative;
  margin-top: 10px;
}

.preview-img {
  width: 100%;
  max-height: 200px;
  border: 1px solid #eee;
  border-radius: 4px;
  padding: 5px;
  background-color: #fafafa;
}

.clear-btn {
  color: #f56c6c !important;
  padding: 0 !important;
  position: absolute;
  top: 5px;
  right: 5px;
  background-color: rgba(255,255,255,0.8);
  border-radius: 4px;
  padding: 2px 5px !important;
}

.tag-bind-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tag-select-area {
  padding: 10px;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
}

.tag-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #666;
}

.bound-title {
  font-weight: 500;
  margin-bottom: 10px;
  color: #333;
}

.bound-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  min-height: 60px;
}

:deep(.el-table__row:hover > td) {
  background-color: #f0f9ff !important;
}

:deep(.el-row) {
  margin-bottom: 10px;
}

:deep(.el-col) {
  margin-bottom: 10px;
}

:deep(.el-image-viewer__wrapper) {
  z-index: 9999;
}
</style>