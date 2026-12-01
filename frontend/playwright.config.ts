import { defineConfig, devices } from '@playwright/test'

/**
 * 前端 e2e：真实浏览器 + 真实后端（H2 内存库）。
 *
 * 后端由 scripts/start-backend.mjs 负责打包并启动，前端用 Vite 开发服务器。
 * 推荐用 pwsh scripts/e2e-web.ps1 跑，它会先清端口再执行。
 */
export default defineConfig({
  testDir: './e2e',
  timeout: 30_000,
  fullyParallel: false,
  workers: 1,
  reporter: [['list']],
  use: {
    baseURL: 'http://localhost:5173',
    trace: 'retain-on-failure',
    // 用本机 Chrome，省掉下载 Playwright 自带 chromium（约 150MB）。
    // 想用自带 chromium：删掉 channel，并执行 npx playwright install chromium。
    channel: 'chrome',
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
      url: 'http://localhost:8888/ping',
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
