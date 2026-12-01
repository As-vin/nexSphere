<template>
  <div class="layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: collapsed }">
      <div class="logo">
        <img src="/NexSphere.png" alt="logo" class="logo-img" />
        <span v-show="!collapsed" class="title">{{ appConfig.name }}</span>
      </div>
      <nav class="menu">
        <template v-for="route in menuRoutes" :key="route.path">
          <el-tooltip
            v-if="collapsed"
            :content="route.meta?.title"
            placement="right"
          >
            <router-link
              :to="route.path"
              class="menu-item"
              :class="{ active: isMenuActive(route.path) }"
            >
              <el-icon size="18"><component :is="route.meta?.icon" /></el-icon>
            </router-link>
          </el-tooltip>
          <router-link
            v-else
            :to="route.path"
            class="menu-item"
            :class="{ active: isMenuActive(route.path) }"
          >
            <el-icon size="18"><component :is="route.meta?.icon" /></el-icon>
            <span>{{ route.meta?.title }}</span>
          </router-link>
        </template>
      </nav>
      <div class="collapse-btn" @click="collapsed = !collapsed">
        <el-icon size="18">
          <component :is="collapsed ? Expand : Fold" />
        </el-icon>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main">
      <header class="header">
        <h2 class="page-title">{{ $route.meta?.title }}</h2>
        <div class="header-actions">
          <div class="screen-btn" @click="router.push('/screen')">
            <el-icon size="20"><Monitor /></el-icon>
          </div>
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar" :icon="UserFilled" />
              <span class="username">{{ userStore.userInfo?.nickname || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>个人中心
              </el-dropdown-item>
              <el-dropdown-item command="password">
                <el-icon><Lock /></el-icon>更改密码
              </el-dropdown-item>
              <el-dropdown-item command="settings">
                <el-icon><Setting /></el-icon>系统设置
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      </header>
      <div class="content">
        <router-view :key="$route.path" />
      </div>
    </main>
    <!-- 系统设置抽屉 -->
    <el-drawer v-model="settingsVisible" title="系统设置" :with-header="true" destroy-on-close>
      <el-form label-width="120px">
        <el-form-item label="主题中心">
          <el-select v-model="themeStore.currentTheme" style="width: 100%" @change="themeStore.setTheme">
            <el-option label="北欧冰川" value="nordic" />
            <el-option label="星河紫境" value="galaxy" />
            <el-option label="樱花幻境" value="sakura" />
            <el-option label="极光森林" value="aurora" />
            <el-option label="香槟金曜" value="champagne" />
            <el-option label="画境流年" value="macaron" />
            <el-option label="赛博霓虹" value="cyber" />
            <el-option label="深海潜航" value="abyss" />
          </el-select>
        </el-form-item>
        <el-form-item label="策略配置开关">
          <el-switch
            v-model="strategyMenuForceVisible"
            inline-prompt
            active-text="显示"
            inactive-text="隐藏"
            style="--el-switch-on-color: #409EFF"
          />
          <span style="margin-left: 8px; font-size: 12px; color: var(--text-secondary)">菜单配置双向联动控制</span>
        </el-form-item>
      </el-form>
    </el-drawer>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="passwordVisible" title="更改密码" draggable close-on-click-modal destroy-on-close>
      <el-form :model="passwordForm" label-width="80px">
        <el-form-item label="旧密码">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { UserFilled, ArrowDown, User, Lock, Setting, SwitchButton, Fold, Expand, Monitor } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useThemeStore } from '@/store/modules/theme'
import { useUserStore } from '@/store/modules/user'
import { useChatStore } from '@/store/modules/chat'
import { updateLoginPassword, appConfig } from '@/config/app'
import { useMenuConfig } from '@/composables/useMenuConfig'
import { batchSaveChatRecords } from '@/api/chat'

const route = useRoute()
const router = useRouter()
const themeStore = useThemeStore()
const userStore = useUserStore()
const chatStore = useChatStore()
const { visibleMenuRoutes, loadMenuConfig, strategyMenuForceVisible } = useMenuConfig()

const settingsVisible = ref(false)
const collapsed = ref(false)
const passwordVisible = ref(false)

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

async function handleUserCommand(command: string) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'password':
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      passwordVisible.value = true
      break
    case 'settings':
      settingsVisible.value = true
      break
    case 'logout':
      await saveChatRecordsBeforeLogout()
      userStore.logout()
      router.push('/login')
      break
  }
}

async function handleChangePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (passwordForm.oldPassword !== appConfig.login.password) {
    ElMessage.error('旧密码错误')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }
  updateLoginPassword(passwordForm.newPassword)
  ElMessage.success('密码修改成功请重新登录')
  passwordVisible.value = false
  await saveChatRecordsBeforeLogout()
  userStore.logout()
  router.push('/login')
}

