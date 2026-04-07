<template>
  <div class="tour-register-container">
    <!-- 顶部品牌区（旅游主题统一） -->
    <div class="tour-brand-section">
      <el-icon class="tour-brand-icon">
        <MapLocation />
      </el-icon>
      <div class="tour-brand-name">定制旅游管理系统</div>
    </div>

    <!-- 注册卡片（核心功能区） -->
    <div class="tour-register-card">
      <h2 class="tour-card-title">账号注册</h2>

      <!-- 注册表单（字段与后端@RequestParam完全对齐） -->
      <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="tour-register-form"
          label-width="110px"
      >
        <!-- 用户名（后端@RequestParam String username） -->
        <el-form-item label="用户名" prop="username" class="tour-form-item">
          <el-input
              v-model="registerForm.username"
              placeholder="请输入3-20位用户名"
              clearable
              size="large"
              prefix-icon="User"
              class="tour-input"
          />
        </el-form-item>

        <!-- 密码（后端@RequestParam String password） -->
        <el-form-item label="设置密码" prop="password" class="tour-form-item">
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入6-20位密码"
              show-password
              size="large"
              prefix-icon="Lock"
              class="tour-input"
          />
        </el-form-item>

        <!-- 角色（后端@RequestParam String role，值：user/hotel_merchant） -->
        <el-form-item label="注册身份" prop="role" class="tour-form-item">
          <el-radio-group
              v-model="registerForm.role"
              @change="handleRoleChange"
              class="tour-role-group"
          >
            <el-radio label="user" border class="tour-role-item">
              普通用户
            </el-radio>
            <el-radio label="hotel_merchant" border class="tour-role-item">
              酒店商家
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 联系电话（后端@RequestParam String phone） -->
        <el-form-item label="联系电话" prop="phone" class="tour-form-item">
          <el-input
              v-model="registerForm.phone"
              placeholder="请输入11位手机号"
              clearable
              size="large"
              prefix-icon="Phone"
              class="tour-input"
          />
        </el-form-item>

        <!-- 商家专属字段（后端@RequestParam(required=false)） -->
        <el-transition name="el-fade-in-linear" mode="out-in">
          <div v-if="registerForm.role === 'hotel_merchant'">
            <!-- 商家名称（后端@RequestParam String merchantName） -->
            <el-form-item label="商家名称" prop="merchantName" class="tour-form-item">
              <el-input
                  v-model="registerForm.merchantName"
                  placeholder="请输入酒店全称"
                  clearable
                  size="large"
                  prefix-icon="OfficeBuilding"
                  class="tour-input"
              />
            </el-form-item>
            <!-- 联系人（后端@RequestParam String contactPerson） -->
            <el-form-item label="联系人" prop="contactPerson" class="tour-form-item">
              <el-input
                  v-model="registerForm.contactPerson"
                  placeholder="请输入商家对接人"
                  clearable
                  size="large"
                  prefix-icon="UserFilled"
                  class="tour-input"
              />
            </el-form-item>
          </div>
        </el-transition>

        <!-- 注册按钮 -->
        <el-form-item class="tour-btn-item">
          <el-button
              type="primary"
              :loading="loading"
              @click="handleRegister"
              size="large"
              class="tour-register-btn"
          >
            提交注册
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 登录跳转链接 -->
      <div class="tour-login-link">
        已有账号？
        <el-link type="primary" :underline="false" @click="goToLogin">
          立即登录
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
// 避免所有类型标注，兼容普通JavaScript环境
import {ref, reactive} from 'vue';
import {ElMessage, ElForm,  ElIcon} from 'element-plus';
import {useRouter} from 'vue-router';
import {User, Lock, Phone, OfficeBuilding, UserFilled, MapLocation} from '@element-plus/icons-vue';
import qs from 'qs'; // 关键：将参数转为表单格式，适配后端@RequestParam
// 导入你的前端API（路径按实际项目调整）
import {userRegisterService} from "@/api/login.js";

// 1. 基础实例初始化（无类型断言，避免报错）
const router = useRouter();
const registerFormRef = ref(null); // 替换InstanceType<typeof ElForm>，用普通ref(null)
const loading = ref(false);

// 2. 注册表单数据（字段与后端@RequestParam完全对齐，无多余字段）
const registerForm = reactive({
  username: '',        // 后端：@RequestParam String username
  password: '',        // 后端：@RequestParam String password
  role: 'user',        // 后端：@RequestParam String role（默认普通用户）
  phone: '',           // 后端：@RequestParam String phone
  merchantName: '',    // 后端：@RequestParam(required=false) String merchantName
  contactPerson: ''    // 后端：@RequestParam(required=false) String contactPerson
});

