<template>
  <div class="image-preview">
    <el-image
      :src="src"
      fit="contain"
      :preview-src-list="[src]"
      preview-teleported
      hide-on-click-modal
      class="preview-img"
    />
  </div>
</template>

<script setup lang="ts">
defineProps<{
  src: string
}>()
</script>

<style scoped lang="scss">
.image-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 120px;
}

.preview-img {
  max-width: 100%;
  max-height: 70vh;
  border-radius: 8px;
  cursor: zoom-in;
}
</style>
