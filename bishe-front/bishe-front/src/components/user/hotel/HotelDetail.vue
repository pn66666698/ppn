<template>
  <div class="hotel-detail-page">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <button class="back-btn" @click="$router.back()">
        <ElIcon><Back /></ElIcon>
      </button>
      <h2 class="page-title">酒店详情</h2>
    </div>

    <!-- 轮播图 -->
    <el-carousel height="200px" indicator-position="outside" arrow="always">
      <el-carousel-item v-for="(img, idx) in carouselImages" :key="idx">
        <img :src="`/file/${img.imageUrl || defaultImg}`" class="carousel-img" alt="酒店图片" />
      </el-carousel-item>
    </el-carousel>

    <!-- 酒店基本信息 -->
    <div class="hotel-info">
      <h3 class="hotel-name">{{ hotelInfo.hotelName || '加载中...' }}</h3>
      <div class="tags">
        <span class="star-tag" v-if="hotelInfo.starLevel">{{ hotelInfo.starLevel }}星级</span>
        <span class="addr-tag">{{ hotelInfo.address }}</span>
        <button
            class="location-btn"
            @click="showLocationModal"
            :disabled="!hotelInfo.latitude || !hotelInfo.longitude"
            title="查看酒店地图位置"
        >
          <ElIcon><Location /></ElIcon>
          地图定位
        </button>
      </div>
      <p class="phone">电话：{{ hotelInfo.phone }}</p>
      <p class="price">参考价：¥{{ hotelInfo.price || 0 }} 起/晚</p>
      <p class="desc">{{ hotelInfo.detailDesc || '暂无酒店介绍' }}</p>
    </div>

    <!-- 高德地图弹窗 -->
    <el-dialog
        v-model="locationModalVisible"
        title="酒店地图位置"
        width="90%"
        :max-width="['768px', '100%']"
        :close-on-click-modal="true"
        @open="initAmap"
    >
      <div ref="mapContainer" class="map-container" v-if="hotelInfo.latitude && hotelInfo.longitude"></div>
      <div class="map-info" v-if="hotelInfo.latitude && hotelInfo.longitude">
        <p><span class="info-label">地址：</span>{{ hotelInfo.address }}</p>
        <p><span class="info-label">经纬度：</span>{{ (hotelInfo.latitude || 0).toFixed(6) }}, {{ (hotelInfo.longitude || 0).toFixed(6) }}</p>
      </div>
      <div class="no-location-tip" v-else>
        <ElIcon class="tip-icon"><Coordinate /></ElIcon>
        <p>暂无该酒店的位置信息</p>
      </div>
    </el-dialog>

    <!-- 设施列表 -->
    <div class="section-container">
      <h3 class="section-title">酒店设施</h3>
      <div class="facility-list">
        <div v-for="facility in facilities" :key="facility.facilityId" class="facility-item">
          <img :src="`/file/${facility.facilityImg || defaultFacilityImg}`" class="facility-img" alt="设施图片" />
          <div class="facility-info">
            <h4>{{ facility.facilityName }}</h4>
            <p>{{ facility.facilityDesc }}</p>
          </div>
        </div>
        <div class="empty-tip" v-if="facilities.length === 0 && !loading">暂无设施信息</div>
      </div>
    </div>

    <!-- 房型列表 -->
    <div class="section-container">
      <h3 class="section-title">酒店房型</h3>
      <div class="room-list">
        <div v-for="room in roomList" :key="room.roomId" class="room-item">
          <!-- 房型信息 -->
          <div class="room-info">
            <h4 class="room-name">{{ room.roomName }}</h4>
            <div class="room-meta">
              <span class="area">面积：{{ room.area }}㎡</span>
              <span class="bed-type">床型：{{ room.bedType }}</span>
              <span class="stock" :class="room.stock > 0 ? 'in-stock' : 'out-stock'">
                {{ room.stock > 0 ? `剩余${room.stock}间` : '已售罄' }}
              </span>
            </div>
            <div class="room-facilities">
              <span>设施：{{ room.facilities || '无' }}</span>
            </div>
          </div>
          <!-- 价格+购买按钮 -->
          <div class="room-price-action">
            <div class="price-wrap">
              <span class="current-price">¥{{ room.price.toFixed(2) }}</span>
              <span class="price-desc">/晚</span>
            </div>
            <!-- 购买按钮：库存>0可点击 -->
            <el-button
                type="primary"
                size="small"
                @click="openOrderDialog(room)"
                :disabled="room.stock <= 0"
                class="buy-btn"
            >
              立即预订
            </el-button>
          </div>
        </div>
        <div class="empty-tip" v-if="roomList.length === 0 && !loading">暂无房型信息</div>
      </div>
    </div>

    <!-- 创建订单弹窗表单 -->
    <el-dialog
        v-model="orderDialogVisible"
        title="创建酒店订单"
        width="90%"
        :max-width="['500px', '100%']"
        :close-on-click-modal="false"
        @close="resetOrderForm"
    >
      <el-form
          ref="orderFormRef"
          :model="orderForm"
          :rules="orderRules"
          label-width="120px"
          class="order-form"
      >
        <!-- 隐藏字段 -->
        <el-form-item v-if="false" prop="hotelId">
          <el-input v-model="orderForm.hotelId" />
        </el-form-item>
        <el-form-item v-if="false" prop="roomId">
          <el-input v-model="orderForm.roomId" />
        </el-form-item>

        <!-- 入住时间 -->
        <el-form-item label="入住时间" prop="checkInTime">
          <el-date-picker
              v-model="orderForm.checkInTime"
              type="datetime"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              :min-date="new Date()"
              placeholder="选择入住时间"
              style="width: 100%"
          />
        </el-form-item>

        <!-- 离店时间 -->
        <el-form-item label="离店时间" prop="checkOutTime">
          <el-date-picker
              v-model="orderForm.checkOutTime"
              type="datetime"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              :min-date="orderForm.checkInTime ? new Date(orderForm.checkInTime) : new Date()"
              placeholder="选择离店时间"
              style="width: 100%"
          />
        </el-form-item>

        <!-- 房间数量（修复验证问题的核心区域） -->
        <el-form-item label="房间数量" prop="roomNum">
          <el-input-number
              v-model.number="orderForm.roomNum"
          :min="1"
          :max="orderForm.maxRoomStock || 1"
          label="房间数"
          controls-position="right"
          @change="handleRoomNumChange"
          />
        </el-form-item>

        <!-- 联系人姓名 -->
        <el-form-item label="联系人姓名" prop="contactName">
          <el-input
              v-model="orderForm.contactName"
              placeholder="请输入联系人姓名"
              maxlength="50"
          />
        </el-form-item>

        <!-- 联系人电话 -->
        <el-form-item label="联系人电话" prop="contactPhone">
          <el-input
              v-model="orderForm.contactPhone"
              placeholder="请输入联系人电话"
              maxlength="20"
              oninput="this.value = this.value.replace(/[^0-9]/g, '')"
          />
        </el-form-item>
      </el-form>

      <!-- 弹窗底部按钮 -->
      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button
            type="primary"
            @click="submitOrder"
            :loading="submitting"
        >
          提交订单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, onMounted, nextTick, reactive, unref, watch} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {
  ElDialog,
  ElCarousel,
  ElCarouselItem,
  ElIcon,
  ElMessage,
  ElForm,
  ElFormItem,
  ElInput,
  ElDatePicker,
  ElInputNumber,
  ElButton
} from 'element-plus';
import {Location, Back, Coordinate} from '@element-plus/icons-vue';

