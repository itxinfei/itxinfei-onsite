-- =============================================================
-- V5 密码哈希口径修正（O-113 乙案 · 第 206 批）
-- -------------------------------------------------------------
-- 背景：V1_1 基础种子与 R__seed_dev 曾沿用一个示例 BCrypt 串，
--       该串并非注释宣称的 admin123 的真实摘要；且 merchant 侧实现此前为明文比对，
--       导致 sys_user / merchant_staff 的注释、实际值、实现三方不一致（O-113 缺口）。
-- 处置：merchant 侧已改为 BCrypt.checkpw（强度 10，历史明文行登录成功时透明升级），
--       本脚本把仍持有示例串的账号统一替换为 admin123 的真实 BCrypt(round=10) 摘要，
--       与 docs/14-初始化数据.sql、R__seed_dev.sql 及 admin 登录口径完全一致。
-- 注意：⚠️ 生产部署前必须按 14 号文档警告替换为独立生成的密码哈希。
-- 幂等：仅命中示例串的行会被更新，重复执行 no-op。
-- =============================================================

UPDATE `sys_user`
   SET `password_hash` = '$2a$10$b8we4XOq.7aKpTZISstzquEGSeowBca0NgeMcIDgJJHFS21ds6zVq'
 WHERE `password_hash` = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa';

UPDATE `merchant_staff`
   SET `password_hash` = '$2a$10$b8we4XOq.7aKpTZISstzquEGSeowBca0NgeMcIDgJJHFS21ds6zVq'
 WHERE `password_hash` = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa';

-- 仍为历史明文（如 '123456'）的 merchant_staff 行不在此静态处理：
-- BCrypt salt 随机、无法离线生成，由 MerchantAuthServiceImpl 在登录校验通过后透明升级。
