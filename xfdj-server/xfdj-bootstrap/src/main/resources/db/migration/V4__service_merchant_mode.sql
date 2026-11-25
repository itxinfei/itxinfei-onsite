-- 第 204 批：平台自营服务显式语义（O-111 乙案；07 vX §2 service）。
-- V1/V1_1/R__seed_dev 已执行，禁止回改；本脚本为下一个顺延版本（V4，V2 预留 FULLTEXT、V3 已用）。
-- 口径：22 §9.2「枚举一律 TINYINT」；1=PLATFORM 平台自营（merchant_id 为空，订单归属 0，平台运营承接）；
--       2=MERCHANT 商户自营（merchant_id 必填，订单归属该商户）。

ALTER TABLE `service`
    ADD COLUMN `merchant_mode` TINYINT NOT NULL DEFAULT 2
    COMMENT '归属模式(22§9.2 TINYINT枚举):1=PLATFORM平台自营(merchant_id为空,平台运营承接);2=MERCHANT商户自营(merchant_id必填)' AFTER `merchant_id`;

-- 存量与种子 merchant_id 全 NULL（平台发布）→ 显式回填为平台自营，消除「NULL 即归属未知」歧义
UPDATE `service` SET `merchant_mode` = 1 WHERE `merchant_id` IS NULL;
