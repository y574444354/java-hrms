// 迁移校验：把 sql/mysql/schema.sql + data_<租户>.sql 灌进 H2（MODE=MySQL），
// 再和 go 的 sqlite 逐表比行数，并抽查金额合计。
//
// 用法：node scripts/verify-migration.mjs [--go-dir ../go-hrms] [--sql-dir sql/mysql] [--h2 <h2.jar>]
// 退出码 0 表示全部一致。
//
// 之所以用 H2：本机不一定装了 MySQL；H2 的 MySQL 兼容模式能跑同一份 DDL/DML，
// 顺便验证 App 的 MyBatis 语句在迁移后的数据上能不能跑通。
// 作者：鄢桥志

import { DatabaseSync } from 'node:sqlite'
import { execFileSync } from 'node:child_process'
import { existsSync, mkdirSync, readdirSync, rmSync } from 'node:fs'
import { join, resolve } from 'node:path'
import { homedir } from 'node:os'

import { TABLES } from './lib/migration-tables.mjs'

function arg(name, fallback) {
  const i = process.argv.indexOf(name)
  return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : fallback
}

// 找本机的 h2 jar（mvn 依赖里就有，不用另外装）
function findH2() {
  const explicit = arg('--h2', '')
  if (explicit) return explicit
  const root = join(homedir(), '.m2', 'repository', 'com', 'h2database', 'h2')
  if (!existsSync(root)) return ''
  const jars = []
  for (const version of readdirSync(root)) {
    const dir = join(root, version)
    for (const file of readdirSync(dir)) {
      if (/^h2-.*\.jar$/.test(file)) jars.push(join(dir, file))
    }
  }
  // 版本号排序，取最新的
  jars.sort()
  return jars.length > 0 ? jars[jars.length - 1] : ''
}

const goDir = resolve(arg('--go-dir', '../go-hrms'))
const sqlDir = resolve(arg('--sql-dir', 'sql/mysql'))
const workDir = resolve(arg('--work-dir', '.tmp/migration'))
const h2 = findH2()
if (!h2) {
  console.error('找不到 h2 jar，用 --h2 指定')
  process.exit(1)
}
if (!existsSync(workDir)) mkdirSync(workDir, { recursive: true })

function runScript(url, file) {
  execFileSync('java', ['-Dfile.encoding=UTF-8', '-cp', h2, 'org.h2.tools.RunScript', '-url', url, '-user', 'sa', '-script', file], {
    stdio: 'pipe',
  })
}

// H2 Shell 的输出是 "列 | 列"，按行解析
function query(url, sql) {
  const out = execFileSync('java', ['-Dfile.encoding=UTF-8', '-cp', h2, 'org.h2.tools.Shell', '-url', url, '-user', 'sa', '-sql', sql], {
    encoding: 'utf8',
  })
  return out
    .split(/\r?\n/)
    .filter((line) => line.includes('|'))
    .map((line) => line.split('|').map((cell) => cell.trim()))
}

// go 的 sqlite：逐表数行数
function sqliteCounts(dbPath) {
  const db = new DatabaseSync(dbPath, { readOnly: true })
  const counts = {}
  for (const table of TABLES) {
    const info = db.prepare('pragma table_info(' + table.name + ')').all()
    if (info.length === 0) {
      counts[table.name] = null // 源库没有这张表
      continue
    }
    counts[table.name] = db.prepare('select count(*) as n from ' + table.name).get().n
  }
  const money = db.prepare('select round(sum(round(total, 2)), 2) as total from salary_record').get()
  db.close()
  return { counts, money: money.total }
}

const dbs = readdirSync(join(goDir, 'data')).filter((f) => /^hrms_.+\.db$/.test(f))
if (dbs.length === 0) {
  console.error('没有 hrms_*.db 可校验')
  process.exit(1)
}

let failed = false
for (const file of dbs) {
  const tenant = file.replace(/^hrms_/, '').replace(/\.db$/, '')
  const sqlite = sqliteCounts(join(goDir, 'data', file))
  const dbFile = join(workDir, 'hrms_' + tenant)
  for (const suffix of ['.mv.db', '.trace.db']) {
    if (existsSync(dbFile + suffix)) rmSync(dbFile + suffix)
  }
  const url = 'jdbc:h2:file:' + dbFile + ';MODE=MySQL;DATABASE_TO_LOWER=TRUE'

  console.log('')
  console.log('== ' + tenant + ' ==')
  let total = 0
  for (const t of TABLES) if (sqlite.counts[t.name]) total += sqlite.counts[t.name]
  console.log('源库行数合计: ' + total)
  if (total === 0) {
    console.log('源库为空，只校验 DDL')
    try {
      runScript(url, join(sqlDir, 'schema.sql'))
      console.log('DDL 执行通过')
    } catch (e) {
      console.log('DDL 执行失败')
      failed = true
    }
    continue
  }

  try {
    runScript(url, join(sqlDir, 'schema.sql'))
    runScript(url, join(sqlDir, 'data_' + tenant + '.sql'))
  } catch (e) {
    console.log('导入失败: ' + String(e.stderr || e.message).split(/\r?\n/)[0])
    failed = true
    continue
  }

  // 逐表比行数
  const selectParts = TABLES.filter((t) => sqlite.counts[t.name] !== null).map(
    (t) => "select '" + t.name + "' as t, count(*) as n from " + t.name
  )
  const rows = query(url, selectParts.join(' union all '))
  const header = rows.shift()
  const actual = {}
  for (const row of rows) actual[row[0]] = Number(row[1])
  console.log((header ? '表'.padEnd(20) : '') + 'go'.padStart(6) + 'H2'.padStart(8) + '  结果')

  for (const t of TABLES) {
    const expected = sqlite.counts[t.name]
    if (expected === null) continue
    const got = actual[t.name] ?? -1
    const ok = expected === got
    if (!ok) failed = true
    console.log('  ' + t.name.padEnd(20) + String(expected).padStart(6) + String(got).padStart(8) + '  ' + (ok ? 'OK' : '不一致'))
  }

  // 抽查金额合计，确认 decimal 没被截断
  const moneyRows = query(url, "select 'sum' as t, round(sum(total), 2) as n from salary_record")
  const money = moneyRows.length > 1 ? Number(moneyRows[1][1]) : NaN
  const moneyOk = Math.abs((sqlite.money ?? 0) - money) < 0.01
  if (!moneyOk) failed = true
  console.log('  salary_record 合计       go=' + sqlite.money + '  H2=' + money + '  ' + (moneyOk ? 'OK' : '不一致'))
}

console.log('')
console.log(failed ? '校验未通过' : '校验通过')
process.exit(failed ? 1 : 0)
