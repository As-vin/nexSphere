/**
 * 文档一键生成入口
 * 依次执行 API 文档生成 + 项目地图生成
 * 使用方式: node scripts/generate-docs.js
 */

const { execSync } = require('child_process')
const path = require('path')

const scriptsDir = __dirname

function runScript(name) {
  const scriptPath = path.join(scriptsDir, name)
  console.log(`\n[文档生成] 执行 ${name} ...`)
  try {
    execSync(`node "${scriptPath}"`, { stdio: 'inherit', cwd: path.join(scriptsDir, '..') })
  } catch (e) {
    console.error(`[文档生成] ${name} 执行失败`)
    process.exit(1)
  }
}

console.log('============================================')
console.log('  NexSphere 文档一键生成')
console.log('============================================')

runScript('generate-api-doc.js')
runScript('generate-project-map.js')

console.log('\n============================================')
console.log('  全部文档生成完成')
console.log('============================================')
