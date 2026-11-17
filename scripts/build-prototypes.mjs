#!/usr/bin/env node
/**
 * 原型页组件展开器（prototype partial builder）
 *
 * 用法：
 *   node scripts/build-prototypes.mjs            # 展开所有 marker 区块并写回页面
 *   node scripts/build-prototypes.mjs --check    # 只校验，不写入；不一致则退出码 1
 *
 * 页面里的写法（marker 与渲染结果成对出现，页面本身仍是可直接双击打开的静态 HTML）：
 *
 *   <!-- @proj-row-list {"name":"足疗按摩", ...} -->
 *   <article class="proj-row"> ...渲染结果... </article>
 *   <!-- /@proj-row-list -->
 *
 * 组件模板放在 docs/prototypes/_partials/<name>.html，支持：
 *   {{key}}              取值
 *   {{#if key}}...{{/if}} 条件块
 *
 * 改组件 = 改 _partials 里那一个模板 → 跑一次本脚本 → 全站同步。
 * 页面正文禁止手写组件结构，只能写 marker；--check 在 pre-commit 里兜住漂移。
 */
import { readFileSync, writeFileSync, readdirSync, existsSync } from 'node:fs';
import { join, dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const HERE = dirname(fileURLToPath(import.meta.url));
const ROOT = resolve(HERE, '..');
const PAGE_DIR = join(ROOT, 'docs', 'prototypes');
const PARTIAL_DIR = join(PAGE_DIR, '_partials');

const checkOnly = process.argv.includes('--check');

function escapeHtml(s) {
  return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

function renderTemplate(tpl, data) {
  // 条件块：{{#if key}}...{{/if}}
  let out = tpl.replace(/\{\{#if\s+(\w+)\}\}([\s\S]*?)\{\{\/if\}\}/g, (_, key, body) =>
    data[key] === undefined || data[key] === null || data[key] === '' ? '' : body,
  );
  // 原始插值：{{{key}}}（不转义，用于属性段与图标片段）
  const raw = [];
  out = out.replace(/\{\{\{(\w+)\}\}\}/g, (_, key) => {
    if (!(key in data)) throw new Error(`模板变量未提供：{{{${key}}}}`);
    raw.push(String(data[key]));
    return `\u0000${raw.length - 1}\u0000`;
  });
  // 取值：{{key}}
  out = out.replace(/\{\{(\w+)\}\}/g, (_, key) => {
    if (!(key in data)) throw new Error(`模板变量未提供：{{${key}}}`);
    return escapeHtml(data[key]);
  });
  out = out.replace(/\u0000(\d+)\u0000/g, (_, i) => raw[Number(i)]);
  return out;
}

function indentOf(line) {
  const m = line.match(/^[ \t]*/);
  return m ? m[0] : '';
}

function expandPage(text, partials) {
  const lines = text.split('\n');
  const result = [];
  let changed = 0;
  let inlineViolations = 0;
  let i = 0;
  const openRe = /^([ \t]*)<!--\s*@([\w-]+)\s+(\{[\s\S]*\})\s*-->$/;
  while (i < lines.length) {
    const line = lines[i];
    const m = line.match(openRe);
    if (!m) {
      // 内联检测：marker 区间之外不得出现组件结构（手抄结构 = 单一事实源被破坏）
      if (/<article class="proj-row/.test(line)) inlineViolations += 1;
      result.push(line);
      i += 1;
      continue;
    }
    const [, indent, name, jsonText] = m;
    if (!partials[name]) throw new Error(`找不到组件模板 _partials/${name}.html（${PAGE_DIR}）`);
    let data;
    try {
      data = JSON.parse(jsonText);
    } catch (e) {
      throw new Error(`marker JSON 解析失败：@${name} ${e.message}`);
    }
    // 找闭合 marker
    const closeTag = `<!-- /@${name} -->`;
    let j = i + 1;
    while (j < lines.length && lines[j].trim() !== closeTag) j += 1;
    if (j >= lines.length) throw new Error(`缺少闭合 marker：${closeTag}（@${name} 起始于第 ${i + 1} 行）`);

    const body = renderTemplate(partials[name], data)
      .replace(/\s+$/, '')
      .split('\n')
      .map((l) => indent + l)
      .join('\n');

    result.push(line); // 原样保留 marker
    result.push(body);
    result.push(indent + closeTag);
    const oldBody = lines.slice(i + 1, j).join('\n');
    if (oldBody !== body) changed += 1;
    i = j + 1;
  }
  if (inlineViolations > 0) {
    throw new Error(`marker 之外出现 ${inlineViolations} 处 proj-row 结构：组件结构只能由 _partials 模板生成`);
  }
  return { text: result.join('\n'), changed };
}

function loadPartials() {
  const map = {};
  if (!existsSync(PARTIAL_DIR)) return map;
  for (const f of readdirSync(PARTIAL_DIR)) {
    if (!f.endsWith('.html')) continue;
    map[f.replace(/\.html$/, '')] = readFileSync(join(PARTIAL_DIR, f), 'utf8').replace(/\r\n/g, '\n');
  }
  return map;
}

const SPRITE_INC = join(PAGE_DIR, 'icons-sprite.inc');
let ICON_LIB = null;

function loadIconLib() {
  if (ICON_LIB) return ICON_LIB;
  const map = {};
  if (existsSync(SPRITE_INC)) {
    const s = readFileSync(SPRITE_INC, 'utf8');
    for (const m of s.matchAll(/<symbol id="([^"]+)"[\s\S]*?<\/symbol>/g)) {
      map[m[1]] = m[0].replace(/\s+/g, ' ').trim();
    }
  }
  return (ICON_LIB = map);
}

// 图标唯一来源：icons-sprite.inc 声明「页面内的 symbol 副本由脚本注入」，这里把它落地。
// ① 页面只写 <use href="#id">；② sprite 缺的 symbol 按需注入；③ 已存在但与权威库
// 漂移的 symbol 用权威库版本覆盖——改图标只改 icons-sprite.inc 一处，展开即全站同步。
// 手抄 sprite 必漏：返回箭头 #i-chevron-left 曾在 c-confirm / c-emergency-contact 渲染空白。
function syncSprite(text) {
  const used = new Set([...text.matchAll(/<use href="#([^"]+)"/g)].map((m) => m[1]));
  if (!used.size) return { text, injected: 0 };
  const block = text.match(/(<svg class="sprite-defs"[^>]*>)([\s\S]*?)(<\/svg>)/);
  if (!block) throw new Error(`用了 ${used.size} 个 sprite 图标，但缺少 <svg class="sprite-defs"> 容器`);
  const lib = loadIconLib();
  const unknown = [...used].filter((id) => !lib[id]);
  if (unknown.length) throw new Error(`权威库 icons-sprite.inc 缺图标：${unknown.join('、')}`);
  let inner = block[2];
  let touched = 0;
  const seen = new Set();
  inner = inner.replace(/<symbol id="([^"]+)"[\s\S]*?<\/symbol>/g, (all, id) => {
    seen.add(id);
    if (!used.has(id)) return all; // 本页未引用：保留原样，不擅自删
    const want = lib[id];
    if (all.replace(/\s+/g, ' ').trim() === want) return all;
    touched += 1;
    return want;
  });
  for (const id of used) {
    if (seen.has(id)) continue;
    inner += lib[id];
    touched += 1;
  }
  if (!touched) return { text, injected: 0 };
  return { text: text.replace(block[0], () => block[1] + inner + block[3]), injected: touched };
}

const partials = loadPartials();
const pages = readdirSync(PAGE_DIR).filter((f) => f.endsWith('.html'));
let filesChanged = 0;
let blocksChanged = 0;
const dirty = [];
const errors = [];

for (const page of pages) {
  const path = join(PAGE_DIR, page);
  const raw = readFileSync(path, 'utf8');
  const crlf = raw.includes('\r\n');
  const text = raw.replace(/\r\n/g, '\n');
  let next = text;
  let changed = 0;
  let spriteInjected = 0;
  if (text.includes('<!-- @')) {
    try {
      ({ text: next, changed } = expandPage(text, partials));
    } catch (e) {
      errors.push(`${page}：${e.message}`);
      continue;
    }
  }
  try {
    const r = syncSprite(next);
    next = r.text;
    spriteInjected = r.injected;
  } catch (e) {
    errors.push(`${page}：${e.message}`);
    continue;
  }
  if (changed > 0 || spriteInjected > 0) {
    blocksChanged += changed;
    filesChanged += 1;
    dirty.push(`${page}（${changed} 处区块${spriteInjected ? ` + ${spriteInjected} 个图标` : ''}）`);
    if (!checkOnly) writeFileSync(path, crlf ? next.replace(/\n/g, '\r\n') : next, 'utf8');
  }
}

if (errors.length) {
  for (const e of errors) console.error(`✗ ${e}`);
  console.error(`  共 ${errors.length} 个页面同步失败，其余页面已正常展开；修完再跑一次。`);
  process.exit(1);
}

if (checkOnly) {
  if (filesChanged > 0) {
    console.error(`✗ 组件区块与模板不一致：${dirty.join('、')}`);
    console.error('  修复：node scripts/build-prototypes.mjs');
    process.exit(1);
  }
  console.log('✓ 组件区块与 _partials 模板一致');
} else {
  console.log(`✓ 展开完成：${filesChanged} 个页面 / ${blocksChanged} 处区块${filesChanged ? '' : '（无变化）'}`);
}
