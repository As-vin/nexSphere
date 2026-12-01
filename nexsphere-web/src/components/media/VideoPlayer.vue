<template>
  <div class="video-player">
    <video :src="src" controls class="video-ctrl" />
  </div>
</template>

<script setup lang="ts">
defineProps<{
  src: string
}>()
</script>

<style scoped lang="scss">
.video-player {
  width: 100%;
  display: flex;
  justify-content: center;
  border-radius: 10px;
  overflow: hidden;
  background: #000;
}

.video-ctrl {
  width: 100%;
  max-height: 60vh;
  object-fit: contain;
}
</style>
