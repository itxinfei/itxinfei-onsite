-- 第 195 批：退款时间规则种子与申请时规则快照（07 v1.30）。
-- V1/V1_1 已执行，禁止回改；本脚本在 V2 预占 FULLTEXT 迁移之后顺延为 V3。

ALTER TABLE `order_refund`
    ADD COLUMN `refund_rule_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '申请时适用的时间退款规则ID;不适用时为NULL' AFTER `audit_user`,
    ADD COLUMN `audit_rule_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '申请时适用的金额审批规则ID' AFTER `refund_rule_id`,
    ADD COLUMN `audit_level` TINYINT DEFAULT NULL COMMENT '申请时审批等级快照:0自动/1 L1/2 L2/3运营主管' AFTER `audit_rule_id`,
    ADD COLUMN `rule_snapshot` JSON DEFAULT NULL COMMENT '申请时规则快照;后续热更新不影响存量退款单' AFTER `audit_level`;

ALTER TABLE `refund_rule`
    MODIFY COLUMN `max_hours` DECIMAL(6,2) DEFAULT NULL COMMENT '右边界(小时,开区间);NULL=无上限(仅末档)';

INSERT INTO `refund_rule`
(`id`, `tier_code`, `tier_name`, `min_hours`, `max_hours`, `refund_ratio`, `travel_fee_ratio`, `is_active`)
VALUES
(1, 'TIER_1', '24h以上全额退',      24, NULL, 100, 100, 1),
(2, 'TIER_2', '12h≤T<24h 退80%',    12, 24,  80,  80, 1),
(3, 'TIER_3', '2h≤T<12h 退50%',      2, 12,  50,  50, 1),
(4, 'TIER_4', '<2h 不可取消',         0,  2,   0,   0, 1)
ON DUPLICATE KEY UPDATE
    `tier_name` = VALUES(`tier_name`),
    `min_hours` = VALUES(`min_hours`),
    `max_hours` = VALUES(`max_hours`),
    `refund_ratio` = VALUES(`refund_ratio`),
    `travel_fee_ratio` = VALUES(`travel_fee_ratio`),
    `is_active` = VALUES(`is_active`),
    `deleted` = 0;
