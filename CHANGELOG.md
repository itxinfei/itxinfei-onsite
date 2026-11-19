# 变更记录

> 格式：`日期 | 模块 | 更新内容 | 开发者`（遵循 personal myrule §三「文档同步」）。
> 仅记录工程代码与配置的实质变更；需求文档（docs/）的版本演进由各文档头部与 45 矩阵变更记录承载，不在本表重复。

2026-11-19 | frontend/xfdj-admin（运营后台 PC） | 修复 localStorage token 无过期时间：setToken 写入 24h 兜底 TTL，getToken 过期即清理并返回 null，响应 401 的 toLogin 链路不变 | 心飞为你飞
2026-11-19 | frontend/xfdj-merchant（商户端 PC） | 同上，token 存储加 24h 兜底过期时间，对齐 myrule §二/§六「localStorage 必须设置过期时间」 | 心飞为你飞