// 3. 表单校验规则（贴合后端业务逻辑：用户名/手机号唯一、商家字段必填）
const registerRules = reactive({
  username: [
    {required: true, message: '请输入用户名', trigger: 'blur'},
    {min: 3, max: 20, message: '用户名长度需3-20位', trigger: 'blur'},
    {pattern: /^\S+$/, message: '用户名不能包含空格', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请设置密码', trigger: 'blur'},
    {min: 6, max: 20, message: '密码长度需6-20位', trigger: 'blur'}
  ],
  role: [
    {required: true, message: '请选择注册身份', trigger: 'change'}
  ],
  phone: [
    {required: true, message: '请输入联系电话', trigger: 'blur'},
    {pattern: /^1[3-9]\d{9}$/, message: '请输入正确的11位手机号', trigger: 'blur'}
  ],
  // 商家字段：仅role=hotel_merchant时必填（匹配后端商家信息完整性校验）
  merchantName: [
    {
      required: () => registerForm.role === 'hotel_merchant',
      message: '请输入商家名称',
      trigger: 'blur'
    }
  ],
  contactPerson: [
    {
      required: () => registerForm.role === 'hotel_merchant',
      message: '请输入联系人',
      trigger: 'blur'
    }
  ]
});

// 4. 角色切换：清空商家字段（避免普通用户切换到商家时残留无效值）
const handleRoleChange = () => {
  if (registerForm.role === 'user') {
    registerForm.merchantName = '';
    registerForm.contactPerson = '';
  }
};

// 5. 核心注册逻辑（适配前端api和后端接口，无error: any类型）
const handleRegister = async () => {
  try {
    // 第一步：表单基础校验
    await registerFormRef.value.validate();
    // 第二步：开启加载状态
    loading.value = true;

    // 第三步：处理参数格式（关键！后端@RequestParam需表单格式，用qs.stringify转换）
    const submitData = qs.stringify(registerForm);

    // 第四步：调用前端封装的api（userRegisterService，路径：/user/register）
    const res = await userRegisterService(submitData);

    // 第五步：处理后端返回的业务逻辑反馈
    if (res.success || res.code === 200) { // 匹配后端Result的success/code字段
      // 区分用户类型提示（普通用户/商家）
      ElMessage.success(res.message || '注册成功');
      // 注册成功跳登录页（按你的登录页路由调整）
      setTimeout(() => {
        router.push('/login');
      }, 1500);
    } else {
      // 显示后端业务错误（如用户名已存在、手机号已存在）
      ElMessage.error(res.message || '注册失败');
    }
  } catch (error) { // 不写error: any，兼容普通JS
    // 捕获表单校验失败或网络错误
    ElMessage.error(error.message || '网络异常，请重试');
  } finally {
    // 关闭加载状态
    loading.value = false;
  }
};

// 6. 跳转到登录页
const goToLogin = () => {
  router.push('/login'); // 按你的实际登录页路由修改
};
</script>

<style scoped>
/* 1. 页面整体样式（旅游主题：淡蓝渐变背景） */
.tour-register-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4f0f8 100%);
  padding: 20px;
  box-sizing: border-box;
}

/* 2. 品牌区样式（突出系统身份） */
.tour-brand-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 36px;
}

.tour-brand-icon {
  font-size: 32px;
  color: #2d8cf0; /* 旅游主题蓝 */
}

.tour-brand-name {
  font-size: 26px;
  font-weight: 600;
  color: #1d2129;
}

/* 3. 注册卡片样式（整洁白色卡片） */
.tour-register-card {
  width: 100%;
  max-width: 500px;
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(45, 140, 240, 0.1);
  padding: 40px 32px;
  box-sizing: border-box;
}

/* 4. 卡片标题样式 */
.tour-card-title {
  font-size: 19px;
  font-weight: 600;
  color: #1d2129;
  text-align: center;
  margin-bottom: 32px;
}

/* 5. 表单样式（统一间距和风格） */
.tour-register-form {
  width: 100%;
}

.tour-form-item {
  margin-bottom: 22px;
}

.tour-input {
  width: 100%;
  border-radius: 10px;
  border-color: #e4e7ed;
  transition: border-color 0.2s;
}

.tour-input:focus {
  border-color: #2d8cf0; /* 聚焦时主题色边框 */
  box-shadow: 0 0 0 2px rgba(45, 140, 240, 0.1);
}

/* 6. 角色选择样式 */
.tour-role-group {
  display: flex;
  gap: 16px;
  margin-top: 6px;
}

.tour-role-item {
  padding: 8px 20px;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.tour-role-item:hover {
  background-color: #f0f7ff;
}

/* 7. 注册按钮样式（主题色突出） */
.tour-btn-item {
  margin-bottom: 24px;
}

.tour-register-btn {
  width: 100%;
  height: 50px;
  border-radius: 10px;
  font-size: 16px;
  background-color: #2d8cf0;
  border: none;
}

.tour-register-btn:hover {
  background-color: #1d78e0; /* hover加深 */
}

/* 8. 登录链接样式 */
.tour-login-link {
  text-align: center;
  font-size: 14px;
  color: #666;
}

.tour-login-link :deep(.el-link) {
  color: #2d8cf0 !important;
  margin-left: 4px;
}

/* 9. 响应式适配（移动端优化） */
@media (max-width: 576px) {
  .tour-brand-name {
    font-size: 22px;
  }

  .tour-register-card {
    padding: 32px 20px;
  }

  .tour-role-group {
    flex-direction: column;
    gap: 10px;
  }

  .tour-register-btn {
    height: 46px;
    font-size: 15px;
  }
}
</style>