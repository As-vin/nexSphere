<template>
  <div class="tool-container fade-in">
    <div class="tool-header glass-card">
      <el-icon size="24" color="var(--accent-blue)"><Timer /></el-icon>
      <h3>时间戳转换</h3>
      <p>时间戳与日期格式互转</p>
    </div>

    <div class="tool-content">
      <!-- 当前时间 -->
      <div class="current-time glass-card">
        <div class="time-display">
          <span class="label">当前时间戳</span>
          <span class="value timestamp" @click="handleCopyTimestamp">{{ currentTimestamp }}</span>
        </div>
        <div class="time-display">
          <span class="label">当前时间</span>
          <span class="value datetime">{{ currentDatetime }}</span>
        </div>
        <el-button size="small" @click="refreshTime">刷新</el-button>
      </div>

      <!-- 转换面板 -->
      <div class="convert-panel">
        <!-- 时间戳转日期 -->
        <div class="convert-card glass-card">
          <h4>时间戳 → 日期</h4>
          <div class="input-group">
            <el-input
              v-model="timestampInput"
              placeholder="输入时间戳（秒或毫秒）"
              @input="handleTimestampInput"
            >
              <template #append>
                <el-select v-model="timestampUnit" style="width: 90px">
                  <el-option label="秒" value="s" />
                  <el-option label="毫秒" value="ms" />
                </el-select>
              </template>
            </el-input>
          </div>
          <div class="result-group">
            <div class="result-item">
              <span class="result-label">本地时间</span>
              <span class="result-value">{{ timestampToLocal }}</span>
            </div>
            <div class="result-item">
              <span class="result-label">UTC 时间</span>
              <span class="result-value">{{ timestampToUtc }}</span>
            </div>
            <div class="result-item">
              <span class="result-label">ISO 8601</span>
              <span class="result-value">{{ timestampToIso }}</span>
            </div>
          </div>
        </div>

        <!-- 日期转时间戳 -->
        <div class="convert-card glass-card">
          <h4>日期 → 时间戳</h4>
          <div class="input-group">
            <el-date-picker
              v-model="datetimeInput"
              type="datetime"
              placeholder="选择日期时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </div>
          <div class="result-group">
            <div class="result-item">
              <span class="result-label">秒级时间戳</span>
              <span class="result-value clickable" @click="handleCopy(dateToTimestampS)">
                {{ dateToTimestampS }}
              </span>
            </div>
            <div class="result-item">
              <span class="result-label">毫秒时间戳</span>
              <span class="result-value clickable" @click="handleCopy(dateToTimestampMs)">
                {{ dateToTimestampMs }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- 常用时间快捷操作 -->
      <div class="quick-actions glass-card">
        <h4>快捷转换</h4>
        <div class="action-btns">
          <el-button @click="setNow">当前时间</el-button>
          <el-button @click="setTodayStart">今天 00:00</el-button>
          <el-button @click="setTodayEnd">今天 23:59</el-button>
          <el-button @click="setTomorrow">明天 00:00</el-button>
          <el-button @click="setYesterday">昨天 00:00</el-button>
          <el-button @click="setLastWeek">一周前</el-button>
          <el-button @click="setLastMonth">一月前</el-button>
          <el-button @click="setLastYear">一年前</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Timer } from '@element-plus/icons-vue'

const currentTimestamp = ref(0)
const currentDatetime = ref('')
const timestampInput = ref('')
const timestampUnit = ref<'s' | 'ms'>('s')
const datetimeInput = ref('')
let timer: ReturnType<typeof setInterval>

function refreshTime() {
  const now = Date.now()
  currentTimestamp.value = Math.floor(now / 1000)
  currentDatetime.value = formatDatetime(new Date())
}

