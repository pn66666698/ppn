import { createApp } from 'vue'
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from "@/router/index.js";
import {createPinia} from "pinia";
import {createPersistedState} from "pinia-persistedstate-plugin";
import Antd from 'ant-design-vue'
// import 'ant-design-vue/dist/antd.css'
const pinia = createPinia()
const persist = createPersistedState();
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
const app = createApp(App)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}
pinia.use(persist)
app.use(router)
app.use(pinia)
app.use(Antd)
app.use(ElementPlus)
app.mount('#app')

