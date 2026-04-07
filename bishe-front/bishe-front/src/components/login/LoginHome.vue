<template>
  <div class="tour-login-container">
    <!-- 顶部品牌区（突出旅游系统主题） -->
    <div class="tour-login-header">
      <div class="tour-brand">
        <!-- 旅游主题图标（可替换为实际Logo） -->
        <el-icon class="tour-brand-icon">
          <MapLocation />
        </el-icon>
        <div class="tour-brand-name">定制旅游管理系统</div>
      </div>
    </div>

    <!-- 登录卡片（核心功能区，简洁无冗余） -->
    <div class="tour-login-card">
      <h2 class="tour-login-title">系统登录</h2>

      <!-- 登录表单（仅保留用户名/密码核心字段） -->
      <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="tour-login-form"
          label-width="0"
      >
        <!-- 用户名输入 -->
        <el-form-item prop="username" class="tour-form-item">
          <el-input
              v-model="loginForm.username"
              placeholder="请输入登录账号"
              clearable
              size="large"
              prefix-icon="User"
              class="tour-input"
          />
        </el-form-item>

        <!-- 密码输入 -->
        <el-form-item prop="password" class="tour-form-item">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入登录密码"
              show-password
              size="large"
              prefix-icon="Lock"
              class="tour-input"
          />
        </el-form-item>

        <!-- 记住密码（基础功能保留） -->
        <el-form-item class="tour-remember-item">
          <el-checkbox v-model="loginForm.rememberMe" size="small">
            记住密码
          </el-checkbox>
        </el-form-item>

        <!-- 登录按钮（主题色突出，全屏宽度） -->
        <el-form-item class="tour-btn-item">
          <el-button
              type="primary"
              :loading="loading"
              @click="handleLogin"
              size="large"
              class="tour-login-btn"
          >
            登录系统
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 注册入口（仅保留链接，无多余功能） -->
      <div class="tour-register-link">
        还没有账号？
        <el-link type="primary" :underline="false" @click="goToRegister">
          申请注册
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted} from 'vue';
import {ElMessage, ElForm, ElIcon} from 'element-plus';
import {useRouter} from 'vue-router';
import {User, Lock, MapLocation} from '@element-plus/icons-vue';
// 导入你的API和Pinia存储
import {userLoginService} from "@/api/login.js";
import {useTokenStore} from "@/stores/TokenStore.js";
import {useUserInfoStore} from "@/stores/UserInfoStore.js";
import {getCurrentUser} from "@/api/user.js";
// 基础实例初始化
const router = useRouter();
const loginFormRef = ref(null);
const loading = ref(false);
const tokenStore = useTokenStore();
const userInfoStore = useUserInfoStore();



// 登录表单数据（仅含API所需的username/password）
const loginForm = reactive({
  username: '',
  password: '',
  rememberMe: false // 基础记住密码功能
});

