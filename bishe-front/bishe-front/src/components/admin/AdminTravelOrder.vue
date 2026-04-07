<template>
  <div class="travel-order-management">
    <!-- 操作栏 -->
    <div class="operation-bar">
      <el-input
          v-model="searchKey"
          placeholder="搜索订单号/联系人/线路名/商家名"
          prefix-icon="Search"
          clearable
          @keyup.enter="loadOrderList"
          class="search-input"
      ></el-input>
      <el-button type="primary" @click="loadOrderList">搜索</el-button>
    </div>

    <!-- 订单列表 -->
    <el-table
        :data="orderList"
        border
        stripe
        :loading="loading"
        empty-text="暂无订单数据"
    >
      <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
      <el-table-column prop="orderNo" label="订单号" width="200" align="center"></el-table-column>
      <el-table-column label="用户信息" width="150" align="center">
        <template #default="scope">
          <div>{{ scope.row.userNickname || '未设置' }}</div>
          <div class="text-secondary">{{ scope.row.userPhone }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="routeName" label="旅游线路" width="180" align="center"></el-table-column>
      <el-table-column label="行程信息" width="200" align="center">
        <template #default="scope">
          <div>{{ scope.row.duration }}</div>
          <div class="text-secondary">{{ scope.row.startPlace }} → {{ scope.row.endPlace }}</div>
        </template>
      </el-table-column>
      <el-table-column label="订单金额" width="120" align="center">
        <template #default="scope">
          ¥{{ scope.row.totalPrice.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120" align="center">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.orderStatus)">
            {{ getStatusText(scope.row.orderStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="180" align="center"></el-table-column>
      <el-table-column label="操作" width="180" align="center">
        <template #default="scope">
          <el-button
              type="primary"
              size="small"
              @click="showOrderDetail(scope.row.orderId)"
          >
            详情
          </el-button>

          <el-button
              v-if="scope.row.orderStatus === 'paid'"
              type="success"
              size="small"
              @click="updateOrderStatus(scope.row.orderId)"
          >
            完成
          </el-button>

          <el-button
              v-if="['completed', 'cancelled'].includes(scope.row.orderStatus)"
              type="danger"
              size="small"
              @click="confirmDeleteOrder(scope.row.orderId)"
          >
            删除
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
      ></el-pagination>
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog
        v-model="detailDialogVisible"
        title="旅游订单详情"
        :width="700"
    >
      <el-descriptions :column="1" border v-if="detailForm.orderId">
        <el-descriptions-item label="订单号">{{ detailForm.orderNo }}</el-descriptions-item>

        <el-descriptions-item label="用户信息">
          <div>昵称：{{ detailForm.userNickname || '未设置' }}</div>
          <div>手机：{{ detailForm.userPhone }}</div>
          <div v-if="detailForm.userEmail">邮箱：{{ detailForm.userEmail }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="线路信息">
          <div>名称：{{ detailForm.routeName }}</div>
          <div>时长：{{ detailForm.duration }}</div>
          <div>行程：{{ detailForm.startPlace }} → {{ detailForm.endPlace }}</div>
          <div v-if="detailForm.departureTime">出发时间：{{ detailForm.departureTime }}</div>
          <div>原价：¥{{ (detailForm.routePrice || 0).toFixed(2) }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="订单信息">
          <div>实付金额：¥{{ detailForm.totalPrice.toFixed(2) }}</div>
          <div>状态：{{ getStatusText(detailForm.orderStatus) }}</div>
          <div>联系人：{{ detailForm.contactName }}</div>
          <div>联系电话：{{ detailForm.contactPhone }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="时间信息">
          <div>下单时间：{{ detailForm.createTime }}</div>
          <div>支付时间：{{ detailForm.payTime || '未支付' }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="商家信息" v-if="detailForm.merchantName">
          <div>商家：{{ detailForm.merchantName }}</div>
          <div>联系人：{{ detailForm.merchantContactPerson }}</div>
          <div>电话：{{ detailForm.merchantContactPhone }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="出行人信息" v-if="detailForm.travelers">
          <div>{{ detailForm.travelers }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import { Search } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";

// API导入（需要根据实际路径调整）
import {
  getTravelOrderListService,
  getTravelOrderDetailService,
  updateTravelOrderStatusService,
  deleteTravelOrderService,
} from "@/api/adminTravelOrder.js";

// 状态管理
const orderList = ref([]);
const loading = ref(false);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);
const searchKey = ref("");

// 弹窗状态
const detailDialogVisible = ref(false);

// 详情数据
const detailForm = reactive({
  orderId: null,
  orderNo: "",
  totalPrice: 0,
  orderStatus: "",
  contactName: "",
  contactPhone: "",
  createTime: "",
  payTime: "",
  travelers: "",

  // 用户信息
  userId: null,
  userNickname: "",
  userPhone: "",
  userEmail: "",
  userAvatar: "",

  // 旅游路线信息
  routeId: null,
  routeName: "",
  routeDesc: "",
  routePrice: 0,
  duration: "",
  startPlace: "",
  endPlace: "",
  departureTime: "",
  coverImg: "",
  detailImg: "",

  // 商家信息
  merchantId: null,
  merchantName: "",
  merchantContactPerson: "",
  merchantContactPhone: ""
});

// 状态映射
const statusMap = {
  to_pay: { text: "待支付", type: "warning" },
  paid: { text: "已支付", type: "primary" },
  completed: { text: "已完成", type: "success" },
  cancelled: { text: "已取消", type: "info" }
};

// 获取状态文本
const getStatusText = (status) => {
  return statusMap[status]?.text || "未知状态";
};

// 获取状态标签类型
const getStatusTagType = (status) => {
  return statusMap[status]?.type || "default";
};

// 初始化加载
onMounted(() => {
  loadOrderList();
});

// 加载订单列表
const loadOrderList = async () => {
  loading.value = true;
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      key: searchKey.value
    };

    const res = await getTravelOrderListService(params);
    if (res.flag && res.code === 200) {
      orderList.value = res.data.data || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.message || "获取订单列表失败");
    }
  } catch (err) {
    console.error("加载订单列表错误:", err);
    ElMessage.error("网络错误，加载失败");
  } finally {
    loading.value = false;
  }
};

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size;
  pageNum.value = 1;
  loadOrderList();
};

const handlePageChange = (page) => {
  pageNum.value = page;
  loadOrderList();
};

// 查看订单详情
const showOrderDetail = async (orderId) => {
  try {
    const res = await getTravelOrderDetailService(orderId);
    if (res.flag && res.code === 200) {
      Object.assign(detailForm, res.data);
      detailDialogVisible.value = true;
    } else {
      ElMessage.error(res.message || "获取订单详情失败");
    }
  } catch (err) {
    console.error("获取订单详情错误:", err);
    ElMessage.error("网络错误，加载失败");
  }
};

// 更新订单状态（标记为完成）
const updateOrderStatus = async (orderId) => {
  try {
    await ElMessageBox.confirm(
        "确定要将此订单标记为已完成吗？",
        "确认操作",
        {
          type: "warning",
          confirmButtonText: "确认",
          cancelButtonText: "取消"
        }
    );

    const res = await updateTravelOrderStatusService(orderId);
    if (res.flag && res.code === 200) {
      ElMessage.success("订单状态更新成功");
      loadOrderList();
    } else {
      ElMessage.error(res.message || "状态更新失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("更新订单状态错误:", err);
    ElMessage.error("网络错误，操作失败");
  }
};

// 删除订单
const confirmDeleteOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm(
        "确定要删除此订单吗？此操作不可恢复！",
        "确认删除",
        {
          type: "danger",
          confirmButtonText: "确认删除",
          cancelButtonText: "取消"
        }
    );

    const res = await deleteTravelOrderService(orderId);
    if (res.flag && res.code === 200) {
      ElMessage.success("删除成功");
      loadOrderList();
    } else {
      ElMessage.error(res.message || "删除失败");
    }
  } catch (err) {
    if (err === "cancel") return;
    console.error("删除订单错误:", err);
    ElMessage.error("网络错误，删除失败");
  }
};
</script>

<style scoped>
.travel-order-management {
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
}

.search-input {
  width: 300px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.text-secondary {
  color: #999;
  font-size: 12px;
  margin-top: 2px;
}

:deep(.el-table__row:hover > td) {
  background-color: #f0f9ff !important;
}

:deep(.el-descriptions__label) {
  width: 100px;
  font-weight: 500;
}

:deep(.el-descriptions__content) {
  padding: 8px 12px;
}
</style>