// 导入API
import {
  getHotelDetailService,
  getHotelFacilityService,
  getCarouselService,
  queryHotelRoomPageService
} from '@/api/hotel.js';
import {userHotelOrderAdd} from '@/api/userHotelOrder.js';

const route = useRoute();
const router = useRouter();
const hotelId = route.params.id;

// 状态管理
const hotelInfo = ref({});
const carouselImages = ref([]);
const facilities = ref([]);
const roomList = ref([]);
const loading = ref(false);
const locationModalVisible = ref(false);
const mapContainer = ref(null);
let mapInstance = null;
const defaultImg = 'https://picsum.photos/375/200?text=酒店图片';
const defaultFacilityImg = 'https://picsum.photos/80/80?text=设施图片';

// 订单弹窗相关状态
const orderDialogVisible = ref(false);
const orderFormRef = ref(null);
const submitting = ref(false);

// 订单表单数据
const orderForm = reactive({
  hotelId: Number(hotelId),  // 确保是数字类型
  roomId: null,
  checkInTime: null,
  checkOutTime: null,
  roomNum: 1,  // 默认为1
  maxRoomStock: 1
});

// 订单表单校验规则（修复roomNum验证）
const orderRules = reactive({
  checkInTime: [
    {required: true, message: '请选择入住时间', trigger: 'blur'}
  ],
  checkOutTime: [
    {required: true, message: '请选择离店时间', trigger: 'blur'},
    {
      validator: (rule, value, callback) => {
        if (orderForm.checkInTime && new Date(value) <= new Date(orderForm.checkInTime)) {
          callback(new Error('离店时间必须晚于入住时间'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
  roomNum: [
    {required: true, message: '请选择房间数量', trigger: ['blur', 'change']},
    // 使用validator函数而不是min属性，更可靠地验证数字
    {
      validator: (rule, value, callback) => {
        // 确保值是数字且大于等于1
        if (typeof value !== 'number' || value < 1) {
          callback(new Error('房间数量至少1间'));
        } else {
          callback();
        }
      },
      trigger: ['blur', 'change']  // 同时监听blur和change事件
    }
  ],
  contactName: [
    {required: true, message: '请输入联系人姓名', trigger: 'blur'},
    {max: 50, message: '联系人姓名不能超过50个字符', trigger: 'blur'}
  ],
  contactPhone: [
    {required: true, message: '请输入联系人电话', trigger: 'blur'},
    {pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur'},
    {max: 20, message: '联系人电话不能超过20个字符', trigger: 'blur'}
  ]
});

// 页面加载数据
onMounted(async () => {
  loading.value = true;
  try {
    const [detailRes, carouselRes, facilityRes, roomRes] = await Promise.all([
      getHotelDetailService(hotelId),
      getCarouselService(hotelId),
      getHotelFacilityService(hotelId),
      queryHotelRoomPageService(hotelId, 1, 10, '')
    ]);

    // 酒店详情
    if (detailRes.flag && detailRes.data) {
      hotelInfo.value = detailRes.data;
      hotelInfo.value.latitude = Number(hotelInfo.value.latitude);
      hotelInfo.value.longitude = Number(hotelInfo.value.longitude);
    }

    // 轮播图
    if (carouselRes.flag && carouselRes.data) {
      carouselImages.value = carouselRes.data;
    }

    // 设施
    if (facilityRes.flag && facilityRes.data) {
      facilities.value = facilityRes.data;
    }

    // 房型
    if (roomRes.flag && roomRes.data?.data) {
      roomList.value = roomRes.data.data;
    }
  } catch (err) {
    console.error('酒店数据加载失败：', err);
    ElMessage.error('页面加载失败，请刷新重试');
  } finally {
    loading.value = false;
  }
});

// 地图相关方法
const showLocationModal = () => {
  if (!hotelInfo.value.latitude || !hotelInfo.value.longitude) {
    ElMessage.warning('暂无该酒店的位置信息');
    return;
  }
  locationModalVisible.value = true;
};

const initAmap = async () => {
  await nextTick();
  if (!window.AMap) {
    ElMessage.error('高德地图SDK加载失败，请检查引入链接');
    return;
  }
  if (mapInstance) {
    mapInstance.destroy();
  }
  const {latitude, longitude, hotelName} = hotelInfo.value;
  mapInstance = new window.AMap.Map(mapContainer.value, {
    zoom: 16,
    center: [longitude, latitude],
    resizeEnable: true
  });
  new window.AMap.Marker({
    position: [longitude, latitude],
    map: mapInstance,
    title: hotelName
  });
  new window.AMap.InfoWindow({
    content: `<div style="padding:5px;">${hotelName}</div><div style="padding:5px;">${hotelInfo.value.address || '地址不详'}</div>`,
    offset: new window.AMap.Pixel(0, -30)
  }).open(mapInstance, [longitude, latitude]);
};

// 订单相关方法
const openOrderDialog = (room) => {
  // 初始化表单数据
  orderForm.roomId = room.roomId;
  orderForm.maxRoomStock = room.stock;
  orderForm.roomNum = 1; // 确保初始值为1
  orderForm.checkInTime = null;
  orderForm.checkOutTime = null;

  // 显示弹窗
  orderDialogVisible.value = true;
  // 重置表单校验状态
  nextTick(() => {
    unref(orderFormRef)?.clearValidate();
  });
};

// 新增：处理房间数量变化
const handleRoomNumChange = (value) => {
  // 确保值是数字且不小于1
  if (typeof value !== 'number' || value < 1) {
    orderForm.roomNum = 1;
  }
  // 手动触发验证
  unref(orderFormRef)?.validateField('roomNum');
};

// 重置订单表单
const resetOrderForm = () => {
  unref(orderFormRef)?.resetFields();
  orderForm.roomId = null;
  orderForm.maxRoomStock = 1;
  orderForm.roomNum = 1; // 重置为1
  submitting.value = false;
};

// 提交订单
const submitOrder = async () => {
  // 1. 前端表单校验
  const formRef = unref(orderFormRef);
  if (!formRef) return;

  try {
    await formRef.validate();

    // 2. 提交加载状态
    submitting.value = true;

    // 3. 调用创建订单接口
    const res = await userHotelOrderAdd(orderForm);
    if (res.flag) {
      ElMessage.success(`订单创建成功！订单号：${res.data || ''}`);
      // 4. 关闭弹窗+跳转订单列表
      orderDialogVisible.value = false;
      router.push('/orderToPay' );
    } else {
      ElMessage.error(res.msg || '订单创建失败，请重试');
    }
  } catch (err) {
    // 表单验证失败不关闭弹窗
    console.log('表单验证失败:', err);
  } finally {
    // 5. 关闭加载状态
    submitting.value = false;
  }
};

// 监听roomNum变化，确保其为有效数字
watch(() => orderForm.roomNum, (newVal) => {
  if (newVal === null || newVal === undefined || isNaN(newVal) || newVal < 1) {
    orderForm.roomNum = 1;
  }
});
</script>

<style scoped>
/* 价格+按钮容器 */
.room-price-action {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
  gap: 8px;
}

.price-wrap {
  text-align: right;
}

/* 购买按钮样式 */
.buy-btn {
  min-width: 100px;
}

/* 订单表单样式 */
.order-form {
  margin-top: 15px;
}

/* 响应式适配 */
@media (max-width: 375px) {
  .room-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .room-price-action {
    align-items: flex-start;
    width: 100%;
  }

  .price-wrap {
    text-align: left;
  }

  .buy-btn {
    width: 100%;
  }
}

/* 基础样式 */
.hotel-detail-page {
  background-color: #fff;
  min-height: 100vh;
}

.top-nav {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  background: linear-gradient(90deg, #4cd964, #5ac8fa);
  color: #fff;
  position: sticky;
  top: 0;
  z-index: 10;
}

.back-btn {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  margin-right: 10px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0;
}

.carousel-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.hotel-info {
  padding: 15px;
  border-bottom: 1px solid #f5f5f5;
}

.hotel-name {
  font-size: 20px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #333;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.star-tag {
  background-color: #FFA500;
  color: #fff;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

.addr-tag {
  font-size: 14px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: calc(100% - 120px);
}

.location-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background-color: #1890ff;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 4px 10px;
  font-size: 13px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.location-btn:disabled {
  background-color: #c9e2f6;
  color: #8cc5e5;
  cursor: not-allowed;
}

.location-btn:hover:not(:disabled) {
  background-color: #096dd9;
}

.phone, .price, .desc {
  font-size: 14px;
  color: #666;
  margin: 5px 0;
  line-height: 1.5;
}

.price {
  color: #f5222d;
  font-weight: 500;
}

.map-container {
  width: 100%;
  height: 300px;
  border-radius: 4px;
}

.map-info {
  padding: 12px 0;
  font-size: 14px;
  color: #333;
}

.info-label {
  color: #666;
  font-weight: 500;
}

.no-location-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
  color: #999;
}

.tip-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.section-container {
  padding: 15px;
  border-bottom: 1px solid #f5f5f5;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 15px 0;
  color: #333;
  display: flex;
  align-items: center;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 16px;
  background-color: #1989fa;
  margin-right: 8px;
  border-radius: 2px;
}

.empty-tip {
  text-align: center;
  padding: 30px 0;
  color: #999;
  font-size: 14px;
}

.facility-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.facility-item {
  display: flex;
  align-items: flex-start;
  width: calc(50% - 8px);
}

.facility-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 10px;
  flex-shrink: 0;
}

.facility-info h4 {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 5px 0;
  color: #333;
}

.facility-info p {
  font-size: 12px;
  color: #666;
  margin: 0;
  line-height: 1.4;
}

.room-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.room-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background-color: #fafafa;
  border-radius: 8px;
}

.room-name {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 8px 0;
  color: #333;
}

.room-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.in-stock {
  color: #4cd964;
}

.out-stock {
  color: #f5222d;
}

.current-price {
  font-size: 16px;
  color: #f5222d;
  font-weight: bold;
}

@media (max-width: 768px) {
  .map-container {
    height: 250px;
  }

  .addr-tag {
    max-width: calc(100% - 100px);
  }
}
</style>
