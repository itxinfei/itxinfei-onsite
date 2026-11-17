#!/usr/bin/env node
/**
 * 原型布局契约审计（零依赖，node >=18）
 *
 * 解决的问题：原型页面反复出现「子项写了 flex:1，父级漏写 display:flex」和
 * 「同一个组件被复制到多个页面、各自改一套」两类布局事故。肉眼看 CSS 看不出来，
 * 渲染出来才发现，所以把它变成可执行断言。
 *
 * 检查项：
 *  A. 父子 flex 契约：规则 `X .y { flex: 1 }` 要求 X 自身声明 display:flex|grid|inline-flex。
 *  B. 组件单一来源：同一选择器同时被 >=2 个页面各自定义 → 应收敛到 app.css。
 *     若该选择器已在 app.css 定义、页面又本地定义 → 页面覆盖共享组件，直接报 ERROR。
 *  C. flex 子项缺 min-width:0（长文案溢出风险，WARN）。
 *
 * 用法：
 *   node scripts/audit-prototype-layout.mjs [prototypesDir]
 *   node scripts/audit-prototype-layout.mjs docs/prototypes
 *
 * 退出码：0 = 通过或有 WARN；1 = 有 ERROR（可接 CI / pre-commit）
 */
import { readFileSync, readdirSync, existsSync, writeFileSync } from 'node:fs';
import { join, relative, isAbsolute } from 'node:path';
import { fileURLToPath } from 'node:url';

const SCRIPT_DIR = fileURLToPath(new URL('.', import.meta.url));
const REPO_ROOT = join(SCRIPT_DIR, '..');
const arg = process.argv[2] ?? 'docs/prototypes';
const TARGET = isAbsolute(arg) ? arg : join(REPO_ROOT, arg);

// ---------- 读取与解析 ----------

const stripCommentsKeepLines = (css) => css.replace(/\/\*[\s\S]*?\*\//g, (m) => m.replace(/[^\n]/g, ' '));

/** 手工扫描 CSS，能正确穿过 @media/@supports 嵌套，并记录规则在源文中的偏移 */
function parseStylesheet(css) {
  const rules = [];
  let i = 0;
  let buf = '';
  const atStack = [];
  while (i < css.length) {
    const ch = css[i];
    if (ch === '{') {
      const head = buf.trim();
      const headStart = i - buf.length;
      buf = '';
      if (head.startsWith('@')) {
        atStack.push(head);
        i += 1;
        continue;
      }
      let j = i + 1;
      let depth = 1;
      let body = '';
      while (j < css.length && depth > 0) {
        const c = css[j];
        if (c === '{') depth += 1;
        else if (c === '}') depth -= 1;
        if (depth > 0) body += c;
        j += 1;
      }
      // @keyframes 的 `0% {…}` / `from {…}` 不是布局规则，跳过
      if (!atStack.some((a) => a.startsWith('@keyframes'))) {
        rules.push({ selector: head, body, at: atStack.join(' & '), offset: headStart });
      }
      i = j;
      continue;
    }
    if (ch === '}') {
      if (atStack.length) atStack.pop();
      buf = '';
      i += 1;
      continue;
    }
    buf += ch;
    i += 1;
  }
  return rules;
}

const normalizeSelector = (sel) =>
  sel
    .replace(/\[[^\]]*\]/g, '')          // 去掉属性选择器
    .replace(/::?[a-z-]+(\([^)]*\))?/gi, '') // 去掉伪类/伪元素
    .replace(/\s+/g, ' ')
    .trim();

const splitSelectors = (sel) => sel.split(',').map((s) => s.trim()).filter(Boolean);

const declsOf = (body) => {
  const map = new Map();
  for (const part of body.split(';')) {
    const idx = part.indexOf(':');
    if (idx === -1) continue;
    const prop = part.slice(0, idx).trim().toLowerCase();
    const value = part.slice(idx + 1).trim();
    if (prop) map.set(prop, value.toLowerCase());
  }
  return map;
};

