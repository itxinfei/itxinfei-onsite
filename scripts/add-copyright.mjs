#!/usr/bin/env node
/**
 * 批量为 xfdj-server 下所有 Java 文件添加版权声明头。
 *
 * 目标格式（插入到每个 .java 文件首行前）：
 *   作者：心飞为你飞
 *   主页：https://gitee.com/itxinfei
 *   仓库：https://gitee.com/itxinfei/xfdj
 *   描述：一句话说明本文件职责
 *
 * 描述提取策略：优先取类型声明前最近 Javadoc 的首行摘要，无注释则按类名生成。
 * 保持原文件换行符（CRLF/LF）与 UTF-8 编码不变。
 *
 * 用法：
 *   node scripts/add-copyright.mjs --dry-run   预览
 *   node scripts/add-copyright.mjs             执行
 */
import { readdirSync, readFileSync, writeFileSync } from 'node:fs';
import { join, relative } from 'node:path';

const ROOT = join(import.meta.dirname, '..', 'xfdj-server');
const AUTHOR = '心飞为你飞';
const HOME = 'https://gitee.com/itxinfei';
const REPO = 'https://gitee.com/itxinfei/xfdj';

const KIND_CN = { class: '类', interface: '接口', enum: '枚举', record: '记录', '@interface': '注解' };

function listJavaFiles(dir, acc = []) {
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    if (entry.isDirectory()) listJavaFiles(join(dir, entry.name), acc);
    else if (entry.name.endsWith('.java')) acc.push(join(dir, entry.name));
  }
  return acc;
}

/** 清理 Javadoc inline 标签，保留纯文本。 */
function cleanJavadocTags(text) {
  return text
    .replace(/\{@code\s+([^}]+)\}/g, '$1')
    .replace(/\{@link\s+(?:[^#\s}]+#)?([^}\s]+)\s*([^}]*)\}/g, '$2$1')
    .replace(/\{@value\s+([^}]+)\}/g, '$1')
    .replace(/\{@[a-zA-Z]+\s+[^}]*\}/g, '')
    .replace(/\s+/g, ' ')
    .trim();
}

/** 提取一句话描述：优先 Javadoc 首行摘要，否则按类型声明生成。 */
function extractDescription(content) {
  const typeM = content.match(
    /^[ \t]*(?:public\s+|final\s+|abstract\s+|sealed\s+|static\s+|non-sealed\s+)*(class|interface|enum|record|@interface)\s+(\w+)/m
  );
  if (typeM) {
    const before = content.slice(0, typeM.index);
    const docs = [...before.matchAll(/\/\*\*([\s\S]*?)\*\//g)];
    if (docs.length) {
      const lines = docs.at(-1)[1].trim().split(/\r?\n/);
      for (const raw of lines) {
        const line = cleanJavadocTags(raw.trim().replace(/^\*+\s*/, '').trim());
        if (line && !line.startsWith('@')) return line;
      }
    }
    const [kind, name] = [typeM[1], typeM[2]];
    return `${name} ${KIND_CN[kind] ?? '类'}定义`;
  }
  // package-info.java：提取包名生成描述
  const pkgM = content.match(/^\s*package\s+([\w.]+);/m);
  if (pkgM) return `${pkgM[1]} 包声明`;
  return '本文件职责详见代码';
}

function buildHeader(desc, nl) {
  return [
    '/**',
    ` * 作者：${AUTHOR}`,
    ` * 主页：${HOME}`,
    ` * 仓库：${REPO}`,
    ` * 描述：${desc}`,
    ' */',
    '',
  ].join(nl);
}

function processFile(filepath, dryRun) {
  const buf = readFileSync(filepath);
  const hasBom = buf[0] === 0xef && buf[1] === 0xbb && buf[2] === 0xbf;
  const content = buf.toString('utf8', hasBom ? 3 : 0);
  const nl = content.includes('\r\n') ? '\r\n' : '\n';
  if (content.includes(`作者：${AUTHOR}`) || content.includes('Copyright (c) 2026 itxinfei')) {
    return 'skip';
  }
  const desc = extractDescription(content);
  if (dryRun) return `would-add | ${desc}`;
  const out = buildHeader(desc, nl) + content;
  writeFileSync(filepath, hasBom ? Buffer.concat([Buffer.from([0xef, 0xbb, 0xbf]), Buffer.from(out, 'utf8')]) : out);
  return `added | ${desc}`;
}

const dryRun = process.argv.includes('--dry-run');
const files = listJavaFiles(ROOT).sort();
if (!files.length) { console.log('未找到 Java 文件'); process.exit(0); }

const stats = { added: 0, 'would-add': 0, skip: 0 };
for (const f of files) {
  const result = processFile(f, dryRun);
  stats[result.split(' | ')[0]] = (stats[result.split(' | ')[0]] ?? 0) + 1;
  if (dryRun) console.log(`${relative(join(ROOT, '..'), f)} => ${result}`);
}
console.log(`\n统计: ${JSON.stringify(stats)} (共 ${files.length} 个文件)`);