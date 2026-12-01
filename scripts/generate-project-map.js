/**
 * 项目地图自动生成脚本
 * 扫描项目目录结构 + 解析文件注释，生成 项目地图.md
 * 使用方式: node scripts/generate-project-map.js
 */

const fs = require('fs')
const path = require('path')

const ROOT_DIR = path.join(__dirname, '..')
const OUTPUT_FILE = path.join(ROOT_DIR, '项目地图.md')

const EXCLUDE_DIRS = new Set([
  '.git', '.idea', 'node_modules', 'target', 'dist', '.vscode',
  'logs', 'coverage', 'build'
])

const EXCLUDE_FILES = new Set([
  '.gitignore', '.gitattributes', '.editorconfig', '.npmrc',
  'package-lock.json', 'yarn.lock', 'pnpm-lock.yaml'
])

/**
 * 递归扫描目录，返回树形结构
 */
function scanDir(dir, options = {}) {
  const { maxDepth = 10, currentDepth = 0 } = options
  if (currentDepth > maxDepth) return []

  const items = fs.readdirSync(dir, { withFileTypes: true })
  const result = []

  for (const item of items) {
    if (item.name.startsWith('.') && item.name !== '.env') continue
    if (EXCLUDE_DIRS.has(item.name)) continue

    const fullPath = path.join(dir, item.name)
    const relPath = path.relative(ROOT_DIR, fullPath).replace(/\\/g, '/')

    if (item.isDirectory()) {
      const children = scanDir(fullPath, {
        ...options,
        currentDepth: currentDepth + 1
      })
      result.push({ type: 'dir', name: item.name, path: relPath, children })
    } else {
      if (EXCLUDE_FILES.has(item.name)) continue
      result.push({ type: 'file', name: item.name, path: relPath })
    }
  }

  return result
}

/**
 * 从文件提取首行注释描述
 */
