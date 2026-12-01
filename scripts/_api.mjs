
const cookie = 'user_cookie=sys_admin_C001_566h55CG5ZGY'
const paths = [
  '/staff/query/all?page=1&limit=5',
  '/depart/query/all?page=1&limit=5',
  '/rank/query/all?page=1&limit=5',
  '/notification/query/all?page=1&limit=5',
  '/attendance/query/all?page=1&limit=5',
  '/salary/query/all?page=1&limit=5',
  '/salary_record/query/all?page=1&limit=5',
  '/recruitment/query/all?page=1&limit=5',
  '/candidate/query/all?page=1&limit=5',
  '/example/query/all?page=1&limit=5',
  '/company/query',
  '/message/unread_count/admin',
]
for (const p of paths) {
  const res = await fetch('http://localhost:8091' + p, { headers: { cookie } })
  const text = await res.text()
  let brief = text.slice(0, 90).replace(/\s+/g, ' ')
  let total = ''
  try { const j = JSON.parse(text); total = ' total=' + (j.total ?? j.status) + ' msg=' + (Array.isArray(j.msg) ? j.msg.length : j.msg) } catch {}
  console.log(p.padEnd(38) + ' HTTP ' + res.status + total + '  ' + brief)
}
