import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { BugPlay } from 'lucide-vue-next'
import 'element-plus/dist/index.css'
import '@/styles/global.scss'

import App from './App.vue'
import router from './router'
import { useThemeStore } from '@/store/modules/theme'

/**
 * 应用入口文件
 * 注册顺序：Pinia -> Router -> ElementPlus -> Icons -> 挂载
 */
const app = createApp(App)

// 注册所有 Element Plus 图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册 lucide 图标
app.component('BugPlay', BugPlay)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 初始化主题（从 localStorage 恢复）
const themeStore = useThemeStore()
themeStore.initTheme()

app.mount('#app')
