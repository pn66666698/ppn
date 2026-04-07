<template>
  <div class="home-page">
    <!-- 1. 顶部栏：动态定位城市 -->
    <div class="top-bar">
      <div class="title">定制旅游管理系统</div>
    </div>

    <!-- 2. 导航栏 -->
    <div class="top-nav">
      <button
          v-for="item in navItems"
          :key="item.name"
          @click="handleNavClick(item.name)"
          :class="['nav-btn', { 'active': currentNav === item.name }]"
      >
        {{ item.label }}
      </button>
    </div>

    <!-- 3. 子路由视图 -->
    <router-view />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from "vue-router";
// 导入API函数
import { getAddressByLocationService } from "@/api/location.js";

const router = useRouter()

// 定位相关变量
const cityName = ref('')
const isLocating = ref(false)
const locationError = ref('')

// 导航相关逻辑
const navItems = ref([
  { name: 'Travel', label: '旅游' },
  { name: 'Hotel', label: '酒店' },
  { name: 'Scenic', label: '景点' },
  { name: 'Food', label: '美食' },
  { name: 'Special', label: '特产' }
])
const currentNav = ref('Travel')

// 导航点击事件
const handleNavClick = (navName) => {
  currentNav.value = navName;
  router.push({ name: navName });
}

// // 核心定位逻辑（关键修正：匹配后端返回结构）
// const getLocation = async () => {
//   isLocating.value = true
//   locationError.value = ''
//
//   try {
//     // 1. 检查浏览器定位支持
//     if (!navigator.geolocation) {
//       throw new Error('您的浏览器不支持位置定位，请升级浏览器')
//     }
//
//     // 2. 获取浏览器经纬度
//     const position = await new Promise((resolve, reject) => {
//       navigator.geolocation.getCurrentPosition(
//           (pos) => resolve(pos),
//           (err) => {
//             const errMsgMap = {
//               1: '您拒绝了位置授权，请在浏览器设置中允许',
//               2: '无法获取当前位置，请检查网络',
//               3: '定位超时，请稍后重试'
//             }
//             reject(new Error(errMsgMap[err.code] || '定位失败'))
//           },
//           { enableHighAccuracy: true, timeout: 5000, maximumAge: 0 }
//       )
//     })
//
//     // 3. 提取经纬度
//     const { latitude, longitude } = position.coords
//     console.log('获取经纬度：', latitude, longitude)
//
//     // 4. 调用API（后端返回：{flag, code, message, data}）
//     const res = await getAddressByLocationService({ latitude, longitude })
//     console.log('后端返回结果：', res) // 调试用：查看完整返回结构
//
//     // 5. 关键修正：用res.flag判断是否成功（匹配后端字段）
//     if (!res.flag) {
//       throw new Error(res.message || '地址解析失败')
//     }
//
//     // 6. 提取完整地址（后端data字段即地址字符串）
//     const fullAddress = res.data
//     if (!fullAddress) {
//       throw new Error('后端未返回有效地址')
//     }
//     console.log('完整地址：', fullAddress) // 示例："广东省东莞市大岭山镇石大公路伟创力电源东莞有限公司"
//
//     // 7. 提取城市名（适配"省+市"格式，如从"广东省东莞市..."中提取"东莞市"）
//     const cityMatch = fullAddress.match(/([^省]+市)/)
//     if (cityMatch && cityMatch[1]) {
//       cityName.value = cityMatch[1]
//     } else {
//       // 降级处理：若地址无"市"字（如直辖市），取"省"后前4字
//       const provinceMatch = fullAddress.match(/([^省]+)/)
//       cityName.value = provinceMatch ? provinceMatch[1].slice(0, 4) : '未知城市'
//     }
//
//   } catch (err) {
//     // 定位失败处理
//     locationError.value = err.message
//     console.warn('定位失败：', err.message)
//   } finally {
//     // 结束加载状态
//     isLocating.value = false
//   }
// }

// 重新定位（避免重复点击）
const reGetLocation = () => {
  if (!isLocating.value) {
    getLocation()
  }
}

// 页面挂载时自动定位
onMounted(() => {
  // getLocation()
  // 同步路由与导航激活态
  const currentRouteName = router.currentRoute.value.name
  if (currentRouteName) {
    currentNav.value = currentRouteName
  }
})
</script>

<style scoped>
.home-page {
  padding-bottom: 50px;
  min-height: calc(100vh - 50px);
  background-color: #f5f7fa;
}
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(90deg, #4cd964, #5ac8fa);
  color: #fff;
}
.city {
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
}
.location-tip {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  margin-left: 4px;
}
.top-nav {
  display: flex;
  justify-content: space-around;
  padding: 12px 0;
  background: #fff;
  border-bottom: 1px solid #eee;
  margin-bottom: 16px;
}
.nav-btn {
  padding: 8px 16px;
  border: none;
  background: #fff;
  font-size: 16px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s ease;
}
.nav-btn.active {
  background-color: #e6f7ff;
  color: #1890ff;
}
.nav-btn:hover {
  background-color: #f0f7ff;
}
</style>