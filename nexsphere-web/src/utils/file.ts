/**
 * 文件工具类
 * 提供文件格式分类、预览类型判断、文件图标映射等通用能力
 */

/** 文件分类枚举 */
export type FileCategory = 'image' | 'document' | 'spreadsheet' | 'presentation' | 'text' | 'code' | 'archive' | 'audio' | 'video' | 'pdf' | 'other'

/** 文件分类中文名 */
export const FILE_CATEGORY_NAMES: Record<FileCategory, string> = {
  image: '图片',
  document: '文档',
  spreadsheet: '表格',
  presentation: '演示',
  text: '文本',
  code: '代码',
  archive: '压缩包',
  audio: '音频',
  video: '视频',
  pdf: 'PDF',
  other: '其他'
}

/** 各分类对应的文件扩展名 */
const CATEGORY_MAP: Record<FileCategory, string[]> = {
  image: ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico'],
  document: ['doc', 'docx', 'odt', 'rtf'],
  spreadsheet: ['xls', 'xlsx', 'csv', 'ods'],
  presentation: ['ppt', 'pptx', 'odp'],
  text: ['txt', 'md', 'log', 'ini', 'conf', 'cfg'],
  code: ['js', 'ts', 'vue', 'jsx', 'tsx', 'java', 'py', 'go', 'c', 'cpp', 'h', 'hpp', 'cs', 'php', 'rb', 'swift', 'kt', 'rs', 'html', 'htm', 'css', 'scss', 'less', 'sass', 'json', 'xml', 'yaml', 'yml', 'sql', 'sh', 'bat', 'cmd', 'ps1', 'dockerfile', 'gitignore', 'properties'],
  archive: ['zip', 'rar', '7z', 'tar', 'gz', 'bz2', 'xz'],
  audio: ['mp3', 'wav', 'flac', 'aac', 'ogg', 'wma', 'm4a'],
  video: ['mp4', 'avi', 'mkv', 'mov', 'wmv', 'flv', 'webm', 'm4v'],
  pdf: ['pdf'],
  other: []
}

/**
 * 从文件名提取扩展名（不含点，小写）
 */
export function getFileExt(filename: string): string {
  if (!filename) return ''
  const idx = filename.lastIndexOf('.')
  return idx === -1 ? '' : filename.slice(idx + 1).toLowerCase()
}

/**
 * 获取文件分类
 */
export function getFileCategory(filename: string): FileCategory {
  const ext = getFileExt(filename)
  for (const [cat, exts] of Object.entries(CATEGORY_MAP) as [FileCategory, string[]][]) {
    if (exts.includes(ext)) return cat
  }
  return 'other'
}

/**
 * 是否为图片文件
 */
export function isImageFile(filename: string): boolean {
  return getFileCategory(filename) === 'image'
}

/**
 * 是否为文本文件（可直接预览内容）
 */
export function isTextFile(filename: string): boolean {
  const cat = getFileCategory(filename)
  return ['text', 'code'].includes(cat)
}

/**
 * 是否为PDF文件
 */
export function isPdfFile(filename: string): boolean {
  return getFileCategory(filename) === 'pdf'
}

/**
 * 是否支持浏览器直接预览
 */
export function isPreviewable(filename: string): boolean {
  const cat = getFileCategory(filename)
  return ['image', 'text', 'code', 'pdf'].includes(cat)
}

/**
 * 格式化文件大小
 */
export function formatFileSize(size: number | undefined | null): string {
  if (size === undefined || size === null) return '-'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(2) + ' MB'
  return (size / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

/**
 * 获取文件对应的 Element Plus 图标类名（简化映射）
 */
export function getFileIcon(filename: string): string {
  const cat = getFileCategory(filename)
  const map: Record<FileCategory, string> = {
    image: 'Picture',
    document: 'Document',
    spreadsheet: 'Grid',
    presentation: 'DataLine',
    text: 'Document',
    code: 'Document',
    archive: 'Box',
    audio: 'Headset',
    video: 'VideoPlay',
    pdf: 'Document',
    other: 'Document'
  }
  return map[cat] || 'Document'
}
