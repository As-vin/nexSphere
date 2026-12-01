<template>
  <el-form :model="modelValue" label-width="180px">
    <el-form-item label="显示删除按钮">
      <el-switch
        :model-value="modelValue.showDeleteButton ?? false"
        :active-value="true"
        :inactive-value="false"
        @update:model-value="val => emit('update:modelValue', { ...modelValue, showDeleteButton: Boolean(val) })"
      />
      <span class="form-tip">关闭后会员列表将不显示删除按钮</span>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
interface MemberDeleteSwitch {
  showDeleteButton: boolean
}

const props = defineProps<{
  modelValue: MemberDeleteSwitch
}>()

const emit = defineEmits<{
  'update:modelValue': [val: MemberDeleteSwitch]
}>()
</script>

<style scoped>
.form-tip {
  margin-left: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}
</style>
