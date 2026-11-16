-- ============================================================
-- V1__baseline.sql · 心飞到家数据库基线（Flyway 首个迁移）
-- DDL 唯一来源：07-数据库表结构设计.md v1.24（现行 78 张表，与 07 表名集合逐表对账一致；
--               v1.18 起 07 表数锚点正式裁准 75，见 45 §8.2 O-19 关闭；
--               v1.20 起 service_change_log 两列 ENUM 转 TINYINT，见 45 §8.2 O-16 关闭；
--               v1.24 第 65 批 O-65 新增 consent_log/deletion_log/audit_queue 三张 PIPL 审计表 + user 三承载列，75→78，见 45 §8.2 O-65 关闭）
-- 全局约定：雪花 BIGINT UNSIGNED 主键 / DATETIME(6) 本地时间 / 金额 BIGINT 分 /
--           utf8mb4 / InnoDB / 全库无物理外键（22 §9.2）
-- 表顺序：22 §9.1 八层（M1 表）→ M2 扩展表按 07 章节顺序追加
-- 相对 07 原文的偏差记录（禁顺手改任何列定义）：
--   ① 11 张表 DDL 曾因列 COMMENT 内含半角分号被首轮正则截断，已按 07 原文逐表补全
--      （commission_tier_rule/merchant/therapist/service/order_status_log/split_record/
--       ledger_entry/emergency_contact/refund_rule/refund_audit_rule/insurance_policy）
--      ——纯抽取事故，07 源文档本就正确，永久保留为施工留痕
--   ② merchant_contract 在 07 中位于 markdown 代码围栏外被漏抽，已按 07 §2.2 原文补为第 75 张
--      ——07 v1.18 已将该 DDL 归入 ```sql 围栏（O-17 关闭），本脚本与现行源一致，偏差消除
--   ③ order_refund.audit_user 行首 0x07(BEL) 控制字符系 07 源文档笔误，已删除该 1 字节
--      ——07 v1.18 已删除同源字符（O-17 关闭），本脚本与现行源一致，偏差消除
-- 已裁决冲突收口（05 §7 第 43 批 · 45 §8.2 O-16 关闭）：
--   service_change_log.change_type/operator_role 原沿用 07 的 ENUM 类型、与 22 §9.2 禁 ENUM 冲突，
--   裁准对齐全库 TINYINT 自描述规范——07 v1.20 与本脚本同步转 TINYINT，序号沿用原 ENUM 声明顺序、枚举值集合不变
-- ============================================================

-- ------------------------------------------------------------
-- 01. region
-- ------------------------------------------------------------
CREATE TABLE `region` (
    `id`               INT UNSIGNED     NOT NULL COMMENT '国标code',
    `parent_id`        INT UNSIGNED     DEFAULT 0,
    `name`             VARCHAR(64)      NOT NULL,
    `level`            TINYINT          NOT NULL COMMENT '1省/2市/3区县',
    `postal_code`      VARCHAR(8)       DEFAULT NULL,
    `is_active`        TINYINT          DEFAULT 1,
    PRIMARY KEY (`id`),
    KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行政区划';

-- ------------------------------------------------------------
-- 02. city_open
-- ------------------------------------------------------------
CREATE TABLE `city_open` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `city_id`          INT UNSIGNED     NOT NULL COMMENT '国标行政区划码(关联 region.id)',
    `open_status`      TINYINT          DEFAULT 1 COMMENT '1已开通/0未开通',
    `open_time`        DATETIME(6)     DEFAULT NULL,
    `merchant_count`   INT              DEFAULT 0,
    `therapist_count`  INT              DEFAULT 0,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_city` (`city_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市开通';

-- ------------------------------------------------------------
-- 03. sys_dict
-- ------------------------------------------------------------
CREATE TABLE `sys_dict` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `dict_type`        VARCHAR(64)      NOT NULL COMMENT 'order_status/therapist_level等',
    `dict_code`        VARCHAR(32)      NOT NULL,
    `dict_value`       VARCHAR(128)     NOT NULL,
    `sort_order`       INT              DEFAULT 0,
    `is_active`        TINYINT          DEFAULT 1,
    PRIMARY KEY (`id`),
    KEY `idx_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典';

-- ------------------------------------------------------------
-- 04. sys_user
-- ------------------------------------------------------------
CREATE TABLE `sys_user` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `username`         VARCHAR(64)      NOT NULL,
    `password_hash`    VARCHAR(128)     NOT NULL,
    `real_name`        VARCHAR(32)      DEFAULT NULL,
    `mobile`           VARCHAR(20)      DEFAULT NULL,
    `email`            VARCHAR(64)      DEFAULT NULL,
    `status`           TINYINT          DEFAULT 1,
    `last_login_at`    DATETIME(6)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运营管理员';

-- ------------------------------------------------------------
-- 05. sys_role
-- ------------------------------------------------------------
CREATE TABLE `sys_role` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `role_code`        VARCHAR(64)      NOT NULL COMMENT '角色编码(SUPER_ADMIN/FINANCE/CS)',
    `role_name`        VARCHAR(64)      NOT NULL,
    `is_system`        TINYINT          DEFAULT 0 COMMENT '是否内置(不可删)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色';

-- ------------------------------------------------------------
-- 06. sys_permission
-- ------------------------------------------------------------
CREATE TABLE `sys_permission` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `parent_id`        BIGINT UNSIGNED  DEFAULT 0,
    `perm_code`        VARCHAR(128)     NOT NULL COMMENT 'order:list/therapist:audit等',
    `perm_name`        VARCHAR(64)      NOT NULL,
    `path`             VARCHAR(256)     DEFAULT NULL COMMENT '前端路由/接口path',
    `method`           VARCHAR(8)       DEFAULT NULL COMMENT 'GET/POST等',
    `type`             TINYINT          COMMENT '1菜单/2按钮/3接口',
    `sort_order`       INT              DEFAULT 0,
    `is_active`        TINYINT          DEFAULT 1,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限点';

-- ------------------------------------------------------------
-- 07. category
-- ------------------------------------------------------------
CREATE TABLE `category` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `parent_id`        BIGINT UNSIGNED  DEFAULT 0 COMMENT '父类目',
    `name`             VARCHAR(32)      NOT NULL COMMENT '类目名',
    `icon`             VARCHAR(256)     DEFAULT NULL,
    `sort_order`       INT              DEFAULT 0,
    `is_active`        TINYINT          DEFAULT 1,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_parent` (`parent_id`),
    KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务类目';

-- ------------------------------------------------------------
-- 08. commission_tier_rule
-- ------------------------------------------------------------
CREATE TABLE `commission_tier_rule` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `scope_type`       TINYINT          NOT NULL COMMENT '1平台默认/2商户级覆盖',
    `merchant_id`      BIGINT UNSIGNED  DEFAULT NULL COMMENT 'scope=2时必填',
    `tier_min_gmv`     BIGINT           NOT NULL DEFAULT 0 COMMENT '档下界:月GMV(分,不含;首档为0)',
    `tier_max_gmv`     BIGINT           DEFAULT NULL COMMENT '档上界(分,含;NULL=无上限)',
    `platform_rate`    DECIMAL(5,2)     NOT NULL COMMENT '平台抽佣比例(%)',
    `stat_period`      TINYINT          NOT NULL DEFAULT 1 COMMENT '统计口径:1自然月',
    `status`           TINYINT          NOT NULL DEFAULT 1 COMMENT '1启用/0停用',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_scope` (`scope_type`, `merchant_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阶梯抽佣规则';

-- ------------------------------------------------------------
-- 09. user
-- ------------------------------------------------------------
CREATE TABLE `user` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '用户ID(雪花,应用侧生成)',
    `mobile`           VARCHAR(20)      NOT NULL COMMENT '手机号',
    `nickname`         VARCHAR(64)      DEFAULT NULL COMMENT '昵称',
    `avatar`           VARCHAR(512)     DEFAULT NULL COMMENT '头像URL',
    `gender`           TINYINT          DEFAULT 0 COMMENT '性别:0未知/1男/2女',
    `wechat_openid`    VARCHAR(64)      DEFAULT NULL COMMENT '微信openid',
    `wechat_unionid`   VARCHAR(64)      DEFAULT NULL COMMENT '微信unionid',
    `real_name`        VARCHAR(64)      DEFAULT NULL COMMENT '实名姓名',
    `id_card_no`       VARCHAR(32)      DEFAULT NULL COMMENT '身份证号(加密)',
    `face_verify`      TINYINT          DEFAULT 0 COMMENT '人脸核身:0未/1已',
    `status`           TINYINT          DEFAULT 1 COMMENT '状态:0禁用/1正常',
    `first_login_at`   DATETIME(6)     DEFAULT NULL COMMENT '首登时间',
    `last_login_at`    DATETIME(6)     DEFAULT NULL COMMENT '最近登录',
    `register_city_id` INT UNSIGNED     DEFAULT NULL COMMENT '注册城市ID',
    -- v1.24（第 65 批 O-65）：PIPL 隐私权利承载列（19 §5.1/§7 · 08 §2.9）
    `consent_status`   JSON             DEFAULT NULL COMMENT 'PIPL授权状态：{"marketing":1,"profile":1,"location":1}，1授予0撤回（19 §5.1 三项单独同意，撤回标记+个性化降级判断）',
    `deactivate_at`    DATETIME(6)      DEFAULT NULL COMMENT '注销申请时间(14天冷静期起点，08 §2.9 account-deactivate；冷静期内登录即恢复置NULL)',
    `cancel_status`    TINYINT          NOT NULL DEFAULT 0 COMMENT '注销状态：0=正常 1=冷静期 2=已注销(期满清除实名+PII)',
    -- v1.2：删除 balance 账户余额列——平台不自建钱包（收付通模式下资金在微信侧，见 29/05 §1.3）
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_mobile` (`mobile`),
    UNIQUE KEY `uk_openid` (`wechat_openid`),
    KEY `idx_status_city` (`status`, `register_city_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='C端用户';

-- ------------------------------------------------------------
-- 10. user_address
-- ------------------------------------------------------------
CREATE TABLE `user_address` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `name`             VARCHAR(32)      NOT NULL COMMENT '联系人',
    `mobile`           VARCHAR(20)      NOT NULL COMMENT '联系电话',
    `province`         VARCHAR(32)      DEFAULT NULL,
    `city`             VARCHAR(32)      NOT NULL,
    `district`         VARCHAR(32)      DEFAULT NULL,
    `street`           VARCHAR(32)      DEFAULT NULL,
    `address`          VARCHAR(256)     NOT NULL COMMENT '详细地址',
    `longitude`        DECIMAL(10,6)    DEFAULT NULL COMMENT '经度',
    `latitude`         DECIMAL(10,6)    DEFAULT NULL COMMENT '纬度',
    `is_default`       TINYINT          DEFAULT 0 COMMENT '是否默认地址',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_location` (`longitude`, `latitude`),
    UNIQUE KEY `uk_user_default` (`user_id`, `is_default`) COMMENT '每用户最多一条默认地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户服务地址 -- 每用户上限 10 条（应用层约束）；is_default 唯一（uk_user_default）';

-- ------------------------------------------------------------
-- 11. merchant
-- ------------------------------------------------------------
CREATE TABLE `merchant` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `merchant_name`    VARCHAR(128)     NOT NULL COMMENT '商户名称',
    `merchant_type`    TINYINT          NOT NULL COMMENT '类型:1个体(技师自营)/2企业(门店机构)',
    `user_id`          BIGINT UNSIGNED  DEFAULT NULL COMMENT '关联C端账号(个体商户时)',
    `therapist_id`     BIGINT UNSIGNED  DEFAULT NULL COMMENT '关联技师(个体商户时)',
    `logo`             VARCHAR(512)     DEFAULT NULL,
    `mobile`           VARCHAR(20)      NOT NULL COMMENT '联系电话',
    `contact_name`     VARCHAR(32)      COMMENT '联系人',
    `province`         VARCHAR(32),
    `city_id`          INT UNSIGNED     NOT NULL COMMENT '所在城市ID(关联city_open/region)',
    `city_name`        VARCHAR(32)      NOT NULL COMMENT '城市名冗余(展示用)',
    `district`         VARCHAR(32),
    `address`          VARCHAR(256)     COMMENT '门店地址',
    `longitude`        DECIMAL(10,6),
    `latitude`         DECIMAL(10,6),
    `intro`            TEXT             COMMENT '商户简介',
    `business_hours`   VARCHAR(128)     COMMENT '营业时间(如 09:00-23:00)',
    `avg_rating`       DECIMAL(3,2)     DEFAULT 0.00 COMMENT '综合评分',
    `legal_id_card_no` VARCHAR(128)     DEFAULT NULL COMMENT '法人身份证号(AES加密;企业商户必填)',
    -- v1.2：删除 commission_rate 扁平费率列——抽佣唯一真源为 commission_tier_rule 阶梯表(05 §1.3；商户级覆盖走规则表 scope_type=2)
    `status`           TINYINT          DEFAULT 0 COMMENT '0待审核/1正常/2冻结',
    `audit_remark`     VARCHAR(512)     DEFAULT NULL COMMENT '审核备注',
    `joined_at`        DATETIME(6)     DEFAULT NULL COMMENT '入驻时间',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_merchant_user` (`user_id`),
    KEY `idx_city_status` (`city_id`, `status`),
    KEY `idx_location` (`longitude`, `latitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户';

-- ------------------------------------------------------------
-- 12. merchant_qualification
-- ------------------------------------------------------------
CREATE TABLE `merchant_qualification` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `merchant_id`      BIGINT UNSIGNED  NOT NULL,
    `qual_type`        TINYINT          NOT NULL COMMENT '证照类型:1营业执照/2消防/3卫生/4法人身份证',
    `cert_no`          VARCHAR(64)      DEFAULT NULL COMMENT '证书编号',
    `cert_image`       VARCHAR(512)     NOT NULL COMMENT '证照图片URL',
    `valid_from`       DATE             DEFAULT NULL,
    `valid_until`      DATE             DEFAULT NULL,
    `audit_status`     TINYINT          DEFAULT 0 COMMENT '0待审核/1通过/2驳回',
    `audit_remark`     VARCHAR(256)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户资质';

-- ------------------------------------------------------------
-- 13. merchant_staff
-- ------------------------------------------------------------
CREATE TABLE `merchant_staff` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `merchant_id`      BIGINT UNSIGNED  NOT NULL,
    `name`             VARCHAR(32)      NOT NULL,
    `mobile`           VARCHAR(20)      NOT NULL,
    `role`             TINYINT          NOT NULL COMMENT '1店长/2前台/3财务',
    `password_hash`    VARCHAR(128)     NOT NULL,
    `status`           TINYINT          DEFAULT 1,
    `last_login_at`    DATETIME(6)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_merchant_mobile` (`merchant_id`, `mobile`),
    KEY `idx_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户子账号';

-- ------------------------------------------------------------
-- 14. merchant_account
-- ------------------------------------------------------------
CREATE TABLE `merchant_account` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `merchant_id`      BIGINT UNSIGNED  NOT NULL,
    `total_income`     BIGINT    DEFAULT 0 COMMENT '累计净得(分,对账)',
    `total_pending`    BIGINT    DEFAULT 0 COMMENT '待结算(T+1在途)(分,对账)',
    `frozen`           BIGINT    DEFAULT 0 COMMENT '冻结中(分,微信侧,对账)',
    `wechat_settled`   BIGINT    DEFAULT 0 COMMENT '微信侧已结算累计(分,只读)',
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户资金账户(只读对账)';

-- ------------------------------------------------------------
-- 15. therapist
-- ------------------------------------------------------------
CREATE TABLE `therapist` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `merchant_id`      BIGINT UNSIGNED  DEFAULT NULL COMMENT '所属商户(企业技师时)',
    `user_id`          BIGINT UNSIGNED  DEFAULT NULL COMMENT '关联用户(个体商户时)',
    `name`             VARCHAR(32)      NOT NULL COMMENT '技师姓名',
    `avatar`           VARCHAR(512)     DEFAULT NULL,
    `gender`           TINYINT          NOT NULL COMMENT '1男/2女',
    `birth_year`        YEAR             DEFAULT NULL,
    `mobile`           VARCHAR(20)      DEFAULT NULL COMMENT '联系电话(脱敏)',
    `intro`             TEXT             COMMENT '个人简介',
    `skill`             VARCHAR(256)     DEFAULT NULL COMMENT '专长标签(逗号分隔)',
    `work_years`       TINYINT          DEFAULT 0 COMMENT '从业年限',
    `level`            TINYINT          DEFAULT 1 COMMENT '等级:1新人/2资深/3专家/4金牌',
    `grade_score`       DECIMAL(3,2)     DEFAULT 0.00 COMMENT '综合分(0-5)',
    `rating_count`     INT              DEFAULT 0 COMMENT '评价数',
    `total_orders`     INT              DEFAULT 0 COMMENT '累计接单数',
    `month_orders`     INT              DEFAULT 0 COMMENT '本月接单数',
    `status`           TINYINT          DEFAULT 0 COMMENT '0待审核/1上岗/2休息/3下线/4冻结',
    `online_status`    TINYINT          DEFAULT 0 COMMENT '运行态:0离线/1在线空闲/2在线服务中(订单锁定)/3忙碌(暂缓派单)——01 §4.5.2 四态',
    `city_id`          INT UNSIGNED     NOT NULL COMMENT '服务城市ID',
    `id_card_no`       VARCHAR(128)     DEFAULT NULL COMMENT '身份证号(AES加密;入驻落库,对应08入驻接口idCard)',
    `service_radius`   INT              DEFAULT 50 COMMENT '服务半径km',
    `auth_face`        TINYINT          DEFAULT 0 COMMENT '人脸识别:0未/1已',
    `auth_health`      TINYINT          DEFAULT 0 COMMENT '健康证:0未/1已',
    `auth_skill`       TINYINT          DEFAULT 0 COMMENT '技能证:0未/1已',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_merchant` (`merchant_id`),
    KEY `idx_city_status` (`city_id`, `status`),
    KEY `idx_online` (`online_status`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技师';

-- ------------------------------------------------------------
-- 16. therapist_qualification
-- ------------------------------------------------------------
CREATE TABLE `therapist_qualification` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `therapist_id`     BIGINT UNSIGNED  NOT NULL,
    `qual_type`        TINYINT          NOT NULL COMMENT '1健康证/2技能等级证/3身份证/4培训合格',
    `cert_no`          VARCHAR(64)      DEFAULT NULL,
    `cert_image`       VARCHAR(512)     NOT NULL,
    `valid_from`       DATE             DEFAULT NULL,
    `valid_until`      DATE             DEFAULT NULL,
    `audit_status`     TINYINT          DEFAULT 0 COMMENT '0待审核/1通过/2驳回',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_therapist` (`therapist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技师资质';

-- ------------------------------------------------------------
-- 17. therapist_schedule
-- ------------------------------------------------------------
CREATE TABLE `therapist_schedule` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `therapist_id`     BIGINT UNSIGNED  NOT NULL,
    `schedule_date`    DATE             NOT NULL COMMENT '排班日期',
    `time_slot_start`  TIME             NOT NULL COMMENT '可约开始',
    `time_slot_end`    TIME             NOT NULL COMMENT '可约结束',
    `is_available`     TINYINT          DEFAULT 1 COMMENT '1可约/0不可',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_therapist_slot` (`therapist_id`, `schedule_date`, `time_slot_start`),
    KEY `idx_date` (`schedule_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技师排班';

-- ------------------------------------------------------------
-- 18. sys_user_role
-- ------------------------------------------------------------
CREATE TABLE `sys_user_role` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `role_id`          BIGINT UNSIGNED  NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-用户';

-- ------------------------------------------------------------
-- 19. sys_role_permission
-- ------------------------------------------------------------
CREATE TABLE `sys_role_permission` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `role_id`          BIGINT UNSIGNED  NOT NULL,
    `permission_id`    BIGINT UNSIGNED  NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-权限';

-- ------------------------------------------------------------
-- 20. service
-- ------------------------------------------------------------
CREATE TABLE `service` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `category_id`      INT UNSIGNED     NOT NULL,
    `city_id`          INT UNSIGNED     DEFAULT 0 COMMENT '服务城市(全国=0)',
    `merchant_id`      BIGINT UNSIGNED  DEFAULT NULL COMMENT '发布商户(平台发布为NULL)',
    `name`             VARCHAR(128)     NOT NULL COMMENT '项目名',
    `description`      TEXT             COMMENT '服务说明',
    `cover_image`      VARCHAR(512)     DEFAULT NULL,
    `images`           JSON             DEFAULT NULL COMMENT '详情图集(对应08项目详情images数组)',
    `duration_min`     SMALLINT         NOT NULL COMMENT '时长分钟',
    `price`            BIGINT    NOT NULL COMMENT '价格(分)',
    `original_price`   BIGINT    DEFAULT NULL COMMENT '原价(分,划线价;对应08详情originalPrice)',
    `travel_fee_type`  TINYINT          DEFAULT 1 COMMENT '出行费:0免/1按距离/2固定',
    `travel_fee_rule`  VARCHAR(256)     DEFAULT NULL COMMENT '出行费规则JSON',
    `tags`             VARCHAR(256)     DEFAULT NULL COMMENT '标签(逗号分隔)',
    `status`           TINYINT          DEFAULT 1 COMMENT '0 删除 1 上架 2 下架；下架仅影响新单，进行中订单原价保护',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_merchant` (`merchant_id`),
    KEY `idx_city` (`city_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目';

-- ------------------------------------------------------------
-- 21. service_change_log
-- ------------------------------------------------------------
CREATE TABLE `service_change_log` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `service_id`       BIGINT UNSIGNED  NOT NULL,
    `change_type`      TINYINT          NOT NULL COMMENT '变更类型（v1.20 O-16：原ENUM转TINYINT对齐22§9.2，序号沿用原ENUM声明顺序，枚举值集合不变）：1CREATE新建 2EDIT编辑 3ON_SALE上架 4OFF_SALE下架 5DELETE删除',
    `operator_id`      BIGINT UNSIGNED  NOT NULL COMMENT '操作人（sys=0）',
    `operator_role`    TINYINT          NOT NULL COMMENT '操作角色（v1.20 O-16：原ENUM转TINYINT对齐22§9.2，序号沿用原ENUM声明顺序，枚举值集合不变）：1MERCHANT商户 2ADMIN管理员 3SYS系统',
    `snapshot_before`  JSON             DEFAULT NULL,
    `snapshot_after`   JSON             DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_service_time` (`service_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='service 变更审计日志（保留 180 天，合规留痕）';

-- ------------------------------------------------------------
-- 22. therapist_service
-- ------------------------------------------------------------
CREATE TABLE `therapist_service` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `therapist_id`     BIGINT UNSIGNED  NOT NULL,
    `service_id`       BIGINT UNSIGNED  NOT NULL,
    `custom_price`     BIGINT    DEFAULT NULL COMMENT '技师自定义价(覆盖默认)(分)',
    `is_visible`       TINYINT          DEFAULT 1 COMMENT '是否在技师页面展示',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_therapist_service` (`therapist_id`, `service_id`),
    KEY `idx_service` (`service_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技师服务项目';

-- ------------------------------------------------------------
-- 23. coupon_template
-- ------------------------------------------------------------
CREATE TABLE `coupon_template` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `name`             VARCHAR(64)      NOT NULL,
    `type`              TINYINT          NOT NULL COMMENT '1满减/2折扣/3立减/4新人礼包',
    `value`            BIGINT    NOT NULL COMMENT '面额(分或%)',
    `min_amount`       BIGINT    DEFAULT 0 COMMENT '门槛(分)',
    `scope_type`       TINYINT          DEFAULT 1 COMMENT '1全平台/2商户/3类目',
    `scope_id`         BIGINT UNSIGNED  DEFAULT NULL,
    `total_count`      INT              COMMENT '总量(NULL=不限)',
    `claimed_count`    INT              DEFAULT 0,
    `per_user_limit`   TINYINT          DEFAULT 1,
    `valid_days`       INT              COMMENT '领取后有效天数',
    `valid_from`       DATETIME(6)     DEFAULT NULL COMMENT '绝对有效从',
    `valid_until`      DATETIME(6)     DEFAULT NULL COMMENT '绝对有效至',
    `sponsor_type`     TINYINT          DEFAULT 1 COMMENT '1平台承担/2商户承担',
    `status`           TINYINT          DEFAULT 1,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_valid` (`status`, `valid_from`, `valid_until`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板';

-- ------------------------------------------------------------
-- 24. marketing_activity
-- ------------------------------------------------------------
CREATE TABLE `marketing_activity` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `name`             VARCHAR(128)     NOT NULL,
    `type`              TINYINT          NOT NULL COMMENT '1秒杀/2直降/3邀请有礼/4新人礼包/5拼团',
    `banner`           VARCHAR(512)     DEFAULT NULL,
    `rule_json`        JSON             NOT NULL COMMENT '活动规则(灵活配置)',
    `start_time`       DATETIME(6)     NOT NULL,
    `end_time`         DATETIME(6)     NOT NULL,
    `status`           TINYINT          DEFAULT 1 COMMENT '0待生效/1进行中/2已结束/3暂停',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_time_status` (`start_time`, `end_time`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销活动';

-- ------------------------------------------------------------
-- 25. order
-- ------------------------------------------------------------
CREATE TABLE `order` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_no`         VARCHAR(32)      NOT NULL COMMENT '订单编号(唯一)',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `user_name`        VARCHAR(32)      DEFAULT NULL COMMENT '冗余收件人',
    `user_mobile`      VARCHAR(20)      DEFAULT NULL COMMENT '冗余手机号(一期明文+出参脱敏，05 §7 拍板；二期加密迁移见 26 §9)',
    `address_id`       BIGINT UNSIGNED  NOT NULL COMMENT '用户地址ID',
    `address_snapshot` JSON             NOT NULL COMMENT '快照:地址/联系人/电话',
    `therapist_id`     BIGINT UNSIGNED  DEFAULT NULL COMMENT '指定技师(可选)',
    `merchant_id`      BIGINT UNSIGNED  NOT NULL COMMENT '接单商户',
    `service_id`       BIGINT UNSIGNED  NOT NULL COMMENT '支付项目(主项目)',
    `appoint_time`     DATETIME(6)     NOT NULL COMMENT '预约时间',
    `amount`           BIGINT    NOT NULL COMMENT '订单金额(分)',
    `travel_fee`       BIGINT    DEFAULT 0 COMMENT '出行费(分)',
    `discount_amount`  BIGINT    DEFAULT 0 COMMENT '优惠抵扣(分)',
    `pay_amount`       BIGINT    NOT NULL COMMENT '实付金额(分)',
    `status`           TINYINT          DEFAULT 0 COMMENT '状态机(node:0待支付→1待接单→2已派单→3技师出发→4已到达→5服务中→6待用户确认(G9)→7已完成→8待分账→9售后中→10退款中→11已退款→12已取消→13已分账)',
    `pay_time`         DATETIME(6)     DEFAULT NULL,
    `pay_no`           VARCHAR(64)      DEFAULT NULL COMMENT '第三方支付流水',
    `fulfill_time`     DATETIME(6)     DEFAULT NULL COMMENT '服务结束时间',
    `complete_time`    DATETIME(6)     DEFAULT NULL COMMENT '完成时间',
    `confirm_status`     TINYINT      NOT NULL DEFAULT 0 COMMENT 'G9验收确认状态:0未确认 1用户确认中 2用户已确认 3超时默认通过(25 §1 G9子态;对齐08 §2.5 confirm-start/end)',
    `confirm_start_time` DATETIME(6)  DEFAULT NULL COMMENT 'G9用户发起验收确认时间(confirm-start:status 6→6a)',
    `confirm_end_time`   DATETIME(6)  DEFAULT NULL COMMENT 'G9用户完成验收确认时间(confirm-end:status 6a→7)',
    `cancel_reason`    VARCHAR(256)     DEFAULT NULL,
    `cancel_user`      TINYINT          DEFAULT NULL COMMENT '1用户/2商户/3系统',
    `remark`           VARCHAR(512)     DEFAULT NULL COMMENT '用户备注',
    `extra`            JSON             DEFAULT NULL COMMENT '扩展字段',
    `version`          INT              NOT NULL DEFAULT 0 COMMENT '乐观锁版本号(25 §5.3 状态机 CAS)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_therapist` (`therapist_id`),
    KEY `idx_merchant_status` (`merchant_id`, `status`),
    KEY `idx_created_time` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='主订单';

-- ------------------------------------------------------------
-- 26. order_item
-- ------------------------------------------------------------
CREATE TABLE `order_item` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `service_id`       BIGINT UNSIGNED  NOT NULL,
    `service_name`     VARCHAR(128)     NOT NULL COMMENT '冗余',
    `duration`         SMALLINT         NOT NULL COMMENT '时长分钟',
    `price`            BIGINT    NOT NULL,
    `quantity`         TINYINT          DEFAULT 1,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单服务项';

-- ------------------------------------------------------------
-- 27. order_status_log
-- ------------------------------------------------------------
CREATE TABLE `order_status_log` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `from_status`      TINYINT          DEFAULT NULL,
    `to_status`        TINYINT          NOT NULL,
    `event`            VARCHAR(64)      NOT NULL COMMENT '转换事件名(pay/assign/grab/depart/arrive/start/complete/confirm_start/confirm_end/confirm_timeout/review/settle/refund/rollback等,对齐25 §2.1;G9验收双确认6→6a→7留痕统一归本表)',
    `operator_type`    TINYINT          NOT NULL COMMENT '1用户/2商户/3技师/4运营/5系统/6商户代操作(与25附录A统一;v1.2拆分运营与系统;v1.28补6=MERCHANT_DELEGATE双主体留痕)',
    `operator_id`      BIGINT UNSIGNED  DEFAULT NULL,
    `reason`           VARCHAR(256)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单状态日志';

-- ------------------------------------------------------------
-- 28. order_track
-- ------------------------------------------------------------
CREATE TABLE `order_track` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `event_type`       TINYINT          NOT NULL COMMENT '0已接单/1出发/2到达/3开始/4结束/5异常上报/9报警态',
    `longitude`        DECIMAL(10,6)    DEFAULT NULL,
    `latitude`         DECIMAL(10,6)    DEFAULT NULL,
    `snapshot_image`   VARCHAR(512)     DEFAULT NULL COMMENT '凭证图片',
    `extra`            JSON             DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_order_event` (`order_id`, `event_type`),
    KEY `idx_time` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='履约轨迹';

-- ------------------------------------------------------------
-- 29. order_refund
-- ------------------------------------------------------------
CREATE TABLE `order_refund` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `order_no`         VARCHAR(32)      NOT NULL COMMENT '冗余',
    `refund_no`         VARCHAR(32)      NOT NULL COMMENT '退款单号',
    `refund_amount`    BIGINT    NOT NULL,
    `reason`           VARCHAR(512)     NOT NULL,
    `refund_type`      TINYINT          DEFAULT 1 COMMENT '1全额/2部分',
    `status`           TINYINT          DEFAULT 0 COMMENT '0申请/1审核通过/2打款中/3退款成功/4驳回',
    `audit_user`       VARCHAR(64)      DEFAULT NULL COMMENT '审核人(运营账号)',
    `third_refund_no`  VARCHAR(64)      DEFAULT NULL COMMENT '第三方退款流水',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_refund_no` (`refund_no`),
    KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款单';

-- ------------------------------------------------------------
-- 30. pay_record
-- ------------------------------------------------------------
CREATE TABLE `pay_record` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `pay_no`           VARCHAR(64)      NOT NULL COMMENT '本地支付流水',
    `order_no`         VARCHAR(32)      NOT NULL,
    `pay_amount`       BIGINT    NOT NULL,
    `pay_type`         TINYINT          NOT NULL COMMENT '1微信支付(v1.2:无余额/组合支付——平台不自建钱包)',
    `pay_status`       TINYINT          DEFAULT 0 COMMENT '0待支付/1支付中/2成功/3失败/4关闭',
    `third_pay_no`     VARCHAR(64)      DEFAULT NULL COMMENT '第三方(微信)流水号',
    `third_callback`   JSON             DEFAULT NULL COMMENT '支付回调原文',
    `paid_at`          DATETIME(6)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_no` (`pay_no`),
    KEY `idx_order` (`order_no`),
    KEY `idx_status` (`pay_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录';

-- ------------------------------------------------------------
-- 31. split_record
-- ------------------------------------------------------------
CREATE TABLE `split_record` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_no`         VARCHAR(32)      NOT NULL,
    `paid_amount`      BIGINT    NOT NULL COMMENT '订单实付(分)',
    `service_amount`   BIGINT    NOT NULL COMMENT '服务费(分,不含出行费——佣金基数,29 §7.1拍板;平台券场景取券前原价——券额平台承担不入基数,已拍板按原价,29 §4.1)',
    `platform_amount`  BIGINT    NOT NULL COMMENT '平台所得(分)',
    `platform_rate`    TINYINT UNSIGNED NOT NULL COMMENT '实际抽佣率快照(整数%,50/45/40;v1.2由DECIMAL改TINYINT,对齐29 §9.1)',
    `merchant_amount`  BIGINT    DEFAULT 0 COMMENT '商户所得(分;企业商户场景,个体商户恒0——29 §2.1)',
    `therapist_amount` BIGINT    NOT NULL COMMENT '技师所得(分;企业商户场景为0)',
    `travel_fee_share` BIGINT    DEFAULT 0 COMMENT '出行费(100%归技师,不计佣金基数;v1.2改名对齐29)',
    `coupon_subsidy_platform` BIGINT DEFAULT 0 COMMENT '平台券补贴(分;平台券按原价分成,29 §4.2)',
    `channel_code`     VARCHAR(32)      NOT NULL COMMENT '分账通道(WECHAT_PAY/PLAN_A/AGENCY;SplitChannel实现标识)',
    `channel_txn_id`   VARCHAR(64)      DEFAULT NULL COMMENT '通道侧分账/解冻流水号',
    `channel_account_id` VARCHAR(64)    NOT NULL COMMENT '通道侧收款账户(二级商户号·分账接收方必填)',
    `tier_version`     BIGINT           NOT NULL DEFAULT 1 COMMENT '命中的规则版本(佣金快照依据)',
    `is_split_done`    TINYINT          DEFAULT 0 COMMENT '分账子状态机(29 §5.1):0PENDING待分账/1PROCESSING分账中/2SUCCESS已分账/3FAILED失败/4MANUAL人工介入/5WRITEOFF豁免核销/6ROLLBACK回退中/7ROLLBACK_SUCCESS回退成功/8ROLLBACK_FAILED回退失败',
    `settle_time`      DATETIME(6)      DEFAULT NULL COMMENT '实际分账完成时间(毫秒,v1.2对齐29 §9.1)',
    `operator_id`      BIGINT UNSIGNED  DEFAULT NULL COMMENT '人工处理人(MANUAL/WRITEOFF时)',
    `request_json`     JSON             DEFAULT NULL COMMENT '通道请求报文(审计)',
    `response_json`    JSON             DEFAULT NULL COMMENT '通道响应报文(审计)',
    `client_ip`        VARCHAR(45)      DEFAULT NULL COMMENT '触发方IP(审计)',
    `trace_id`         VARCHAR(64)      DEFAULT NULL COMMENT '链路追踪ID(审计)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order` (`order_no`),
    KEY `idx_status` (`is_split_done`),
    KEY `idx_channel` (`channel_code`, `channel_txn_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='单笔分账记录';

-- ------------------------------------------------------------
-- 32. ledger_account
-- ------------------------------------------------------------
CREATE TABLE `ledger_account` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `owner_type`       TINYINT          NOT NULL COMMENT '1平台/2商户/3技师',
    `owner_id`         BIGINT UNSIGNED  NOT NULL,
    `balance`          BIGINT    DEFAULT 0 COMMENT '余额(分)',
    `frozen`           BIGINT    DEFAULT 0 COMMENT '冻结(分)',
    `total_in`         BIGINT    DEFAULT 0 COMMENT '累计流入(分)',
    `total_out`        BIGINT    DEFAULT 0 COMMENT '累计流出(分)',
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_owner` (`owner_type`, `owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户总账 -- 合规红线：客户备付金账户余额不可挪用给他人结算；平台自有资金记录在独立账簿（物理隔离）';

-- ------------------------------------------------------------
-- 33. ledger_entry
-- ------------------------------------------------------------
CREATE TABLE `ledger_entry` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `account_id`       BIGINT UNSIGNED  NOT NULL,
    `biz_type`         TINYINT          NOT NULL COMMENT '1订单收入/2退款扣回/3预留(方案甲A2A双分录备用,一期不使用——到账统一记17,已拍板单分录)/4手续费/5奖励/16应收佣金/17佣金冲销(应收转实收,方案甲到账亦用此类型)/18豁免兜底(v1.2对齐29 §4/§5;无提现类型——资金在微信侧)',
    `biz_no`           VARCHAR(32)      NOT NULL COMMENT '业务单号',
    `direction`        TINYINT          NOT NULL COMMENT '1入账/2出账',
    `amount`           BIGINT    NOT NULL,
    `balance_after`    BIGINT    NOT NULL COMMENT '变动后余额',
    `split_record_id`  BIGINT UNSIGNED  DEFAULT NULL COMMENT '关联分账记录',
    `remark`           VARCHAR(256)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_account_time` (`account_id`, `created_at`),
    KEY `idx_biz` (`biz_type`, `biz_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分账流水明细';

-- ------------------------------------------------------------
-- 34. coupon
-- ------------------------------------------------------------
CREATE TABLE `coupon` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `template_id`      BIGINT UNSIGNED  NOT NULL,
    `coupon_code`      VARCHAR(32)      NOT NULL,
    `status`           TINYINT          DEFAULT 0 COMMENT '0未使用/1已使用(核销)/2过期/3作废/4冻结(下单预扣)/5已分账(终态)/6已回滚(支付超时或售后)——01 §4.8 券状态机,M3 生效',
    `use_order_no`     VARCHAR(32)      DEFAULT NULL COMMENT '使用订单',
    `claimed_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `used_at`          DATETIME(6)     DEFAULT NULL,
    `expire_at`        DATETIME(6)     NOT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`coupon_code`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_expire` (`expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券';

-- ------------------------------------------------------------
-- 35. review
-- ------------------------------------------------------------
CREATE TABLE `review` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `therapist_id`     BIGINT UNSIGNED  NOT NULL,
    `overall_rating`   TINYINT          NOT NULL COMMENT '总体1-5',
    `skill_rating`     TINYINT          DEFAULT NULL COMMENT '技能评分',
    `service_rating`   TINYINT          DEFAULT NULL COMMENT '服务态度',
    `punctual_rating`  TINYINT          DEFAULT NULL COMMENT '准时',
    `content`          TEXT             COMMENT '文字评价',
    `images`           JSON             COMMENT '图片列表',
    `tags`             VARCHAR(256)     DEFAULT NULL COMMENT '标签(多选)',
    `is_anonymous`     TINYINT          DEFAULT 0,
    `reply`            TEXT             COMMENT '商户/技师回复',
    `reply_at`         DATETIME(6)     DEFAULT NULL,
    `is_visible`       TINYINT          DEFAULT 1,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order` (`order_id`),
    KEY `idx_therapist` (`therapist_id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价';

-- ------------------------------------------------------------
-- 36. review_complaint
-- ------------------------------------------------------------
CREATE TABLE `review_complaint` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `against_type`     TINYINT          NOT NULL COMMENT '1技师/2商户',
    `against_id`       BIGINT UNSIGNED  NOT NULL,
    `type`             TINYINT          NOT NULL COMMENT '1服务态度/2价格争议/3人身安全/4财物纠纷/5爽约',
    `description`      TEXT             NOT NULL,
    `images`           JSON             DEFAULT NULL,
    `status`           TINYINT          DEFAULT 0 COMMENT '0待处理/1处理中/2已处理/3已关闭',
    `after_sale_sub_status` TINYINT     DEFAULT NULL COMMENT '售后裁决子状态(25 §8):90投诉提交/91客服受理/92双方举证/93运营裁决/94执行中/95已关闭(v1.2补——承载25 §8子状态机)',
    `handler_id`       BIGINT UNSIGNED  DEFAULT NULL COMMENT '处理人',
    `handle_result`    TEXT             DEFAULT NULL,
    `handled_at`       DATETIME(6)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉工单';

-- ------------------------------------------------------------
-- 37. user_favorite
-- ------------------------------------------------------------
CREATE TABLE `user_favorite` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `therapist_id`     BIGINT UNSIGNED  NOT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_therapist` (`user_id`, `therapist_id`),
    KEY `idx_therapist` (`therapist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技师收藏';

-- ------------------------------------------------------------
-- 38. user_footprint
-- ------------------------------------------------------------
CREATE TABLE `user_footprint` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `type`             TINYINT          NOT NULL COMMENT '浏览对象类型：1=项目(project) 2=技师(technician)',
    `target_id`        BIGINT UNSIGNED  NOT NULL COMMENT '浏览对象ID（type=1为项目ID、type=2为技师ID，统一承载）',
    `view_duration`    INT UNSIGNED     NOT NULL DEFAULT 0 COMMENT '浏览时长(秒)',
    `source`           TINYINT          NOT NULL DEFAULT 1 COMMENT '浏览来源：1=搜索 2=运营位 3=分享 4=复购',
    `viewed_at`        DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_user_type_time` (`user_id`, `type`, `viewed_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户浏览足迹（项目/技师）';

-- ------------------------------------------------------------
-- 38a. consent_log（PIPL 撤回同意审计 · 08 §2.9 consent-revoke · 19 §7）
-- ------------------------------------------------------------
CREATE TABLE `consent_log` (
    `id`            BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`       BIGINT UNSIGNED  NOT NULL COMMENT '用户ID',
    `consent_type`  TINYINT          NOT NULL COMMENT '授权类型：1=营销推送 2=画像分析 3=位置采集',
    `action`        TINYINT          NOT NULL COMMENT '动作：1=授予 2=撤回',
    `ip`            VARCHAR(64)      DEFAULT NULL COMMENT '操作IP',
    `created_at`    DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_user_type_time` (`user_id`, `consent_type`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='PIPL撤回同意审计（append-only；撤回时同步标记 user.consent_status，19 §5.1）';

-- ------------------------------------------------------------
-- 38b. deletion_log（PIPL 删除权审计 · 08 §2.9 delete-data · 19 §7 · 30天软删）
-- ------------------------------------------------------------
CREATE TABLE `deletion_log` (
    `id`                 BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`            BIGINT UNSIGNED  NOT NULL COMMENT '用户ID',
    `delete_scope`       TINYINT          NOT NULL COMMENT '删除范围：1=浏览记录 2=地址 3=IM记录',
    `request_id`         VARCHAR(64)      DEFAULT NULL COMMENT '请求幂等ID',
    `status`             TINYINT          NOT NULL DEFAULT 0 COMMENT '状态：0=处理中 1=已软删 2=已物理删除',
    `soft_deleted_at`    DATETIME(6)      DEFAULT NULL COMMENT '软删除时间',
    `physical_delete_at` DATETIME(6)      DEFAULT NULL COMMENT '物理删除时间(软删后30天，19 §7)',
    `created_at`         DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_status_physical` (`status`, `physical_delete_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='PIPL删除权审计（30天软删→物理删；不影响已进行订单的法律保留）';

-- ------------------------------------------------------------
-- 38c. audit_queue（PIPL 人工审核/数据导出队列 · 08 §2.9 profile-edit-request · data-export · 19 §7 · 3工作日）
-- ------------------------------------------------------------
CREATE TABLE `audit_queue` (
    `id`            BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`       BIGINT UNSIGNED  NOT NULL COMMENT '用户ID',
    `request_type`  TINYINT          NOT NULL COMMENT '请求类型：1=手机号 2=姓名 3=其他资料 4=数据导出(08 v1.20 data-export·限7天/次)',
    `request_body`  JSON             DEFAULT NULL COMMENT '请求内容(更正：原值/新值，手机号/姓名变更需重新人脸核；导出：scope/format)',
    `status`        TINYINT          NOT NULL DEFAULT 0 COMMENT '审核/导出状态：0=待审核或处理中 1=通过或可下载 2=驳回或过期(19 §7 L293)',
    `reviewer_id`   BIGINT UNSIGNED  DEFAULT NULL COMMENT '审核运营ID(关联 sys_user；数据导出无审核置NULL)',
    `review_at`     DATETIME(6)      DEFAULT NULL COMMENT '审核时间',
    `sla_deadline`  DATETIME(6)      DEFAULT NULL COMMENT 'SLA截止(更正：提交后3工作日19 §5.1；导出：链接24h过期点08 §2.9)',
    `created_at`    DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_status_sla` (`status`, `sla_deadline`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='PIPL人工审核/数据导出队列（更正3工作日处置·导出限7天/次，运营后台审核）';

-- ------------------------------------------------------------
-- 39. im_session
-- ------------------------------------------------------------
CREATE TABLE `im_session` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `session_type`     TINYINT          NOT NULL COMMENT '1单聊/2群聊/3系统通知',
    `order_id`         BIGINT UNSIGNED  DEFAULT NULL COMMENT '关联订单',
    `user_id`          BIGINT UNSIGNED  NOT NULL,
    `therapist_id`     BIGINT UNSIGNED  DEFAULT NULL,
    `merchant_id`      BIGINT UNSIGNED  DEFAULT NULL,
    `last_message`     VARCHAR(512)     DEFAULT NULL COMMENT '最后一条消息',
    `last_time`        DATETIME(6)     DEFAULT NULL,
    `unread_count`     INT              DEFAULT 0,
    `is_muted`         TINYINT          DEFAULT 0,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `channel`  VARCHAR(64)     DEFAULT NULL COMMENT '腾讯IM channelId',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IM会话';

-- ------------------------------------------------------------
-- 40. im_message
-- ------------------------------------------------------------
CREATE TABLE `im_message` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `session_id`       BIGINT UNSIGNED  NOT NULL,
    `sender_type`      TINYINT          NOT NULL COMMENT '1用户/2技师/3商户/4系统',
    `sender_id`        BIGINT UNSIGNED  NOT NULL,
    `msg_type`         TINYINT          NOT NULL COMMENT '1文本/2图片/3语音/4视频/5自定义',
    `content`          TEXT             COMMENT '内容(Base64或引用)',
    `extra`            JSON             DEFAULT NULL COMMENT '自定义扩展',
    `is_read`          TINYINT          DEFAULT 0 COMMENT '是否已读（技师已读后不可撤）',
    `read_at`          DATETIME(6)     DEFAULT NULL,
    `is_recall`        TINYINT          DEFAULT 0 COMMENT '是否已撤回',
    `recall_time`      DATETIME(6)     DEFAULT NULL COMMENT '撤回时间',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_session_time` (`session_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IM消息 -- 业务约束：文本消息 5min 撤回，技师已读不可撤，SYS_NOTIFY 不可撤';

-- ------------------------------------------------------------
-- 41. im_offline_msg
-- ------------------------------------------------------------
CREATE TABLE `im_offline_msg` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `msg_id`           VARCHAR(64)      NOT NULL COMMENT '消息唯一ID',
    `session_id`       BIGINT UNSIGNED  NOT NULL COMMENT '关联 im_session.id',
    `receiver_id`      BIGINT UNSIGNED  NOT NULL COMMENT '接收方 user_id/therapist_id',
    `payload`          MEDIUMTEXT       NOT NULL COMMENT '离线消息体 JSON',
    `push_status`      TINYINT          NOT NULL DEFAULT 0 COMMENT '0待推送/1已推送/2已送达/3失败',
    `retry_count`      INT              NOT NULL DEFAULT 0,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `pushed_at`        DATETIME(6)     DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_msg_id` (`msg_id`),
    KEY `idx_receiver_status` (`receiver_id`, `push_status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IM离线消息表';

-- ------------------------------------------------------------
-- 42. notification
-- ------------------------------------------------------------
CREATE TABLE `notification` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `recipient_type`   TINYINT          NOT NULL COMMENT '1用户/2技师/3运营',
    `recipient_id`     BIGINT UNSIGNED  NOT NULL,
    `type`             TINYINT          NOT NULL COMMENT '1=售后(after_sale)/2=系统(system)/3=活动(activity)/4=工单(ticket)/5=退款(refund) —— G14 五类 Tab 权威真源，与 08 §2.9 行367 notification/list + 30 §9.9 通知中心 + 14 §3 notification_type 种子保持五类一致',
    `title`            VARCHAR(64)      NOT NULL,
    `body`             VARCHAR(512)     NOT NULL,
    `link`             VARCHAR(256)     DEFAULT NULL COMMENT '跳转路径',
    `is_read`          TINYINT          DEFAULT 0,
    `read_at`          DATETIME(6)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_recipient` (`recipient_type`, `recipient_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知';

-- ------------------------------------------------------------
-- 43. privacy_number_bind
-- ------------------------------------------------------------
CREATE TABLE `privacy_number_bind` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL,
    `bind_type`        TINYINT          NOT NULL COMMENT '1用户-技师/2用户-商户',
    `axb_no`           VARCHAR(32)      DEFAULT NULL COMMENT '运营商虚拟号(X号码)',
    `user_real_no`     VARCHAR(64)      NOT NULL COMMENT '用户真实号(加密存储)',
    `target_real_no`   VARCHAR(64)      NOT NULL COMMENT '技师/商户真实号(加密存储)',
    `provider`         TINYINT          NOT NULL DEFAULT 1 COMMENT '1阿里云隐私保护/2腾讯云',
    `subsid_id`        VARCHAR(64)      DEFAULT NULL COMMENT '厂商绑定关系ID',
    `status`           TINYINT          NOT NULL DEFAULT 0 COMMENT '0待绑定/1生效/2已解绑/3失败',
    `expire_at`        DATETIME(6)     DEFAULT NULL COMMENT '失效时间(订单完成+N小时自动解绑)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_bind` (`order_id`, `bind_type`),
    KEY `idx_status_expire` (`status`, `expire_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='虚拟号绑定记录';

-- ------------------------------------------------------------
-- 44. mq_transaction_log
-- ------------------------------------------------------------
CREATE TABLE `mq_transaction_log` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `msg_id`           VARCHAR(64)      NOT NULL COMMENT '消息ID(RocketMQ 返回)',
    `topic`            VARCHAR(64)      NOT NULL,
    `tag`              VARCHAR(64)      DEFAULT NULL,
    `msg_key`          VARCHAR(128)     DEFAULT NULL COMMENT '业务Key',
    `body`             MEDIUMTEXT       NOT NULL COMMENT '消息体 JSON',
    `status`           TINYINT          NOT NULL DEFAULT 0 COMMENT '0待投递/1已投递/2投递失败',
    `retry_count`      INT              NOT NULL DEFAULT 0,
    `max_retry`        INT              NOT NULL DEFAULT 5,
    `next_retry_at`    DATETIME(6)     DEFAULT NULL COMMENT '下次重试时间',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_msg_id` (`msg_id`),
    KEY `idx_status_retry` (`status`, `retry_count`, `next_retry_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RocketMQ本地事务消息表';

-- ------------------------------------------------------------
-- 45. mq_dead_letter_log
-- ------------------------------------------------------------
CREATE TABLE `mq_dead_letter_log` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `origin_topic`     VARCHAR(64)      NOT NULL COMMENT '原始Topic',
    `origin_tag`       VARCHAR(64)      DEFAULT NULL,
    `consumer_group`   VARCHAR(64)      NOT NULL,
    `msg_id`           VARCHAR(64)      NOT NULL COMMENT 'RocketMQ MsgId',
    `msg_key`          VARCHAR(128)     DEFAULT NULL COMMENT '业务Key',
    `body`             MEDIUMTEXT       NOT NULL,
    `error_msg`        TEXT             DEFAULT NULL COMMENT '最后失败原因',
    `retry_count`      INT              NOT NULL DEFAULT 0,
    `status`           TINYINT          NOT NULL DEFAULT 0 COMMENT '0待处理/1已告警/2处理中/3手工重投成功/4手工重投失败/5丢弃',
    `alert_sent`       TINYINT          NOT NULL DEFAULT 0 COMMENT '0未告警/1已告警',
    `handled_by`       BIGINT UNSIGNED  DEFAULT NULL COMMENT '处理人 sys_user.id',
    `handled_at`       DATETIME(6)     DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_msg_id` (`msg_id`),
    KEY `idx_status_alert` (`status`, `alert_sent`, `created_at`),
    KEY `idx_origin_topic` (`origin_topic`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='RocketMQ死信日志';

-- ------------------------------------------------------------
-- 46. audit_log
-- ------------------------------------------------------------
CREATE TABLE `audit_log` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `operator_type`    TINYINT          COMMENT '1运营/2商户/3技师',
    `operator_id`      BIGINT UNSIGNED  NOT NULL,
    `action`           VARCHAR(256)     NOT NULL COMMENT '操作描述',
    `target_type`      VARCHAR(64)      COMMENT '操作对象类型',
    `target_id`        VARCHAR(64)      COMMENT '操作对象ID',
    `ip`               VARCHAR(64)      DEFAULT NULL,
    `user_agent`       VARCHAR(512)     DEFAULT NULL,
    `request_body`     JSON             DEFAULT NULL,
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id`),
    KEY `idx_operator` (`operator_type`, `operator_id`, `created_at`),
    KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计';

-- ------------------------------------------------------------
-- 47. sys_config
-- ------------------------------------------------------------
CREATE TABLE `sys_config` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID(应用侧生成)',
    `config_key` VARCHAR(128) NOT NULL COMMENT '配置键（全局唯一；格式：{module}.{name}，例：order.pay_timeout_minutes）',
    `config_name` VARCHAR(256) NOT NULL COMMENT '可读中文名（例：待支付超时时长）',
    `config_value` TEXT NOT NULL COMMENT '当前值（字符串表达；按 type 转换）',
    `value_type` TINYINT NOT NULL DEFAULT 1 COMMENT '值类型：1=STRING/2=INT/3=BOOLEAN/4=DECIMAL/5=JSON/6=ENUM',
    `allowed_range` VARCHAR(512) DEFAULT NULL COMMENT '允许范围/正则/枚举值集（例：INT 5-60；BOOLEAN true/false；ENUM RETURN/EXPIRE）',
    `default_value` TEXT NOT NULL COMMENT '系统默认值（用于重置）',
    `config_group` VARCHAR(64) NOT NULL COMMENT '所属模块分组（对齐运营后台菜单）：ORDER/REFUND/EVALUATION/SETTLEMENT/DISPATCH/GEO/PAYMENT/COMPLAINT/IM/RISK/EDI',
    `description` TEXT NOT NULL COMMENT '参数用途、生效场景、边界说明',
    `is_hot_reload` TINYINT NOT NULL DEFAULT 1 COMMENT '是否支持热更新（0=需重启；极少使用，如 JDBC URL）',
    `updated_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '最后修改人（sys_user.id）',
    `updated_reason` VARCHAR(256) DEFAULT NULL COMMENT '修改原因（审计留痕）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`, `deleted`),
    KEY `idx_group` (`config_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='系统配置中心：所有业务参数的唯一种子来源；应用通过ConfigService读取，禁止直接读表';

-- ------------------------------------------------------------
-- 48. cs_bot_rule
-- ------------------------------------------------------------
CREATE TABLE `cs_bot_rule` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `rule_name` VARCHAR(128) NOT NULL COMMENT '规则名（例：退款进度查询）',
    `trigger_type` TINYINT NOT NULL DEFAULT 1 COMMENT '触发类型：1=关键词 2=意图分类 3=FAQ向量匹配',
    `keywords` JSON DEFAULT NULL COMMENT '关键词列表（trigger_type=1，例：["退款进度","钱怎么还没退"]）',
    `intent_code` VARCHAR(64) DEFAULT NULL COMMENT '意图编码（trigger_type=2，对接分类器）',
    `match_threshold` DECIMAL(3,2) NOT NULL DEFAULT 0.70 COMMENT '置信度阈值（低于此值→转人工）',
    `reply_template` TEXT NOT NULL COMMENT '回复模板（支持变量：{oNo}/{time}/{step}）',
    `priority` INT NOT NULL DEFAULT 100 COMMENT '优先级（小→优先匹配）',
    `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '0 暂停 1 启用',
    `transfer_on_fail` TINYINT NOT NULL DEFAULT 1 COMMENT '匹配失败转人工通道（L1/L2）',
    `hit_count_day` INT NOT NULL DEFAULT 0 COMMENT '今日命中计数（每日凌晨清零）',
    `success_count_day` INT NOT NULL DEFAULT 0 COMMENT '今日解决计数',
    `created_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '创建人(sys_user.id)',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_enabled_priority` (`enabled`, `priority`),
    KEY `idx_trigger_type` (`trigger_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='客服机器人规则库（关键词/意图/向量三路匹配；匹配失败转人工）';

-- ------------------------------------------------------------
-- 49. cs_bot_faq
-- ------------------------------------------------------------
CREATE TABLE `cs_bot_faq` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `question` VARCHAR(512) NOT NULL COMMENT '问题（唯一）',
    `answer` TEXT NOT NULL COMMENT '答案',
    `category` VARCHAR(64) DEFAULT NULL COMMENT '分类（服务说明/退款政策/排班规则...）',
    `vector_sync_status` TINYINT NOT NULL DEFAULT 0 COMMENT '向量同步状态：0 待同步 1 已同步 2 同步失败',
    `sync_time` DATETIME(6) DEFAULT NULL COMMENT '最近同步时间',
    `enabled` TINYINT NOT NULL DEFAULT 1 COMMENT '0 下架 1 上架',
    `hit_count` INT NOT NULL DEFAULT 0 COMMENT '命中计数（排序参考）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_question` (`question`, `deleted`),
    KEY `idx_category` (`category`),
    KEY `idx_sync_status` (`vector_sync_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='客服机器人 FAQ 知识库（向量检索引擎种子数据）';

-- ------------------------------------------------------------
-- 50. cheat_detection_record
-- ------------------------------------------------------------
CREATE TABLE `cheat_detection_record` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `review_id` BIGINT UNSIGNED NOT NULL COMMENT '关联评价(review.id)',
    `technician_id` BIGINT UNSIGNED NOT NULL COMMENT '关联技师(therapist.id)',
    `composite_score` DECIMAL(4,3) NOT NULL COMMENT '综合评分 0.000-1.000',
    `signal_device` TINYINT NOT NULL DEFAULT 0 COMMENT '同设备多账号命中（0/1）',
    `signal_text_similarity` TINYINT NOT NULL DEFAULT 0 COMMENT '文本相似度命中',
    `signal_time_cluster` TINYINT NOT NULL DEFAULT 0 COMMENT '时间集中度命中',
    `signal_first_last` TINYINT NOT NULL DEFAULT 0 COMMENT '首末次评价满分命中',
    `signal_cross_ip` TINYINT NOT NULL DEFAULT 0 COMMENT '跨IP/设备命中',
    `disposition` TINYINT NOT NULL DEFAULT 0 COMMENT '处置状态：0 待复核 1 确认作弊 2 误报 3 观察中',
    `disposition_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '判定人(sys_user.id)',
    `disposition_at` DATETIME(6) DEFAULT NULL COMMENT '判定时间',
    `disposition_note` VARCHAR(512) DEFAULT NULL COMMENT '判定备注',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_review` (`review_id`),
    KEY `idx_technician` (`technician_id`),
    KEY `idx_composite` (`composite_score`),
    KEY `idx_disposition` (`disposition`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='AI 评价反作弊命中记录（6 维信号 + 3 分支处置：确认作弊/误报/观察）';

-- ------------------------------------------------------------
-- 51. invoice_record
-- ------------------------------------------------------------
CREATE TABLE `invoice_record` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `invoice_no` VARCHAR(64) DEFAULT NULL COMMENT '国税局发票号（开具成功后填充）',
    `apply_type` TINYINT NOT NULL COMMENT '申请类型：1=商户申请平台佣金发票 2=用户申请消费发票',
    `applicant_id` BIGINT UNSIGNED NOT NULL COMMENT '申请人（merchant.id 或 user.id）',
    `invoice_type` TINYINT NOT NULL COMMENT '发票类型：1=增值税电子普票 2=增值税电子专票 3=纸质普票 4=纸质专票',
    `amount` BIGINT NOT NULL COMMENT '开票金额（分）',
    `title` VARCHAR(256) NOT NULL COMMENT '发票抬头',
    `tax_no` VARCHAR(32) DEFAULT NULL COMMENT '税号',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 申请中 1 审批通过 2 已开具 3 红冲中 4 已红冲 5 拒绝',
    `file_url` VARCHAR(512) DEFAULT NULL COMMENT '扫描件 URL（OCR 输入）',
    `ocr_data` JSON DEFAULT NULL COMMENT 'OCR 识别结果（抬头/税号/金额/日期 + 置信度）',
    `electron_invoice_url` VARCHAR(512) DEFAULT NULL COMMENT '电子发票下载链接',
    `paper_mail_no` VARCHAR(64) DEFAULT NULL COMMENT '纸票快递单号',
    `red_void_reason` VARCHAR(256) DEFAULT NULL COMMENT '红冲原因',
    `red_void_original_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '红冲原票 id（自关联）',
    `approved_by` BIGINT UNSIGNED DEFAULT NULL COMMENT '审批人(sys_user.id)',
    `channel_resp` JSON DEFAULT NULL COMMENT '百望/航天通道响应（channel_serial_no + raw）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_invoice_no` (`invoice_no`, `deleted`),
    KEY `idx_applicant` (`apply_type`, `applicant_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='发票记录（申请→审批→开具→红冲全流程；OCR 扫描件 + 电子/纸票双通道）';

-- ------------------------------------------------------------
-- 52. experiment
-- ------------------------------------------------------------
CREATE TABLE `experiment` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `experiment_key` VARCHAR(64) NOT NULL COMMENT '实验 key（全局唯一，例：homepage_v2）',
    `experiment_name` VARCHAR(128) NOT NULL COMMENT '实验名称',
    `description` TEXT DEFAULT NULL COMMENT '实验描述（假设/预期/风险）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 草稿 1 进行中 2 已终止 3 已回滚 4 已全量',
    `traffic_percentage` TINYINT NOT NULL DEFAULT 50 COMMENT '实验组流量占比（0-100）',
    `target_metric` VARCHAR(128) NOT NULL COMMENT '主要指标（例：conversion_rate）',
    `guardrail_metric` VARCHAR(128) DEFAULT NULL COMMENT '护栏指标（例：complaint_rate，超阈值自动回滚）',
    `guardrail_threshold` DECIMAL(5,4) DEFAULT NULL COMMENT '护栏阈值（例：0.05 = 5% 投诉率）',
    `start_time` DATETIME(6) DEFAULT NULL COMMENT '启动时间',
    `end_time` DATETIME(6) DEFAULT NULL COMMENT '结束时间（手动终止/自动回滚时间）',
    `winner_variant_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '胜出分组（推全量时填充）',
    `created_by` BIGINT UNSIGNED NOT NULL COMMENT '创建人(sys_user.id)',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_key` (`experiment_key`, `deleted`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='AB Test 实验配置（流量分流/目标指标/护栏指标/自动回滚）';

-- ------------------------------------------------------------
-- 53. experiment_variant
-- ------------------------------------------------------------
CREATE TABLE `experiment_variant` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `experiment_id` BIGINT UNSIGNED NOT NULL COMMENT '关联实验(experiment.id)',
    `variant_code` VARCHAR(32) NOT NULL COMMENT '分组编码（control/treatment_a/treatment_b）',
    `variant_name` VARCHAR(64) NOT NULL COMMENT '分组名（对照组/实验组A/实验组B）',
    `traffic_share` TINYINT NOT NULL COMMENT '分流占比（0-100；各组合=100）',
    `config_json` JSON DEFAULT NULL COMMENT '分组配置（前端差异化参数，例：banner 列表/文案/CSS）',
    `is_winner` TINYINT NOT NULL DEFAULT 0 COMMENT '是否胜出（0/1）',
    `conversion_count` INT NOT NULL DEFAULT 0 COMMENT '转化计数（动态更新）',
    `conversion_rate` DECIMAL(5,4) DEFAULT NULL COMMENT '转化率（动态计算）',
    `p_value` DECIMAL(6,5) DEFAULT NULL COMMENT '显著性 p 值（每日计算）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_experiment` (`experiment_id`),
    UNIQUE KEY `uk_exp_variant` (`experiment_id`, `variant_code`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='AB Test 实验分组（对照组+多实验组 + 动态指标 + p 值）';

-- ------------------------------------------------------------
-- 54. custom_report
-- ------------------------------------------------------------
CREATE TABLE `custom_report` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `report_name` VARCHAR(128) NOT NULL COMMENT '报表名称',
    `owner_id` BIGINT UNSIGNED NOT NULL COMMENT '创建人(sys_user.id)',
    `visible_scope` TINYINT NOT NULL DEFAULT 1 COMMENT '可见范围：1=个人 2=团队 3=全员',
    `team_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '团队 id（scope=2 时必填）',
    `data_source` TINYINT NOT NULL DEFAULT 1 COMMENT '数据源：1=平台订单 2=商户订单 3=技师绩效',
    `dimensions` JSON NOT NULL COMMENT '维度列表（日期/城市/品类/商户/技师）',
    `metrics` JSON NOT NULL COMMENT '指标列表（GMV/订单数/客单价/退款率等）',
    `filters` JSON DEFAULT NULL COMMENT '筛选条件（城市/状态/时间范围等）',
    `chart_type` VARCHAR(32) NOT NULL DEFAULT 'line' COMMENT '图表类型：line/bar/pie/scatter/table',
    `chart_config` JSON DEFAULT NULL COMMENT 'ECharts 配置（堆叠/百分比/合计行/对比周期）',
    `subscribe_enabled` TINYINT NOT NULL DEFAULT 0 COMMENT '0 不订阅 1 订阅',
    `subscribe_config` JSON DEFAULT NULL COMMENT '订阅配置（日/周/月+收件人列表+格式）',
    `share_link` VARCHAR(256) DEFAULT NULL COMMENT '分享链接 hash',
    `share_expire_at` DATETIME(6) DEFAULT NULL COMMENT '分享过期时间（NULL=永久）',
    `last_export_at` DATETIME(6) DEFAULT NULL COMMENT '最近导出时间',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_owner` (`owner_id`),
    KEY `idx_scope` (`visible_scope`),
    UNIQUE KEY `uk_share_link` (`share_link`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='自定义报表模板（拖拽维度+指标+图表+订阅分享；1=平台/2=商户/3=技师数据源）';

-- ------------------------------------------------------------
-- 55. technician_punish
-- ------------------------------------------------------------
CREATE TABLE `technician_punish` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `technician_id` BIGINT UNSIGNED NOT NULL COMMENT '技师 id（technapist.id）',
    `punish_type` TINYINT NOT NULL COMMENT '处罚类型：1=警告 2=扣信用 3=冻结接单 4=罚款 5=清退',
    `punish_value` VARCHAR(64) DEFAULT NULL COMMENT '处罚值（扣N分/冻结N天/罚款N元）',
    `reason` TEXT NOT NULL COMMENT '处罚原因（≥10 字）',
    `evidence` JSON DEFAULT NULL COMMENT '证据（订单号/截图/通话记录 ID 列表）',
    `source` TINYINT NOT NULL DEFAULT 1 COMMENT '来源：1=人工 2=批量导入 3=风控规则自动',
    `effective_at` DATETIME(6) NOT NULL COMMENT '生效时间',
    `expire_at` DATETIME(6) DEFAULT NULL COMMENT '解除时间（NULL=永久/需手动解除）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0 已撤销 1 生效中 2 已到期',
    `revoke_reason` VARCHAR(256) DEFAULT NULL COMMENT '撤销原因',
    `created_by` BIGINT UNSIGNED NOT NULL COMMENT '操作人(sys_user.id)',
    `batch_no` VARCHAR(64) DEFAULT NULL COMMENT '批量导入批次号',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_technician` (`technician_id`),
    KEY `idx_status_expire` (`status`, `expire_at`),
    KEY `idx_batch_no` (`batch_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='技师处罚记录（5 类型 + 批量导入 + 处罚到期自动解除）';

-- ------------------------------------------------------------
-- 56. technician_training
-- ------------------------------------------------------------
CREATE TABLE `technician_training` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `technician_id` BIGINT UNSIGNED NOT NULL COMMENT '技师 id',
    `trigger_reason` TINYINT NOT NULL COMMENT '触发原因：1=信用降至C 2=差评率>15% 3=投诉成立累计3次',
    `training_courses` JSON NOT NULL COMMENT '必修课时列表（4 课时：政策/话术/技能/安全；含视频 URL 和课时时长）',
    `exam_config` JSON NOT NULL COMMENT '考核配置（题量/通过分数/重考间隔；例：{"total":20,"pass_score":80,"retry_days":7}）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待学习 1 学习中 2 考核中 3 已通过 4 未通过（待重考）5 未通过累计2次',
    `study_progress` TINYINT NOT NULL DEFAULT 0 COMMENT '学习进度 0-100',
    `exam_score` TINYINT UNSIGNED DEFAULT NULL COMMENT '最近考核分数',
    `exam_at` DATETIME(6) DEFAULT NULL COMMENT '最近考核时间',
    `retry_count` TINYINT NOT NULL DEFAULT 0 COMMENT '重考次数',
    `next_retry_at` DATETIME(6) DEFAULT NULL COMMENT '下次重考时间',
    `deadline` DATETIME(6) NOT NULL COMMENT '完成 deadline（超时升级 OWNER 审议）',
    `completed_at` DATETIME(6) DEFAULT NULL COMMENT '完成时间',
    `auto_credit_recovery` TINYINT NOT NULL DEFAULT 0 COMMENT '通过后是否自动信用恢复（1=是）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_technician_status` (`technician_id`, `status`),
    KEY `idx_deadline` (`deadline`),
    KEY `idx_retry_at` (`next_retry_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='技师复训任务（4 课时学习 + 20 题考核；通过后自动信用恢复；累计 2 次不通过升级审议）';

-- ------------------------------------------------------------
-- 57. dashboard_layout
-- ------------------------------------------------------------
CREATE TABLE `dashboard_layout` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `owner_type` TINYINT NOT NULL COMMENT '归属类型：1=个人 2=团队默认 3=时间触发模板',
    `owner_id` BIGINT UNSIGNED NOT NULL COMMENT '归属人/团队 id（sys_user.id 或 team.id）',
    `layout_name` VARCHAR(64) NOT NULL COMMENT '布局名（我的默认视图/周末值班视图...）',
    `layout_config` JSON NOT NULL COMMENT '布局配置（12 列栅格；卡片列表含 widget_code/x/y/w/h 位置）',
    `effective_time_rule` JSON DEFAULT NULL COMMENT '时间触发规则（周末/节假日切换；NULL=始终生效）',
    `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '是否为默认布局（同类 owner_type+owner_id 仅 1 个 default）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_owner` (`owner_type`, `owner_id`),
    KEY `idx_default` (`owner_type`, `owner_id`, `is_default`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='工作台自定义布局（12 列栅格；个人/团队/时间触发三类；每类唯一 default）';

-- ------------------------------------------------------------
-- 58. ticket
-- ------------------------------------------------------------
CREATE TABLE `ticket` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `ticket_no` VARCHAR(32) NOT NULL COMMENT '工单编号(TK202610260001)',
    `ticket_type` TINYINT NOT NULL COMMENT '1=投诉 2=退款 3=咨询 4=建议 5=紧急 6=其他',
    `priority` TINYINT NOT NULL DEFAULT 2 COMMENT '0=P0 1=P1 2=P2 3=P3',
    `source` TINYINT NOT NULL COMMENT '1=C端IM 2=技师端 3=商户端 4=400电话 5=微信客服 6=社交媒体 7=系统',
    `status` TINYINT NOT NULL DEFAULT 90 COMMENT '90提交 91受理 92举证 93裁决 94执行 95关闭',
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '投诉用户',
    `order_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联订单',
    `technician_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联技师',
    `merchant_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联商户',
    `title` VARCHAR(256) NOT NULL,
    `description` TEXT NOT NULL,
    `attachments` JSON DEFAULT NULL,
    `assigned_agent_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '当前处理人',
    `assigned_group_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '所属技能组',
    `merged_from_ticket_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '合并来源',
    `sla_first_response_at` DATETIME(6) DEFAULT NULL COMMENT '首次响应SLA截止',
    `sla_resolve_at` DATETIME(6) DEFAULT NULL COMMENT '解决SLA截止',
    `first_response_at` DATETIME(6) DEFAULT NULL,
    `resolved_at` DATETIME(6) DEFAULT NULL,
    `resolution_type` TINYINT DEFAULT NULL COMMENT '1=退款 2=赔付 3=道歉 4=解释 5=处罚 6=无需 7=撤诉',
    `refund_amount` BIGINT DEFAULT NULL COMMENT '退款(分)',
    `compensation_amount` BIGINT DEFAULT NULL COMMENT '赔付(分)',
    `resolution_note` TEXT DEFAULT NULL,
    `closed_by` BIGINT UNSIGNED DEFAULT NULL,
    `closed_at` DATETIME(6) DEFAULT NULL,
    `satisfaction_rating` TINYINT DEFAULT NULL COMMENT '1-5星',
    `city_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '数据范围',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ticket_no` (`ticket_no`, `deleted`),
    KEY `idx_status_assigned` (`status`, `assigned_agent_id`, `deleted`),
    KEY `idx_user` (`user_id`, `created_at`, `deleted`),
    KEY `idx_order` (`order_id`, `deleted`),
    KEY `idx_city_type` (`city_id`, `ticket_type`, `deleted`),
    KEY `idx_sla` (`sla_resolve_at`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='客服工单主表（六态机90-95+分级P0-P3+SLA）';

-- ------------------------------------------------------------
-- 59. call_record
-- ------------------------------------------------------------
CREATE TABLE `call_record` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `call_id` VARCHAR(64) NOT NULL COMMENT '呼叫平台唯一ID',
    `call_type` TINYINT NOT NULL COMMENT '1=呼入 2=呼出 3=外呼任务 4=语音通知',
    `caller_number_enc` VARBINARY(256) NOT NULL COMMENT '主叫(AES)',
    `caller_number_hash` VARCHAR(64) NOT NULL COMMENT '主叫哈希(查询)',
    `callee_number` VARCHAR(32) NOT NULL,
    `agent_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '接听话务员',
    `agent_extension` VARCHAR(16) DEFAULT NULL,
    `user_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联用户(CRM)',
    `ticket_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '关联工单',
    `ivr_flow_id` BIGINT UNSIGNED DEFAULT NULL,
    `skill_group_id` BIGINT UNSIGNED DEFAULT NULL,
    `call_start_time` DATETIME(6) NOT NULL,
    `call_answer_time` DATETIME(6) DEFAULT NULL,
    `call_end_time` DATETIME(6) DEFAULT NULL,
    `ring_duration_s` INT DEFAULT 0,
    `talk_duration_s` INT DEFAULT 0,
    `call_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=已拨 1=振铃 2=接通 3=坐席未接 4=客户未接 5=ivr结束 6=voicemail',
    `call_result` VARCHAR(32) DEFAULT NULL,
    `recording_url` VARCHAR(512) DEFAULT NULL COMMENT 'OSS URL',
    `recording_duration_s` INT DEFAULT 0,
    `asr_text` MEDIUMTEXT DEFAULT NULL COMMENT 'ASR全文',
    `asr_segments` JSON DEFAULT NULL COMMENT 'ASR分段',
    `asr_confidence` DECIMAL(4,3) DEFAULT NULL,
    `ai_score` INT DEFAULT NULL COMMENT 'AI质检分(0-100)',
    `ai_tags` JSON DEFAULT NULL,
    `agent_score` INT DEFAULT NULL COMMENT '人工质检分',
    `mood_score` DECIMAL(4,3) DEFAULT NULL COMMENT '情绪最低分',
    `direction` TINYINT DEFAULT NULL COMMENT '挂断方 1=客户 2=坐席 3=系统',
    `outbound_task_id` BIGINT UNSIGNED DEFAULT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_call_id` (`call_id`, `deleted`),
    KEY `idx_agent_time` (`agent_id`, `call_start_time`, `deleted`),
    KEY `idx_user` (`user_id`, `deleted`),
    KEY `idx_ticket` (`ticket_id`, `deleted`),
    KEY `idx_caller_hash` (`caller_number_hash`, `deleted`),
    KEY `idx_outbound` (`outbound_task_id`, `call_type`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='通话记录（呼入/呼出/外呼任务+录音+ASR+AI质检）';

-- ------------------------------------------------------------
-- 60. emergency_contact
-- ------------------------------------------------------------
CREATE TABLE `emergency_contact` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `user_id`          BIGINT UNSIGNED  NOT NULL COMMENT '所属用户ID',
    `contact_name`     VARCHAR(32)      NOT NULL COMMENT '联系人姓名',
    `relationship`     TINYINT          NOT NULL DEFAULT 0 COMMENT '关系:0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友',
    `contact_mobile_enc` VARCHAR(256)   NOT NULL COMMENT '联系人手机号(AES-256加密+KMS;禁止明文)',
    `is_default`       TINYINT          NOT NULL DEFAULT 0 COMMENT '是否默认联系人(每用户最多1条默认)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted`          TINYINT          NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`, `deleted`),
    UNIQUE KEY `uk_user_default` (`user_id`, `is_default`, `deleted`) COMMENT '每用户最多1条默认联系人'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='紧急联系人(每用户最多3条;默认联系人用于一键报警+行程分享)';

-- ------------------------------------------------------------
-- 61. refund_rule
-- ------------------------------------------------------------
CREATE TABLE `refund_rule` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `tier_code`        VARCHAR(16)      NOT NULL COMMENT '档位编码:TIER_1/TIER_2/TIER_3/TIER_4',
    `tier_name`        VARCHAR(32)      NOT NULL COMMENT '可读名:如"24h以上全额退"',
    `min_hours`        DECIMAL(6,2)     NOT NULL COMMENT '左边界(小时,开区间);首档填0',
    `max_hours`        DECIMAL(6,2)     NOT NULL COMMENT '右边界(小时,闭区间);末档填9999',
    `refund_ratio`     TINYINT          NOT NULL COMMENT '退款比例(百分比 0-100;服务费部分)',
    `travel_fee_ratio` TINYINT          NOT NULL COMMENT '出行费退款比例(百分比 0-100;同档退)',
    `is_active`        TINYINT          NOT NULL DEFAULT 1 COMMENT '是否启用 0=禁用 1=启用',
    `effective_from`   DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '生效时间(运营可预约)',
    `effective_to`     DATETIME(6)     DEFAULT NULL COMMENT '失效时间(NULL=永久)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted`          TINYINT          NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tier_code` (`tier_code`, `deleted`),
    KEY `idx_active_hours` (`is_active`, `min_hours`, `max_hours`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款规则表(01 §4.1 四档阈值种子;运营后台热更新;禁硬编码)';

-- ------------------------------------------------------------
-- 62. refund_audit_rule
-- ------------------------------------------------------------
CREATE TABLE `refund_audit_rule` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `rule_code`        VARCHAR(32)      NOT NULL COMMENT '规则编码:RAR_200/RAR_1000/RAR_5000/RAR_5000_UP',
    `rule_name`        VARCHAR(64)      NOT NULL COMMENT '可读名:如"¥1000<X<¥5000 转 L2 经理审核"',
    `min_fen`          BIGINT           NOT NULL COMMENT '金额左边界(分,开区间);首档填0',
    `max_fen`          BIGINT           DEFAULT NULL COMMENT '金额右边界(分,闭区间);NULL=无上限(仅末档)',
    `audit_level`      TINYINT          NOT NULL COMMENT '审核等级:0自动/1 L1主管/2 L2经理/3运营主管(对齐 sys_dict refund_audit_level)',
    `sla_hours`        SMALLINT         NOT NULL DEFAULT 0 COMMENT '审批时效(小时;0=即时自动放行)',
    `is_active`        TINYINT          NOT NULL DEFAULT 1 COMMENT '是否启用 0=禁用 1=启用',
    `effective_from`   DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '生效时间(运营可预约)',
    `effective_to`     DATETIME(6)     DEFAULT NULL COMMENT '失效时间(NULL=永久)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted`          TINYINT          NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_rule_code` (`rule_code`, `deleted`),
    KEY `idx_active_amount` (`is_active`, `min_fen`, `max_fen`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款审批金额档位表(金额→等级→时效;左开右闭;运营热更新;close O-13)';

-- ------------------------------------------------------------
-- 63. insurance_policy
-- ------------------------------------------------------------
CREATE TABLE `insurance_policy` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `policy_no`        VARCHAR(32)      NOT NULL COMMENT '保单号(保险平台返回)',
    `order_no`         VARCHAR(32)      NOT NULL COMMENT '关联订单号(对齐 07 order.order_no)',
    `user_id`          BIGINT UNSIGNED  NOT NULL COMMENT '投保人(C端用户)',
    `therapist_id`     BIGINT UNSIGNED  NOT NULL COMMENT '被保险技师',
    `service_id`       BIGINT UNSIGNED  NOT NULL COMMENT '关联服务项目ID',
    `insured_amount`   BIGINT           NOT NULL COMMENT '保额(分)(=service_amount*保额系数;最高¥50000)',
    `premium`          BIGINT           NOT NULL COMMENT '保费(分)(默认¥200;运营可配)',
    `insurance_type`   TINYINT          NOT NULL DEFAULT 0 COMMENT '险种:0SERVICE_ACCIDENT服务意外/1TRIP_SAFETY出行安全/2CANCEL取消险(暂缓)',
    `policy_status`    TINYINT          NOT NULL DEFAULT 0 COMMENT '保单状态:0UNDERWRITING核保中/1EFFECTIVE生效/2EXPIRED期满/3CLAIMING理赔中/4SETTLED已赔付/5REJECTED拒赔',
    `effective_time`   DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6) COMMENT '生效时间(=service_start_time)',
    `expire_time`      DATETIME(6)      NOT NULL COMMENT '失效时间(=service_end_time+24h)',
    `claim_no`         VARCHAR(32)      DEFAULT NULL COMMENT '理赔单号(理赔申请时生成)',
    `claim_amount`     BIGINT           DEFAULT NULL COMMENT '理赔金额(分)(保险平台核定)',
    `claim_result`     VARCHAR(512)     DEFAULT NULL COMMENT '理赔结论(JSON:核赔说明+打款凭证号+拒赔原因)',
    `created_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted`          TINYINT          NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_policy_no` (`policy_no`, `deleted`),
    KEY `idx_order_no` (`order_no`, `deleted`),
    KEY `idx_user` (`user_id`, `deleted`),
    KEY `idx_status` (`policy_status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保险保单表(下单MQ触发投保;保额/保费/状态机;理赔单号)';

-- ------------------------------------------------------------
-- 64. safety_event
-- ------------------------------------------------------------
CREATE TABLE `safety_event` (
    `id`               BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `order_id`         BIGINT UNSIGNED  NOT NULL COMMENT '关联订单ID',
    `user_id`          BIGINT UNSIGNED  NOT NULL COMMENT '触发用户ID',
    `therapist_id`     BIGINT UNSIGNED  NOT NULL COMMENT '关联技师ID',
    `event_type`       TINYINT          NOT NULL DEFAULT 0 COMMENT '事件类型:0SOS一键报警/1GPS跳帧告警(≥30min)/2GPS偏离>2000m/3到达超60min/4用户投诉安全/5技师异常上报',
    `priority`         TINYINT          NOT NULL DEFAULT 1 COMMENT '优先级:0P0紧急(夜间+报警)/1P1高度(GPS偏离+安全)/2P2一般(跳帧)/3P3低',
    `evidence_im`      JSON             DEFAULT NULL COMMENT '证据包IM最近50条消息快照',
    `evidence_images`  JSON             DEFAULT NULL COMMENT '证据包最近5张图片URL',
    `gps_snapshot`     JSON             DEFAULT NULL COMMENT 'GPS快照{longitude,latitude,accuracy,speed,timestamp}',
    `track_snapshot`   JSON             DEFAULT NULL COMMENT '最近5min轨迹[{lng,lat,ts}]',
    `status`           TINYINT          NOT NULL DEFAULT 0 COMMENT '处置状态:0待处理/1处理中/2已处置/3已归档',
    `handler_id`       BIGINT UNSIGNED  DEFAULT NULL COMMENT '处理人(运营ID)',
    `handled_at`       DATETIME(6)      DEFAULT NULL COMMENT '处置时间',
    `handle_result`    VARCHAR(500)     DEFAULT NULL COMMENT '处置结果摘要',
    `created_at`       DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`       DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted`          TINYINT          NOT NULL DEFAULT 0 COMMENT '0正常 1删除',
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`, `deleted`),
    KEY `idx_user_status` (`user_id`, `status`, `deleted`),
    KEY `idx_therapist` (`therapist_id`, `deleted`),
    KEY `idx_priority_created` (`priority`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全事件(GPS偏离/一键报警/跳帧/M2 G2 20§6.3+25§1.1引用)';

-- ------------------------------------------------------------
-- 65. ivr_flow
-- ------------------------------------------------------------
CREATE TABLE `ivr_flow` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `flow_name` VARCHAR(64) NOT NULL COMMENT '流程名称（例：东郊-400主流程-v3）',
    `flow_version` INT NOT NULL DEFAULT 1 COMMENT '流程版本号',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=草稿 1=已发布 2=已归档',
    `entry_node_id` BIGINT UNSIGNED NOT NULL COMMENT '入口节点 ID（关联 ivr_node.id）',
    `effective_time` DATETIME(6) DEFAULT NULL COMMENT '生效时间',
    `expire_time` DATETIME(6) DEFAULT NULL COMMENT '失效时间',
    `created_by` BIGINT UNSIGNED DEFAULT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_flow_name_version` (`flow_name`, `flow_version`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IVR流程定义';

-- ------------------------------------------------------------
-- 66. ivr_node
-- ------------------------------------------------------------
CREATE TABLE `ivr_node` (
    `id` BIGINT UNSIGNED NOT NULL,
    `flow_id` BIGINT UNSIGNED NOT NULL,
    `node_code` VARCHAR(32) NOT NULL COMMENT '节点编号（例：N001）',
    `node_type` TINYINT NOT NULL COMMENT '1=WELCOME 2=MENU 3=PLAY 4=INPUT 5=ROUTE 6=QUEUE 7=SUB_ROUTINE 8=HANGUP',
    `node_config` JSON NOT NULL COMMENT '节点配置（类型不同结构不同）',
    `position_x` INT DEFAULT 0 COMMENT '编辑器画布 X',
    `position_y` INT DEFAULT 0 COMMENT '编辑器画布 Y',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_flow` (`flow_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IVR节点定义';

-- ------------------------------------------------------------
-- 67. ivr_edge
-- ------------------------------------------------------------
CREATE TABLE `ivr_edge` (
    `id` BIGINT UNSIGNED NOT NULL,
    `flow_id` BIGINT UNSIGNED NOT NULL,
    `from_node_id` BIGINT UNSIGNED NOT NULL,
    `to_node_id` BIGINT UNSIGNED NOT NULL,
    `edge_condition` VARCHAR(256) DEFAULT NULL COMMENT '触发条件（按键值/表达式）',
    `priority` INT DEFAULT 0 COMMENT '优先级（数字小优先）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_from_node` (`from_node_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='IVR连线';

-- ------------------------------------------------------------
-- 68. outbound_task
-- ------------------------------------------------------------
CREATE TABLE `outbound_task` (
    `id` BIGINT UNSIGNED NOT NULL,
    `task_name` VARCHAR(128) NOT NULL COMMENT '任务名称（例：Q3流失客户召回）',
    `task_type` TINYINT NOT NULL COMMENT '1=满意回访 2=流失召回 3=问卷调查 4=节日关怀 5=通知广播',
    `target_group` TINYINT NOT NULL COMMENT '1=用户 2=技师 3=商户',
    `target_filter` JSON NOT NULL COMMENT '圈选条件（最近N天未下单/上次消费金额/城市...）',
    `estimated_count` INT DEFAULT 0 COMMENT '预估触达人数',
    `call_start_time` TIME NOT NULL DEFAULT '09:00' COMMENT '每日开始时间',
    `call_end_time` TIME NOT NULL DEFAULT '21:00' COMMENT '每日结束时间',
    `max_retry` TINYINT NOT NULL DEFAULT 2 COMMENT '单号码最大重试次数',
    `retry_interval_minutes` INT NOT NULL DEFAULT 30 COMMENT '重试最小间隔(分钟)',
    `ivr_script_id` BIGINT UNSIGNED DEFAULT NULL COMMENT 'IVR 流程 ID（通知类外呼）',
    `agent_group_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '目标技能组（人工外呼）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=草稿 1=待启动 2=执行中 3=暂停 4=完成 5=终止',
    `start_date` DATE DEFAULT NULL,
    `end_date` DATE DEFAULT NULL,
    `created_by` BIGINT UNSIGNED DEFAULT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外呼任务';

-- ------------------------------------------------------------
-- 69. outbound_task_detail
-- ------------------------------------------------------------
CREATE TABLE `outbound_task_detail` (
    `id` BIGINT UNSIGNED NOT NULL,
    `task_id` BIGINT UNSIGNED NOT NULL,
    `target_id` BIGINT UNSIGNED NOT NULL COMMENT '目标用户/技师/商户 ID',
    `target_name` VARCHAR(64) DEFAULT NULL,
    `target_phone_enc` VARBINARY(256) NOT NULL COMMENT '目标手机号（加密）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0=待呼 1=拨打中 2=接通 3=未接 4=忙音 5=失败 6=已预约 7=已成交',
    `call_count` TINYINT NOT NULL DEFAULT 0 COMMENT '已拨打次数',
    `last_call_at` DATETIME(6) DEFAULT NULL,
    `next_retry_at` DATETIME(6) DEFAULT NULL,
    `call_record_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '接通时关联 call_record.id',
    `agent_id` BIGINT UNSIGNED DEFAULT NULL,
    `result_code` VARCHAR(32) DEFAULT NULL COMMENT '结果码（接通/拒绝/有意向/成交...）',
    `result_note` VARCHAR(512) DEFAULT NULL,
    `connection_duration_s` INT DEFAULT 0 COMMENT '通话时长(秒)',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_task_status` (`task_id`, `status`, `deleted`),
    KEY `idx_target` (`target_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外呼任务明细';

-- ------------------------------------------------------------
-- 70. training_course
-- ------------------------------------------------------------
CREATE TABLE `training_course` (
    `id` BIGINT UNSIGNED NOT NULL,
    `course_name` VARCHAR(128) NOT NULL,
    `course_type` TINYINT NOT NULL COMMENT '1=入职 2=合规 3=话术复训 4=专项选修 5=安全',
    `description` TEXT DEFAULT NULL,
    `duration_minutes` INT NOT NULL DEFAULT 0 COMMENT '课程总时长(分钟)',
    `passing_score` INT NOT NULL DEFAULT 80 COMMENT '及格分',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0=暂停 1=启用',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训课程';

-- ------------------------------------------------------------
-- 71. training_question
-- ------------------------------------------------------------
CREATE TABLE `training_question` (
    `id` BIGINT UNSIGNED NOT NULL,
    `course_id` BIGINT UNSIGNED NOT NULL,
    `question_type` TINYINT NOT NULL COMMENT '1=单选 2=多选 3=判断 4=情景模拟',
    `question_text` TEXT NOT NULL COMMENT '题目（支持图文）',
    `options` JSON DEFAULT NULL COMMENT '选项（单选/多选时）',
    `correct_answer` VARCHAR(256) NOT NULL COMMENT '正确答案（选项编码）',
    `analysis` TEXT DEFAULT NULL COMMENT '解析',
    `difficulty` TINYINT DEFAULT 1 COMMENT '1=易 2=中 3=难',
    `score` INT NOT NULL DEFAULT 10 COMMENT '本题分值',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_course` (`course_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训题库';

-- ------------------------------------------------------------
-- 72. training_exam_record
-- ------------------------------------------------------------
CREATE TABLE `training_exam_record` (
    `id` BIGINT UNSIGNED NOT NULL,
    `course_id` BIGINT UNSIGNED NOT NULL,
    `agent_id` BIGINT UNSIGNED NOT NULL COMMENT '坐席 sys_user.id',
    `exam_type` TINYINT NOT NULL COMMENT '1=正考 2=补考',
    `start_time` DATETIME(6) NOT NULL,
    `end_time` DATETIME(6) DEFAULT NULL,
    `total_score` INT DEFAULT NULL,
    `is_passed` TINYINT DEFAULT NULL COMMENT '0=否 1=是',
    `answers` JSON DEFAULT NULL COMMENT '答题详情 {question_id: answer}',
    `proctor_note` VARCHAR(512) DEFAULT NULL COMMENT '监考备注',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_agent` (`agent_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训考试记录';

-- ------------------------------------------------------------
-- 73. call_queue
-- ------------------------------------------------------------
CREATE TABLE `call_queue` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `queue_id` VARCHAR(32) NOT NULL COMMENT '队列编号（运营商队列/技能组队列标识）',
    `call_record_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '接通后关联 call_record.id',
    `skill_group_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '技能组（综合客服/投诉专组/企业大客户/技师支持，41 §2.2.1）',
    `agent_id` BIGINT UNSIGNED DEFAULT NULL COMMENT '分配坐席 sys_user.id（分配前为 NULL）',
    `enqueue_time` DATETIME(6) NOT NULL COMMENT '入队时间',
    `assign_time` DATETIME(6) DEFAULT NULL COMMENT '分配坐席时间',
    `dequeue_time` DATETIME(6) DEFAULT NULL COMMENT '出队时间',
    `wait_duration_s` INT DEFAULT NULL COMMENT '排队等待时长(秒)（溢出判定：>60s 升级技能组 / >120s 跨城溢出，41 §2.2.1）',
    `ring_duration_s` INT DEFAULT NULL COMMENT '振铃时长(秒)',
    `queue_status` TINYINT NOT NULL COMMENT '1=排队中 2=已分配 3=已接通 4=放弃 5=溢出 6=超时',
    `abandon_reason` VARCHAR(64) DEFAULT NULL COMMENT '出队/放弃原因码',
    `caller_number_hash` CHAR(64) DEFAULT NULL COMMENT '来电号码哈希（骚扰黑名单拦截匹配，41 §2.2.1；与 call_record.caller_number_hash 同哈希）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_skill_time` (`skill_group_id`, `enqueue_time`, `deleted`),
    KEY `idx_call_record` (`call_record_id`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='呼叫排队流水（入队/分配/出队/放弃+振铃时长，§1 #53）';

-- ------------------------------------------------------------
-- 74. agent_status_log
-- ------------------------------------------------------------
CREATE TABLE `agent_status_log` (
    `id` BIGINT UNSIGNED NOT NULL COMMENT '雪花ID',
    `agent_id` BIGINT UNSIGNED NOT NULL COMMENT '坐席 sys_user.id',
    `from_status` TINYINT NOT NULL COMMENT '源状态：1=签入 2=空闲IDLE 3=通话TALKING 4=事后处理WRAP_UP 5=示忙BUSY 6=小休BREAK 7=签出SIGNOFF（41 §2.2.2）',
    `to_status` TINYINT NOT NULL COMMENT '目标状态（枚举同上）',
    `channel` VARCHAR(8) NOT NULL DEFAULT 'PHONE' COMMENT '渠道：PHONE/CHAT/BOTH（41 §11.3）',
    `changed_at` DATETIME(6) NOT NULL COMMENT '状态变更时间',
    `duration_s` INT DEFAULT NULL COMMENT '源状态持续时长(秒)（结算于变更时回填）',
    `reason_code` VARCHAR(32) DEFAULT NULL COMMENT '原因码（小休申请/超时自动签出/强拆等）',
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_agent_time` (`agent_id`, `changed_at`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='坐席状态变更日志（签入/空闲/通话/处理/示忙/小休/签出+时长，§1 #54）';

-- ------------------------------------------------------------
-- 75. merchant_contract（补录：07 §2.2 商户域表，源 DDL 位于 markdown 代码围栏外，
--     首轮正则抽取存在围栏盲区致漏表；按 07 原文机械补入，22 版本计划 V15 口径 M2 启用）
-- ------------------------------------------------------------
CREATE TABLE `merchant_contract` (
    `id`                      BIGINT UNSIGNED  NOT NULL COMMENT '雪花ID(应用侧生成)',
    `merchant_id`             BIGINT UNSIGNED  NOT NULL COMMENT '商户 ID',
    `contract_no`             VARCHAR(32)      NOT NULL COMMENT '合同编号(CO202610260001 · 平台自动生成)',
    `contract_version`        INT              NOT NULL DEFAULT 1 COMMENT '合同版本号（重签递增）',
    `party_a_name`            VARCHAR(128)     NOT NULL COMMENT '甲方名称（平台运营主体 · 统一社会信用代码）',
    `party_b_name`            VARCHAR(128)     NOT NULL COMMENT '乙方名称（商户 · 同营业执照/身份证）',
    `party_b_id_card`         VARBINARY(256)   DEFAULT NULL COMMENT '乙方法人身份证密文(AES-256 · 07 §3 加密规范)',
    `party_b_id_card_hash`    CHAR(64)         DEFAULT NULL COMMENT '身份证 SHA-256 索引（三要素核验用 · 明文字段不落库）',
    `party_b_phone`           VARBINARY(128)   DEFAULT NULL COMMENT '乙方手机密文(AES-256)',
    `party_b_phone_hash`      CHAR(64)         DEFAULT NULL COMMENT '手机号 SHA-256 索引（登录/短信 · 明文字段不落库）',
    `party_b_photo_url`       VARCHAR(256)     DEFAULT NULL COMMENT '乙方人脸照片 URL（活体检测 · MSS CDN · 30 天留存对齐 19 §2.2）',
    `platform_rate_snapshot`  DECIMAL(5,2)     NOT NULL COMMENT '平台抽佣比例（签约时快照 · 单位% · 抽佣唯一真源=commission_tier_rule · 签约时固化版本号至 tier_version）',
    `travel_fee_bearer`       TINYINT          NOT NULL DEFAULT 0 COMMENT '出行费承担方 0=商户承担(技师免出行费)/1=用户承担/2=平台补贴',
    `coupon_subsidy_bearer`   TINYINT          NOT NULL DEFAULT 0 COMMENT '券补贴承担方 0=平台承担/1=商户承担/2=按品类分摊',
    `platform_subsidy_bearer` TINYINT          NOT NULL DEFAULT 0 COMMENT '平台补贴承担方 0=平台承担/1=商户承担',
    `radius_km`               DECIMAL(5,1)     NOT NULL DEFAULT 5.0 COMMENT '接单半径(KM · 默认5.0 · 商户可申请调整)',
    `contract_start_at`       DATETIME(6)      NOT NULL COMMENT '合同生效时间',
    `contract_end_at`         DATETIME(6)      NOT NULL COMMENT '合同到期时间（首次签约=入驻通过日+1年）',
    `signature_url`           VARCHAR(256)     DEFAULT NULL COMMENT '电子签章文件 URL（含时间戳 · MSS CDN）',
    `signature_time`          DATETIME(6)      DEFAULT NULL COMMENT '电子签章完成时间',
    `signed_by`               VARCHAR(64)      DEFAULT NULL COMMENT '签章操作人（商户 OWNER 姓名或小三通签章流水号）',
    `status`                  TINYINT          NOT NULL DEFAULT 0 COMMENT '0=草稿 1=已签约(生效中) 2=待续签(到期前30天) 3=已到期 4=已解约',
    `termination_reason`      VARCHAR(256)     DEFAULT NULL COMMENT '解约原因（仅 status=4 时填写）',
    `created_at`              DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`              DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    `version`                 INT              NOT NULL DEFAULT 0 COMMENT '乐观锁(07 §5)',
    `deleted`                 TINYINT          NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_contract_no` (`contract_no`, `deleted`),
    UNIQUE KEY `uk_merchant_version` (`merchant_id`, `contract_version`, `deleted`),
    KEY `idx_status_end` (`status`, `contract_end_at`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户合同快照（签约主体/抽佣版本/费用承担方/电子签章留痕）';
