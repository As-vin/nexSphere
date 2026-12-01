<template>
  <el-form :model="modelValue" label-width="140px">
    <el-form-item label="每消费">
      <el-input-number v-model="modelValue.rate" :min="1" :precision="0" style="width: 150px" />
      <span class="form-tip">元积1分，不足部分不计积分</span>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
interface PointsRule {
  rate: number
}

defineProps<{
  modelValue: PointsRule
}>()

defineEmits<{
  'update:modelValue': [val: PointsRule]
}>()
</script>

<style scoped>
.form-tip {
  margin-left: 12px;
  color: var(--text-secondary);
  font-size: 13px;
}
</style>