// 表单校验规则（简洁适配核心字段）
const loginRules = reactive({
  username: [
    {required: true, message: '请输入登录账号', trigger: 'blur'},
    {min: 2, max: 20, message: '账号长度2-20个字符', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入登录密码', trigger: 'blur'},
    {min: 6, max: 20, message: '密码长度6-20个字符', trigger: 'blur'}
  ]
});

// 页面挂载：读取本地记住的账号密码
onMounted(() => {
  const savedLogin = localStorage.getItem('tourLoginInfo');
  if (savedLogin) {
    try {
      const {username, password, rememberMe} = JSON.parse(savedLogin);
      loginForm.username = username;
      loginForm.password = password;
      loginForm.rememberMe = rememberMe;
    } catch (e) {
      console.error('读取登录信息失败:', e);
    }
  }
});

// 核心登录逻辑（仅调用你的userLoginService API）
const handleLogin = async () => {
  try {
    // 1. 表单基础校验
    await loginFormRef.value.validate();
    // 2. 开启加载状态
    loading.value = true;

    // 3. 记住密码：存储到localStorage
    if (loginForm.rememberMe) {
      localStorage.setItem('tourLoginInfo', JSON.stringify({
        username: loginForm.username,
        password: loginForm.password,
        rememberMe: true
      }));
    } else {
      localStorage.removeItem('tourLoginInfo');
    }

    // 4. 调用你的登录API（仅传递username/password）
    const res = await userLoginService({
      username: loginForm.username,
      password: loginForm.password
    });

    // 5. 登录成功：存储Token + 跳首页（按你的路由调整）
    if (res.code === 200 && res.data) {
      tokenStore.setToken(res.data); // 存储Token到Pinia
      const userInfo = await getCurrentUser();
      userInfoStore.setInfo(userInfo.data);
      console.log(userInfoStore.info)
      ElMessage.success(res.message || '登录成功，欢迎使用定制旅游管理系统');
      if(res.message ==='管理员登录成功，欢迎进入系统管理后台！'){
        router.push('/admin');
      }else if(res.message ==='酒店商家登录成功，欢迎进入商家管理中心！'){
        router.push('/hotelMerchant');
      }else if(res.message === '旅游商家，欢迎使用系统！'){
        router.push('/travelMerchant');
      }else{
        router.push('/'); // 跳系统首页（按实际路由修改）
      }

    } else {
      ElMessage.error(res.message || '登录失败，请检查账号密码');
    }
  } catch (error) {
    ElMessage.error(error.message || '登录异常，请重试');
  } finally {
    loading.value = false; // 关闭加载
  }
};

// 跳注册页（仅保留基础跳转，无多余逻辑）
const goToRegister = () => {
  router.push('/register'); // 按你的注册页路由修改
};
</script>

<style scoped>
/* 旅游系统主题样式：柔和蓝绿色调，贴合旅游行业 */
.tour-login-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  /* 淡色旅游风背景：渐变模拟天空/海洋 */
  background: linear-gradient(135deg, #f5f7fa 0%, #e4f0f8 100%);
  padding: 20px;
  box-sizing: border-box;
}

/* 品牌区：突出系统身份 */
.tour-login-header {
  margin-bottom: 36px;
  text-align: center;
}

.tour-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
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

/* 登录卡片：整洁白色卡片，柔和阴影 */
.tour-login-card {
  width: 100%;
  max-width: 400px;
  background-color: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(45, 140, 240, 0.1); /* 主题色阴影，更贴合 */
  padding: 40px 32px;
  box-sizing: border-box;
}

/* 卡片标题 */
.tour-login-title {
  font-size: 19px;
  font-weight: 600;
  color: #1d2129;
  text-align: center;
  margin-bottom: 32px;
}

/* 表单样式：统一间距 */
.tour-login-form {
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
}

/* 记住密码 */
.tour-remember-item {
  margin-bottom: 28px;
  font-size: 14px;
  color: #666;
}

/* 登录按钮：主题色，全屏宽度 */
.tour-btn-item {
  margin-bottom: 24px;
}

.tour-login-btn {
  width: 100%;
  height: 50px;
  border-radius: 10px;
  font-size: 16px;
  background-color: #2d8cf0;
  border: none;
}

.tour-login-btn:hover {
  background-color: #1d78e0; /*  hover加深，反馈清晰 */
}

.tour-login-btn:disabled {
  background-color: #a0cfff;
}

/* 注册链接：简洁引导 */
.tour-register-link {
  text-align: center;
  font-size: 14px;
  color: #666;
}

.tour-register-link :deep(.el-link) {
  color: #2d8cf0 !important;
  margin-left: 4px;
}

/* 响应式适配：移动端优化 */
@media (max-width: 576px) {
  .tour-brand-name {
    font-size: 22px;
  }

  .tour-login-card {
    padding: 32px 24px;
  }

  .tour-login-title {
    font-size: 18px;
    margin-bottom: 28px;
  }

  .tour-login-btn {
    height: 46px;
    font-size: 15px;
  }
}
</style>