/**
 * 退出登录前保存对话记录到后端
 */
async function saveChatRecordsBeforeLogout() {
  const records = chatStore.getAllMessages()
  if (records.length === 0) return
  try {
    await batchSaveChatRecords(records)
  } catch (err) {
    console.warn('保存对话记录失败', err)
  }
}

function isMenuActive(path: string) {
  const fullPath = path.startsWith('/') ? path : '/' + path
  return route.path === fullPath
}

const menuRoutes = visibleMenuRoutes

// 定时检查登录会话是否超时
let sessionTimer: ReturnType<typeof setInterval> | null = null

// 页面不可见时暂停 infinite 动画，节省 GPU
function handleVisibilityChange() {
  document.body.classList.toggle('pause-animations', document.hidden)
}

function checkSessionTimeout() {
  const token = localStorage.getItem('token')
  if (!token) return
  const loginTimeStr = localStorage.getItem('nexsphere_login_time')
  const timeoutStr = localStorage.getItem('nexsphere_login_timeout')
  if (!loginTimeStr || !timeoutStr) return
  try {
    const cfg = JSON.parse(timeoutStr)
    if (cfg.enabled && cfg.timeout > 0) {
      const loginTime = parseInt(loginTimeStr, 10)
      const elapsed = Date.now() - loginTime
      const limit = cfg.timeout * 60 * 1000
      if (elapsed > limit) {
        userStore.logout()
        if (sessionTimer) {
          clearInterval(sessionTimer)
          sessionTimer = null
        }
        ElMessageBox.alert('登录已过期，请重新登录', '提示', {
          confirmButtonText: '去登录',
          callback: () => {
            router.push('/login')
          }
        })
      }
    }
  } catch { /* ignore */ }
}

onMounted(() => {
  // 每 30 秒检查一次会话超时
  sessionTimer = setInterval(checkSessionTimeout, 30000)
  // 加载菜单配置
  loadMenuConfig()
  // 页面不可见时暂停 infinite 动画
  document.addEventListener('visibilitychange', handleVisibilityChange)
})

onUnmounted(() => {
  if (sessionTimer) {
    clearInterval(sessionTimer)
    sessionTimer = null
  }
  document.removeEventListener('visibilitychange', handleVisibilityChange)
})
</script>

<style scoped lang="scss">
.layout {
  display: flex;
  width: 100vw;
  height: 100vh;
  background: var(--bg-primary);
}

.sidebar {
  width: var(--sidebar-width);
  background: var(--bg-secondary);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 20px 0;
  transition: width 0.3s ease;

  &.collapsed {
    width: 64px;
    align-items: center;

    .logo {
      padding: 0 0 30px;
      justify-content: center;
    }

    .menu {
      padding: 0;
      align-items: center;
    }

    .menu-item {
      justify-content: center;
      align-items: center;
      width: 48px;
      height: 48px;
      padding: 0;
      margin: 4px auto;
      border-radius: var(--radius-base);
    }
  }
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 20px 30px;
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 16px;

  .logo-img {
    width: 28px;
    height: 28px;
    object-fit: contain;
    border-radius: 6px;
  }

  .title {
    font-size: 20px;
    font-weight: 700;
    color: var(--accent-blue);
    text-shadow: var(--neon-glow);
  }
}

.menu {
  flex: 1;
  padding: 0 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  margin-bottom: 8px;
  border-radius: 10px;
  color: var(--text-secondary);
  text-decoration: none;
  transition: var(--transition-base);
  cursor: pointer;
  position: relative;
  overflow: visible;

  &:hover {
    background: var(--bg-hover);
    color: var(--text-primary);
  }

  &.active {
    background: rgba(var(--accent-rgb), 0.18);
    //color: var(--accent-blue);
    //border: 1px solid rgba(var(--accent-rgb), 0.45);
    box-shadow: 0 0 16px rgba(var(--accent-rgb), 0.2), inset 0 0 10px rgba(var(--accent-rgb), 0.1);
    font-weight: 700;
    //text-shadow: 0 0 12px rgba(var(--accent-rgb), 0.7);
    letter-spacing: 0.5px;

    span {
      color: var(--accent-blue);
      font-weight: 600;
    }

    .el-icon {
      color: var(--accent-blue);
      filter: drop-shadow(0 0 6px rgba(var(--accent-rgb), 0.7));
    }
  }
}

.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: var(--header-height);
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.screen-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: var(--transition-base);

  &:hover {
    background: var(--bg-hover);
    color: var(--accent-blue);
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--text-secondary);
}

.content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  width: 100%;
  min-width: 0;
  position: relative;
}

.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px;
  margin: 0 12px;
  border-radius: 8px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: var(--transition-base);
  border-top: 1px solid var(--border-color);
  margin-top: 8px;

  &:hover {
    background: var(--bg-hover);
    color: var(--accent-blue);
  }
}
</style>
