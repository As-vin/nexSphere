<template>
  <el-form :model="modelValue" label-width="100px">
    <el-row :gutter="16">
      <el-col :span="4">
        <el-form-item label="预览">
          <el-tag size="large" style="width: 100%; justify-content: center; font-weight: 600">{{ preview }}</el-tag>
        </el-form-item>
      </el-col>
      <el-col :span="5">
        <el-form-item label="编号前缀">
          <el-input v-model="modelValue.prefix" placeholder="如：HY" maxlength="10" />
        </el-form-item>
      </el-col>
      <el-col :span="5">
        <el-form-item label="起始序号">
          <el-input-number v-model="modelValue.startNum" :min="1" style="width: 100%" />
        </el-form-item>
      </el-col>
      <el-col :span="5">
        <el-form-item label="序号长度">
          <el-input-number v-model="modelValue.length" :min="1" :max="10" style="width: 100%" />
        </el-form-item>
      </el-col>
      <el-col :span="5">
        <el-form-item label="允许重复">
          <el-switch
            :model-value="modelValue.allowDuplicate ?? false"
            :active-value="true"
            :inactive-value="false"
            @update:model-value="val => emit('update:modelValue', { ...modelValue, allowDuplicate: Boolean(val) })"
          />
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface MemberNoRule {
  prefix: string
  startNum: number
  length: number
  allowDuplicate: boolean
}

const props = defineProps<{
  modelValue: MemberNoRule
}>()

const emit = defineEmits<{
  'update:modelValue': [val: MemberNoRule]
}>()

const preview = computed(() => {
  const { prefix, startNum, length } = props.modelValue
  return prefix + String(startNum).padStart(length, '0')
})
</script>
