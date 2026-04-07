<template>
  <div class="order-management">
    <!-- 操作栏 -->
    <div class="operation-bar">
      <el-input
          v-model="searchKey"
          placeholder="搜索订单号/手机号/酒店名"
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
      <el-table-column prop="hotelName" label="酒店名称" width="180" align="center"></el-table-column>
      <el-table-column prop="roomType" label="房型" width="120" align="center"></el-table-column>
      <el-table-column label="入住/离店" width="220" align="center">
        <template #default="scope">
          <div>{{ scope.row.checkInTime }}</div>
          <div class="text-secondary">至 {{ scope.row.checkOutTime }}</div>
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
        title="订单详情"
        :width="700"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">
          {{ detailForm.orderNo || '-' }}
        </el-descriptions-item>

        <el-descriptions-item label="用户信息">
          <div>昵称：{{ detailForm.userNickname || '未设置' }}</div>
          <div>手机：{{ detailForm.userPhone || '-' }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="酒店信息">
          <div>名称：{{ detailForm.hotelName || '-' }}</div>
          <div>地址：{{ detailForm.hotelAddress || '-' }}</div>
          <div>电话：{{ detailForm.hotelPhone || '-' }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="房型信息">
          <div>房型：{{ detailForm.roomType || '-' }}</div>
          <div>数量：{{ detailForm.roomNum || 0 }}间</div>
        </el-descriptions-item>

        <el-descriptions-item label="时间信息">
          <div>入住：{{ detailForm.checkInTime || '-' }}</div>
          <div>离店：{{ detailForm.checkOutTime || '-' }}</div>
          <div>下单：{{ detailForm.createTime || '-' }}</div>
          <div>支付：{{ detailForm.payTime || '未支付' }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="订单信息">
          <div>金额：¥{{ (detailForm.totalPrice || 0).toFixed(2) }}</div>
          <div>状态：{{ getStatusText(detailForm.orderStatus) }}</div>
          <div>联系人：{{ detailForm.contactName || '-' }}</div>
          <div>联系电话：{{ detailForm.contactPhone || '-' }}</div>
        </el-descriptions-item>

        <el-descriptions-item label="商家信息">
          <div>商家：{{ detailForm.merchantName || '-' }}</div>
          <div>联系人：{{ detailForm.merchantContactPerson || '-' }}</div>
          <div>电话：{{ detailForm.merchantContactPhone || '-' }}</div>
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
import {
  hotelOrderQueryByPageService,
  hotelOrderGetDetailService,
  hotelOrderUpdateStatusService,
  hotelOrderDeleteService,
} from "@/api/adminHotelOrder.js";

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
  checkInTime: "",
  checkOutTime: "",
  roomType: "",
  roomNum: 0,
  totalPrice: 0,
  orderStatus: "",
  contactName: "",
  contactPhone: "",
  createTime: "",
  payTime: "",
  userId: null,
  userNickname: "",
  userPhone: "",
  hotelId: null,
  hotelName: "",
  hotelAddress: "",
  hotelPhone: "",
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
    const res = await hotelOrderQueryByPageService({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      key: searchKey.value,
    });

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
    const res = await hotelOrderGetDetailService(orderId);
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

    const res = await hotelOrderUpdateStatusService(orderId);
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

    const res = await hotelOrderDeleteService(orderId);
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
.order-management {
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