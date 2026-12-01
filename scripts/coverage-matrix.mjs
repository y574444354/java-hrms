#!/usr/bin/env node
// 生成「端点 × 验证方式」覆盖矩阵：后端 e2e / 前端 e2e / 差分用例
// 用法: node scripts/coverage-matrix.mjs

import { readFileSync, writeFileSync, readdirSync, statSync } from 'node:fs'
import { join, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = join(dirname(fileURLToPath(import.meta.url)), '..')

function walk(dir, filter) {
  const out = []
  for (const name of readdirSync(dir)) {
    const full = join(dir, name)
    if (statSync(full).isDirectory()) out.push(...walk(full, filter))
    else if (filter(name)) out.push(full)
  }
  return out
}

const controllers = walk(join(root, 'backend/src/main/java/com/hrms/controller'), (n) => n.endsWith('.java'))
const endpoints = []
for (const file of controllers) {
  const text = readFileSync(file, 'utf8')
  const base = (text.match(/@RequestMapping\("([^"]+)"\)/) || [])[1] || ''
  const re = /@(Get|Post|Delete|Put)Mapping\((?:value\\s*=\\s*)?(\\{[^}]*\\}|"[^"]*")\)/g
  let m
  while ((m = re.exec(text))) {
    const method = m[1].toUpperCase()
    const raw = m[2]
    const paths = [...raw.matchAll(/"([^"]*)"/g)].map((x) => x[1])
    for (const p of paths) {
      const joined = base + p
      const path = joined.length > 1 && joined.endsWith('/') ? joined.slice(0, -1) : joined
      endpoints.push({ method, path, file: file.slice(root.length + 1) })
    }
  }
}

const backendTests = walk(join(root, 'backend/src/test'), (n) => n.endsWith('.java'))
  .map((f) => readFileSync(f, 'utf8')).join('\n')
const frontendTests = walk(join(root, 'frontend/e2e'), (n) => n.endsWith('.ts'))
  .map((f) => readFileSync(f, 'utf8')).join('\n')
let parityCases = ''
try {
  parityCases = readFileSync(join(root, 'parity/cases.json'), 'utf8')
} catch {
  parityCases = ''
}

function matched(candidates, ep) {
  const prefix = ep.path.split('{')[0]
  if (prefix.length < 4) return false
  return candidates.includes(prefix)
}

const rows = endpoints.map((ep) => ({
  ...ep,
  backend: matched(backendTests, ep) ? 'Y' : '-',
  frontend: matched(frontendTests, ep) ? 'Y' : '-',
  parity: matched(parityCases, ep) ? 'Y' : '-',
}))

const groups = {}
for (const r of rows) {
  const key = r.path.split('/')[1] || 'root'
  const list = groups[key] || []
  list.push(r)
  groups[key] = list
}

const lines = ['# 端点覆盖矩阵', '', '> 由 `scripts/coverage-matrix.mjs» 生成，勿手改。', '']
lines.push('| 端点 | 后端 e2e | 前端 e2e | 差分 |')
lines.push('| --- | :---: | :---: | :---: |')
for (const key of Object.keys(groups).sort()) {
  for (const r of groups[key]) {
    lines.push('| `' + r.method + ' ' + r.path + '» | ' + r.backend + ' | ' + r.frontend + ' | ' + r.parity + ' |')
  }
}

const total = rows.length
const be = rows.filter((r) => r.backend === 'Y').length
const fe = rows.filter((r) => r.frontend === 'Y').length
const pa = rows.filter((r) => r.parity === 'Y').length
lines.push('', '## 汇总', '', '- 端点总数：' + total, '- 有后端 e2e：' + be, '- 有前端 e2e：' + fe, '- 有差分用例：' + pa)

writeFileSync(join(root, 'docs/coverage-matrix.md'), lines.join('\n') + '\n')
console.log('端点 ' + total + '，后端 ' + be + '，前端 ' + fe + '，差分 ' + pa)
