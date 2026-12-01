import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import Workbench from '@/views/Workbench.vue'
import Dashboard from '@/views/Dashboard.vue'
import MemberList from '@/views/member/MemberList.vue'
import StrategyConfig from '@/views/strategy/StrategyConfig.vue'
import DeviceCenter from '@/views/device/DeviceCenter.vue'
import DispatchCenter from '@/views/dispatch/DispatchCenter.vue'
import PasswordManager from '@/views/password/PasswordManager.vue'
import CreativeWorkshop from '@/views/workshop/CreativeWorkshop.vue'
import JsonFormatter from '@/views/workshop/tools/JsonFormatter.vue'
import UuidGenerator from '@/views/workshop/tools/UuidGenerator.vue'
import TimestampConverter from '@/views/workshop/tools/TimestampConverter.vue'
import CronBuilder from '@/views/workshop/tools/CronBuilder.vue'
import SmartSpace from '@/views/smart-space/SmartSpace.vue'

/**
 * 路由配置
 * 所有业务页面均通过 Layout 组件包裹（侧边栏 + 头部 + 内容区）
 * 核心高频页面直接导入，避免懒加载 chunk 下载延迟
 */
export const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', hidden: true, public: true }
  },
  {
    path: '/screen',
    name: 'Screen',
    component: () => import('@/views/screen/Screen.vue'),
    meta: { title: '可视化大屏', hidden: true, public: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/Login.vue'),
    meta: { title: '404', hidden: true, public: true }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/workbench',
    children: [
      {
        path: 'workbench',
        name: 'Workbench',
        component: Workbench,
        meta: { title: '工作台', icon: 'HomeFilled', desc: '常用功能快捷入口' }
      },
      {
        path: 'smart-space',
        name: 'SmartSpace',
        component: SmartSpace,
        meta: { title: '智慧空间', icon: 'Monitor', desc: 'AI 智能体系功能集合' }
      },
      {
        path: 'knowledge',
        name: 'Knowledge',
        component: () => import('@/views/knowledge/KnowledgeVault.vue'),
        meta: { title: '知识宝库', icon: 'Collection', desc: '知识分类、笔记与文档管理' }
      },
      {
        path: 'dispatch',
        name: 'Dispatch',
        component: DispatchCenter,
        meta: { title: '项目总控', icon: 'BugPlay', desc: '本地项目全生命周期管理' }
      },
      {
        path: 'device',
        name: 'Device',
        component: DeviceCenter,
        meta: { title: '设备中心', icon: 'Cpu', desc: '移动终端与智能硬件统一管理' }
      },
      {
        path: 'member',
        name: 'Member',
        component: MemberList,
        meta: { title: '会员管理', icon: 'User', desc: '会员档案、充值、扣费' }
      },
      {
        path: 'password',
        name: 'Password',
        component: PasswordManager,
        meta: { title: '帕斯沃德', icon: 'Lock', desc: '网站应用账号密码安全管理' }
      },
      {
        path: 'workshop',
        name: 'Workshop',
        component: CreativeWorkshop,
        meta: { title: '创意工坊', icon: 'MagicStick', desc: '创意工具集合与应用管理' }
      },
      {
        path: 'workshop/tools/json-formatter',
        name: 'JsonFormatter',
        component: JsonFormatter,
        meta: { title: 'JSON 美化', hidden: true }
      },
      {
        path: 'workshop/tools/uuid-generator',
        name: 'UuidGenerator',
        component: UuidGenerator,
        meta: { title: 'UUID 生成器', hidden: true }
      },
      {
        path: 'workshop/tools/timestamp-converter',
        name: 'TimestampConverter',
        component: TimestampConverter,
        meta: { title: '时间戳转换', hidden: true }
      },
      {
        path: 'workshop/tools/cron-builder',
        name: 'CronBuilder',
        component: CronBuilder,
        meta: { title: 'CRON 构建器', hidden: true }
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { title: '数据看板', icon: 'Odometer', desc: '营收趋势与订单分析' }
      },
      {
        path: 'strategy',
        name: 'Strategy',
        component: StrategyConfig,
        meta: { title: '策略配置', icon: 'Setting', desc: '业务规则与系统设置' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', hidden: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局路由守卫
 * - 未登录用户访问非公开页面时强制跳转登录页
 * - 已登录用户访问登录页时自动跳转工作台
 * - 每次路由切换时检查登录是否超时
 */
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const isLoggedIn = !!token

  // 已登录访问登录页，跳转到工作台
  if (isLoggedIn && to.path === '/login') {
    return '/workbench'
  }

  // 未登录访问非公开页面，跳转到登录页
  const isPublic = to.meta?.public === true
  if (!isLoggedIn && !isPublic) {
    return '/login'
  }

  // 已登录用户检查会话是否超时
  if (isLoggedIn) {
    const loginTimeStr = localStorage.getItem('nexsphere_login_time')
    const timeoutStr = localStorage.getItem('nexsphere_login_timeout')
    if (loginTimeStr && timeoutStr) {
      try {
        const cfg = JSON.parse(timeoutStr)
        if (cfg.enabled && cfg.timeout > 0) {
          const loginTime = parseInt(loginTimeStr, 10)
          const elapsed = Date.now() - loginTime
          const limit = cfg.timeout * 60 * 1000
          if (elapsed > limit) {
            localStorage.removeItem('token')
            localStorage.removeItem('nexsphere_login_time')
            return '/login'
          }
        }
      } catch { /* ignore */ }
    }
  }
})

export default router
