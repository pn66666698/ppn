<template>
  <div class="admin-food">
    <el-card>
      <!-- 标题与新增按钮 -->
      <div class="header">
        <h2>美食管理</h2>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>新增美食
        </el-button>
      </div>

      <!-- 搜索区 -->
      <div class="search-bar">
        <el-input
            v-model="searchKey"
            placeholder="搜索美食名称/产地"
            prefix-icon="Search"
            clearable
            @keyup.enter="loadFoodList"
            style="width: 300px"
        />
        <el-button type="primary" @click="loadFoodList" style="margin-left: 10px">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch" style="margin-left: 10px">重置</el-button>
      </div>

      <!-- 美食列表 -->
      <el-table
          :data="foodList"
          border
          stripe
          :loading="listLoading"
          empty-text="暂无美食数据"
          style="width: 100%; margin-top: 20px"
      >
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="foodId" label="ID" width="100" />
        <el-table-column label="封面图" width="120">
          <template #default="scope">
            <el-image
                :src="`/file/${scope.row.coverImg}`"
                alt="美食封面"
                width="60"
                height="60"
                fit="cover"
                v-if="scope.row.coverImg"
                preview-teleported
                :preview-src-list="[`/file/${scope.row.coverImg}`]"
            />
            <div class="no-img" v-else>无图</div>
          </template>
        </el-table-column>
        <el-table-column prop="foodName" label="美食名称" width="180" />
        <el-table-column prop="address" label="产地" width="200" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">¥{{ scope.row.price.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="recommendLevel" label="推荐等级（1-5）" width="160">
          <template #default="scope">
            <span class="level-number">{{ scope.row.recommendLevel }}</span>
          </template>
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
            <el-button type="primary" size="small" @click="handleViewDetail(scope.row.foodId)">
              <el-icon><Eye /></el-icon>详情
            </el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row.foodId)">
              <el-icon><Edit /></el-icon>编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.foodId, scope.row.foodName)">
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
        title="美食详情"
        :width="700"
        :before-close="closeDetailDialog"
    >
      <div v-if="detailLoading" class="loading">加载中...</div>
      <el-descriptions column="1" border v-else>
        <el-descriptions-item label="ID">{{ currentFood.foodId }}</el-descriptions-item>
        <el-descriptions-item label="名称">{{ currentFood.foodName }}</el-descriptions-item>
        <el-descriptions-item label="产地">{{ currentFood.address }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ currentFood.price?.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="推荐等级（1-5）">
          <span class="detail-level">{{ currentFood.recommendLevel }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="经纬度">
          {{ currentFood.latitude }}, {{ currentFood.longitude }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentFood.status === 1 ? 'success' : 'danger'">
            {{ currentFood.status === 1 ? '可用' : '不可用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(currentFood.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(currentFood.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="封面图">
          <el-image
              :src="`/file/${currentFood.coverImg}`"
              alt="封面图"
              style="max-width: 100%; max-height: 200px"
              v-if="currentFood.coverImg"
              preview-teleported
          />
          <div class="no-img" v-else>无图片</div>
        </el-descriptions-item>
        <el-descriptions-item label="简介">{{ currentFood.foodDesc || '无简介' }}</el-descriptions-item>
        <el-descriptions-item label="详细描述">
          <p style="white-space: pre-line">{{ currentFood.detailDesc || '无详细描述' }}</p>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
        v-model="formVisible"
        :title="isEdit ? '编辑美食' : '新增美食'"
        :width="700"
        :before-close="closeFormDialog"
    >
      <el-form
          ref="foodFormRef"
          :model="formData"
          :rules="formRules"
          label-width="100px"
      >
        <el-form-item label="美食名称" prop="foodName">
          <el-input v-model="formData.foodName" placeholder="请输入美食名称" />
        </el-form-item>
        <el-form-item label="产地" prop="address">
          <el-input v-model="formData.address" placeholder="请输入产地地址" />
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
        <el-form-item label="推荐等级" prop="recommendLevel">
          <el-input
              v-model.number="formData.recommendLevel"
              type="number"
              min="1"
              max="5"
              step="1"
              placeholder="请输入1-5的数字"
              class="level-input"
          />
          <div class="form-hint">推荐等级范围：1（最低）-5（最高）</div>
        </el-form-item>

        <!-- 经纬度选择区域 -->
        <el-form-item label="位置选择" prop="location">
          <el-button
              type="primary"
              @click="openMapDialog"
              style="margin-right: 10px"
          >
            <el-icon><Map /></el-icon>选择位置
          </el-button>
          <template v-if="formData.latitude && formData.longitude">
            <span class="location-info">
              已选：{{ formData.latitude.toFixed(6) }}, {{ formData.longitude.toFixed(6) }}
            </span>
          </template>
          <template v-else>
            <span class="location-hint">未选择位置，请点击按钮选择</span>
          </template>
          <el-input
              v-model.number="formData.latitude"
              type="hidden"
              prop="latitude"
          />
          <el-input
              v-model.number="formData.longitude"
              type="hidden"
              prop="longitude"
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
        <el-form-item label="简介" prop="foodDesc">
          <el-input v-model="formData.foodDesc" placeholder="请输入美食简介" />
        </el-form-item>
        <el-form-item label="详细描述" prop="detailDesc">
          <el-input v-model="formData.detailDesc" type="textarea" rows="4" placeholder="请输入详细描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">可用</el-radio>
            <el-radio :label="0">不可用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">{{ isEdit ? '更新' : '保存' }}</el-button>
      </template>
    </el-dialog>

    <!-- 地图选择弹窗 -->
    <el-dialog
        v-model="mapVisible"
        title="选择位置（点击地图确定）"
        :width="800"
        :before-close="closeMapDialog"
    >
      <div v-if="mapLoading" class="map-loading">
        <el-spinner size="30" />
        <span>地图加载中...</span>
      </div>
      <!-- 地图容器（确保DOM存在） -->
      <div id="mapContainer" class="map-container" v-else />
      <template #footer>
        <el-button @click="closeMapDialog">取消</el-button>
        <el-button type="primary" @click="confirmMapSelection">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, onUnmounted, nextTick } from "vue";
import { Plus, Search, Expand as Eye, Edit, Delete, Upload, Check, MapLocation as Map } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
// 请确保以下API服务正确引入（根据实际项目路径调整）
import {
  addFoodService,
  getFoodListService,
  getFoodDetailService,
  updateFoodService,
  deleteFoodService,
  updateFoodStatusService
} from "@/api/food.js";
import { fileUploadService } from "@/api/file.js";

// 列表状态
const foodList = ref([]);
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
const currentFood = ref({});
const foodFormRef = ref(null);

// 地图相关状态（核心优化）
const mapVisible = ref(false);
const mapLoading = ref(false);
let mapInstance = null; // 地图实例
let selectedPoint = null; // 选中的坐标
let isBMapLoaded = false; // 百度地图API是否加载完成

// 上传状态
const coverUploading = ref(false);
const coverFileInfo = ref(null);

// 表单数据
const formData = reactive({
  foodId: null,
  foodName: "",
  foodDesc: "",
  address: "",
  latitude: null,
  longitude: null,
  coverImg: "",
  detailDesc: "",
  price: 0,
  recommendLevel: 3,
  status: 1
});

// 表单验证规则
const validatePriceDecimal = (rule, value, callback) => {
  if (value === null || value === undefined) return callback(new Error("请输入价格"));
  const decimalPart = value.toString().split(".")[1] || "";
  if (decimalPart.length > 2) {
    return callback(new Error("价格最多保留2位小数"));
  }
  callback();
};

const validateLocation = (rule, value, callback) => {
  if (!formData.latitude || !formData.longitude) {
    return callback(new Error("请通过地图选择位置"));
  }
  callback();
};

const formRules = reactive({
  foodName: [{ required: true, message: "请输入美食名称", trigger: "blur" }],
  address: [{ required: true, message: "请输入产地", trigger: "blur" }],
  price: [
    { required: true, message: "请输入价格", trigger: "blur" },
    { type: "number", min: 0, message: "价格不能为负数", trigger: ["blur", "change"] },
    { validator: validatePriceDecimal, message: "价格最多保留2位小数", trigger: ["blur", "change"] }
  ],
  recommendLevel: [
    { required: true, message: "请输入推荐等级", trigger: ["blur", "change"] },
    { type: "number", min: 1, max: 5, message: "推荐等级需在1-5之间", trigger: ["blur", "change"] }
  ],
  location: [
    { required: true, validator: validateLocation, trigger: ["blur", "change"] }
  ],
  coverImg: [{ required: true, message: "请上传封面图", trigger: "change" }],
  foodDesc: [{ required: true, message: "请输入美食简介", trigger: "blur" }]
});

// 加载美食列表
const loadFoodList = async () => {
  listLoading.value = true;
  try {
    const res = await getFoodListService(pageNum.value, pageSize.value, searchKey.value);
    if (res.flag && res.code === 200) {
      foodList.value = (res.data.data || []).map(item => ({
        ...item,
        status: Number(item.status),
        price: Number(item.price),
        recommendLevel: Number(item.recommendLevel),
        latitude: Number(item.latitude),
        longitude: Number(item.longitude)
      }));
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "加载美食列表失败");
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
  loadFoodList();
};

const handlePageChange = (page) => {
  pageNum.value = page;
  loadFoodList();
};

// 搜索重置
const resetSearch = () => {
  searchKey.value = "";
  pageNum.value = 1;
  loadFoodList();
};

// 日期格式化
const formatDate = (dateStr) => {
  if (!dateStr) return "-";
  const date = new Date(dateStr.replace("T", " ").replace(/\.\d+Z$/, " UTC"));
  return date.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  });
};

// 查看详情
const handleViewDetail = async (id) => {
  detailVisible.value = true;
  detailLoading.value = true;
  try {
    const res = await getFoodDetailService(id);
    if (res.flag && res.code === 200) {
      currentFood.value = {
        ...res.data,
        status: Number(res.data.status),
        price: Number(res.data.price),
        recommendLevel: Number(res.data.recommendLevel),
        latitude: Number(res.data.latitude),
        longitude: Number(res.data.longitude)
      };
    } else {
      ElMessage.error(res.message || "获取详情失败");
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
  currentFood.value = {};
  detailVisible.value = false;
};

// 打开新增弹窗
const openAddDialog = () => {
  isEdit.value = false;
  Object.keys(formData).forEach(key => {
    if (key === "status") formData[key] = 1;
    else if (key === "price") formData[key] = 0;
    else if (key === "recommendLevel") formData[key] = 3;
    else if (key === "latitude" || key === "longitude") formData[key] = null;
    else formData[key] = "";
  });
  coverFileInfo.value = null;
  formVisible.value = true;
};

// 编辑处理
const handleEdit = async (id) => {
  isEdit.value = true;
  formVisible.value = true;
  coverFileInfo.value = null;
  try {
    const res = await getFoodDetailService(id);
    if (res.flag && res.code === 200) {
      const data = res.data;
      formData.foodId = data.foodId;
      formData.foodName = data.foodName;
      formData.foodDesc = data.foodDesc;
      formData.address = data.address;
      formData.latitude = Number(data.latitude);
      formData.longitude = Number(data.longitude);
      formData.coverImg = data.coverImg;
      formData.detailDesc = data.detailDesc;
      formData.price = Number(data.price);
      formData.recommendLevel = Number(data.recommendLevel);
      formData.status = Number(data.status);

      if (data.coverImg) {
        coverFileInfo.value = { originalName: `已上传：${data.coverImg.substring(0, 10)}...` };
      }
    } else {
      ElMessage.error(res.message || "获取编辑数据失败");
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

// 清除上传
const clearCoverUpload = () => {
  formData.coverImg = "";
  coverFileInfo.value = null;
};

// 提交表单
const submitForm = async () => {
  try {
    await foodFormRef.value.validate();
    let res;
    const submitData = { ...formData };
    submitData.recommendLevel = Math.floor(Number(submitData.recommendLevel));
    submitData.price = Number(submitData.price);
    submitData.latitude = Number(submitData.latitude.toFixed(6));
    submitData.longitude = Number(submitData.longitude.toFixed(6));
    submitData.status = Number(submitData.status);

    if (isEdit.value) {
      res = await updateFoodService(submitData);
    } else {
      res = await addFoodService(submitData);
    }

    if (res.flag && res.code === 200) {
      ElMessage.success(isEdit.value ? "更新成功" : "新增成功");
      formVisible.value = false;
      loadFoodList();
    } else {
      ElMessage.error(res.message || (isEdit.value ? "更新失败" : "新增失败"));
    }
  } catch (err) {
    if (err.name === "ValidationError") return;
    console.error("提交错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 状态变更
const handleStatusChange = async (row) => {
  try {
    const res = await updateFoodStatusService(row.foodId, row.status);
    if (!res.flag || res.code !== 200) {
      row.status = row.status === 1 ? 0 : 1;
      ElMessage.error(res.message || "状态修改失败");
    } else {
      ElMessage.success(`已${row.status === 1 ? "启用" : "禁用"}`);
    }
  } catch (err) {
    row.status = row.status === 1 ? 0 : 1;
    console.error("状态错误:", err);
    ElMessage.error("网络错误，修改失败");
  }
};

// 删除处理
const handleDelete = async (id, name) => {
  try {
    await ElMessageBox.confirm(
        `确定删除美食【${name}】吗？此操作不可恢复！`,
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "删除",
          cancelButtonText: "取消"
        }
    );
    const res = await deleteFoodService(id);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadFoodList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};

// 地图相关功能（适配新AK）
const openMapDialog = () => {
  mapVisible.value = true;
  // 确保弹窗DOM完全渲染后加载地图
  nextTick(() => {
    initMap();
  });
};

const closeMapDialog = () => {
  mapVisible.value = false;
  mapInstance = null;
  selectedPoint = null;
};

// 初始化地图（关键：适配新AK）
const initMap = () => {
  if (mapInstance) return; // 避免重复初始化
  mapLoading.value = true;

  // 如果API已加载，直接创建实例
  if (isBMapLoaded) {
    createMapInstance();
    return;
  }

  // 清除旧脚本，避免冲突
  const oldScripts = document.querySelectorAll('script[src*="api.map.baidu.com/getscript"]');
  oldScripts.forEach(script => script.remove());

  // 替换为你的新AK（必须是「浏览器端」类型）
  const ak = "6wQuZ0VDa6IrijfBgWaY7JwFJhK4QWWX"; // ！！！这里替换为你新创建的AK
  const script = document.createElement("script");
  // 使用v2.0版本（兼容性更好，适合新AK）
  script.src = `https://api.map.baidu.com/getscript?v=2.0&ak=${ak}&t=${new Date().getTime()}`;

  // 脚本加载成功回调
  script.onload = () => {
    console.log("百度地图API加载成功");
    isBMapLoaded = true;
    createMapInstance();
  };

  // 脚本加载失败（新AK可能有问题）
  script.onerror = () => {
    mapLoading.value = false;
    ElMessage.error("地图加载失败！请检查：1.AK是否为浏览器端类型 2.白名单是否包含当前地址（本地开发建议填*）");
  };

  document.body.appendChild(script);
};

// 创建地图实例（确保API加载完成后调用）
const createMapInstance = () => {
  // 检查BMap对象是否存在（新AK是否有效）
  if (typeof BMap === "undefined") {
    mapLoading.value = false;
    ElMessage.error("地图API初始化失败，AK可能无效或白名单错误");
    return;
  }

  // 检查地图容器是否存在
  const container = document.getElementById("mapContainer");
  if (!container) {
    mapLoading.value = false;
    ElMessage.error("地图容器不存在");
    return;
  }

  // 创建地图实例（v2.0兼容写法）
  mapInstance = new BMap.Map(container);
  // 设置中心点（编辑时回显或默认北京）
  const defaultPoint = formData.latitude && formData.longitude
      ? new BMap.Point(formData.longitude, formData.latitude)
      : new BMap.Point(116.404, 39.915);

  mapInstance.centerAndZoom(defaultPoint, 15); // 缩放级别15
  mapInstance.enableScrollWheelZoom(true); // 允许滚轮缩放

  // 编辑时添加已有位置标记
  if (formData.latitude && formData.longitude) {
    const marker = new BMap.Marker(defaultPoint);
    mapInstance.addOverlay(marker);
    selectedPoint = defaultPoint;
  }

  // 地图点击事件（选择位置）
  mapInstance.addEventListener("click", (e) => {
    mapInstance.clearOverlays(); // 清除旧标记
    const marker = new BMap.Marker(e.point); // 创建新标记
    mapInstance.addOverlay(marker);
    selectedPoint = e.point; // 记录坐标
  });

  mapLoading.value = false;
  ElMessage.success("地图加载完成，点击地图选择位置");
};

// 确认地图选择
const confirmMapSelection = () => {
  if (!selectedPoint) {
    ElMessage.warning("请在地图上点击选择位置");
    return;
  }
  formData.latitude = selectedPoint.lat;
  formData.longitude = selectedPoint.lng;
  ElMessage.success("位置选择成功");
  mapVisible.value = false;
};

// 监听推荐等级
watch(() => formData.recommendLevel, (val) => {
  if (val) {
    formData.recommendLevel = Math.max(1, Math.min(5, Math.floor(Number(val))));
  }
});

// 组件卸载时清理
onUnmounted(() => {
  const scripts = document.querySelectorAll('script[src*="api.map.baidu.com"]');
  scripts.forEach(script => script.remove());
  isBMapLoaded = false;
  window.BMap = undefined;
});

// 初始化加载
onMounted(() => {
  loadFoodList();
});
</script>

<style scoped>
.admin-food {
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

/* 推荐等级样式 */
.level-number {
  display: inline-block;
  padding: 2px 8px;
  background: #f0f9ff;
  color: #0284c7;
  border-radius: 4px;
  font-weight: 500;
}

.detail-level {
  font-size: 16px;
  color: #0284c7;
  font-weight: 500;
}

.level-input {
  width: 120px;
}

/* 位置选择样式 */
.location-info {
  color: #0284c7;
  margin-left: 10px;
  font-size: 14px;
}

.location-hint {
  color: #999;
  margin-left: 10px;
  font-size: 14px;
}

.map-container {
  width: 100%;
  height: 400px;
  border: 1px solid #eee;
}

.map-loading {
  text-align: center;
  padding: 100px 0;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
}

.map-loading span {
  margin-left: 10px;
  font-size: 14px;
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
</style>