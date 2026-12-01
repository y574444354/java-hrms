// Playwright 用：先打包后端，再以本地 profile 启动（H2 内存库）
import { spawn } from 'node:child_process'
import { join } from 'node:path'

const backend = join(process.cwd(), '..', 'backend')
const jar = join(backend, 'target', 'java-hrms-0.1.0.jar')
const isWindows = process.platform === 'win32'

function run(cmd, args, options) {
  return spawn(cmd, args, { stdio: 'inherit', shell: isWindows, ...options })
}

const build = run('mvn', ['-q', '-DskipTests', 'package'], { cwd: backend })
const code = await new Promise((resolve) => build.on('exit', resolve))
if (code !== 0) {
  console.error('后端打包失败')
  process.exit(code ?? 1)
}

const server = spawn('java', ['-jar', jar, '--spring.profiles.active=local'], {
  cwd: backend,
  stdio: 'inherit',
})

const stop = () => {
  server.kill()
  process.exit(0)
}
process.on('SIGTERM', stop)
process.on('SIGINT', stop)
server.on('exit', (c) => process.exit(c ?? 0))
