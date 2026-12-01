<template>
  <div class="login-page">
    <ParticleBackground />

    <div class="login-box" :class="{ shake: isShaking }">
      <div class="brand">
        <div class="logo-ring">
          <img src="/NexSphere.png" alt="logo" class="logo-img" />
        </div>
        <h1 class="title gradient-text">{{ appConfig.name }}</h1>
        <div class="step-dots">
          <span :class="['dot', { active: !!form.username }]"></span>
          <span :class="['dot', { active: !!form.password }]"></span>
        </div>
      </div>

      <div class="login-form">
        <div class="input-wrap" :class="{ 'error-pulse': errorField === 'username' }">
          <el-input
            ref="usernameRef"
            v-model="form.username"
            placeholder="请输入账号"
            size="large"
            :prefix-icon="User"
            clearable
            @keyup.enter="attemptLogin(true)"
          />
        </div>

        <Transition name="slide-down">
          <div v-show="step >= 2" class="input-wrap" :class="{ 'error-pulse': errorField === 'password' }">
            <el-input
              ref="passwordRef"
              v-model="form.password"
              placeholder="请输入密码"
              type="password"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="attemptLogin(true)"
            />
          </div>
        </Transition>

        <button
          class="login-btn"
          :class="buttonState"
          :disabled="buttonState === 'loading'"
          @click="handleBtnClick"
        >
          <el-icon v-if="buttonState === 'loading'" class="btn-icon is-loading">
            <Loading />
          </el-icon>
          <el-icon v-else-if="buttonState === 'idle'" class="btn-icon">
            <ArrowRight />
          </el-icon>
          <span class="btn-text">{{ buttonText }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, ArrowRight, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { appConfig } from '@/config/app'
import { useUserStore } from '@/store/modules/user'
import { useChatStore } from '@/store/modules/chat'
import ParticleBackground from '@/components/ParticleBackground.vue'

const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()

const usernameRef = ref<any>(null)
const passwordRef = ref<any>(null)

const form = reactive({
  username: appConfig.login.username,
  password: appConfig.login.password
})

const initialUsername = form.username
const hasExpanded = ref(false)
const step = ref(1)
const isShaking = ref(false)
const errorField = ref('')
const buttonState = ref<'idle' | 'loading'>('idle')

const buttonText = computed(() => {
  if (buttonState.value === 'loading') return '验证中'
  return '进入系统'
})

function expandPassword() {
  step.value = 2
  hasExpanded.value = true
  nextTick(() => {
    passwordRef.value?.focus?.()
  })
}

function triggerShake(field = '') {
  isShaking.value = false
  errorField.value = field
  nextTick(() => {
    isShaking.value = true
    setTimeout(() => {
      isShaking.value = false
      errorField.value = ''
    }, 400)
  })
}

function attemptLogin(showError: boolean) {
  if (!form.username) {
    if (showError) triggerShake('username')
    return
  }
  if (!form.password) {
    if (!hasExpanded.value) {
      expandPassword()
    } else if (showError) {
      triggerShake('password')
    }
    return
  }

  buttonState.value = 'loading'

  setTimeout(() => {
    if (form.username !== 'admin' || form.password !== appConfig.login.password) {
      buttonState.value = 'idle'
      if (showError) {
        triggerShake()
        ElMessage.error('账号或密码错误')
      }
      if (!hasExpanded.value) {
        expandPassword()
      }
      return
    }

    localStorage.setItem('token', 'demo-token')
    localStorage.setItem('nexsphere_login_time', String(Date.now()))

    const prev = getPreviousUserInfo()
    userStore.setUserInfo({
      id: 1,
      username: 'admin',
      nickname: prev?.nickname || '管理员',
      avatar: prev?.avatar || '',
      roles: ['admin']
    })

    chatStore.resetSession()
    router.push('/workbench')
  }, 800)
}

function handleBtnClick() {
  if (buttonState.value === 'loading') return
  attemptLogin(true)
}

function getPreviousUserInfo() {
  try {
    const stored = localStorage.getItem('nexsphere_userinfo')
    if (stored) return JSON.parse(stored)
  } catch { /* empty */ }
  return null
}

watch(() => form.username, (newVal) => {
  if (newVal !== initialUsername && !hasExpanded.value) {
    expandPassword()
  }
})
</script>

<style scoped lang="scss">
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: var(--bg-primary);
}

.login-box {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 48px 40px;
  text-align: center;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border);
  border-radius: var(--radius-card);
  box-shadow: var(--glass-shadow);
  backdrop-filter: blur(var(--backdrop-blur));
  transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);

  &.shake {
    animation: form-shake 0.4s ease;
  }
}

.brand {
  margin-bottom: 32px;
}

.logo-ring {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    inset: -2px;
    border-radius: 50%;
    background: conic-gradient(
      from 0deg,
      transparent 0%,
      var(--color-primary) 25%,
      var(--color-accent) 50%,
      var(--color-secondary) 75%,
      transparent 100%
    );
    animation: ring-rotate 4s linear infinite;
    opacity: 0.5;
    mask: radial-gradient(circle, transparent 65%, black 66%);
    -webkit-mask: radial-gradient(circle, transparent 65%, black 66%);
  }
}

.logo-img {
  width: 48px;
  height: 48px;
  object-fit: contain;
  border-radius: 12px;
}

.title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 12px;
}

.step-dots {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;

  .dot {
    width: 15px;
    height: 3px;
    border-radius: 1px;
    background: var(--text-placeholder);
    transition: background 0.3s ease;

    &.active {
      background: var(--color-primary);
    }
  }
}

.input-wrap {
  margin-bottom: 16px;
  transition: box-shadow 0.3s ease;

  &.error-pulse :deep(.el-input__wrapper) {
    animation: input-error-pulse 1.5s ease infinite;
  }
}

.login-btn {
  width: 100%;
  height: 44px;
  margin-top: 8px;
  border: none;
  border-radius: var(--radius-button);
  background: var(--gradient-primary);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-1px);
    box-shadow: var(--shadow-glow);
  }

  &:active {
    transform: translateY(0);
  }

  &.loading {
    background: var(--gradient-primary);
    opacity: 0.85;

    &::after {
      content: '';
      position: absolute;
      inset: 0;
      background: linear-gradient(
        90deg,
        transparent 0%,
        rgba(255, 255, 255, 0.25) 50%,
        transparent 100%
      );
      animation: btn-shimmer 1.2s infinite;
    }
  }

  .btn-icon {
    transition: transform 0.3s ease;
  }

  .btn-icon.is-loading {
    animation: rotating 1s linear infinite;
  }
}

/* 渐进式展开动画 */
.slide-down-enter-active {
  transition: all 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);
  max-height: 80px;
  opacity: 1;
  transform: translateY(0);
}

.slide-down-enter-from,
.slide-down-leave-to {
  max-height: 0;
  opacity: 0;
  transform: translateY(-12px);
  margin-bottom: 0;
  overflow: hidden;
}

.slide-down-leave-active {
  transition: all 0.25s ease;
}

/* 覆盖浏览器记住密码的自动填充背景色 */
:deep(.el-input__inner) {
  &:-webkit-autofill,
  &:-webkit-autofill:hover,
  &:-webkit-autofill:focus,
  &:-webkit-autofill:active {
    -webkit-box-shadow: 0 0 0 1000px var(--bg-secondary) inset !important;
    -webkit-text-fill-color: var(--text-primary) !important;
    caret-color: var(--text-primary) !important;
    transition: background-color 5000s ease-in-out 0s;
  }
}

@keyframes ring-rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes btn-shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