function formatDatetime(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  const s = String(date.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${d} ${h}:${min}:${s}`
}

function handleTimestampInput() {
  // 自动触发转换
}

const timestampToLocal = computed(() => {
  const ts = parseTimestamp()
  if (!ts) return '-'
  return formatDatetime(new Date(ts))
})

const timestampToUtc = computed(() => {
  const ts = parseTimestamp()
  if (!ts) return '-'
  const date = new Date(ts)
  return date.toUTCString()
})

const timestampToIso = computed(() => {
  const ts = parseTimestamp()
  if (!ts) return '-'
  return new Date(ts).toISOString()
})

const dateToTimestampS = computed(() => {
  if (!datetimeInput.value) return '-'
  const ts = new Date(datetimeInput.value).getTime()
  return Math.floor(ts / 1000).toString()
})

const dateToTimestampMs = computed(() => {
  if (!datetimeInput.value) return '-'
  return new Date(datetimeInput.value).getTime().toString()
})

function parseTimestamp(): number | null {
  const val = timestampInput.value.trim()
  if (!val) return null
  const num = parseInt(val, 10)
  if (isNaN(num)) return null
  
  // 自动判断秒/毫秒
  if (timestampUnit.value === 's') {
    return num < 1e12 ? num * 1000 : num
  } else {
    return num
  }
}

function setNow() {
  datetimeInput.value = formatDatetime(new Date())
}

function setTodayStart() {
  const d = new Date()
  d.setHours(0, 0, 0, 0)
  datetimeInput.value = formatDatetime(d)
}

function setTodayEnd() {
  const d = new Date()
  d.setHours(23, 59, 59, 999)
  datetimeInput.value = formatDatetime(d)
}

function setTomorrow() {
  const d = new Date()
  d.setDate(d.getDate() + 1)
  d.setHours(0, 0, 0, 0)
  datetimeInput.value = formatDatetime(d)
}

function setYesterday() {
  const d = new Date()
  d.setDate(d.getDate() - 1)
  d.setHours(0, 0, 0, 0)
  datetimeInput.value = formatDatetime(d)
}

function setLastWeek() {
  const d = new Date()
  d.setDate(d.getDate() - 7)
  datetimeInput.value = formatDatetime(d)
}

function setLastMonth() {
  const d = new Date()
  d.setMonth(d.getMonth() - 1)
  datetimeInput.value = formatDatetime(d)
}

function setLastYear() {
  const d = new Date()
  d.setFullYear(d.getFullYear() - 1)
  datetimeInput.value = formatDatetime(d)
}

function handleCopy(text: string) {
  if (text === '-') return
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制')
  })
}

function handleCopyTimestamp() {
  handleCopy(currentTimestamp.value.toString())
}

onMounted(() => {
  refreshTime()
  timer = setInterval(refreshTime, 1000)
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped lang="scss">
.tool-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 20px;
  overflow-y: auto;
}

.tool-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;

  h3 {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: var(--text-primary);
  }

  p {
    margin: 0;
    margin-left: auto;
    font-size: 13px;
    color: var(--text-secondary);
  }
}

.tool-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.current-time {
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 20px;

  .time-display {
    display: flex;
    flex-direction: column;
    gap: 4px;

    .label {
      font-size: 12px;
      color: var(--text-secondary);
    }

    .value {
      font-size: 20px;
      font-weight: 600;
      font-family: 'Consolas', monospace;
      color: var(--accent-blue);
    }

    .timestamp {
      cursor: pointer;

      &:hover {
        text-decoration: underline;
      }
    }
  }

  .el-button {
    margin-left: auto;
  }
}

.convert-panel {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;

  @media (max-width: 1000px) {
    grid-template-columns: 1fr;
  }
}

.convert-card {
  padding: 20px;

  h4 {
    margin: 0 0 16px;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.input-group {
  margin-bottom: 16px;
}

.result-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.result-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: var(--bg-secondary);
  border-radius: var(--radius-base);

  .result-label {
    font-size: 12px;
    color: var(--text-secondary);
  }

  .result-value {
    font-family: 'Consolas', monospace;
    font-size: 13px;
    color: var(--text-primary);

    &.clickable {
      cursor: pointer;

      &:hover {
        color: var(--accent-blue);
      }
    }
  }
}

.quick-actions {
  padding: 16px 20px;

  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    font-weight: 500;
    color: var(--text-primary);
  }

  .action-btns {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
}
</style>
