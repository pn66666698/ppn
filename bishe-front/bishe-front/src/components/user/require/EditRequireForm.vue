<template>
  <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      label-position="left"
  >
    <el-form-item label="需求标题" prop="requireContent">
      <el-input
          v-model="formData.requireContent"
          placeholder="请输入需求标题"
          maxlength="100"
          show-word-limit
      />
    </el-form-item>

    <el-form-item label="详细描述" prop="requireDesc">
      <el-input
          v-model="formData.requireDesc"
          type="textarea"
          :rows="3"
          placeholder="请详细描述您的旅行需求"
          maxlength="500"
          show-word-limit
      />
    </el-form-item>

    <el-form-item label="出行人数" prop="travelPeople">
      <el-input-number
          v-model="formData.travelPeople"
          :min="1"
          :max="20"
          placeholder="请输入出行人数"
      />
    </el-form-item>

    <el-form-item label="预算范围" prop="budget">
      <el-input-number
          v-model="formData.budget"
          :min="0"
          :step="100"
          placeholder="请输入预算金额"
      >
        <template #append>元</template>
      </el-input-number>
    </el-form-item>

    <el-form-item label="期望天数" prop="expectDays">
      <el-input-number
          v-model="formData.expectDays"
          :min="1"
          :max="30"
          placeholder="请输入期望行程天数"
      >
        <template #append>天</template>
      </el-input-number>
    </el-form-item>

    <el-form-item label="偏好类型" prop="preferType">
      <el-select
          v-model="formData.preferType"
          placeholder="请选择旅行偏好"
          style="width: 100%"
          filterable
      >
        <el-option
            v-for="tag in tagList"
            :key="tag.tagId"
            :label="tag.tagName"
            :value="tag.tagName"
        />
      </el-select>
    </el-form-item>

    <el-form-item label="联系电话" prop="contactPhone">
      <el-input
          v-model="formData.contactPhone"
          placeholder="请输入联系电话"
          maxlength="20"
      />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" @click="handleSubmit" :loading="loading">
        保存修改
      </el-button>
      <el-button @click="$emit('cancel')">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { editCustomRequireService } from '@/api/costomRequire.js'

const props = defineProps({
  requireData: {
    type: Object,
    required: true
  },
  tagList: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['success', 'cancel'])

const formRef = ref()
const loading = ref(false)

const formData = reactive({
  requireId: null,
  requireContent: '',
  requireDesc: '',
  travelPeople: 1,
  budget: null,
  expectDays: null,
  preferType: '',
  contactPhone: ''
})

const formRules = {
  requireContent: [
    { required: true, message: '请输入需求标题', trigger: 'blur' },
    { min: 4, message: '需求标题至少4个字符', trigger: 'blur' }
  ],
  travelPeople: [
    { required: true, message: '请输入出行人数', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ]
}

// 监听props变化，更新表单数据
watch(() => props.requireData, (newVal) => {
  if (newVal) {
    Object.keys(formData).forEach(key => {
      if (newVal[key] !== undefined) {
        formData[key] = newVal[key]
      }
    })
  }
}, { immediate: true })

const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate()
    if (!valid) return
    loading.value = true
    const response = await editCustomRequireService(formData)

    if (response.success) {
      ElMessage.success(response.message || '修改成功')
      emit('success')
    } else {
      ElMessage.error(response.message || '修改失败')
    }
  } catch (error) {
    console.error('修改需求失败:', error)
    ElMessage.error('修改失败，请重试')
  } finally {
    loading.value = false
  }
}
</script>