<template>
  <div class="tool-container fade-in">
    <div class="tool-header glass-card">
      <el-icon size="24" color="var(--accent-blue)"><Clock /></el-icon>
      <h3>CRON 表达式构建器</h3>
      <p>可视化生成和解析 CRON 表达式</p>
    </div>

    <div class="tool-content">
      <!-- 表达式输入 -->
      <div class="expression-panel glass-card">
        <div class="expression-input">
          <label>CRON 表达式</label>
          <el-input
            v-model="cronExpression"
            placeholder="例: 0 0 12 * * ?"
            @input="handleExpressionChange"
          />
        </div>
        <div class="expression-result">
          <span class="result-label">含义：</span>
          <span class="result-value">{{ expressionMeaning }}</span>
        </div>
        <div class="next-runs">
          <span class="result-label">下次执行：</span>
          <div class="run-list">
            <el-tag v-for="(time, idx) in nextRuns" :key="idx" size="small">{{ time }}</el-tag>
          </div>
        </div>
      </div>

      <!-- 快捷模板 -->
      <div class="templates glass-card">
        <h4>常用模板</h4>
        <div class="template-btns">
          <el-button v-for="tpl in templates" :key="tpl.value" @click="applyTemplate(tpl.value)">
            {{ tpl.label }}
            <span class="tpl-expr">{{ tpl.value }}</span>
          </el-button>
        </div>
      </div>

      <!-- 可视化构建器 -->
      <div class="builder-panel glass-card">
        <h4>可视化构建</h4>
        <div class="field-grid">
          <!-- 秒 -->
          <div class="field-item">
            <label>秒</label>
            <el-select v-model="fields.second" @change="buildExpression">
              <el-option label="每秒" value="*" />
              <el-option label="指定" value="specified" />
              <el-option label="周期" value="range" />
            </el-select>
            <el-input v-if="fields.second === 'specified'" v-model="fields.secondVal" placeholder="0-59" @change="buildExpression" />
            <div v-if="fields.second === 'range'" class="range-inputs">
              <el-input v-model="fields.secondStart" placeholder="起始" @change="buildExpression" />
              <el-input v-model="fields.secondEnd" placeholder="结束" @change="buildExpression" />
            </div>
          </div>

          <!-- 分 -->
          <div class="field-item">
            <label>分</label>
            <el-select v-model="fields.minute" @change="buildExpression">
              <el-option label="每分" value="*" />
              <el-option label="指定" value="specified" />
              <el-option label="周期" value="range" />
            </el-select>
            <el-input v-if="fields.minute === 'specified'" v-model="fields.minuteVal" placeholder="0-59" @change="buildExpression" />
            <div v-if="fields.minute === 'range'" class="range-inputs">
              <el-input v-model="fields.minuteStart" placeholder="起始" @change="buildExpression" />
              <el-input v-model="fields.minuteEnd" placeholder="结束" @change="buildExpression" />
            </div>
          </div>

          <!-- 时 -->
          <div class="field-item">
            <label>时</label>
            <el-select v-model="fields.hour" @change="buildExpression">
              <el-option label="每时" value="*" />
              <el-option label="指定" value="specified" />
              <el-option label="周期" value="range" />
            </el-select>
            <el-input v-if="fields.hour === 'specified'" v-model="fields.hourVal" placeholder="0-23" @change="buildExpression" />
            <div v-if="fields.hour === 'range'" class="range-inputs">
              <el-input v-model="fields.hourStart" placeholder="起始" @change="buildExpression" />
              <el-input v-model="fields.hourEnd" placeholder="结束" @change="buildExpression" />
            </div>
          </div>

          <!-- 日 -->
          <div class="field-item">
            <label>日</label>
            <el-select v-model="fields.day" @change="buildExpression">
              <el-option label="每日" value="*" />
              <el-option label="指定" value="specified" />
              <el-option label="周期" value="range" />
              <el-option label="不指定" value="?" />
            </el-select>
            <el-input v-if="fields.day === 'specified'" v-model="fields.dayVal" placeholder="1-31" @change="buildExpression" />
            <div v-if="fields.day === 'range'" class="range-inputs">
              <el-input v-model="fields.dayStart" placeholder="起始" @change="buildExpression" />
              <el-input v-model="fields.dayEnd" placeholder="结束" @change="buildExpression" />
            </div>
          </div>

          <!-- 月 -->
          <div class="field-item">
            <label>月</label>
            <el-select v-model="fields.month" @change="buildExpression">
              <el-option label="每月" value="*" />
              <el-option label="指定" value="specified" />
              <el-option label="周期" value="range" />
            </el-select>
            <el-input v-if="fields.month === 'specified'" v-model="fields.monthVal" placeholder="1-12" @change="buildExpression" />
            <div v-if="fields.month === 'range'" class="range-inputs">
              <el-input v-model="fields.monthStart" placeholder="起始" @change="buildExpression" />
              <el-input v-model="fields.monthEnd" placeholder="结束" @change="buildExpression" />
            </div>
          </div>

          <!-- 周 -->
          <div class="field-item">
            <label>周</label>
            <el-select v-model="fields.week" @change="buildExpression">
              <el-option label="每周" value="*" />
              <el-option label="指定" value="specified" />
              <el-option label="不指定" value="?" />
            </el-select>
            <el-select v-if="fields.week === 'specified'" v-model="fields.weekVal" @change="buildExpression">
              <el-option label="周日" value="1" />
              <el-option label="周一" value="2" />
              <el-option label="周二" value="3" />
              <el-option label="周三" value="4" />
              <el-option label="周四" value="5" />
              <el-option label="周五" value="6" />
              <el-option label="周六" value="7" />
            </el-select>
          </div>
        </div>
      </div>

      <!-- 复制按钮 -->
      <div class="action-panel">
        <el-button type="primary" size="large" @click="handleCopy">复制表达式</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock } from '@element-plus/icons-vue'