function extractBlocks(filePath, text) {
  const file = relative(REPO_ROOT, filePath).replace(/\\/g, '/');
  if (filePath.endsWith('.css')) return [{ file, css: text, lineOffset: 0 }];
  const blocks = [];
  const re = /<style\b[^>]*>([\s\S]*?)<\/style>/gi;
  let m;
  while ((m = re.exec(text)) !== null) {
    const bodyStart = m.index + m[0].indexOf(m[1]);
    const lineOffset = text.slice(0, bodyStart).split('\n').length - 1;
    blocks.push({ file, css: m[1], lineOffset });
  }
  return blocks;
}

// ---------- 收集 ----------

if (!existsSync(TARGET)) {
  console.error(`目录不存在：${TARGET}`);
  process.exit(1);
}
const entries = readdirSync(TARGET).filter(
  (f) => (f.endsWith('.html') || f.endsWith('.css')) && !f.startsWith('_'), // 下划线前缀 = 历史归档，不参与审计
);
const skippedArchives = readdirSync(TARGET).filter((f) => f.startsWith('_') && f.endsWith('.html'));
const allRules = [];
const blocksByFile = new Map();
// 页面实际引用的样式表：决定「共享层」是哪几个文件。
// 不能把所有 .css 当全局共享——pc.css 只被 PC 后台页引用，C 端页面里的同名 .page-head 与它无关。
const linkedCssByFile = new Map();

