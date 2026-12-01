/**
 * 简易 Markdown 解析器
 * 将 Markdown 文本转换为 HTML 字符串
 */

export function md2html(md: string): string {
  if (!md) return ''

  let html = md
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')

  // 代码块 ```...```
  html = html.replace(/```(\w*)\n?([\s\S]*?)```/g, (_, lang, code) => {
    return `<pre class="md-code-block"><code class="language-${lang || 'text'}">${code.trim()}</code></pre>`
  })

  // 行内代码 `code`
  html = html.replace(/`([^`]+)`/g, '<code class="md-inline-code">$1</code>')

  // 标题 ##### -> h5, #### -> h4, ### -> h3, ## -> h2, # -> h1
  html = html.replace(/^###### (.*$)/gim, '<h6>$1</h6>')
  html = html.replace(/^##### (.*$)/gim, '<h5>$1</h5>')
  html = html.replace(/^#### (.*$)/gim, '<h4>$1</h4>')
  html = html.replace(/^### (.*$)/gim, '<h3>$1</h3>')
  html = html.replace(/^## (.*$)/gim, '<h2>$1</h2>')
  html = html.replace(/^# (.*$)/gim, '<h1>$1</h1>')

  // 粗体 **text**
  html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')

  // 斜体 *text*（排除已被替换的粗体和列表标记）
  html = html.replace(/(?<!\*)\*(?!\*)(.*?)\*(?!\*)/g, '<em>$1</em>')

  // 删除线 ~~text~~
  html = html.replace(/~~(.*?)~~/g, '<del>$1</del>')

  // 图片 ![alt](url)
  html = html.replace(/!\[(.*?)\]\((.*?)\)/g, '<img src="$2" alt="$1" class="md-image" />')

  // 链接 [text](url)
  html = html.replace(/\[(.*?)\]\((.*?)\)/g, '<a href="$2" target="_blank" class="md-link">$1</a>')

  // 引用 > text
  html = html.replace(/^> (.*$)/gim, '<blockquote class="md-quote">$1</blockquote>')

  // 合并连续的 blockquote
  html = html.replace(/(<blockquote[^>]*>[\s\S]*?<\/blockquote>\n?)+/g, (match) => {
    const inner = match.replace(/<\/?blockquote[^>]*>/g, '').trim()
    return `<blockquote class="md-quote">${inner.replace(/\n/g, '<br/>')}</blockquote>\n`
  })

  // 无序列表 - 或 *
  html = html.replace(/(^|\n)[\*\-] (.*)/g, '$1<li class="md-li">$2</li>')
  html = html.replace(/(<li[^>]*>[\s\S]*?<\/li>\n?)+/g, (match) => {
    return `<ul class="md-ul">${match}</ul>\n`
  })

  // 有序列表 1. 2. 等
  html = html.replace(/(^|\n)\d+\. (.*)/g, '$1<li class="md-li">$2</li>')
  html = html.replace(/(<li[^>]*>[\s\S]*?<\/li>\n?)+/g, (match) => {
    if (match.includes('<ul')) return match
    return `<ol class="md-ol">${match}</ol>\n`
  })

  // 分隔线 --- 或 *** 或 ___
  const lines = html.split('\n')
  html = lines.map(l => {
    if (/^(---+|\*\*\*|___)$/.test(l.trim())) return '<hr class="md-hr" />'
    return l
  }).join('\n')

  // 段落：按空行分段
  const blocks = html.split(/\n\n+/)
  html = blocks
    .map((block) => {
      const trimmed = block.trim()
      if (!trimmed) return ''
      // 已包裹的标签不再处理
      if (/^<(h[1-6]|ul|ol|blockquote|pre|hr|li)/i.test(trimmed)) return trimmed
      // 将单行换行转为 <br/>
      const content = trimmed.replace(/\n/g, '<br/>')
      return `<p class="md-p">${content}</p>`
    })
    .filter(Boolean)
    .join('\n')

  return html
}
