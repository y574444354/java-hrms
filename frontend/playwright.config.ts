import { defineConfig, devices } from '@playwright/test'

/**
 * 前端 e2e：真实浏览器 + 真实后端（H2 内存库）。
 *
 * 后端由 scripts/start-backend.mjs 负责打包并启动，前端用 Vite 开发服务器。
 * 推荐用 pwsh scripts/e2e-web.ps1 跑，它会先清端口再执行。
 */
// 浏览器来源三选一：
//   默认                         本机 Chrome
//   PW_CHANNEL=bundled           Playwright 自带 chromium（先 npx playwright install chromium）
//   PW_EXECUTABLE=<chrome.exe>   直接指定可执行文件（内网下不动自带 chromium 时用）
const executable = process.env.PW_EXECUTABLE

export default defineConfig({
  testDir: './e2e',
  timeout: 30_000,
  fullyParallel: false,
  workers: 1,
  reporter: [['list']],
  use: {
    // PW_BASE_URL 指到另一个 Vite 实例（比如代理到 python 版的 5174），用例不用改
    baseURL: process.env.PW_BASE_URL || 'http://localhost:5173',
    trace: 'retain-on-failure',
    // 用本机 Chrome，省掉下载 Playwright 自带 chromium（约 150MB）。
    ...(executable
      ? { launchOptions: { executablePath: executable } }
      : { channel: process.env.PW_CHANNEL === 'bundled' ? undefined : process.env.PW_CHANNEL || 'chrome' }),
  },
  projects: [
    { name: 'setup', testMatch: /auth\.setup\.ts/ },
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'], storageState: 'e2e/.auth/user.json' },
      dependencies: ['setup'],
    },
  ],
  webServer: [
    {
      command: 'node scripts/start-backend.mjs',
      url: 'http://localhost:8081/ping',
      reuseExistingServer: true,
      timeout: 180_000,
      gracefulShutdown: { signal: 'SIGTERM', timeout: 5_000 },
    },
    {
      command: 'npm run dev -- --port 5173 --strictPort',
      url: 'http://localhost:5173',
      reuseExistingServer: true,
      timeout: 120_000,
    },
  ],
})
