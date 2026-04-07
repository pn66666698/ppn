<template>
  <div class="user-profile-container">
    <!-- 页面标题 -->
    <div class="page-title">
      <h2>个人资料</h2>
      <p>管理您的个人信息和账户安全</p>
    </div>

    <!-- 加载状态 -->
    <el-loading v-loading="loading" class="loading-overlay" text="加载中...">
      <div class="profile-content">
        <!-- 头像与基本信息区 -->
        <el-card class="avatar-card">
          <div class="avatar-section">
            <!-- 头像展示与上传 -->
            <div class="avatar-upload">
              <el-upload
                  class="avatar-uploader"
                  action="#"
                  :show-file-list="false"
                  :before-upload="beforeAvatarUpload"
                  :http-request="handleAvatarUpload"
                  :disabled="uploading"
              >
                <img
                    v-if="userInfo.avatar"
                    :src="`/file/${userInfo.avatar}`"
                    class="user-avatar"
                    alt="用户头像"
                />
                <el-icon v-else class="avatar-placeholder"><User /></el-icon>
              </el-upload>
              <p class="upload-hint">点击更换头像（支持JPG/PNG，不超过2MB）</p>
            </div>

            <!-- 基本信息：新增用户ID、昵称、创建/更新时间 -->
            <div class="basic-info">
              <h3 class="username">{{ userInfo.username || '未设置' }}</h3>
              <p class="user-id">用户ID：{{ userInfo.userId }}</p>
              <p class="user-nickname">昵称：{{ userInfo.nickname || '未设置' }}</p>
              <p class="user-create-time">创建时间：{{ formatTime(userInfo.createTime) }}</p>
              <p class="user-update-time">更新时间：{{ formatTime(userInfo.updateTime) }}</p>
              <p class="user-status">
                账号状态：<el-tag type="success">正常</el-tag>
              </p>
            </div>
          </div>
        </el-card>

        <!-- 信息编辑表单：新增“昵称”字段 -->
        <el-card class="info-form-card" style="margin-top: 20px;">
          <el-form
              ref="infoFormRef"
              :model="infoForm"
              :rules="infoFormRules"
              label-width="120px"
              class="info-form"
          >
            <el-form-item label="用户名" prop="username">
              <el-input v-model="infoForm.username" placeholder="请输入用户名" />
            </el-form-item>

            <el-form-item label="昵称" prop="nickName">
              <el-input v-model="infoForm.nickName" placeholder="请输入昵称（选填）" />
            </el-form-item>

            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入联系电话" />
            </el-form-item>

            <el-form-item label="邮箱（选填）" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleSaveInfo" :loading="savingInfo">
                保存信息
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 密码修改表单（保持不变） -->
        <el-card class="password-form-card" style="margin-top: 20px;">
          <h3 class="form-title">修改密码</h3>
          <el-form
              ref="pwdFormRef"
              :model="pwdForm"
              :rules="pwdFormRules"
              label-width="120px"
              class="pwd-form"
          >
            <el-form-item label="原密码" prop="oldPwd">
              <el-input
                  v-model="pwdForm.oldPwd"
                  type="password"
                  placeholder="请输入原密码"
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPwd">
              <el-input
                  v-model="pwdForm.newPwd"
                  type="password"
                  placeholder="请输入新密码（至少6位）"
              />
            </el-form-item>

            <el-form-item label="确认新密码" prop="confirmPwd">
              <el-input
                  v-model="pwdForm.rePwd"
                  type="password"
                  placeholder="请再次输入新密码"
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleUpdatePwd" :loading="updatingPwd">
                修改密码
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </el-loading>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue';
import { ElMessage, ElTag, ElForm, ElFormItem, ElInput, ElButton, ElUpload, ElIcon } from 'element-plus';
import { User } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
// 导入用户相关API
import { getCurrentUser, editUserInfo, updateUserAvatar, updateUserPwd } from '@/api/user.js';
// 导入文件上传API
import { fileUploadService } from '@/api/file.js';
// 导入Pinia存储
import { useUserInfoStore } from '@/stores/UserInfoStore';

