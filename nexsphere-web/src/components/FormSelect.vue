<template>
  <el-form-item :class="formItemClass">
    <template #label>
      <span
        style="display: block; width: 100%; height: 100%; text-align: right;"
        @click.stop.prevent
      >
        <span v-if="required" style="color: var(--color-danger); font-weight: 700;">* </span>
        {{ label }}
      </span>
    </template>
    <el-select
      v-bind="$attrs"
      :key="selectKey"
      :style="{ width: width }"
      :teleported="teleported"
      :fit-input-width="fitInputWidth"
    >
      <slot />
    </el-select>
  </el-form-item>
</template>

<script setup lang="ts">
defineOptions({ inheritAttrs: false })

withDefaults(defineProps<{
  label: string
  required?: boolean
  width?: string
  teleported?: boolean
  fitInputWidth?: boolean
  formItemClass?: any
  selectKey?: string
}>(), {
  width: '100%',
  teleported: false,
  fitInputWidth: true
})
</script>
