<template>
  <el-form :model="modelValue" label-width="180px">
    <el-form-item label="启用登录失效">
      <el-switch
        :model-value="modelValue.enabled ?? false"
        :active-value="true"
        :inactive-value="false"
        @update:model-value="val => emit('update:modelValue', { ...modelValue, enabled: Boolean(val) })"
      />
      <span class="form-tip">关闭则表示长期有效，不会自动退出</span>
    </el-form-item>
    <el-form-item label="失效时间（分钟）">
      <el-input-number
        :model-value="modelValue.timeout ?? 30"
        :min="1"
        :max="1440"
        :precision="0"
        :disabled="!(modelValue.enabled ?? false)"
        style="width: 200px"
        @update:model-value="val => emit('update:modelValue', { ...modelValue, timeout: Number(val) })"
      />
      <span class="form-tip">超过该时间未操作将自动退出登录，范围 1~1440 分钟</span>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
interface LoginTimeout {
  enabled: boolean
  timeout: number
}

const props = defineProps<{
  modelValue: LoginTimeout
}>()

const emit = defineEmits<{
  'update:modelValue': [val: LoginTimeout]
}>()
</script>

<style scoped>
.form-tip {
  margin-left: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}
</style>
