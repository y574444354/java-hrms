// 把 go-hrms 的 sqlite 库导成 MySQL 可执行的 INSERT 脚本。
//
// 用法：
//   node scripts/migrate-from-go.mjs
//   node scripts/migrate-from-go.mjs --go-dir ../go-hrms --out-dir sql/mysql
//
// 只读 go 的库，不改它；输出按租户一个文件，可重复生成。
// 作者：鄢桥志

import { DatabaseSync } from 'node:sqlite'
import { existsSync, mkdirSync, readdirSync, writeFileSync } from 'node:fs'
import { join, resolve } from 'node:path'

import { TABLES } from './lib/migration-tables.mjs'

// 反引号包标识符（rank / date / limit / describe 在 MySQL 里是关键字）
const BT = String.fromCharCode(96)
const qi = (name) => BT + name + BT

// 表 → 列定义在 scripts/lib/migration-tables.mjs，校验脚本共用

const BATCH = 100

// go 的 gorm 会写出 '2025-12-10 16:49:07.9239788 +0800 CST' 这种 Go 时间串，
// MySQL 的 datetime 不认，统一裁成 'YYYY-MM-DD HH:MM:SS'
const DATETIME_COLS = new Set(['created_at', 'updated_at', 'deleted_at'])
// 按表补充额外的 datetime 列（notification.date 是 datetime，其余 date 是 varchar）
const TABLE_DATETIME = { notification: ['date'] }
// 真正的 date 列
const TABLE_DATE = { staff: ['birthday', 'entry_date'] }

function toDateTime(value) {
  if (value === null || value === undefined) return value
  const text = String(value).trim()
  const full = text.match(/^(\d{4})-(\d{2})-(\d{2})[ T](\d{2}:\d{2}:\d{2})/)
  if (full) return full[1] === '0001' ? null : full[1] + '-' + full[2] + '-' + full[3] + ' ' + full[4]
  const day = text.match(/^(\d{4})-(\d{2})-(\d{2})/)
  if (day) return day[1] === '0001' ? null : day[1] + '-' + day[2] + '-' + day[3] + ' 00:00:00'
  return null
}

function toDate(value) {
  if (value === null || value === undefined) return value
  const day = String(value).trim().match(/^(\d{4})-(\d{2})-(\d{2})/)
  if (!day || day[1] === '0001') return null
  return day[1] + '-' + day[2] + '-' + day[3]
}

// 按列类型归一化，避免 Go 时间串进 MySQL 报错
function normalize(table, column, value) {
  const isDateTime = DATETIME_COLS.has(column) || (TABLE_DATETIME[table] || []).includes(column)
  if (isDateTime) return toDateTime(value)
  if ((TABLE_DATE[table] || []).includes(column)) return toDate(value)
  return value
}

function arg(name, fallback) {
  const i = process.argv.indexOf(name)
  return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : fallback
}

// 转义成 MySQL 字符串字面量：反斜杠、引号、换行、控制字符都要处理
function sqlValue(value) {
  if (value === null || value === undefined) return 'NULL'
  if (typeof value === 'number') return Number.isFinite(value) ? String(value) : 'NULL'
  if (typeof value === 'bigint') return value.toString()
  if (value instanceof Uint8Array) return "x'" + Buffer.from(value).toString('hex') + "'"
  return (
    "'" +
    String(value)
      .replace(/\\/g, '\\\\')
      .replace(/'/g, "\\'")
      .replace(/\n/g, '\\n')
      .replace(/\r/g, '\\r')
      .replace(/\u0000/g, '\\0')
      .replace(/\u001a/g, '\\Z') +
    "'"
  )
}

// 只保留源表真实存在的列，老库缺列时不至于整段报错
function existingColumns(db, table) {
  return db.prepare('pragma table_info(' + qi(table) + ')').all().map((r) => r.name)
}

function dumpTenant(dbPath, tenant, outDir) {
  const db = new DatabaseSync(dbPath, { readOnly: true })
  const fileName = dbPath.split(/[\\/]/).pop()
  const lines = [
    '-- 数据迁移：来自 go-hrms/data/' + fileName + '（租户 ' + tenant + '）',
    '-- 由 scripts/migrate-from-go.mjs 生成，勿手改。',
    '-- 作者：鄢桥志',
    '--',
    '-- 导入：mysql -uroot -p ' + tenant + ' < sql/mysql/data_' + tenant + '.sql',
    '',
    '/*!40101 SET NAMES utf8mb4 */;',
    '',
  ]
  const counts = []
  for (const table of TABLES) {
    const present = existingColumns(db, table.name)
    if (present.length === 0) continue // 源库没有这张表（例如本版新增的 message）
    const columns = table.columns.filter((c) => present.includes(c))
    if (columns.length === 0) continue
    const rows = db.prepare('select ' + columns.map(qi).join(', ') + ' from ' + qi(table.name) + ' order by id').all()
    counts.push({ table: table.name, rows: rows.length })
    if (rows.length === 0) {
      lines.push('-- ' + table.name + '：源库 0 行，跳过', '')
      continue
    }
    lines.push('-- ' + table.name + '：' + rows.length + ' 行')
    for (let i = 0; i < rows.length; i += BATCH) {
      const chunk = rows.slice(i, i + BATCH)
      lines.push('insert into ' + qi(table.name) + ' (' + columns.map(qi).join(', ') + ') values')
      lines.push(
        chunk
          .map((row) => '  (' + columns.map((c) => sqlValue(normalize(table.name, c, row[c]))).join(', ') + ')')
          .join(',\n') + ';'
      )
    }
    lines.push('')
  }
  db.close()
  if (!existsSync(outDir)) mkdirSync(outDir, { recursive: true })
  const file = join(outDir, 'data_' + tenant + '.sql')
  writeFileSync(file, lines.join('\n'), 'utf8')
  return { tenant, file, counts, total: counts.reduce((sum, c) => sum + c.rows, 0) }
}

const goDir = resolve(arg('--go-dir', '../go-hrms'))
const outDir = resolve(arg('--out-dir', 'sql/mysql'))
const dataDir = join(goDir, 'data')
if (!existsSync(dataDir)) {
  console.error('找不到 go 的数据目录: ' + dataDir)
  process.exit(1)
}

const dbs = readdirSync(dataDir).filter((f) => /^hrms_.+\.db$/.test(f))
if (dbs.length === 0) {
  console.error('没有 hrms_*.db 可迁移: ' + dataDir)
  process.exit(1)
}

for (const file of dbs) {
  const tenant = file.replace(/^hrms_/, '').replace(/\.db$/, '')
  const result = dumpTenant(join(dataDir, file), tenant, outDir)
  console.log('')
  console.log(result.tenant + ' -> ' + result.file)
  for (const c of result.counts) console.log('  ' + c.table.padEnd(20) + c.rows)
  console.log('  ' + '合计'.padEnd(19) + result.total)
  if (result.total === 0) console.log('  （空库，只生成空脚本，便于占位）')
}

