<template>
  <div class="doc-preview">
    <div v-if="isMarkdown" class="md-content" v-html="renderedHtml" />
    <div v-else-if="isHtml" class="html-content" v-html="content" />
    <div v-else class="plain-content">
      <pre>{{ content }}</pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { md2html } from '@/utils/markdown'

const props = defineProps<{
  content: string
  format?: 'markdown' | 'html' | 'auto'
}>()

const isMarkdown = computed(() => {
  if (props.format === 'markdown') return true
  if (props.format === 'html') return false
  // auto detect
  const c = props.content || ''
  return /^#{1,6}\s|^\*\*|^\[.*\]\(|^```|^>\s|^-\s/.test(c)
})

const isHtml = computed(() => props.format === 'html')

const renderedHtml = computed(() => md2html(props.content || ''))
</script>

<style scoped lang="scss">
.doc-preview {
  padding: 16px;
  background: var(--bg-container);
  border-radius: 8px;
  min-height: 120px;
}

.md-content {
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.8;

  :deep(h1) { font-size: 22px; margin: 12px 0 8px; font-weight: 600; }
  :deep(h2) { font-size: 19px; margin: 10px 0 6px; font-weight: 600; }
  :deep(h3) { font-size: 16px; margin: 8px 0 4px; font-weight: 600; }
  :deep(p) { margin: 6px 0; }
  :deep(ul, ol) { margin: 6px 0; padding-left: 20px; }
  :deep(li) { margin: 3px 0; }
  :deep(blockquote) { margin: 8px 0; padding: 8px 12px; border-left: 3px solid var(--color-primary); background: var(--bg-secondary); border-radius: 0 6px 6px 0; color: var(--text-secondary); }
  :deep(pre) { margin: 8px 0; padding: 10px 12px; background: var(--bg-secondary); border-radius: 6px; overflow-x: auto; }
  :deep(code) { font-family: 'Fira Code', 'Consolas', monospace; font-size: 13px; background: var(--bg-secondary); padding: 2px 5px; border-radius: 4px; }
  :deep(pre code) { background: none; padding: 0; }
  :deep(img) { max-width: 100%; border-radius: 6px; margin: 8px 0; }
  :deep(a) { color: var(--color-primary); text-decoration: none; }
  :deep(hr) { border: none; border-top: 1px solid var(--border-color); margin: 12px 0; }
}

.html-content {
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.8;
  :deep(img) { max-width: 100%; border-radius: 6px; }
}

.plain-content {
  pre {
    margin: 0;
    font-family: 'Fira Code', 'Consolas', monospace;
    font-size: 13px;
    line-height: 1.7;
    color: var(--text-primary);
    white-space: pre-wrap;
    word-break: break-word;
  }
}
</style>
