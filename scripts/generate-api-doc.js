/**
 * API 文档自动生成脚本
 * 扫描后端所有 Controller，解析 Javadoc + Spring 注解，生成 API文档.md
 * 使用方式: node scripts/generate-api-doc.js
 */

const fs = require('fs')
const path = require('path')

const SERVER_DIR = path.join(__dirname, '..', 'nexsphere-server')
const OUTPUT_FILE = path.join(__dirname, '..', 'API文档.md')

/**
 * 递归查找所有 Controller.java 文件
 */
function findControllers(dir, files = []) {
  const items = fs.readdirSync(dir, { withFileTypes: true })
  for (const item of items) {
    const fullPath = path.join(dir, item.name)
    if (item.isDirectory() && item.name !== 'target') {
      findControllers(fullPath, files)
    } else if (item.isFile() && item.name.endsWith('Controller.java')) {
      files.push(fullPath)
    }
  }
  return files
}

/**
 * 清理 Javadoc 中的 HTML 标签和 Javadoc 内联标签
 */
function cleanJavadoc(text) {
  return text
    .replace(/\{@link\s+[^}]+\}/g, '')
    .replace(/\{@code\s+[^}]+\}/g, '')
    .replace(/<\/?[a-zA-Z][^>]*>/g, '')
    .replace(/\s+/g, ' ')
    .trim()
}

/**
 * 解析 Javadoc 注释块
 */
function parseDocComment(block) {
  const lines = block
    .split('\n')
    .map(l => l.replace(/^\s*\*\s?/, '').trim())
    .filter(l => l.length > 0)

  let description = ''
  let brief = ''
  const params = {}
  let returns = ''

  for (const line of lines) {
    const paramMatch = line.match(/^@param\s+(\w+)\s+(.*)/)
    if (paramMatch) {
      params[paramMatch[1]] = cleanJavadoc(paramMatch[2])
      continue
    }
    const returnMatch = line.match(/^@return\s+(.*)/)
    if (returnMatch) {
      returns = cleanJavadoc(returnMatch[1])
      continue
    }
    if (!line.startsWith('@')) {
      // brief 取第一个非 HTML 标签的纯文本行（通常为第一行功能简述）
      if (!brief && !line.match(/^<\/?[a-zA-Z]/)) {
        brief = cleanJavadoc(line)
      }
      description += (description ? ' ' : '') + line
    }
  }

  const fullDesc = cleanJavadoc(description)

  return {
    description: fullDesc,
    brief: brief || fullDesc.split(/[。\.\n]/)[0].trim(),
    params,
    returns
  }
}

/**
 * 分割方法参数字符串，正确处理泛型中的逗号
 */
function splitParams(paramsStr) {
  const params = []
  let depth = 0
  let current = ''
  for (const ch of paramsStr) {
    if (ch === '<') depth++
    else if (ch === '>') depth--
    else if (ch === ',' && depth === 0) {
      params.push(current.trim())
      current = ''
      continue
    }
    current += ch
  }
  if (current.trim()) params.push(current.trim())
  return params
}

/**
 * 解析单个 Controller 文件
 */
