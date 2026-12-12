-- ============================================================
-- docker-compose.dev.yml 首次启动初始化（仅 dev 环境，挂载到
-- /docker-entrypoint-initdb.d/；应用表结构由 Flyway V1__baseline.sql 管理，本文件只管库与账号）
-- ============================================================

-- 应用库：utf8mb4 / unicode 排序（13 §5.1）
CREATE DATABASE IF NOT EXISTS `itxinfei_onsite`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- XXL-Job 调度中心库（表结构由 xxl-job-admin 2.4.1 官方 Tables_xxl_job.sql 导入，见 compose 注释）
CREATE DATABASE IF NOT EXISTS `xxl_job`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 应用账号：dev 按要求使用简单口令 admin123（生产严禁沿用）
CREATE USER IF NOT EXISTS 'itxinfei_onsite'@'%' IDENTIFIED BY 'admin123';
GRANT ALL PRIVILEGES ON `itxinfei_onsite`.* TO 'itxinfei_onsite'@'%';
GRANT ALL PRIVILEGES ON `xxl_job`.* TO 'itxinfei_onsite'@'%';
FLUSH PRIVILEGES;