// 状态管理
const userInfoStore = useUserInfoStore();
const router = useRouter();
const loading = ref(true); // 页面加载状态
const uploading = ref(false); // 头像上传状态
const savingInfo = ref(false); // 保存信息状态
const updatingPwd = ref(false); // 修改密码状态

// 用户信息数据（初始化包含所有字段，避免undefined）
const userInfo = ref({
  userId: '',
  username: '',
  nickname: '',
  phone: '',
  email: '',
  createTime: '',
  updateTime: '',
  avatar: ''
});

// 信息编辑表单（新增nickName字段）
const infoForm = reactive({
  username: '',
  nickName: '',
  phone: '',
  email: ''
});

// 密码修改表单
const pwdForm = reactive({
  oldPwd: '',
  newPwd: '',
  rePwd: ''
});

// 表单引用
const infoFormRef = ref(null);
const pwdFormRef = ref(null);

// 信息表单验证规则（新增nickName规则）
const infoFormRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在2-20之间', trigger: 'blur' }
  ],
  nickname: [
    { min: 0, max: 20, message: '昵称长度在0-20之间', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
});

// 密码表单验证规则
const pwdFormRules = reactive({
  oldPwd: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPwd: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  rePwd: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPwd) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
});

// 页面挂载时加载用户信息
onMounted(async () => {
  await loadUserInfo();
});

// 加载当前用户信息（适配新的返回结构）
const loadUserInfo = async () => {
  try {
    const res = await getCurrentUser();
    if (res.flag && res.data) {
      // 严格映射返回字段，处理空值默认值
      userInfo.value = {
        userId: res.data.userId || '',
        username: res.data.username || '未设置',
        nickname: res.data.nickname || '',
        phone: res.data.phone || '',
        email: res.data.email || '',
        createTime: res.data.createTime || '',
        updateTime: res.data.updateTime || '',
        avatar: res.data.avatar || ''
      };
      // 填充表单数据
      infoForm.username = userInfo.value.username;
      infoForm.nickname = userInfo.value.nickname;
      infoForm.phone = userInfo.value.phone;
      infoForm.email = userInfo.value.email;
    } else {
      ElMessage.error(res.message || '获取用户信息失败，请刷新页面');
    }
  } catch (error) {
    console.error('加载用户信息异常：', error);
    ElMessage.error('网络异常，无法加载用户信息');
  } finally {
    loading.value = false;
  }
};

// 时间格式化工具函数
const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  });
};

// 头像上传前校验
const beforeAvatarUpload = (file) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isJpgOrPng) {
    ElMessage.error('只能上传JPG/PNG格式的图片');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB');
    return false;
  }
  return true;
};

// 处理头像上传
const handleAvatarUpload = async (options) => {
  const file = options.file;
  uploading.value = true;
  try {
    // 1. 上传文件到服务器
    const uploadRes = await fileUploadService(file);
    if (uploadRes.flag && uploadRes.data) {
      const avatarUrl = uploadRes.data.fileName; // 适配后端返回的文件名
      // 2. 更新用户头像
      const updateRes = await updateUserAvatar(avatarUrl);
      if (updateRes.flag) {
        // 3. 更新本地和全局用户信息
        userInfo.value.avatar = avatarUrl;
        userInfoStore.info.avatar = avatarUrl;
        ElMessage.success('头像更新成功');
      } else {
        ElMessage.error(updateRes.message || '更新头像失败');
      }
    } else {
      ElMessage.error(uploadRes.message || '上传图片失败');
    }
  } catch (error) {
    console.error('头像上传异常：', error);
    ElMessage.error('头像上传失败，请重试');
  } finally {
    uploading.value = false;
  }
};

