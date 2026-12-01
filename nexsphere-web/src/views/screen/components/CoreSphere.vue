<template>
  <div class="core-sphere">
    <div class="sphere-wrap">
      <div class="sphere">
        <div class="ring r1"></div>
        <div class="ring r2"></div>
        <div class="ring r3"></div>
        <div class="core">
          <span class="core-text">Nex</span>
        </div>
      </div>
    </div>
    <div class="orbit-data">
      <div class="orbit-item" v-for="(item, i) in orbitItems" :key="i" :style="item.style">
        <span class="dot"></span>
        <span class="orbit-label">{{ item.label }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const orbitItems = [
  { label: '实时营收', style: { top: '10%', left: '5%' } },
  { label: '会员增长', style: { top: '15%', right: '8%' } },
  { label: '订单处理', style: { bottom: '20%', left: '10%' } },
  { label: '设备状态', style: { bottom: '15%', right: '5%' } }
]
</script>

<style scoped lang="scss">
.core-sphere {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sphere-wrap {
  position: relative;
  width: 220px;
  height: 220px;
}

.sphere {
  position: relative;
  width: 100%;
  height: 100%;
  transform-style: preserve-3d;
  animation: rotateSphere 12s linear infinite;
}

.ring {
  position: absolute;
  top: 50%;
  left: 50%;
  border: 1px solid rgba(0, 200, 255, 0.2);
  border-radius: 50%;
  transform: translate(-50%, -50%);

  &.r1 {
    width: 100%;
    height: 100%;
    animation: pulse 3s ease-in-out infinite;
  }

  &.r2 {
    width: 70%;
    height: 70%;
    border-color: rgba(0, 200, 255, 0.35);
    animation: pulse 3s ease-in-out infinite 0.5s;
  }

  &.r3 {
    width: 40%;
    height: 40%;
    border-color: rgba(0, 200, 255, 0.5);
    animation: pulse 3s ease-in-out infinite 1s;
  }
}

.core {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 60px;
  height: 60px;
  background: radial-gradient(circle, rgba(0, 180, 255, 0.4), rgba(0, 80, 180, 0.1));
  border-radius: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 30px rgba(0, 150, 255, 0.3);
  animation: breathe 3s ease-in-out infinite;

  .core-text {
    font-size: 12px;
    font-weight: 700;
    color: var(--accent-blue);
    letter-spacing: 1px;
  }
}

.orbit-data {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.orbit-item {
  position: absolute;
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(0, 20, 50, 0.6);
  border: 1px solid rgba(0, 180, 255, 0.15);
  padding: 4px 10px;
  border-radius: 4px;
  animation: float 4s ease-in-out infinite;

  &:nth-child(2) { animation-delay: 1s; }
  &:nth-child(3) { animation-delay: 2s; }
  &:nth-child(4) { animation-delay: 3s; }

  .dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: var(--accent-blue);
    box-shadow: 0 0 6px var(--accent-blue);
  }

  .orbit-label {
    font-size: 11px;
    color: var(--text-secondary);
  }
}

@keyframes rotateSphere {
  from { transform: rotateY(0deg); }
  to { transform: rotateY(360deg); }
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.6; }
  50% { transform: translate(-50%, -50%) scale(1.05); opacity: 1; }
}

@keyframes breathe {
  0%, 100% { box-shadow: 0 0 20px rgba(0, 150, 255, 0.2); }
  50% { box-shadow: 0 0 40px rgba(0, 150, 255, 0.5); }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}
</style>