function extractFileComment(filePath) {
  try {
    const content = fs.readFileSync(filePath, 'utf-8')
    const ext = path.extname(filePath)

    if (ext === '.java') {
      // 优先提取 public class/interface/enum 前的 Javadoc
      const classMatch = content.match(
        /\/\*\*([\s\S]*?)\*\/\s*(?:@[\w\(\)"=\s,{}\/\.-]+\s*)*public\s+(?:class|interface|enum)\s+\w+/
      )
      if (classMatch) {
        const lines = classMatch[1]
          .split('\n')
          .map(l => l.replace(/^\s*\*\s?/, '').trim())
          .filter(l => l.length > 0 && !l.startsWith('@'))
        return lines[0] || ''
      }
    }

    if (ext === '.vue') {
      // 提取 script setup 前的 Javadoc
      const scriptMatch = content.match(
        /\/\*\*([\s\S]*?)\*\/\s*<script\s+setup/
      )
      if (scriptMatch) {
        const lines = scriptMatch[1]
          .split('\n')
          .map(l => l.replace(/^\s*\*\s?/, '').trim())
          .filter(l => l.length > 0 && !l.startsWith('@'))
        return lines[0] || ''
      }
      // 提取 template 前的 HTML 注释
      const tmplMatch = content.match(/<!--\s*\n?([\s\S]*?)\n?-->\s*<template>/)
      if (tmplMatch) {
        const firstLine = tmplMatch[1].split('\n')[0].trim()
        if (firstLine) return firstLine
      }
    }

    if (ext === '.ts' || ext === '.js') {
      const match = content.match(/\/\*\*([\s\S]*?)\*\//)
      if (match) {
        const lines = match[1]
          .split('\n')
          .map(l => l.replace(/^\s*\*\s?/, '').trim())
          .filter(l => l.length > 0 && !l.startsWith('@'))
        return lines[0] || ''
      }
    }

    if (ext === '.md') {
      const match = content.match(/^#\s+(.+)/)
      if (match) return match[1]
    }
  } catch (e) {
    // 忽略读取失败
  }
  return ''
}

/**
 * 生成 ASCII 树形目录图
 */
function generateTree(items, prefix = '') {
  let result = ''
  const dirs = items.filter(i => i.type === 'dir')
  const files = items.filter(i => i.type === 'file')
  const all = [...dirs, ...files]

  for (let i = 0; i < all.length; i++) {
    const item = all[i]
    const isLast = i === all.length - 1
    const connector = isLast ? '└── ' : '├── '
    const childPrefix = isLast ? '    ' : '│   '

    if (item.type === 'dir') {
      result += `${prefix}${connector}${item.name}/\n`
      if (item.children && item.children.length > 0) {
        result += generateTree(item.children, prefix + childPrefix)
      }
    } else {
      const comment = extractFileComment(path.join(ROOT_DIR, item.path))
      const suffix = comment ? `  # ${comment}` : ''
      result += `${prefix}${connector}${item.name}${suffix}\n`
    }
  }

  return result
}

/**
 * 生成后端模块职责详情
 */
function generateBackendModules() {
  const serverDir = path.join(ROOT_DIR, 'nexsphere-server')
  const modules = []

  const items = fs.readdirSync(serverDir, { withFileTypes: true })
  for (const item of items) {
    if (!item.isDirectory() || item.name === 'target') continue

    const modulePath = path.join(serverDir, item.name)
    const srcPath = path.join(
      modulePath, 'src', 'main', 'java', 'com', 'smart', 'platform'
    )

    // 从 pom.xml 提取模块描述
    let description = ''
    const pomPath = path.join(modulePath, 'pom.xml')
    if (fs.existsSync(pomPath)) {
      const pomContent = fs.readFileSync(pomPath, 'utf-8')
      const descMatch = pomContent.match(/<description>([^<]*)<\/description>/)
      if (descMatch) description = descMatch[1]
    }

    // 扫描核心类
    const coreClasses = []
    let fileCount = 0

    function scanJava(dir) {
      const files = fs.readdirSync(dir, { withFileTypes: true })
      for (const f of files) {
        const fp = path.join(dir, f.name)
        if (f.isDirectory()) {
          scanJava(fp)
        } else if (f.name.endsWith('.java')) {
          fileCount++
          const baseName = f.name.replace('.java', '')
          if (
            baseName.endsWith('Controller') ||
            baseName.endsWith('Service') ||
            baseName.endsWith('Mapper') ||
            baseName === 'AdminApplication'
          ) {
            const comment = extractFileComment(fp)
            if (comment) {
              coreClasses.push({ name: baseName, comment })
            }
          }
        }
      }
    }

    if (fs.existsSync(srcPath)) {
      try {
        scanJava(srcPath)
      } catch (e) {
        // 忽略扫描异常
      }
    }

    modules.push({
      name: item.name,
      description,
      fileCount,
      coreClasses: coreClasses.slice(0, 6)
    })
  }

  return modules
}

/**
 * 生成前端页面列表
 */
function generateFrontendPages() {
  const viewsDir = path.join(ROOT_DIR, 'nexsphere-web', 'src', 'views')
  const pages = []

  function scanViews(dir, parentPath = '') {
    if (!fs.existsSync(dir)) return
    const items = fs.readdirSync(dir, { withFileTypes: true })
    for (const item of items) {
      const fullPath = path.join(dir, item.name)
      if (item.isDirectory()) {
        scanViews(fullPath, parentPath + item.name + '/')
      } else if (item.name.endsWith('.vue')) {
        const comment = extractFileComment(fullPath)
        pages.push({
          path: parentPath + item.name,
          name: item.name.replace('.vue', ''),
          comment
        })
      }
    }
  }

  scanViews(viewsDir)
  return pages
}

/**
 * 生成前端组件列表
 */
function generateFrontendComponents() {
  const compsDir = path.join(ROOT_DIR, 'nexsphere-web', 'src', 'components')
  const components = []

  function scanComponents(dir, parentPath = '') {
    if (!fs.existsSync(dir)) return
    const items = fs.readdirSync(dir, { withFileTypes: true })
    for (const item of items) {
      const fullPath = path.join(dir, item.name)
      if (item.isDirectory()) {
        scanComponents(fullPath, parentPath + item.name + '/')
      } else if (item.name.endsWith('.vue')) {
        const comment = extractFileComment(fullPath)
        components.push({
          path: parentPath + item.name,
          name: item.name.replace('.vue', ''),
          comment
        })
      }
    }
  }

  scanComponents(compsDir)
  return components
}

/**
 * 生成 Markdown 文档
 */
function generateMarkdown() {
  let md = '# NexSphere 项目地图\n\n'
  md += '> **文档定位**: 项目代码工程结构、模块职责、文件用途的全景地图\n'
  md += '> **生成方式**: 基于 AST 语法解析、目录结构、文件注释全自动生成\n'
  md += '> **更新机制**: 架构、目录重构后自动刷新\n'
  md += '> **禁止行为**: 手动维护结构说明\n\n'
  md += '---\n\n'
  md += '## 自动化生成说明\n\n'
  md += '本文档通过 AST 语法树 + 目录结构 + 文件注释脚本自动生成，**禁止手动编写或修改**。\n\n'
  md += '### 生成命令\n\n'
  md += '```bash\n'
  md += '# 自动生成最新项目地图（Node.js 脚本）\n'
  md += 'node scripts/generate-project-map.js\n'
  md += '# 或一键生成全部文档\n'
  md += 'node scripts/generate-docs.js\n'
  md += '```\n\n'
  md += '### 文档能力\n\n'
  md += '- 自动解析模块功能、文件用途、职责边界\n'
  md += '- 直观展示每个目录、每个文件的职责与归属\n'
  md += '- 新人快速上手、代码评审、架构巡检核心依据\n\n'
  md += '---\n\n'

  // 项目根目录结构
  md += '## 项目根目录结构\n\n'
  md += '```\n'
  const rootItems = scanDir(ROOT_DIR, { exclude: ['scripts'], maxDepth: 2 })
  md += generateTree(rootItems)
  md += '```\n\n'
  md += '---\n\n'

  // 后端模块职责
  md += '## 后端模块职责\n\n'
  const modules = generateBackendModules()
  for (const mod of modules) {
    md += `### ${mod.name}\n\n`
    if (mod.description) {
      md += `- **描述**: ${mod.description}\n`
    }
    md += `- **Java 文件数**: ${mod.fileCount}\n`
    if (mod.coreClasses.length > 0) {
      md += '- **核心类**:\n'
      for (const cls of mod.coreClasses) {
        md += `  - \`${cls.name}\` — ${cls.comment}\n`
      }
    }
    md += '\n'
  }
  md += '---\n\n'

  // 前端页面
  md += '## 前端页面清单 (views)\n\n'
  md += '| 页面路径 | 说明 |\n'
  md += '|----------|------|\n'
  const pages = generateFrontendPages()
  for (const page of pages) {
    md += `| ${page.path} | ${page.comment} |\n`
  }
  md += '\n---\n\n'

  // 前端组件
  md += '## 前端组件清单 (components)\n\n'
  md += '| 组件路径 | 说明 |\n'
  md += '|----------|------|\n'
  const components = generateFrontendComponents()
  for (const comp of components) {
    md += `| ${comp.path} | ${comp.comment} |\n`
  }
  md += '\n---\n\n'

  // 数据库脚本
  md += '## 数据库脚本\n\n'
  md += '- **路径**: `database/database.sql`\n'
  md += '- **规范**: 仅追加、不删除、不修改历史语句\n'
  md += '- **要求**: 每条 SQL 变更必须携带日期 + 变更说明 + 功能场景\n\n'
  md += '---\n\n'

  md += `> **生成时间**: ${new Date().toLocaleString('zh-CN', { timeZone: 'Asia/Shanghai' })}\n`
  md += '> **脚本路径**: `scripts/generate-project-map.js`\n'
  md += '> **说明**: 架构或目录调整后，请执行 `node scripts/generate-project-map.js` 重新生成本文档\n'

  return md
}

function main() {
  console.log('[项目地图生成] 开始扫描项目结构...')
  const markdown = generateMarkdown()
  fs.writeFileSync(OUTPUT_FILE, markdown, 'utf-8')
  console.log(`[项目地图生成] 文档已生成: ${OUTPUT_FILE}`)
}

main()
