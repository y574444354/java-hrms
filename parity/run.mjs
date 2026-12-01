// 差分测试：同一组请求分别打到 go 与 java，归一化后比对
import { readFileSync, writeFileSync } from 'node:fs'

const here = new URL('.', import.meta.url)
const spec = JSON.parse(readFileSync(new URL('cases.json', here), 'utf8'))
const batch = String(Date.now()).slice(-6)
const sides = { go: 'http://localhost:8888', java: 'http://localhost:8890' }

// go 返回 gorm.Model 的 ID，本版返回 id；取键时大小写回退，避免每个用例写两套
function pick(obj, key) {
  if (obj == null) return undefined
  if (key in obj) return obj[key]
  const lower = key.toLowerCase()
  for (const k of Object.keys(obj)) {
    if (k.toLowerCase() === lower) return obj[k]
  }
  return undefined
}

function fill(value, vars, run) {
  if (typeof value === 'string') {
    // 整串就是一个占位符时保留原始类型（go 的 int64 不接受字符串）
    const whole = value.match(/^\{\{vars\.([^.}]+)\.([^}]+)\}\}$/)
    if (whole) {
      let cur = vars[whole[1]]
      for (const key of whole[2].split('.')) {
        cur = pick(cur, key)
      }
      return cur == null ? '' : cur
    }
    return value
      .replaceAll('{{run}}', run)
      .replace(/\{\{vars\.([^.}]+)\.([^}]+)\}\}/g, (_, step, path) => {
        let cur = vars[step]
        for (const key of path.split('.')) {
          cur = pick(cur, key)
        }
        return cur == null ? '' : String(cur)
      })
  }
  return value
}

function fillBody(body, vars, run) {
  const out = {}
  for (const [k, v] of Object.entries(body)) out[k] = fill(v, vars, run)
  return out
}

async function call(base, cookie, step, vars, run) {
  const path = fill(step.path, vars, run)
  const headers = { 'Content-Type': 'application/json' }
  if (cookie) headers.Cookie = 'user_cookie=' + cookie
  const response = await fetch(base + path, {
    method: step.method,
    headers,
    body: step.body ? JSON.stringify(fillBody(step.body, vars, run)) : undefined,
  })
  const text = await response.text()
  let json
  try {
    json = JSON.parse(text)
  } catch {
    json = text
  }
  const setCookie = response.headers.get('set-cookie') || ''
  const match = setCookie.match(/user_cookie=([^;]+)/)
  return { status: response.status, json, cookie: match ? match[1] : null }
}

// 日期：go 序列化成 RFC3339，java 用 yyyy-MM-dd；这是已登记的差异，只比日期部分
function normalizeDate(value) {
  if (typeof value === 'string' && /^\d{4}-\d{2}-\d{2}(T.*)?$/.test(value)) {
    return value.slice(0, 10)
  }
  return value
}

function normalize(value, ignore, keyHint) {
  if (Array.isArray(value)) {
    const items = value.map((v) => normalize(v, ignore))
    items.sort((a, b) => JSON.stringify(a).localeCompare(JSON.stringify(b)))
    // go 的空 slice 序列化成 null，本版是 []；空集合视为等价
    return items.length === 0 ? null : items
  }
  if (value && typeof value === 'object') {
    const out = {}
    for (const key of Object.keys(value).sort()) {
      if (ignore.includes(key)) continue
      out[key] = normalize(value[key], ignore)
    }
    return out
  }
  if (typeof value === 'number' && !Number.isInteger(value)) return Number(value.toFixed(6))
  if (value === '') return null
  if (typeof value === 'string') return normalizeDate(value)
  if (typeof value === 'number' && Number.isInteger(value)) return value
  return value
}

async function login(base) {
  const r = await call(base, null, { method: 'POST', path: '/account/login', body: spec.auth }, {})
  return r.cookie
}

async function runCase(base, testCase, cookie, run) {
  const vars = {}
  let last = null
  for (const step of testCase.steps) {
    last = await call(base, testCase.auth === false ? null : cookie, step, vars, run)
    vars[step.name] = last.json
    if (process.env.PARITY_DEBUG) {
      console.log('  [' + base + '] ' + step.name + ' -> ' + last.status + ' ' + JSON.stringify(last.json).slice(0, 200))
    }
  }
  return last
}

const cookies = {}
for (const [name, base] of Object.entries(sides)) {
  try {
    cookies[name] = await login(base)
  } catch (e) {
    console.error('登录失败 ' + name + ': ' + e.message)
  }
}

const results = []
const only = process.env.PARITY_ONLY
const selected = only ? spec.cases.filter((c) => c.id === only) : spec.cases

let caseIndex = 0
for (const testCase of selected) {
  const run = batch + String(caseIndex++).padStart(2, '0')
  let go
  let java
  try {
    go = await runCase(sides.go, testCase, cookies.go, run)
    java = await runCase(sides.java, testCase, cookies.java, run)
  } catch (e) {
    results.push({ id: testCase.id, status: '请求失败', detail: e.message })
    continue
  }
  if (go.status !== java.status) {
    results.push({ id: testCase.id, status: 'HTTP 不同', detail: go.status + ' vs ' + java.status })
    continue
  }
  const ignore = [...spec.ignore, ...(testCase.ignoreKeys || [])]
  const a = JSON.stringify(normalize(go.json, ignore))
  const b = JSON.stringify(normalize(java.json, ignore))
  const same = a === b
  if (testCase.expectDiff) {
    results.push(same
      ? { id: testCase.id, status: '意外一致', detail: '登记为已知差异但两端一致，确认后请去掉 expectDiff' }
      : { id: testCase.id, status: '已知差异', detail: testCase.expectDiff.reason })
  } else if (same) {
    results.push({ id: testCase.id, status: '一致' })
  } else {
    results.push({ id: testCase.id, status: '值不同', detail: 'go=' + a.slice(0, 300) + ' | java=' + b.slice(0, 300) })
  }
}

const lines = ['# 差分报告（go vs java）', '', '运行批次：' + batch, '', '| 用例 | 结果 | 详情 |', '| --- | --- | --- |']
for (const r of results) {
  lines.push('| ' + r.id + ' | ' + r.status + ' | ' + (r.detail ? r.detail.replaceAll('|', '\\|') : '') + ' |')
}
const ok = results.filter((r) => r.status === '一致').length
const known = results.filter((r) => r.status === '已知差异').length
const bad = results.filter((r) => !['一致', '已知差异'].includes(r.status)).length
lines.push('', '一致 ' + ok + ' / 已知差异 ' + known + ' / 失败 ' + bad + ' / 共 ' + results.length)
writeFileSync(new URL('report.md', here), lines.join('\n') + '\n')
console.log('一致 ' + ok + ' / 已知差异 ' + known + ' / 失败 ' + bad)
for (const r of results) {
  if (!['一致', '已知差异'].includes(r.status)) console.log('  ' + r.id + ': ' + r.status + (r.detail ? ' — ' + r.detail : ''))
}
process.exit(bad === 0 ? 0 : 1)
