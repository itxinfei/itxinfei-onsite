-- ============================================================
-- R__seed_dev.sql · dev/test 造数（Flyway repeatable，checksum 变化即整体重跑）
-- 加载边界：仅 application-dev.yml 的 flyway.locations 挂接本目录；
--           prod profile 只含 classpath:db/migration，本文件永不入生产（07 §6）
-- 幂等策略：固定造数 ID 段，重跑先按 ID 段带 WHERE 删除再插入；
--           不触碰 V1_1 基础种子小 ID 与应用侧雪花 ID 数据
-- ID 段约定（BIGINT UNSIGNED，99 开头 19 位，远离雪花 ID 实际产出区间）：
--   user 9200000000000000001+ / address ...1000001+ / merchant ...2000001+ /
--   merchant_account ...3000001+ / merchant_staff ...4000001+ / therapist ...5000001+ /
--   therapist_schedule ...6000001+ / service ...7000001+ / therapist_service ...8000001+
-- 数据声明：手机号全虚构（135-139 段连号）、无身份证/银行卡/真实密钥、
--           地址虚构、口令为 V1_1 同款示例 BCrypt（admin123），金额单位分
-- 量级说明：本批每表 100 条满足开发联调；07 §6 压测量级（user 1w/order 5w 等）
--           后续按域增量到本文件，不在 Week1 一次造满
-- 依赖：MySQL 8.0 递归 CTE（cte_max_recursion_depth 默认 1000，本文件最大深度 100）
-- ============================================================

-- ── 清理（子表先于父表；全部带 WHERE，仅删造数 ID 段）────────────
DELETE FROM `therapist_service` WHERE id BETWEEN 9200000000008000001 AND 9200000000008000101;
DELETE FROM `therapist_schedule` WHERE id BETWEEN 9200000000006000001 AND 9200000000006000101;
DELETE FROM `therapist`          WHERE id BETWEEN 9200000000005000001 AND 9200000000005000101;
DELETE FROM `merchant_staff`     WHERE id BETWEEN 9200000000004000001 AND 9200000000004000101;
DELETE FROM `merchant_account`   WHERE id BETWEEN 9200000000003000001 AND 9200000000003000101;
DELETE FROM `merchant`           WHERE id BETWEEN 9200000000002000001 AND 9200000000002000101;
DELETE FROM `user_address`       WHERE id BETWEEN 9200000000001000001 AND 9200000000001000101;
DELETE FROM `user`               WHERE id BETWEEN 9200000000000000001 AND 9200000000000000101;
DELETE FROM `service`            WHERE id BETWEEN 9200000000007000001 AND 9200000000007000101;

