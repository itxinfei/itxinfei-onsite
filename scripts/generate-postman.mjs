#!/usr/bin/env node
/**
 * 从 Controller 源码自动提取 M1 接口，生成 Postman v2.1 Collection。
 *
 * 用法：node scripts/generate-postman.mjs
 * 输出：docs/postman/xfdj-m1.postman_collection.json
 *
 * @author xfdj
 * @since 1.0.0
 */
import { readFileSync, writeFileSync, readdirSync, statSync, mkdirSync } from 'node:fs';
import { relative } from 'node:path';

const ROOT = 'xfdj-server/xfdj-modules';
const OUT_DIR = 'docs/postman';
const OUT_FILE = OUT_DIR + '/xfdj-m1.postman_collection.json';

/** 递归收集 *Controller.java */
function collectControllers(dir, acc = []) {
  for (const name of readdirSync(dir)) {
    const full = dir + '/' + name;
    if (statSync(full).isDirectory()) collectControllers(full, acc);
    else if (name.endsWith('Controller.java')) acc.push(full);
  }
  return acc;
}

/** 提取类级 @RequestMapping 前缀 */
function extractClassPrefix(src) {
  const m = src.match(/@RequestMapping\s*\(\s*(?:value\s*=\s*)?"([^"]+)"/);
  return m ? m[1] : '';
}

/** 提取 @Tag(name = "...") */
function extractTag(src) {
  const m = src.match(/@Tag\s*\(\s*name\s*=\s*"([^"]+)"/);
  return m ? m[1] : '';
}

const MAPPING_RE = /@(Get|Post|Put|Delete)Mapping\s*(?:\(\s*(?:"([^"]*)"|value\s*=\s*"([^"]*)")?\s*\))?/g;

/**
 * 提取方法级 mapping 注解。
 * 分两步：先匹配注解本身（HTTP 方法 + 路径），再向后搜索方法签名（允许中间隔其他注解）。
 */
function extractEndpoints(src, classPrefix) {
  const endpoints = [];
  MAPPING_RE.lastIndex = 0;
  let m;
  while ((m = MAPPING_RE.exec(src)) !== null) {
    const httpMethod = m[1].toUpperCase();
    const subPath = m[2] || m[3] || '';
    const annoEnd = MAPPING_RE.lastIndex;

    // 向后找最近的 public 方法签名（到下一个 mapping 注解为止）
    let methodName = '';
    const rest = src.slice(annoEnd);
    const nextIdx = rest.search(/@(Get|Post|Put|Delete)Mapping/);
    const scope = nextIdx === -1 ? rest : rest.slice(0, nextIdx);
    const sig = scope.match(/public\s+[\w<>,\s.[\]?]+?\s+(\w+)\s*\(/);
    if (sig) methodName = sig[1];

    // 向前找最近的 /** ... */ 注释
    let comment = '';
    const before = src.slice(0, m.index);
    const cm = before.match(/\/\*\*([\s\S]*?)\*\/\s*$/);
    if (cm) {
      comment = cm[1]
        .split('\n')
        .map((l) => l.replace(/^\s*\*\s?/, '').trim())
        .filter(Boolean)
        .join(' ');
    }

    const fullUrl = (classPrefix + subPath).replace(/\/+/g, '/').replace(/\/$/, '') || '/';
    endpoints.push({ httpMethod, url: fullUrl, methodName, comment });
  }
  return endpoints;
}

/** 按端分组 */
function classifyByUrl(url) {
  if (url.startsWith('/api/v1/user/')) return 'C 端（用户小程序）';
  if (url.startsWith('/api/v1/therapist/')) return '技师端 App';
  if (url.startsWith('/api/v1/merchant/')) return '商户端 PC';
  if (url.startsWith('/api/v1/admin/')) return '运营后台';
  return '回调与其它';
}

/** URL 含路径变量 {xxx} → Postman 占位符 :xxx */
function toPostmanUrl(url) {
  const parts = url.split('/').map((p) =>
    p.startsWith('{') && p.endsWith('}') ? ':' + p.slice(1, -1) : p
  );
  const raw = '{{baseUrl}}' + parts.join('/');
  const result = { raw };
  if (parts.some((p) => p.startsWith(':'))) {
    result.path = parts;
    result.host = ['{{baseUrl}}'];
    result.variable = parts.filter((p) => p.startsWith(':')).map((p) => ({ key: p.slice(1) }));
  }
  return result;
}

// ---- 主流程 ----
const files = collectControllers(ROOT);
const groups = new Map();
let total = 0;

for (const file of files) {
  const src = readFileSync(file, 'utf-8');
  const prefix = extractClassPrefix(src);
  const tag = extractTag(src);
  const controllerName = tag || file.split('/').pop().replace('.java', '');
  const endpoints = extractEndpoints(src, prefix);
  if (endpoints.length === 0) continue;
  total += endpoints.length;
  for (const ep of endpoints) {
    const folder = classifyByUrl(ep.url);
    if (!groups.has(folder)) groups.set(folder, new Map());
    const ctrlMap = groups.get(folder);
    if (!ctrlMap.has(controllerName)) ctrlMap.set(controllerName, []);
    ctrlMap.get(controllerName).push(ep);
  }
}

// ---- 组装 Postman v2.1 ----
const folderOrder = ['C 端（用户小程序）', '技师端 App', '商户端 PC', '运营后台', '回调与其它'];
const folders = folderOrder
  .filter((f) => groups.has(f))
  .map((folderName) => ({
    name: folderName,
    item: [...groups.get(folderName).entries()].map(([ctrlName, eps]) => ({
      name: ctrlName,
      item: eps.map((ep) => ({
        name: ep.methodName
          ? `${ep.methodName} — ${ep.httpMethod} ${ep.url}`
          : `${ep.httpMethod} ${ep.url}`,
        request: {
          method: ep.httpMethod,
          header: [
            { key: 'Content-Type', value: 'application/json' },
            { key: 'Authorization', value: 'Bearer {{token}}' },
          ],
          url: toPostmanUrl(ep.url),
          description: ep.comment || undefined,
        },
        response: [],
      })),
    })),
  }));

const collection = {
  info: {
    name: '心飞到家 M1 接口',
    _postman_id: 'xfdj-m1-' + Date.now(),
    description:
      '心飞到家 O2O 平台 M1 全量接口（自动生成自 Controller 源码 scripts/generate-postman.mjs）。\n\n' +
      '变量：baseUrl（默认 http://localhost:8080）、token（登录后回填）。\n' +
      '鉴权：Sa-Token，Header Authorization: Bearer {{token}}。',
    schema: 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json',
  },
  variable: [
    { key: 'baseUrl', value: 'http://localhost:8080', type: 'string' },
    { key: 'token', value: '', type: 'string' },
  ],
  item: folders,
};

mkdirSync(OUT_DIR, { recursive: true });
writeFileSync(OUT_FILE, JSON.stringify(collection, null, 2), 'utf-8');

console.log('✅ 生成完成：' + relative('.', OUT_FILE));
console.log('   Controller：' + files.length + ' 个');
console.log('   端点总数：' + total);
for (const f of folderOrder) {
  if (groups.has(f)) {
    const eps = [...groups.get(f).values()].flat();
    console.log('   ' + f + '：' + eps.length + ' 端点 / ' + groups.get(f).size + ' Controller');
  }
}