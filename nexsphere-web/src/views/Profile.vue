<template>
  <div class="profile-page">
    <div class="profile-card glass-card">
      <h2 class="title">个人中心</h2>
      <div class="avatar-section" @click="triggerUpload">
        <el-avatar :size="100" :src="form.avatar" :icon="UserFilled" />
        <div class="avatar-mask">
          <el-icon size="24"><Camera /></el-icon>
          <span>更换头像</span>
        </div>
      </div>
      <input
        ref="fileInput"
        type="file"
        accept="image/*"
        style="display: none"
        @change="handleFileChange"
      />
      <el-form :model="form" label-width="80px" class="profile-form">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="form.username" disabled />
        </el-form-item>
      </el-form>
      <div class="actions">
        <el-button type="primary" @click="handleSave">保存</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { UserFilled, Camera } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()
const fileInput = ref<HTMLInputElement | null>(null)

const form = reactive({
  nickname: userStore.userInfo?.nickname || '管理员',
  username: userStore.userInfo?.username || 'admin',
  avatar: userStore.userInfo?.avatar || ''
})

function triggerUpload() {
  fileInput.value?.click()
}

function handleFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }

  const reader = new FileReader()
  reader.onload = () => {
    form.avatar = reader.result as string
    ElMessage.success('头像已选择点击保存生效')
  }
  reader.readAsDataURL(file)
  target.value = ''
}

function handleSave() {
  if (!form.nickname.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  userStore.setUserInfo({
    id: userStore.userInfo?.id || 1,
    username: form.username,
    nickname: form.nickname.trim(),
    avatar: form.avatar,
    roles: userStore.userInfo?.roles || ['admin']
  })
  ElMessage.success('保存成功')
}
</script>

<style scoped lang="scss">
.profile-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100%;
  padding: 40px 20px;
}

.profile-card {
  width: 480px;
  max-width: 100%;
  padding: 40px;
  text-align: center;
}

.title {
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 32px;
}

.avatar-section {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  margin-bottom: 32px;

  .el-avatar {
    border: 3px solid var(--border-color);
    transition: var(--transition-base);
  }

  .avatar-mask {
    position: absolute;
    inset: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 4px;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.45);
    color: #fff;
    font-size: 12px;
    opacity: 0;
    transition: opacity 0.25s ease;
    pointer-events: none;
  }

  &:hover {
    .avatar-mask {
      opacity: 1;
    }

    .el-avatar {
      transform: scale(1.05);
    }
  }
}

.profile-form {
  text-align: left;
  margin-bottom: 24px;
}

.actions {
  display: flex;
  justify-content: flex-end;
}
</style>