// 保存用户信息
const handleSaveInfo = async () => {
  // 表单验证
  if (!infoFormRef.value) return;
  const valid = await infoFormRef.value.validate();
  if (!valid) return;

  savingInfo.value = true;
  try {
    const res = await editUserInfo(infoForm);
    if (res.flag) {
      // 更新本地和全局用户信息
      userInfo.value.username = infoForm.username;
      userInfo.value.nickname = infoForm.nickname;
      userInfo.value.phone = infoForm.phone;
      userInfo.value.email = infoForm.email;
      userInfoStore.info = {...userInfoStore.info, ...infoForm};
      ElMessage.success('信息保存成功');
    } else {
      ElMessage.error(res.message || '保存信息失败');
    }
  } catch (error) {
    console.error('保存用户信息异常：', error);
    ElMessage.error('网络异常，保存失败');
  } finally {
    savingInfo.value = false;
  }
};

// 修改密码
const handleUpdatePwd = async () => {
  // 表单验证
  if (!pwdFormRef.value) return;
  const valid = await pwdFormRef.value.validate();
  if (!valid) return;

  updatingPwd.value = true;
  try {
    // 构造参数：后端需要oldPwd、newPwd
    const params = {
      oldPwd: pwdForm.oldPwd,
      newPwd: pwdForm.newPwd,
      rePwd:pwdForm.rePwd
    };
    const res = await updateUserPwd(params);
    if (res.flag) {
      ElMessage.success('密码修改成功，请重新登录');
      // 清空表单并跳转登录页
      pwdForm.oldPwd = '';
      pwdForm.newPwd = '';
      pwdForm.rePwd = '';
      // 延迟跳转，确保用户看到提示
      setTimeout(() => {
        userInfoStore.removeInfo();// 清除全局用户信息
        router.push('/login'); // 跳转到登录页
      }, 1500);
    } else {
      ElMessage.error(res.message || '修改密码失败');
    }
  } catch (error) {
    console.error('修改密码异常：', error);
    ElMessage.error('网络异常，修改失败');
  } finally {
    updatingPwd.value = false;
  }
};
</script>

<style scoped>
.user-profile-container {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
  background-color: #f9f9f9;
  min-height: calc(100vh - 60px);
  box-sizing: border-box;
}

.page-title {
  margin-bottom: 24px;
  color: #303133;
}

.page-title h2 {
  margin: 0 0 8px;
  font-size: 20px;
}

.page-title p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.loading-overlay {
  min-height: 600px;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 头像卡片样式 */
.avatar-card {
  padding: 24px;
}

.avatar-section {
  display: flex;
  align-items: flex-start;
  gap: 30px;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
  width: 160px;
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 48px;
  color: #909399;
}

.upload-hint {
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
}

.basic-info {
  flex: 1;
}

.username {
  font-size: 22px;
  font-weight: 500;
  margin: 0 0 12px;
  color: #303133;
}

.user-id, .user-nickname, .user-create-time, .user-update-time {
  margin: 0 0 8px;
  color: #606266;
  font-size: 14px;
}

.user-status {
  margin: 0 0 8px;
  color: #606266;
  font-size: 14px;
}

/* 表单卡片样式 */
.info-form-card, .password-form-card {
  padding: 24px;
}

.form-title {
  margin: 0 0 20px;
  font-size: 16px;
  color: #303133;
  font-weight: 500;
}

.info-form, .pwd-form {
  margin-top: 10px;
}

.el-form-item {
  margin-bottom: 20px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .avatar-section {
    flex-direction: column;
    text-align: center;
  }

  .basic-info {
    margin-top: 20px;
    text-align: left;
  }

  .user-profile-container {
    padding: 10px;
  }

  .avatar-card, .info-form-card, .password-form-card {
    padding: 16px;
  }

  .el-form-item__label {
    width: 80px !important;
  }
}
</style>