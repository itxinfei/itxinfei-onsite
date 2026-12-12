#!/usr/bin/env node
/**
 * 心飞到家 · README 界面预览截图
 * 直接以 file:// 协议加载原型 HTML → Playwright 截取核心页面首屏 → 存 assets/screenshots/。
 * 原型源文件在 docs/prototypes（内部资料，不随开源版发布），此处仅导出公开预览图。
 * 输出宽度 = README 展示宽度的 2 倍（手机 220→440、PC 420→840），避免仓库塞入超大图。
 *
 * 用法：node assets/screenshots/shoot.mjs
 */
import { createRequire } from 'node:module';
import { mkdirSync, readdirSync, existsSync } from 'node:fs';
import { join } from 'node:path';
import { platform, homedir } from 'node:os';

const require = createRequire('D:/MyCode/itxinfei-onsite/docs/prototypes/');
const { chromium } = require('playwright');

const ROOT = 'D:/MyCode/itxinfei-onsite/docs/prototypes';
const OUT = 'D:/MyCode/itxinfei-onsite/assets/screenshots';

// 未显式指定 CHROME_PATH 时，自动在本机 ms-playwright 目录下找完整 chrome.exe，
// 避免缺 chrome-headless-shell 时启动失败；其他机器装好默认内核后可直接跑。
function resolveChromePath() {
  if (process.env.CHROME_PATH) return process.env.CHROME_PATH;
  const base = join(homedir(), 'AppData', 'Local', 'ms-playwright');
  if (!existsSync(base)) return undefined;
  const exe = platform() === 'win32' ? 'chrome.exe' : 'chrome';
  for (const dir of readdirSync(base).sort().reverse()) {
    const candidate = join(base, dir, 'chrome-win64', exe);
    if (existsSync(candidate)) return candidate;
    const candidateLinux = join(base, dir, 'chrome-linux', exe);
    if (existsSync(candidateLinux)) return candidateLinux;
  }
  return undefined;
}

// 核心功能页：端 → 页面（不含 .html）、视口、输出文件名
const SHOTS = [
  // C 端（移动端 390 宽）
  { page: 'c-home',             view: 'mobile',  file: 'c-home.png',             label: '用户端 · 首页' },
  { page: 'c-therapist-detail', view: 'mobile',  file: 'c-therapist-detail.png', label: '用户端 · 技师详情' },
  { page: 'c-booking',          view: 'mobile',  file: 'c-booking.png',          label: '用户端 · 预约下单' },
  { page: 'c-order-list',       view: 'mobile',  file: 'c-order-list.png',       label: '用户端 · 订单列表' },
  // 技师端（移动端 390 宽，M2 启用）
  { page: 't-grab',            view: 'mobile',  file: 't-grab.png',             label: '技师端 · 抢单池' },
  { page: 't-earnings',        view: 'mobile',  file: 't-earnings.png',         label: '技师端 · 收入明细' },
  // PC 后台（1440 宽）
  { page: 'merchant',          view: 'desktop', file: 'm-dashboard.png',        label: '商户端 · 工作台' },
  { page: 'operator',          view: 'desktop', file: 'o-dispatch.png',         label: '运营后台 · 派单值守' },
];

const VIEWS = { mobile: [390, 844], desktop: [1440, 900] };
// 缩放系数按输出宽度反推：mobile 440 / 390、desktop 840 / 1440
const SCALE = { mobile: 440 / 390, desktop: 840 / 1440 };

async function main() {
  mkdirSync(OUT, { recursive: true });

  const chromePath = resolveChromePath();
  const launchOpts = { headless: true };
  if (chromePath) launchOpts.executablePath = chromePath;
  const browser = await chromium.launch(launchOpts);
  console.log(`[shoot] 共 ${SHOTS.length} 页，file:// 加载`);

  try {
    for (const s of SHOTS) {
      const [w, h] = VIEWS[s.view];
      const ctx = await browser.newContext({ viewport: { width: w, height: h }, deviceScaleFactor: SCALE[s.view] });
      const pg = await ctx.newPage();
      try {
        await pg.goto(`file:///${ROOT}/${s.page}.html`.replace(/\\/g, '/'), { waitUntil: 'load', timeout: 15000 });
        // 隐藏原型评审导航条（proto-bar），预览图只留业务界面
        await pg.addStyleTag({ content: '.proto-bar{display:none !important;} body{padding-top:0 !important;}' });
        await pg.waitForTimeout(600);
        await pg.screenshot({ path: join(OUT, s.file), fullPage: false });
        console.log(`  OK  ${s.file}  (${w}×${h}) ${s.label}`);
      } catch (e) {
        console.log(`  ERR ${s.page}: ${e.message}`);
      } finally {
        await ctx.close();
      }
    }
  } finally {
    await browser.close();
  }
  console.log('[shoot] 完成');
}

main().catch(e => { console.error(e); process.exit(1); });