const cronExpression = ref('0 0 12 * * ?')
const expressionMeaning = ref('')
const nextRuns = ref<string[]>([])

const fields = reactive({
  second: '*' as string,
  secondVal: '',
  secondStart: '',
  secondEnd: '',
  minute: '*' as string,
  minuteVal: '',
  minuteStart: '',
  minuteEnd: '',
  hour: '*' as string,
  hourVal: '',
  hourStart: '',
  hourEnd: '',
  day: '*' as string,
  dayVal: '',
  dayStart: '',
  dayEnd: '',
  month: '*' as string,
  monthVal: '',
  monthStart: '',
  monthEnd: '',
  week: '?' as string,
  weekVal: ''
})

const templates = [
  { label: '每秒', value: '* * * * * ?' },
  { label: '每分钟', value: '0 * * * * ?' },
  { label: '每小时', value: '0 0 * * * ?' },
  { label: '每天中午', value: '0 0 12 * * ?' },
  { label: '每天凌晨', value: '0 0 0 * * ?' },
  { label: '每周一', value: '0 0 0 ? * 2' },
  { label: '每月1号', value: '0 0 0 1 * ?' },
  { label: '每5分钟', value: '0 0/5 * * * ?' },
  { label: '每30分钟', value: '0 0/30 * * * ?' },
  { label: '工作日每小时', value: '0 0 * ? * 2-6' }
]

function buildExpression() {
  const parts: string[] = []
  
  // 秒
  if (fields.second === '*') parts.push('*')
  else if (fields.second === 'specified') parts.push(fields.secondVal || '0')
  else if (fields.second === 'range') parts.push(`${fields.secondStart || '0'}/${fields.secondEnd || '0'}`)
  else parts.push('0')
  
  // 分
  if (fields.minute === '*') parts.push('*')
  else if (fields.minute === 'specified') parts.push(fields.minuteVal || '0')
  else if (fields.minute === 'range') parts.push(`${fields.minuteStart || '0'}/${fields.minuteEnd || '0'}`)
  else parts.push('0')
  
  // 时
  if (fields.hour === '*') parts.push('*')
  else if (fields.hour === 'specified') parts.push(fields.hourVal || '0')
  else if (fields.hour === 'range') parts.push(`${fields.hourStart || '0'}/${fields.hourEnd || '0'}`)
  else parts.push('0')
  
  // 日
  if (fields.day === '*') parts.push('*')
  else if (fields.day === '?') parts.push('?')
  else if (fields.day === 'specified') parts.push(fields.dayVal || '1')
  else if (fields.day === 'range') parts.push(`${fields.dayStart || '1'}/${fields.dayEnd || '1'}`)
  
  // 月
  if (fields.month === '*') parts.push('*')
  else if (fields.month === 'specified') parts.push(fields.monthVal || '1')
  else if (fields.month === 'range') parts.push(`${fields.monthStart || '1'}/${fields.monthEnd || '1'}`)
  else parts.push('*')
  
  // 周
  if (fields.week === '*') parts.push('*')
  else if (fields.week === '?') parts.push('?')
  else if (fields.week === 'specified') parts.push(fields.weekVal || '1')
  
  cronExpression.value = parts.join(' ')
  parseMeaning()
}

