<template>
  <el-form :model="modelValue" label-width="180px">
    <el-form-item label="启用空闲自动锁定">
      <el-switch
        :model-value="modelValue.enabled ?? true"
        :active-value="true"
        :inactive-value="false"
        @update:model-value="val => emit('update:modelValue', { ...modelValue, enabled: Boolean(val) })"
      />
      <span class="form-tip">关闭则表示不会自动锁定，密码将保持显示状态</span>
    </el-form-item>
    <el-form-item label="空闲锁定时间（秒）">
      <div ref="wrapperRef">
        <el-input-number
          :model-value="modelValue.timeout ?? 60"
          :min="15"
          :precision="0"
          :step="1"
          :disabled="!(modelValue.enabled ?? true)"
          style="width: 200px"
          @update:model-value="handleUpdate"
        />
      </div>
      <span class="form-tip">可直接输入任意数值，最小 15 秒</span>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'

interface PasswordIdleTimeout {
  enabled: boolean
  timeout: number
}

const props = defineProps<{
  modelValue: PasswordIdleTimeout
}>()

const emit = defineEmits<{
  'update:modelValue': [val: PasswordIdleTimeout]
}>()

const wrapperRef = ref<HTMLElement>()

function handleUpdate(val: number | undefined) {
  if (val === undefined || val === null) return
  emit('update:modelValue', { ...props.modelValue, timeout: Number(val) })
}

function handleStepMouseDown(e: MouseEvent) {
  const target = e.target as HTMLElement
  const isUp = !!target.closest('.el-input-number__increase')
  const isDown = !!target.closest('.el-input-number__decrease')
  if (!isUp && !isDown) return
  // 篡改 button 使组件内部 repeat-click 指令的 evt.button !== 0 检查直接返回，接管步进逻辑
  Object.defineProperty(e, 'button', { value: 2, configurable: true })
  const current = props.modelValue.timeout ?? 60
  let next: number
  if (isUp) {
    // 点加：向上取整到 5 的倍数（27 -> 30），已是 5 的倍数则 +5（30 -> 35）
    next = current % 5 === 0 ? current + 5 : Math.ceil(current / 5) * 5
  } else {
    // 点减：向下取整到 5 的倍数（27 -> 25），已是 5 的倍数则 -5（30 -> 25），最小 15
    next = Math.max(15, current % 5 === 0 ? current - 5 : Math.floor(current / 5) * 5)
  }
  emit('update:modelValue', { ...props.modelValue, timeout: next })
}

onMounted(() => {
  // 捕获阶段监听，先于组件内部 repeat-click 指令执行
  wrapperRef.value?.addEventListener('mousedown', handleStepMouseDown, true)
})

onBeforeUnmount(() => {
  wrapperRef.value?.removeEventListener('mousedown', handleStepMouseDown, true)
})
</script>

<style scoped>
.form-tip {
  margin-left: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}
</style>
