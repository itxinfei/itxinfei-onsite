#!/usr/bin/env node
/**
 * 心飞到家原型 · UI 验收脚本（P0）
 * 用法：
 *   node tools/ui-check.mjs                  # 默认关键页
 *   node tools/ui-check.mjs c-home c-login   # 指定页（自动补 .html）
 *
 * 流程：起本地静态服务（8124）→ playwright 截图
 *       mobile(390) / desktop(1440) → 存 shots/
 *       基线存 shots/baseline/ → 逐页哈希对比 → 输出差异报告。
 * 首次运行存基线，后续运行对比。改完页面跑本脚本，
 * 直接看「哪些页与基线不同」，无需人工逐页盯截图。
 */
import { chromium } from 'playwright';
import { createServer } from 'node:http';
import { readFile, mkdir, writeFile } from 'node:fs/promises';
import { existsSync } from 'node:fs';
import { extname, join } from 'node:path';

const ROOT = 'D:/MyCode/xfdj/docs/prototypes';
const PORT = 8130;
const SHOTS = join(ROOT, 'shots');
const BASE = join(ROOT, 'shots', 'baseline');

const DEFAULT = [
  'index', 'c-home', 'c-login', 'c-merchants', 'c-mine',
  'c-order-list', 'c-order-detail', 'c-merchant-detail', 'c-scene',
  'c-therapist-list', 'c-therapist-detail', 'c-booking', 'c-confirm',
  'c-review', 'c-complaint', 'c-message', 'c-discover',
  'merchant', 'm-contract', 'm-orders',
  'operator', 'o-dispatch', 'o-rbac',
  't-login', 't-grab', 't-earnings', 'states',
];

const VIEWS = [
  ['mobile', 390, 844],
  ['desktop', 1440, 900],
];

function contentType(ext) {
  if (ext === '.css') return 'text/css; charset=utf-8';
  if (ext === '.js') return 'text/javascript; charset=utf-8';
  if (ext === '.html') return 'text/html; charset=utf-8';
  if (ext === '.png') return 'image/png';
  if (ext === '.svg') return 'image/svg+xml';
  return 'application/octet-stream';
}

const server = createServer((req, res) => {
  let u = decodeURIComponent(req.url.split('?')[0]);
  if (u === '/') u = '/index.html';
  const fp = join(ROOT, u.replace(/^\//, ''));
  readFile(fp, (e, d) => {
    if (e) { res.writeHead(404); res.end('nf'); return; }
    res.writeHead(200, { 'Content-Type': contentType(extname(fp)) });
    res.end(d);
  });
});

function hash(buf) {
  let h = 0;
  for (let i = 0; i < buf.length; i++) h = ((h << 5) ^ buf[i]) | 0;
  return h >>> 0;
}

async function main() {
  await mkdir(SHOTS, { recursive: true });
  await mkdir(BASE, { recursive: true });

  const pages = process.argv.slice(2).length
    ? process.argv.slice(2).map(p => (p.endsWith('.html') ? p : p + '.html'))
    : DEFAULT.map(p => p + '.html');

  await new Promise(r => server.listen(PORT, r));
  console.log(`[ui-check] 服务已起 http://localhost:${PORT}，截图 ${pages.length} 页 × ${VIEWS.length} 视图`);

  const browser = await chromium.launch({ headless: true });
  const report = [];
  try {
    for (const page of pages) {
      const pageName = page.replace(/\.html$/, '');
      for (const [name, w, h] of VIEWS) {
        const ctx = await browser.newContext({ viewport: { width: w, height: h } });
        const pg = await ctx.newPage();
        try {
          await pg.goto(`http://localhost:${PORT}/${page}`, { waitUntil: 'networkidle', timeout: 15000 });
          const shotPath = join(SHOTS, `${pageName}__${name}.png`);
          await pg.screenshot({ path: shotPath, fullPage: true });
          const basePath = join(BASE, `${pageName}__${name}.png`);
          let state;
          if (!existsSync(basePath)) {
            await writeFile(basePath, await readFile(shotPath));
            state = '首次·存基线';
          } else {
            const [a, b] = await Promise.all([readFile(basePath), readFile(shotPath)]);
            state = hash(a) === hash(b) ? '一致' : '变化';
          }
          report.push({ page: pageName, view: name, state });
          console.log(`  ${pageName} [${name} ${w}px] ${state}`);
        } catch (e) {
          report.push({ page: pageName, view: name, state: '错误' });
          console.log(`  ${pageName} [${name}] 错误: ${e.message}`);
        } finally {
          await ctx.close();
        }
      }
    }
  } finally {
    await browser.close();
    server.close();
  }

  const changed = report.filter(r => r.state === '变化').length;
  console.log(`\n[ui-check] 完成 ${report.length} 截图，${changed} 处与基线不同。\n`);
}

main().catch(e => {
  console.error('[ui-check] 运行失败:', e.message);
  process.exit(1);
});
