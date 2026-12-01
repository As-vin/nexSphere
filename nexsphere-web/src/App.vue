<template>
  <router-view />
</template>

<script setup lang="ts">
/**
 * 根组件
 * 负责全局主题初始化
 */
import { onMounted } from 'vue'
import { useThemeStore } from '@/store/modules/theme'

const themeStore = useThemeStore()

onMounted(() => {
  themeStore.initTheme()
})
</script>

<style lang="scss">
</style>