-- ── 1. user ×100（状态/性别/注册城市分散；武汉 420100 为主）─────
INSERT INTO `user`
    (`id`, `mobile`, `nickname`, `gender`, `status`, `register_city_id`, `first_login_at`, `last_login_at`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000000000001 + n,
    CONCAT('139', LPAD(n, 8, '0')),
    CONCAT('测试用户', LPAD(n, 3, '0')),
    (n MOD 3),
    CASE WHEN n MOD 20 = 0 THEN 0 ELSE 1 END,
    CASE WHEN n MOD 4 = 0 THEN 440100 ELSE 420100 END,
    DATE_SUB(NOW(6), INTERVAL n DAY),
    DATE_SUB(NOW(6), INTERVAL (n MOD 30) DAY)
FROM seq;

-- ── 2. user_address ×100（每用户一条默认地址，uk_user_default 不冲突）──
INSERT INTO `user_address`
    (`id`, `user_id`, `name`, `mobile`, `province`, `city`, `district`, `street`, `address`,
     `longitude`, `latitude`, `is_default`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000001000001 + n,
    9200000000000000001 + n,
    CONCAT('联系人', LPAD(n, 3, '0')),
    CONCAT('139', LPAD(n, 8, '0')),
    '湖北省',
    '武汉市',
    ELT((n MOD 5) + 1, '江岸区', '江汉区', '武昌区', '洪山区', '汉阳区'),
    CONCAT('虚构路', n, '号'),
    CONCAT('武汉市虚构路', n, '号测试小区', n, '栋', (n MOD 30) + 1, '01室'),
    114.300000 + n * 0.001000,
    30.590000 + n * 0.000500,
    1
FROM seq;

-- ── 3. merchant ×100（70 个体 + 30 企业，对齐 07 §6 构成；前 70 关联 C 端账号）──
INSERT INTO `merchant`
    (`id`, `merchant_name`, `merchant_type`, `user_id`, `mobile`, `contact_name`,
     `city_id`, `city_name`, `district`, `address`, `longitude`, `latitude`,
     `business_hours`, `status`, `joined_at`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000002000001 + n,
    CONCAT(CASE WHEN n <= 70 THEN '个体技师工作室' ELSE '企业康养连锁' END, LPAD(n, 3, '0')),
    CASE WHEN n <= 70 THEN 1 ELSE 2 END,
    CASE WHEN n <= 70 THEN 9200000000000000001 + n ELSE NULL END,
    CONCAT('137', LPAD(n, 8, '0')),
    CONCAT('商户联系人', LPAD(n, 3, '0')),
    420100,
    '武汉市',
    ELT((n MOD 5) + 1, '江岸区', '江汉区', '武昌区', '洪山区', '汉阳区'),
    CONCAT('武汉市虚构商街', n, '号'),
    114.300000 + n * 0.001000,
    30.590000 + n * 0.000500,
    '09:00-23:00',
    CASE WHEN n MOD 25 = 0 THEN 0 WHEN n MOD 15 = 0 THEN 2 ELSE 1 END,
    DATE_SUB(NOW(6), INTERVAL (n + 30) DAY)
FROM seq;

-- ── 4. merchant_account ×100（与商户一一对应，金额留默认 0 由业务事件驱动）──
INSERT INTO `merchant_account` (`id`, `merchant_id`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT 9200000000003000001 + n, 9200000000002000001 + n
FROM seq;

-- ── 5. merchant_staff ×100（每商户一个店长 role=1，密码 admin123 / BCrypt round=10，O-113）──
INSERT INTO `merchant_staff`
    (`id`, `merchant_id`, `name`, `mobile`, `role`, `password_hash`, `status`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000004000001 + n,
    9200000000002000001 + n,
    CONCAT('店长', LPAD(n, 3, '0')),
    CONCAT('136', LPAD(n, 8, '0')),
    1,
    '$2a$10$b8we4XOq.7aKpTZISstzquEGSeowBca0NgeMcIDgJJHFS21ds6zVq',
    1
FROM seq;

-- ── 6. service ×100（类目轮换 V1_1 category 1-5；平台发布 merchant_id=NULL）──
INSERT INTO `service`
    (`id`, `category_id`, `city_id`, `merchant_id`, `merchant_mode`, `name`, `duration_min`,
     `price`, `original_price`, `travel_fee_type`, `tags`, `status`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000007000001 + n,
    (n MOD 5) + 1,
    0,
    NULL,
    1,
    CONCAT(ELT((n MOD 5) + 1, '中式推拿', '泰式SPA', '足疗按摩', '运动康复', '产后调理'),
           '套餐', LPAD(n, 3, '0')),
    ELT((n MOD 4) + 1, 30, 45, 60, 90),
    9900 + n * 100,
    12900 + n * 100,
    1,
    '测试,造数',
    1
FROM seq;

-- ── 7. therapist ×100（前 70 个体关联 user，后 30 企业技师归属 71-100 号商户）──
INSERT INTO `therapist`
    (`id`, `merchant_id`, `user_id`, `name`, `gender`, `mobile`, `work_years`, `level`,
     `grade_score`, `rating_count`, `total_orders`, `month_orders`, `status`, `online_status`,
     `city_id`, `service_radius`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000005000001 + n,
    CASE WHEN n <= 70 THEN NULL ELSE 9200000000002000001 + n END,
    CASE WHEN n <= 70 THEN 9200000000000000001 + n ELSE NULL END,
    CONCAT('技师', LPAD(n, 3, '0')),
    CASE WHEN n MOD 2 = 0 THEN 1 ELSE 2 END,
    CONCAT('135', LPAD(n, 8, '0')),
    (n MOD 15) + 1,
    ((n - 1) MOD 4) + 1,
    3.50 + (n MOD 15) * 0.10,
    n * 3,
    n * 12,
    n MOD 20,
    CASE WHEN n MOD 25 = 0 THEN 0 WHEN n MOD 10 = 0 THEN 2 ELSE 1 END,
    n MOD 4,
    420100,
    50
FROM seq;

-- ── 8. therapist_schedule ×100（每技师未来第 n%14 天一条可约排班，uk 不冲突）──
INSERT INTO `therapist_schedule`
    (`id`, `therapist_id`, `schedule_date`, `time_slot_start`, `time_slot_end`, `is_available`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000006000001 + n,
    9200000000005000001 + n,
    DATE_ADD(CURDATE(), INTERVAL (n MOD 14) DAY),
    '09:00:00',
    '18:00:00',
    1
FROM seq;

-- ── 9. therapist_service ×100（技师 n 挂服务 n，uk_therapist_service 不冲突）──
INSERT INTO `therapist_service`
    (`id`, `therapist_id`, `service_id`, `custom_price`, `is_visible`)
WITH RECURSIVE seq(n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 100
)
SELECT
    9200000000008000001 + n,
    9200000000005000001 + n,
    9200000000007000001 + n,
    NULL,
    1
FROM seq;
