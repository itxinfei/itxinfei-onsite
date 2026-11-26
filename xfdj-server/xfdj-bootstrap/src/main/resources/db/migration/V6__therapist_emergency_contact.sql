-- =============================================================
-- V6 技师紧急联系人表（O-115 乙案 · 第 210 批）
-- -------------------------------------------------------------
-- 背景：08 §5.28 技师端安全中心八接口（emergency-contacts CRUD + set-default 5 个）
--       原无承载——emergency_contact.user_id 仅用户维度、technician 表无联系人字段，
--       用户拍板乙案＝新增独立表，与 emergency_contact 同构、归属列改 therapist_id，
--       两端语义隔离、C 端零改动（否决甲 owner_type 加列 / 丙 user_id 混用）。
-- 口径：07 v1.32 §2.14.4；雪花 BIGINT UNSIGNED 主键 / DATETIME(6) / TINYINT 自描述枚举 /
--       软删 deleted / utf8mb4 / InnoDB / 无物理外键；每技师最多 3 条由应用层校验。
-- 幂等：建表无数据写入，重复执行按 Flyway checksum 管理，不做 UPDATE 回填。
-- =============================================================

CREATE TABLE `therapist_emergency_contact` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `therapist_id`     BIGINT UNSIGNED  NOT NULL COMMENT '所属技师ID(technician.id)',
    `contact_name`     VARCHAR(32)      NOT NULL COMMENT '联系人姓名',
    `relationship`     TINYINT          NOT NULL DEFAULT 0 COMMENT '关系:0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友',
    `contact_mobile_enc` VARCHAR(256)   NOT NULL COMMENT '联系人手机号(AES-256加密+KMS;禁止明文)',
    `is_default`       TINYINT          NOT NULL DEFAULT 0 COMMENT '是否默认联系人(每技师最多1条默认)',
    `created_at`       DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted`          TINYINT          NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_therapist` (`therapist_id`, `deleted`),
    UNIQUE KEY `uk_therapist_default` (`therapist_id`, `is_default`, `deleted`) COMMENT '每技师最多1条默认联系人'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技师紧急联系人(O-115 乙案:每技师最多3条;默认联系人用于技师一键报警+行程分享)';