function handleExpressionChange() {
  parseMeaning()
}

function parseMeaning() {
  const expr = cronExpression.value.trim()
  if (!expr) {
    expressionMeaning.value = '请输入 CRON 表达式'
    nextRuns.value = []
    return
  }
  
  const parts = expr.split(/\s+/)
  if (parts.length < 6) {
    expressionMeaning.value = '表达式格式不正确（至少 6 位）'
    nextRuns.value = []
    return
  }
  
  const meanings: string[] = []
  const [second, minute, hour, day, month, week] = parts
  
  if (second === '*' && minute === '*' && hour === '*') meanings.push('每秒执行')
  else if (second === '0' && minute === '*' && hour === '*') meanings.push('每分钟执行')
  else if (second === '0' && minute !== '*' && hour === '*') {
    if (minute.includes('/')) meanings.push(`每 ${minute.split('/')[1]} 分钟执行`)
    else meanings.push(`第 ${minute} 分钟执行`)
  }
  else meanings.push(`${hour}时 ${minute}分 ${second}秒`)
  
  if (day !== '*' && day !== '?') meanings.push(`每月第 ${day} 天`)
  if (month !== '*') meanings.push(`${month} 月`)
  if (week !== '*' && week !== '?') {
    const weekNames: Record<string, string> = { '1': '日', '2': '一', '3': '二', '4': '三', '5': '四', '6': '五', '7': '六' }
    meanings.push(`每周${weekNames[week] || week}`)
  }
  
  expressionMeaning.value = meanings.join('，') || '自定义规则'
  
  // 计算下次执行时间（简化版）
  calculateNextRuns()
}

function calculateNextRuns() {
  const runs: string[] = []
  const now = new Date()
  
  // 简化计算，只给出大概的下次执行时间
  for (let i = 0; i < 5; i++) {
    const next = new Date(now.getTime() + (i + 1) * 60000)
    runs.push(formatTime(next))
  }
  
  nextRuns.value = runs
}

function formatTime(date: Date): string {
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  const h = String(date.getHours()).padStart(2, '0')
  const min = String(date.getMinutes()).padStart(2, '0')
  return `${m}-${d} ${h}:${min}`
}

function applyTemplate(expr: string) {
  cronExpression.value = expr
  parseMeaning()
}

function handleCopy() {
  navigator.clipboard.writeText(cronExpression.value).then(() => {
    ElMessage.success('已复制表达式')
  })
}

// 初始化
parseMeaning()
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

.expression-panel {
  padding: 20px;

  .expression-input {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 16px;

    label {
      font-size: 14px;
      font-weight: 500;
      color: var(--text-primary);
      min-width: 100px;
    }

    .el-input {
      flex: 1;

      :deep(.el-input__inner) {
        font-family: 'Consolas', monospace;
        font-size: 15px;
      }
    }
  }

  .expression-result,
  .next-runs {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 10px;

    .result-label {
      font-size: 13px;
      color: var(--text-secondary);
      min-width: 70px;
    }

    .result-value {
      font-size: 14px;
      color: var(--accent-blue);
      font-weight: 500;
    }

    .run-list {
      display: flex;
      gap: 8px;
      flex-wrap: wrap;
    }
  }
}

.templates {
  padding: 16px 20px;

  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    font-weight: 500;
    color: var(--text-primary);
  }

  .template-btns {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;

    .el-button {
      .tpl-expr {
        margin-left: 6px;
        font-size: 11px;
        color: var(--text-muted);
        font-family: 'Consolas', monospace;
      }
    }
  }
}

.builder-panel {
  padding: 20px;

  h4 {
    margin: 0 0 16px;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.field-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;

  @media (max-width: 1000px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
}

.field-item {
  display: flex;
  flex-direction: column;
  gap: 8px;

  label {
    font-size: 13px;
    font-weight: 500;
    color: var(--text-primary);
  }

  .range-inputs {
    display: flex;
    gap: 8px;
  }
}

.action-panel {
  display: flex;
  justify-content: center;
  padding: 10px 0;
}
</style>
