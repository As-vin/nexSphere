<template>
  <div class="ai-chat-strategy-form">
    <el-form label-width="140px">
      <el-form-item label="智能助手功能">
        <el-switch
          v-model="form.enabled"
          inline-prompt
          active-text="开启"
          inactive-text="关闭"
          style="--el-switch-on-color: var(--color-success)"
        />
        <span class="form-hint">关闭后工作台将不再显示智能助手组件</span>
      </el-form-item>

      <el-form-item label="语音识别">
        <el-switch
          v-model="form.voiceInput"
          inline-prompt
          active-text="开启"
          inactive-text="关闭"
          :disabled="!form.enabled"
          style="--el-switch-on-color: var(--color-success)"
        />
        <span class="form-hint">开启后对话框显示麦克风按钮，点击即可语音输入</span>
      </el-form-item>

      <el-form-item label="对话训练">
        <el-switch
          v-model="form.showTraining"
          inline-prompt
          active-text="开启"
          inactive-text="关闭"
          :disabled="!form.enabled"
        />
        <span class="form-hint">允许系统记录对话内容用于后续训练优化</span>
      </el-form-item>

      <el-form-item label="功能训练">
        <el-switch
          v-model="form.functionTraining"
          inline-prompt
          active-text="开启"
          inactive-text="关闭"
          :disabled="!form.enabled"
        />
        <span class="form-hint">允许系统学习新的功能指令和问答模式</span>
      </el-form-item>

      <el-form-item label="功能说明">
        <div class="feature-desc">
          <p>智能助手组件位于工作台页面，用户可与智能助手进行交互：</p>
          <ul>
            <li>数据查询：今日新增会员、会员总数、会员排行、订单数量、房间状态、营收统计</li>
            <li>页面导航：快速跳转至会员管理、订单管理、房间管理、策略配置、数据看板等模块</li>
            <li>主题切换：通过对话指令切换系统主题风格，支持多轮上下文选择</li>
            <li>系统信息：当前时间、日期、登录用户信息查询</li>
            <li>工具功能：简单数学计算</li>
            <li>闲聊互动：问候、感谢、告别、笑话、心情安抚等</li>
            <li>对话记录：同一次登录期间的对话自动保存，退出登录时持久化到数据库</li>
          </ul>
        </div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { reactive, watch } from 'vue'

export interface CustomQaItem {
  id: string
  question: string
  answer: string
  enabled: boolean
  tags: string[]
}

export interface AiChatStrategy {
  enabled: boolean
  voiceInput: boolean
  showTraining: boolean
  functionTraining: boolean
  style?: 'formal' | 'casual' | 'witty'
  responseMode?: 'quick' | 'normal' | 'detailed'
  customQaList?: CustomQaItem[]
  enabledFunctions?: string[]
}

const props = defineProps<{
  modelValue: AiChatStrategy
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: AiChatStrategy): void
}>()

const form = reactive<AiChatStrategy>({
  enabled: true,
  voiceInput: false,
  showTraining: true,
  functionTraining: true,
  style: 'casual',
  responseMode: 'normal',
  customQaList: [],
  enabledFunctions: [],
  ...props.modelValue
})

// 父组件复原时同步更新内部状态
watch(() => props.modelValue, (newVal) => {
  Object.assign(form, newVal)
}, { deep: true })

watch(form, (val) => {
  emit('update:modelValue', { ...val })
}, { deep: true })
</script>

<style scoped lang="scss">
.ai-chat-strategy-form {
  .form-hint {
    margin-left: 12px;
    font-size: 13px;
    color: var(--text-secondary);
  }

  .feature-desc {
    font-size: 13px;
    color: var(--text-regular);
    line-height: 1.8;

    p {
      margin: 0 0 6px;
    }

    ul {
      margin: 0;
      padding-left: 18px;

      li {
        margin-bottom: 4px;
      }
    }
  }
}
</style>