function parseController(filePath) {
  const content = fs.readFileSync(filePath, 'utf-8')

  // 类级 RequestMapping 前缀
  const classMappingMatch = content.match(/@RequestMapping\("([^"]+)"\)/)
  const prefix = classMappingMatch ? classMappingMatch[1] : ''

  // 类名与类 Javadoc
  const classMatch = content.match(
    /\/\*\*([\s\S]*?)\*\/\s*(?:@[\w\(\)"=\s,{}\/\.-]+\s*)*public\s+class\s+(\w+)/
  )
  const className = classMatch ? classMatch[2] : path.basename(filePath, '.java')
  const classDoc = classMatch ? parseDocComment(classMatch[1]) : { description: '' }

  // 定位类声明位置，只从类体内部搜索方法，避免方法正则将类 Javadoc 误识别为方法 Javadoc
  const classDeclIndex = content.search(/public\s+class\s+\w+\s*\{/)
  const methodSearchContent = classDeclIndex > 0 ? content.slice(classDeclIndex) : content

  // 提取所有公开方法（Javadoc + 注解 + public 签名）
  const methodRegex =
    /\/\*\*([\s\S]*?)\*\/\s*((?:@\w+(?:\([^)]*\))?\s*)+)public\s+([\w<>,\s]+)\s+(\w+)\s*\(([^)]*)\)/g

  const methods = []
  let m
  while ((m = methodRegex.exec(methodSearchContent)) !== null) {
    const doc = parseDocComment(m[1])
    const annotations = m[2]
    const returnType = m[3].trim()
    const methodName = m[4]
    const paramsStr = m[5]

    // 解析 HTTP 方法与路径
    let httpMethod = ''
    let pathStr = ''

    const mappingPatterns = [
      { regex: /@GetMapping\("([^"]*)"\)/, method: 'GET' },
      { regex: /@PostMapping\("([^"]*)"\)/, method: 'POST' },
      { regex: /@GetMapping(?!\()/, method: 'GET' },
      { regex: /@PostMapping(?!\()/, method: 'POST' }
    ]

    for (const p of mappingPatterns) {
      const match = annotations.match(p.regex)
      if (match) {
        httpMethod = p.method
        pathStr = match[1] || ''
        break
      }
    }

    if (!httpMethod) continue // 非 HTTP 接口方法，跳过

    // 解析参数
    const params = []
    if (paramsStr.trim()) {
      const paramItems = splitParams(paramsStr)
      for (const item of paramItems) {
        const cleanItem = item.replace(/@\w+(?:\([^)]*\))?\s*/g, '').trim()
        const parts = cleanItem.split(/\s+/)
        const paramName = parts[parts.length - 1]
        const paramType = parts.slice(0, -1).join(' ')

        params.push({
          name: paramName,
          type: paramType,
          description: doc.params[paramName] || '',
          required:
            item.includes('@Valid') ||
            item.includes('@RequestBody') ||
            item.includes('@PathVariable')
              ? '是'
              : '否'
        })
      }
    }

    methods.push({
      name: methodName,
      description: doc.description || methodName,
      httpMethod,
      path: prefix + (pathStr.startsWith('/') || !pathStr ? pathStr : '/' + pathStr),
      params,
      returns: doc.returns || returnType
    })
  }

  return {
    className,
    moduleName: classDoc.brief || classDoc.description || className,
    prefix,
    methods
  }
}

/**
 * 生成 Markdown 文档
 */
function generateMarkdown(controllers) {
  let md = '# NexSphere API 文档\n\n'
  md += '> **文档定位**: 项目所有对外、对内接口的标准化说明文档\n'
  md += '> **生成方式**: 100% 自动化生成，禁止手动编辑\n'
  md += '> **数据源**: 代码标准注释\n'
  md += '> **更新机制**: 每次代码提交自动刷新，保证绝对一致\n\n'
  md += '---\n\n'
  md += '## 自动化生成说明\n\n'
  md += '本文档由代码注释自动解析生成，**禁止任何手动改动**。\n\n'
  md += '### 生成命令\n\n'
  md += '```bash\n'
  md += '# 自动生成最新 API 文档（Node.js 脚本）\n'
  md += 'node scripts/generate-api-doc.js\n'
  md += '# 或一键生成全部文档\n'
  md += 'node scripts/generate-docs.js\n'
  md += '```\n\n'
  md += '### 接口注释规范\n\n'
  md += '所有对外接口必须按以下格式编写注释，方可被解析生成文档：\n\n'
  md += '```java\n'
  md += '/**\n'
  md += ' * 接口功能描述\n'
  md += ' *\n'
  md += ' * @param paramName 参数说明\n'
  md += ' * @return 返回值说明\n'
  md += ' */\n'
  md += '```\n\n'

  // 接口模块清单汇总表
  md += '### 接口模块清单\n\n'
  md += '| 模块 | 前缀 | 接口数 |\n'
  md += '|------|------|--------|\n'
  for (const ctrl of controllers) {
    if (ctrl.methods.length === 0) continue
    md += `| ${ctrl.moduleName} | \`${ctrl.prefix || '/'}\` | ${ctrl.methods.length} |\n`
  }
  md += '\n---\n\n'

  // 各模块详细接口
  for (const ctrl of controllers) {
    if (ctrl.methods.length === 0) continue

    md += `## ${ctrl.moduleName}\n\n`
    md += `- **Controller**: \`${ctrl.className}\`\n`
    md += `- **前缀**: \`${ctrl.prefix || '/'}\`\n\n`

    for (const method of ctrl.methods) {
      md += `### ${method.description}\n\n`
      md += `- **请求方式**: \`${method.httpMethod}\`\n`
      md += `- **请求路径**: \`${method.path}\`\n`
      md += `- **方法名**: \`${method.name}\`\n\n`

      if (method.params.length > 0) {
        md += '**请求参数**:\n\n'
        md += '| 参数名 | 类型 | 必填 | 说明 |\n'
        md += '|--------|------|------|------|\n'
        for (const p of method.params) {
          md += `| ${p.name} | \`${p.type}\` | ${p.required} | ${p.description} |\n`
        }
        md += '\n'
      }

      md += `**返回说明**: ${method.returns}\n\n`
      md += '---\n\n'
    }
  }

  md += `\n> **生成时间**: ${new Date().toLocaleString('zh-CN', { timeZone: 'Asia/Shanghai' })}\n`
  md += '> **脚本路径**: `scripts/generate-api-doc.js`\n'

  return md
}

function main() {
  console.log('[API文档生成] 开始扫描 Controller...')
  const controllers = findControllers(SERVER_DIR)
  console.log(`[API文档生成] 发现 ${controllers.length} 个 Controller`)

  const parsed = controllers.map(parseController).filter(c => c.methods.length > 0)
  const totalMethods = parsed.reduce((sum, c) => sum + c.methods.length, 0)
  console.log(`[API文档生成] 解析到 ${totalMethods} 个接口`)

  const markdown = generateMarkdown(parsed)
  fs.writeFileSync(OUTPUT_FILE, markdown, 'utf-8')
  console.log(`[API文档生成] 文档已生成: ${OUTPUT_FILE}`)
}

main()