for (const name of entries) {
  const full = join(TARGET, name);
  const text = readFileSync(full, 'utf8');
  const relFile = relative(REPO_ROOT, full).replace(/\\/g, '/');
  if (name.endsWith('.html')) {
    const linked = new Set();
    for (const m of text.matchAll(/<link[^>]*rel=["']stylesheet["'][^>]*href=["']([^"']+)["']/gi)) {
      const href = m[1].replace(/^\.\//, '');
      linked.add(relative(REPO_ROOT, join(TARGET, href)).replace(/\\/g, '/'));
    }
    linkedCssByFile.set(relFile, linked);
  }
  for (const block of extractBlocks(full, text)) {
    const css = stripCommentsKeepLines(block.css);
    const parsed = parseStylesheet(css);
    const rules = parsed.map((r) => ({
      ...r,
      file: block.file,
      line: block.lineOffset + css.slice(0, r.offset).split('\n').length,
      selectors: splitSelectors(r.selector),
      decls: declsOf(r.body),
    }));
    blocksByFile.set(block.file, (blocksByFile.get(block.file) ?? 0) + rules.length);
    allRules.push(...rules);
  }
}

// ---------- 检查 ----------

const errors = [];
const warns = [];

// 选择器 -> 是否声明了 flex/grid 容器
const containerSelectors = new Set();
// 选择器 -> 出现在哪些文件（去伪类归一化，供父子契约查找）
const selectorFiles = new Map();
// 选择器原文（只压缩空白，保留属性选择器）-> 出现在哪些文件（供重复定义检查，
// 否则 `.btn[disabled]` 会被归一化成 `.btn` 误判成覆盖共享组件）
const rawSelectorFiles = new Map();

for (const rule of allRules) {
  const display = rule.decls.get('display') ?? '';
  for (const sel of rule.selectors) {
    const norm = normalizeSelector(sel);
    const raw = sel.replace(/\s+/g, ' ').trim();
    if (!norm) continue;
    if (/^(flex|grid|inline-flex|inline-grid)$/.test(display)) containerSelectors.add(norm);
    const files = selectorFiles.get(norm) ?? new Set();
    files.add(rule.file);
    selectorFiles.set(norm, files);
    const rawFiles = rawSelectorFiles.get(raw) ?? new Set();
    rawFiles.add(rule.file);
    rawSelectorFiles.set(raw, rawFiles);
  }
}

// 共享层 = 所有 .css 文件（tokens / base / app），页面样式一律不算共享
const isShared = (f) => f.endsWith('.css');

// 仅触控热区用的属性：这类规则不算「组件已在外观层面定义」，
// 否则 `.head-back` 只在 app.css 里被 ::after 热区引用过，就会被误判成「共享层已有定义」，
// 而真正的外观（尺寸/颜色/圆角）其实写在页面里，一删页面就坏。
const HOTZONE_PROPS = new Set(['position', 'content', 'inset', 'top', 'right', 'bottom', 'left', 'border-radius', 'cursor']);
const isAppearanceRule = (rule) => {
  const props = [...rule.decls.keys()].filter((p) => !HOTZONE_PROPS.has(p));
  return props.length > 0;
};

// A. 父子 flex 契约
for (const rule of allRules) {
  if (rule.decls.has('display')) continue; // 容器自身声明了 display，不在此列
  const flexValue = rule.decls.get('flex') ?? rule.decls.get('flex-grow');
  if (!flexValue) continue;
  const grows = /^1(\s|$)|^1 1|grow/.test(flexValue) || rule.decls.get('flex-grow') === '1';
  if (!grows) continue;

  for (const sel of rule.selectors) {
    const norm = normalizeSelector(sel);
    const tokens = norm.split(' ').map((t) => t.trim()).filter((t) => t && !/^[>+~]$/.test(t));
    if (tokens.length < 2) continue; // `.spacer {}` 这类自身是子项、父级不在本规则的，跳过
    const child = tokens[tokens.length - 1];
    const parent = tokens.slice(0, -1).join(' ');

    if (containerSelectors.has(parent)) continue;

    // 宽松兜底：父级可能由复合选择器声明（如 `.x .parent`）
    const parentDeclared = [...selectorFiles.keys()].some((k) => k.endsWith(' ' + parent) || k === parent);
    const parentIsContainer = [...containerSelectors].some((k) => k.endsWith(' ' + parent) || k === parent);

    if (parentIsContainer) continue;

    const where = `${rule.file}:${rule.line}`;
    if (!parentDeclared) {
      warns.push(`${where}  ${norm} { ${rule.decls.get('flex') ? 'flex' : 'flex-grow'} }：父级 ${parent} 未找到任何样式定义，flex 等分可能不生效`);
    } else {
      errors.push(`${where}  ${norm} { ${rule.decls.get('flex') ? 'flex' : 'flex-grow'} }：父级 ${parent} 未声明 display:flex|grid，子项 flex 不会等分（典型“没对半”根因）`);
    }
  }
}

// B. 组件单一来源（只看组件根类：`.foo`，后代组合选择器会随根类一起重复，只作噪声）
// 判定按「该页面真正引用的样式表」计算：
//   ERROR = 页面与它引用的共享层声明了同一属性（真冲突：改共享层不生效）
//   WARN  = 页面补的是共享层没写的属性（可能是页面差异，也可能是同一段被抄了多次）
// prefers-reduced-motion 内的无障碍覆盖不参与判定，否则「关动效」会被误判成样式冲突。
const skipRule = (rule) => (rule.at ?? '').includes('prefers-reduced-motion');
// 比较时只剔除 content（伪元素内容不是样式属性）。注意不能连 bottom 一起剔除——
// toast 的 bottom 是真实布局属性，剔掉会漏报「PC 端 bottom:32 覆盖移动端 108」这类冲突。
const effectiveProps = (decls) => [...decls.keys()].filter((p) => p !== 'content');

const propsByCssSel = new Map();
for (const rule of allRules) {
  if (!isShared(rule.file) || skipRule(rule) || !isAppearanceRule(rule)) continue;
  for (const sel of rule.selectors) {
    const raw = sel.replace(/\s+/g, ' ').trim();
    if (/::?(before|after)/.test(raw)) continue;
    const key = `${rule.file}|${raw}`;
    const props = propsByCssSel.get(key) ?? new Set();
    for (const p of effectiveProps(rule.decls)) props.add(p);
    propsByCssSel.set(key, props);
  }
}

const conflictBySel = new Map();
const supplementBySel = new Map();
const noSharedBySel = new Map();

for (const rule of allRules) {
  if (isShared(rule.file) || skipRule(rule)) continue;
  const linked = linkedCssByFile.get(rule.file) ?? new Set();
  const pageProps = new Set(effectiveProps(rule.decls));
  if (!pageProps.size) continue;

  for (const sel of rule.selectors) {
    const raw = sel.replace(/\s+/g, ' ').trim();
    if (!/^\.\w[\w-]*$/.test(raw)) continue;

    const sharedProps = new Set();
    let hasShared = false;
    for (const css of linked) {
      const p = propsByCssSel.get(`${css}|${raw}`);
      if (!p) continue;
      hasShared = true;
      for (const x of p) sharedProps.add(x);
    }
    if (!hasShared) {
      const rec = noSharedBySel.get(raw) ?? new Set();
      rec.add(rule.file);
      noSharedBySel.set(raw, rec);
      continue;
    }

    const overlap = [...pageProps].filter((p) => sharedProps.has(p));
    const map = overlap.length ? conflictBySel : supplementBySel;
    const rec = map.get(raw) ?? { props: new Set(), files: new Set() };
    for (const p of (overlap.length ? overlap : pageProps)) rec.props.add(p);
    rec.files.add(rule.file);
    map.set(raw, rec);
  }
}

for (const [sel, rec] of conflictBySel) {
  errors.push(`${sel}：页面用 ${[...rec.props].join('/')} 覆盖了它引用的共享层同名属性（${[...rec.files].join('、')}）——改共享层不生效`);
}
for (const [sel, rec] of supplementBySel) {
  if (rec.files.size < 2) continue;
  warns.push(`${sel}：共享层已有该组件，${rec.files.size} 个页面又补了 ${[...rec.props].join('/')}（${[...rec.files].join('、')}）——确认是页面差异还是同一段抄了多次`);
}
for (const [sel, files] of noSharedBySel) {
  if (files.size < 2) continue;
  warns.push(`${sel}：被 ${files.size} 个页面各自定义外观，共享层缺失该组件（${[...files].join('、')}）`);
}

// C. flex 子项缺 min-width:0（只在同容器多子项时才有溢出风险，故为 WARN）
for (const rule of allRules) {
  const normAll = rule.selectors.map(normalizeSelector).join(', ');
  if (!/\.btn\b/.test(normAll)) continue;
  if (!rule.decls.has('flex')) continue;
  if (rule.decls.has('min-width')) continue;
  // flex: none / 0 / 0 0 auto / 0 0 <n> 表示不伸缩，固定宽度不依赖 min-width:0，跳过
  const fx = (rule.decls.get('flex') ?? '').trim();
  if (/^(none|0|0\s+0|0\s+0\s+auto|0\s+0\s+[^ ]+)$/.test(fx)) continue;
  warns.push(`${rule.file}:${rule.line}  ${normAll} { flex } 缺 min-width:0：窄屏长文案会把兄弟按钮挤出容器`);
}

// D. 反魔法数字：页面 <style> 里的尺寸必须走 tokens.css 令牌
//    存量一次性冻结在 scripts/style-baseline.json，之后「新增」一条即 ERROR。
//    共享层（.css）不在此列——令牌定义本身就要写具体值。
const SIZE_PROPS = /^(font-size|width|height|min-width|min-height|max-width|max-height|padding|padding-(top|right|bottom|left|inline|block|inline-start|inline-end|block-start|block-end)|margin|margin-(top|right|bottom|left|inline|block)|gap|row-gap|column-gap|border-radius|flex-basis)$/;
const SIZE_OK = new Set(['0', '0px', '1px', '2px', 'auto', '100%', 'inherit', 'initial', 'unset', 'none', 'fit-content', 'max-content', 'min-content']);
const magicSigs = new Map(); // 指纹 -> {file,line,sel,prop,value}
const magicByFile = new Map(); // file -> 条数
for (const rule of allRules) {
  if (!rule.file.endsWith('.html')) continue;
  for (const [prop, value] of rule.decls) {
    if (!SIZE_PROPS.test(prop)) continue;
    if (!/\d(px|rem)/.test(value) || value.includes('var(')) continue;
    if (SIZE_OK.has(value)) continue;
    const px = value.match(/^(-?[0-9.]+)px$/);
    if (px && Math.abs(parseFloat(px[1])) <= 2) continue; // 1–2px 描边/发丝线放行
    for (const sel of rule.selectors) {
      const sig = `${rule.file}~${sel.replace(/\s+/g, ' ').trim()}~${prop}~${value}`;
      if (!magicSigs.has(sig)) magicSigs.set(sig, { file: rule.file, line: rule.line, sel: sel.trim(), prop, value });
    }
  }
}
// 按文件计数
for (const info of magicSigs.values()) magicByFile.set(info.file, (magicByFile.get(info.file) ?? 0) + 1);
const totalMagic = magicSigs.size;

const BASELINE_PATH = join(SCRIPT_DIR, 'style-baseline.json');
const updateBaseline = process.argv.includes('--update-baseline');
let baselineSigs = null;
if (existsSync(BASELINE_PATH)) {
  baselineSigs = new Set(JSON.parse(readFileSync(BASELINE_PATH, 'utf8')).signatures ?? []);
}
if (updateBaseline) {
  const payload = {
    note: '页面硬编码尺寸基线：只许下降，不许上升。清理后运行 node scripts/audit-prototype-layout.mjs docs/prototypes --update-baseline 刷新。',
    total: totalMagic,
    perFile: Object.fromEntries([...magicByFile.entries()].sort((a, b) => b[1] - a[1])),
    signatures: [...magicSigs.keys()],
  };
  writeFileSync(BASELINE_PATH, JSON.stringify(payload, null, 1) + '\n', 'utf8');
  console.log(`已写入基线：${totalMagic} 条硬编码尺寸（${magicByFile.size} 个页面）→ ${relative(REPO_ROOT, BASELINE_PATH)}`);
} else if (baselineSigs) {
  const added = [...magicSigs.keys()].filter((s) => !baselineSigs.has(s));
  for (const sig of added.slice(0, 20)) {
    const i = magicSigs.get(sig);
    errors.push(`${i.file}:${i.line}  ${i.sel} { ${i.prop}: ${i.value} }：新增硬编码尺寸，必须改用 tokens.css 令牌（间距 --space-* / 字号 --text-* / 圆角 --radius-* / 几何 --geo-*）`);
  }
  if (added.length > 20) errors.push(`……另有 ${added.length - 20} 条新增硬编码尺寸未列出`);
} else {
  warns.push('未找到 scripts/style-baseline.json：本次不校验硬编码尺寸，请先运行 --update-baseline 生成基线');
}

// ---------- 输出 ----------

const rel = (p) => p.replace(/\\/g, '/');
console.log(`原型布局契约审计 · 目标 ${rel(relative(REPO_ROOT, TARGET))} · ${entries.length} 个文件 / ${allRules.length} 条规则`);
if (errors.length) {
  console.log(`\nERROR ${errors.length} 项：`);
  for (const e of errors) console.log(`  ✗ ${e}`);
}
if (warns.length) {
  console.log(`\nWARN ${warns.length} 项：`);
  for (const w of warns) console.log(`  ! ${w}`);
}
if (!errors.length && !warns.length) console.log('\n✓ 全部通过');
console.log(`\n结论：ERROR ${errors.length} · WARN ${warns.length}`);
process.exit(errors.length ? 1 : 0);
