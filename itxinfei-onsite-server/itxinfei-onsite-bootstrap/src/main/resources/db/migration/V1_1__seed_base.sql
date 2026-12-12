-- ============================================================
-- V1_1__seed_base.sql · 基础种子数据（Flyway 迁移，紧随 V1__baseline.sql 执行）
-- 数据库：MySQL 8.0 (utf8mb4)；列集与 V1 基线表结构逐表对齐
-- 覆盖：region 省市区 / city_open 城市开通 / sys_dict 字典 /
--       category 服务类目 / sys_user+sys_role+sys_permission RBAC /
--       commission_tier_rule 平台抽佣档 / sys_config 参数中心 /
--       refund_audit_rule 退款审批档位
-- 脱敏评审：手机号全虚构（138000000xx 段）、无身份证/银行卡/真实密钥、
--           口令为示例 BCrypt 哈希、地址虚构；金额一律 BIGINT「分」，JSON 内亦然
-- ============================================================
-- ⚠️ 仅供 dev/test 环境初始化；生产环境请拆分执行并审计敏感数据。
-- ⚠️ 密码均为示例哈希（BCrypt），部署前必须替换为实际值。
-- ⚠️ 种子固定 ID 仅为可读性（region 用国标码除外），与应用侧雪花 ID 区间隔离。
-- ⚠️ 待办（开源发布快照前二次脱敏）：正文注释与部分 description 字面量中
--    尚存内部文档章节编号指针与文末变更记录块；数据行本身本次搬入一字未改，
--    二次脱敏涉及字面量改动时须同步回写权威种子来源，禁止迁移脚本单方改数。

-- ────────────────────────────────────────────────────────────
-- 1. region 省市区（重点覆盖湖北省 + 竞品所在省份；其他按需扩展）
--    id = 6 位国标行政区划码（07 §2.11，region 主键例外为 INT 国标码）
--    开发区（经开/东湖高新/东湖风景）无独立国标码，按所属行政区划归属，不单列。
-- ────────────────────────────────────────────────────────────

-- 一级：省/直辖市（部分示例）
INSERT INTO `region` (`id`, `parent_id`, `level`, `name`, `postal_code`, `is_active`) VALUES
(110000, 0, 1, '北京市', NULL, 1),
(310000, 0, 1, '上海市', NULL, 1),
(420000, 0, 1, '湖北省', NULL, 1),
(440000, 0, 1, '广东省', NULL, 1),
(510000, 0, 1, '四川省', NULL, 1);

-- 二级：市（湖北省 + 亮点城市；宜昌=420500、襄阳=420600 为国标真实码）
INSERT INTO `region` (`id`, `parent_id`, `level`, `name`, `postal_code`, `is_active`) VALUES
(420100, 420000, 2, '武汉市', NULL, 1),
(420500, 420000, 2, '宜昌市', NULL, 1),
(420600, 420000, 2, '襄阳市', NULL, 1),
(440100, 440000, 2, '广州市', NULL, 1),
(440300, 440000, 2, '深圳市', NULL, 1),
(510100, 510000, 2, '成都市', NULL, 1);

-- 三级：区（武汉市 12 个行政区；postal_code 待物流模块启用时补齐）
INSERT INTO `region` (`id`, `parent_id`, `level`, `name`, `postal_code`, `is_active`) VALUES
(420102, 420100, 3, '江岸区', NULL, 1),
(420103, 420100, 3, '江汉区', NULL, 1),
(420104, 420100, 3, '硚口区', NULL, 1),
(420105, 420100, 3, '汉阳区', NULL, 1),
(420106, 420100, 3, '武昌区', NULL, 1),
(420107, 420100, 3, '青山区', NULL, 1),
(420111, 420100, 3, '洪山区', NULL, 1),
(420112, 420100, 3, '东西湖区', NULL, 1),
(420113, 420100, 3, '蔡甸区', NULL, 1),
(420114, 420100, 3, '江夏区', NULL, 1),
(420115, 420100, 3, '黄陂区', NULL, 1),
(420116, 420100, 3, '新洲区', NULL, 1);

-- ────────────────────────────────────────────────────────────
-- 2. city_open 城市开通（M1 首发武汉，其余 open_status=0 待运营后置）
--    城市名/经纬度/调度半径等展示信息由 region 与前端配置承载，
--    07 §2.11 city_open 仅存开通状态与计数。
-- ────────────────────────────────────────────────────────────

INSERT INTO `city_open` (`id`, `city_id`, `open_status`, `open_time`) VALUES
(1, 420100, 1, '2026-11-01 00:00:00'),
(2, 440100, 0, NULL),
(3, 440300, 0, NULL),
(4, 510100, 0, NULL),
(5, 420500, 0, NULL);

-- ────────────────────────────────────────────────────────────
-- 3. sys_dict 核心字典项（07 §2.10：dict_type 组 / dict_code 值码 / dict_value 显示名）
--    服务类目不建字典组——权威载体为 category 表（07 §2.4），
--    避免字典/类目双源。
-- ────────────────────────────────────────────────────────────

-- 商户入驻类型
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(1, 'merchant_type', '1', '个体商户', 1, 1),
(2, 'merchant_type', '2', '企业商户', 2, 1);

-- 订单状态（对照 07 §4 order.status 枚举，14 态 0-13；权威状态机=25）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(20, 'order_status', '0', '待支付', 0, 1),
(21, 'order_status', '1', '待接单', 1, 1),
(22, 'order_status', '2', '已派单', 2, 1),
(23, 'order_status', '3', '技师出发', 3, 1),
(24, 'order_status', '4', '已到达', 4, 1),
(25, 'order_status', '5', '服务中', 5, 1),
(26, 'order_status', '6', '待用户确认(G9)', 6, 1),
(27, 'order_status', '7', '已完成', 7, 1),
(28, 'order_status', '8', '待分账', 8, 1),
(29, 'order_status', '9', '售后中', 9, 1),
(30, 'order_status', '10', '退款中', 10, 1),
(31, 'order_status', '11', '已退款', 11, 1),
(32, 'order_status', '12', '已取消', 12, 1),
(33, 'order_status', '13', '已分账', 13, 1);

-- 审核状态（仅 0/1/2；「冻结」语义由 merchant.status=2 / therapist.status=4 承载，
-- 不作为 audit_status 字典值）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(40, 'audit_status', '0', '待审核', 0, 1),
(41, 'audit_status', '1', '审核通过', 1, 1),
(42, 'audit_status', '2', '审核驳回', 2, 1);

-- 出行费计算方式
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(50, 'travel_fee_type', '0', '免费', 0, 1),
(51, 'travel_fee_type', '1', '按距离计算', 1, 1),
(52, 'travel_fee_type', '2', '固定收费', 2, 1);

-- G10 补齐：技师等级（晋升体系 1-9 级；M2 启用自动晋升规则后绑定 technician.level 字段）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(60, 'technician_level', '1', 'C1 实习技师', 1, 1),
(61, 'technician_level', '2', 'C2 初级技师', 2, 1),
(62, 'technician_level', '3', 'C3 中级技师', 3, 1),
(63, 'technician_level', '4', 'B1 高级技师', 4, 1),
(64, 'technician_level', '5', 'B2 资深技师', 5, 1),
(65, 'technician_level', '6', 'A1 专家技师', 6, 1),
(66, 'technician_level', '7', 'A2 首席技师', 7, 1),
(67, 'technician_level', '8', 'S1 品牌技师', 8, 1),
(68, 'technician_level', '9', 'S2 明星技师', 9, 1);

-- G10 补齐：性别字典（技师/用户可选；order 派单 2.0 权重因子之一）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(70, 'gender', '0', '未知', 0, 1),
(71, 'gender', '1', '男', 1, 1),
(72, 'gender', '2', '女', 2, 1);

-- G10 补齐：服务场景类型（G6 联动；M2 下单页"场景选择"下拉数据源）
-- 字典值与 07 user_address.scene_type + order.scene_type 字段一致
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(80, 'service_scene', '1', '家庭', 1, 1),
(81, 'service_scene', '2', '酒店', 2, 1),
(82, 'service_scene', '3', '写字楼', 3, 1),
(83, 'service_scene', '4', '医院', 4, 1),
(84, 'service_scene', '5', '其他', 5, 1);

-- G10 补齐：退款原因（售后工单 refund_reason 字段；C 端申请下拉展示）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(90, 'refund_reason', '1', '服务时长不足', 1, 1),
(91, 'refund_reason', '2', '技师未按约定时间到达', 2, 1),
(92, 'refund_reason', '3', '技师服务态度差', 3, 1),
(93, 'refund_reason', '4', '服务效果不满意', 4, 1),
(94, 'refund_reason', '5', '技师推销/过度营销', 5, 1),
(95, 'refund_reason', '6', '技师多收费', 6, 1),
(96, 'refund_reason', '7', '技师人身/财产安全隐患', 7, 1),
(97, 'refund_reason', '8', '更换技师', 8, 1),
(98, 'refund_reason', '9', '其他（文字说明）', 9, 1);

-- G10 补齐：工单类型（ticket.type 字段；G3 关闭 - 投诉/退款/紧急三类以区分 SLA 与技能组路由）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(100, 'ticket_type', '1', '投诉工单', 1, 1),
(101, 'ticket_type', '2', '退款工单', 2, 1),
(102, 'ticket_type', '3', '紧急工单（安全/报警关联）', 3, 1),
(103, 'ticket_type', '4', '咨询工单', 4, 1),
(104, 'ticket_type', '5', '建议工单', 5, 1);

-- G10 补齐：工单优先级/等级（ticket.priority 字段；P0-P3 驱动 SLA 动态计算）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(110, 'ticket_priority', '0', 'P0 紧急（安全/人身）', 0, 1),
(111, 'ticket_priority', '1', 'P1 严重（资金/合规）', 1, 1),
(112, 'ticket_priority', '2', 'P2 一般（服务争议）', 2, 1),
(113, 'ticket_priority', '3', 'P3 轻微（咨询建议）', 3, 1);

-- G14 通知类型（notification.type 字段 · 五类 Tab 权威真源 = 30 §9.9 通知中心 · 与 07 notification 表 + 08 §2.9 行367 notification/list 保持一致）
-- 取值：1=售后(after_sale) / 2=系统(system) / 3=活动(activity) / 4=工单(ticket) / 5=退款(refund)
-- ⚠️ 任何端新增通知类型请先在此字典 + 07 DDL + 08 接口 + 30 §9.9 五处联动变更
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(120, 'notification_type', '1', '售后通知（投诉/退款/工单/评价）', 1, 1),
(121, 'notification_type', '2', '系统通知（版本/维护/公告）', 2, 1),
(122, 'notification_type', '3', '活动通知（营销/优惠/套餐）', 3, 1),
(123, 'notification_type', '4', '工单通知（投诉/咨询/建议）', 4, 1),
(124, 'notification_type', '5', '退款通知（退款进度/到账/拒绝）', 5, 1);

-- G10 补齐：内容类型（content_post.type 字段；M3 Feed 启用时 C 端信息流分类筛选项）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(130, 'content_type', '1', '图文资讯', 1, 1),
(131, 'content_type', '2', '短视频', 2, 1),
(132, 'content_type', '3', '技师服务案例', 3, 1),
(133, 'content_type', '4', '营销活动公告', 4, 1);

-- G10 补齐：订单来源（order.source 字段；运营后台订单列表"来源"筛选项）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(140, 'order_source', '1', '小程序', 1, 1),
(141, 'order_source', '2', 'H5 公众号', 2, 1),
(142, 'order_source', '3', 'App', 3, 1),
(143, 'order_source', '4', '运营后台人工创建', 4, 1);

-- G2 补齐：安全事件类型（safety_event.event_type 字段；07 §2.10 + 20 §6.3 + 25 §1.1 引用）
-- 取值：0=SOS一键报警 / 1=GPS跳帧≥30min / 2=GPS偏离>2000m / 3=到达超60min / 4=用户投诉安全 / 5=技师异常上报
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(150, 'safety_event_type', '0', 'SOS一键报警', 0, 1),
(151, 'safety_event_type', '1', 'GPS跳帧≥30min', 1, 1),
(152, 'safety_event_type', '2', 'GPS偏离>2000m', 2, 1),
(153, 'safety_event_type', '3', '到达超60min', 3, 1),
(154, 'safety_event_type', '4', '用户投诉安全', 4, 1),
(155, 'safety_event_type', '5', '技师异常上报', 5, 1);

-- G2 补齐：安全事件优先级（safety_event.priority 字段；0=P0紧急 / 1=P1高度 / 2=P2一般 / 3=P3低）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(156, 'safety_priority', '0', 'P0 紧急', 0, 1),
(157, 'safety_priority', '1', 'P1 高度', 1, 1),
(158, 'safety_priority', '2', 'P2 一般', 2, 1),
(159, 'safety_priority', '3', 'P3 低', 3, 1);

-- G1 补齐：保险类型（insurance_policy.product_code 映射展示名；险种字典）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(160, 'insurance_type', 'SERVICE_LIABILITY', '服务责任险', 0, 1),
(161, 'insurance_type', 'ACCIDENT', '意外伤害险', 1, 1),
(162, 'insurance_type', 'PROPERTY', '财产损失险', 2, 1);

-- G1 补齐：保险保单状态（insurance_policy.policy_status 字段；0-5 状态机展示名）
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(163, 'insurance_status', '0', '核保中', 0, 1),
(164, 'insurance_status', '1', '生效', 1, 1),
(165, 'insurance_status', '2', '到期', 2, 1),
(166, 'insurance_status', '3', '理赔中', 3, 1),
(167, 'insurance_status', '4', '已赔付', 4, 1),
(168, 'insurance_status', '5', '拒赔', 5, 1);

-- G1 补齐：退款审核等级（refund_audit_rule.audit_level 字段；M1 阶梯退款审批矩阵）
-- 取值：0=自动审核(≤200元) / 1=L1主管(200-1000) / 2=L2经理(¥1000<X<¥5000) / 3=运营主管(≥5000)
-- ✅ O-13 已闭环（45 §8.2 · 05 §7 第 12 批裁决 · 07 v1.15）：载体 = 金额维度表 `refund_audit_rule`
--    （本文件 §12 四行种子；`refund_rule` 保持时间阶梯单一职责，不再挂 audit_level）；¥5000 唯一归运营主管，
--    L2 收敛为 ¥1000<X<¥5000（显示 ¥1000.01-¥4999.99）；区间 min 开 / max 闭、末档 max NULL 无上限。
INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(169, 'refund_audit_level', '0', '自动审核', 0, 1),
(170, 'refund_audit_level', '1', 'L1 主管审核', 1, 1),
(171, 'refund_audit_level', '2', 'L2 经理审核', 2, 1),
(172, 'refund_audit_level', '3', '运营主管审核', 3, 1);

-- ── 第 6 批审计注（运行态业务表无行种子说明）──────────────────
-- 上述 safety_event_type / safety_priority（安全事件枚举）、insurance_type / insurance_status（保单枚举）、
-- refund_audit_level（退款审核等级）均为 **sys_dict 字典枚举**种子；
-- 对应的运行态业务表 safety_event / insurance_policy / merchant_contract **本文件不落地任何表行数据**——
-- 事件、保单、合同系运行期产生，非初始化种子，此为有意设计。若其它文档称本文件含这三表的行种子，属误述，应以本注为准。
-- merchant_contract 无字典枚举（合同状态机以 07 表定义为准），故此处亦无其字典种子。
-- ────────────────────────────────────────────────────────────

-- ────────────────────────────────────────────────────────────
-- 4. category 服务类目（供 M1 测试数据；权威类目树，07 §2.4）
-- ────────────────────────────────────────────────────────────

INSERT INTO `category` (`id`, `parent_id`, `name`, `icon`, `sort_order`, `is_active`) VALUES
(1, 0, '中式推拿', 'icon-zhong.png', 1, 1),
(2, 0, '泰式SPA', 'icon-thai.png', 2, 1),
(3, 0, '足疗', 'icon-foot.png', 3, 1),
(4, 0, '运动康复', 'icon-sport.png', 4, 1),
(5, 0, '产后调理', 'icon-post.png', 5, 1);

-- ────────────────────────────────────────────────────────────
-- 5. sys_user 超管/运营账号（BCrypt 密码哈希示例）
-- ────────────────────────────────────────────────────────────
-- ⚠️ 部署前必须替换密码哈希
-- 示例：admin123 经 BCrypt round=10 生成
-- 生成命令：BCrypt.hashpw("admin123", BCrypt.gensalt(10))

INSERT INTO `sys_user` (`id`, `username`, `password_hash`, `real_name`, `mobile`, `email`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '超级管理员', '13800000000', 'admin@itxinfei-onsite.com', 1),
(2, 'operation', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '运营主管', '13800000001', 'ops@itxinfei-onsite.com', 1);

-- ────────────────────────────────────────────────────────────
-- 6. sys_role 基础角色（role_code 无前缀，对齐 07 §2.10 注释示例 SUPER_ADMIN/FINANCE/CS）
-- ────────────────────────────────────────────────────────────

INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `is_system`) VALUES
(1, 'SUPER_ADMIN', '超级管理员', 1),
(2, 'OPERATION', '运营管理员', 1),
(3, 'FINANCE', '财务审核', 1),
(4, 'CS', '客服专员', 1),
(5, 'RISK', '风控专员', 1);

-- ────────────────────────────────────────────────────────────
-- 7. sys_permission 权限基础数据（菜单 type=1 + 按钮 type=2；
--    path 为前端路由，接口权限 type=3 由代码注解登记，不在此种子）
-- ────────────────────────────────────────────────────────────

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_code`, `perm_name`, `path`, `method`, `type`, `sort_order`, `is_active`) VALUES
-- 顶级菜单
(1, 0, 'menu:dashboard', '工作台', '/dashboard', NULL, 1, 1, 1),
(2, 0, 'menu:user', '用户管理', '/user/list', NULL, 1, 2, 1),
(3, 0, 'menu:merchant', '商户管理', '/merchant', NULL, 1, 3, 1),
(4, 0, 'menu:therapist', '技师管理', '/therapist', NULL, 1, 4, 1),
(5, 0, 'menu:order', '订单管理', '/order/list', NULL, 1, 5, 1),
(6, 0, 'menu:finance', '财务管理', '/finance/payments', NULL, 1, 6, 1),
(7, 0, 'menu:marketing', '营销管理', '/coupon/list', NULL, 1, 7, 1),
(8, 0, 'menu:catalog', '商城管理', '/catalog', NULL, 1, 8, 1),
(9, 0, 'menu:content', '内容管理', '/review/list', NULL, 1, 9, 1),
(10, 0, 'menu:risk', '风控中心', '/risk', NULL, 1, 10, 1),
(11, 0, 'menu:system', '系统设置', '/sys/user', NULL, 1, 11, 1),
-- 用户管理子权限
(20, 2, 'user:list', '用户列表查询', NULL, NULL, 2, 1, 1),
(21, 2, 'user:detail', '用户详情', NULL, NULL, 2, 2, 1),
(22, 2, 'user:freeze', '用户冻结', NULL, NULL, 2, 3, 1),
-- 商户管理子权限
(30, 3, 'merchant:list', '商户列表', NULL, NULL, 2, 1, 1),
(31, 3, 'merchant:audit', '商户审核', NULL, NULL, 2, 2, 1),
(32, 3, 'merchant:freeze', '商户冻结', NULL, NULL, 2, 3, 1),
(33, 3, 'merchant:rate', '抽佣比例调整', NULL, NULL, 2, 4, 1),
-- 技师管理子权限
(40, 4, 'therapist:list', '技师列表', NULL, NULL, 2, 1, 1),
(41, 4, 'therapist:audit', '技师审核', NULL, NULL, 2, 2, 1),
(42, 4, 'therapist:level', '技师等级', NULL, NULL, 2, 3, 1),
-- 订单管理子权限
(50, 5, 'order:list', '订单列表', NULL, NULL, 2, 1, 1),
(51, 5, 'order:dispatch', '订单调度', NULL, NULL, 2, 2, 1),
(52, 5, 'order:force-cancel', '订单强制取消', NULL, NULL, 2, 3, 1),
-- 财务管理子权限（一期无提现——平台不自建钱包/提现，05 §1.3；
--   抽佣唯一真源为 commission_tier_rule，故以「佣金档管理」替代旧「提现审核」）
(60, 6, 'finance:split', '分账管理', NULL, NULL, 2, 1, 1),
(61, 6, 'finance:tier-rule', '佣金档管理', NULL, NULL, 2, 2, 1),
(62, 6, 'finance:reconcile', '对账', NULL, NULL, 2, 3, 1),
-- 营销子权限（券/秒杀功能 M3 上线，02 v1.2；权限点先占位，由功能开关控制）
(70, 7, 'marketing:coupon', '优惠券管理', NULL, NULL, 2, 1, 1),
(71, 7, 'marketing:seckill', '秒杀活动', NULL, NULL, 2, 2, 1),
-- 风控子权限
(80, 10, 'risk:rule', '风险规则', NULL, NULL, 2, 1, 1),
(81, 10, 'risk:abnormal', '异常订单', NULL, NULL, 2, 2, 1),
-- 系统设置子权限
(90, 11, 'system:role', '角色管理', NULL, NULL, 2, 1, 1),
(91, 11, 'system:user', '用户管理（后台）', NULL, NULL, 2, 2, 1),
(92, 11, 'system:dict', '字典管理', NULL, NULL, 2, 3, 1),
(93, 11, 'system:audit-log', '审计日志', NULL, NULL, 2, 4, 1),
(94, 11, 'system:city', '城市开通', NULL, NULL, 2, 5, 1),

-- C2 补齐：客服中心顶级菜单 + 子系统子权限（§23 CS 系统 7 页面路由绑定）
(150, 0, 'menu:cs', '客服中心', '/ticket/list', NULL, 1, 12, 1),
(151, 150, 'cs:ticket', '工单中心', '/cs/ticket', NULL, 2, 1, 1),
(152, 150, 'cs:agent', '客服坐席', '/cs/agent', NULL, 2, 2, 1),
(153, 150, 'cs:ivr', 'IVR配置', '/cs/ivr-editor', NULL, 2, 3, 1),
(154, 150, 'cs:call-search', '录音检索', '/cs/call-search', NULL, 2, 4, 1),
(155, 150, 'cs:quality', 'AI质检', '/cs/quality', NULL, 2, 5, 1),
(156, 150, 'cs:dashboard', '实时大屏', '/cs/dashboard', NULL, 2, 6, 1),
(157, 150, 'cs:outbound', '外呼管理', '/cs/outbound', NULL, 2, 7, 1),

-- C2 补齐：培训管理顶级菜单 + 子系统子权限（G18 关闭 - 5 类型课程 + 4 题型 + 补考规则）
(160, 0, 'menu:training', '培训管理', '/training', NULL, 1, 13, 1),
(161, 160, 'training:course', '课程管理', '/training/course', NULL, 2, 1, 1),
(162, 160, 'training:exam', '考试管理', '/training/exam', NULL, 2, 2, 1),
(163, 160, 'training:progress', '学员进度', '/training/progress', NULL, 2, 3, 1),

-- C2 补齐：保险管理顶级菜单 + 子系统子权限（G1 关闭 - 投保/台账/理赔）
(170, 0, 'menu:insurance', '保险管理', '/insurance', NULL, 1, 14, 1),
(171, 170, 'insurance:policy', '保单管理', '/insurance/policy', NULL, 2, 1, 1),
(172, 170, 'insurance:claim', '理赔管理', '/insurance/claim', NULL, 2, 2, 1),

-- C2 补齐：回访任务顶级菜单 + 外呼人群圈选（G17 关闭 - 流失召回 + 话术模板）
(175, 0, 'menu:outbound', '回访任务', '/outbound', NULL, 1, 15, 1),
(176, 175, 'outbound:task', '任务管理', '/outbound/task', NULL, 2, 1, 1),
(177, 175, 'outbound:audience', '人群圈选', '/outbound/audience', NULL, 2, 2, 1),

-- C2 补齐：营销管理子权限扩展（Banner/自定义报表 - M2 §19 已有落地基础）
(180, 7, 'marketing:banner', 'Banner管理', NULL, NULL, 2, 3, 1),
(181, 7, 'marketing:report', '自定义报表', NULL, NULL, 2, 4, 1),

-- C2 补齐：内容管理子权限扩展（内容评价审核 - 33 §7.4 后台审核队列操作入口）
(185, 9, 'content:audit', '评价审核', NULL, NULL, 2, 1, 1),
(186, 9, 'content:review', '内容审核', NULL, NULL, 2, 2, 1),

-- C2 补齐：技师管理子权限扩展（资质到期预警 - 01 §4 运营后台资质到期预警队列预警提示）
(190, 4, 'therapist:qualifying-expire', '资质到期预警', NULL, NULL, 2, 4, 1),

-- C2 补齐：风控子权限扩展（AI 反作弊 - §19.3 已落地）
(195, 10, 'risk:cheat-detection', 'AI反作弊', NULL, NULL, 2, 3, 1),

-- 第 156 批补注册（O-98 闭环，05 v3.95 裁决；id 200-209 集中段；
--   命名规范 `<模块>:<动作>`，两段式本质=「资源:操作」；菜单显隐由 perm_code 驱动，path 仅作路由参考）
(200, 4, 'therapist:punish', '处罚执行', NULL, NULL, 2, 5, 1),
(201, 150, 'cs:sos-handle', '一键报警处置', NULL, NULL, 2, 8, 1),
(202, 6, 'finance:invoice', '发票管理', NULL, NULL, 2, 4, 1),
(203, 10, 'risk:l3-data', 'L3+ 数据访问', NULL, NULL, 2, 4, 1),
(204, 10, 'risk:sensitive-word', '敏感词库', NULL, NULL, 2, 5, 1),
(205, 11, 'system:feature-flag', 'Feature Flag', NULL, NULL, 2, 6, 1),
(206, 11, 'system:notify-template', '通知模板', NULL, NULL, 2, 7, 1),
(207, 11, 'system:rate-limit', '接口限流', NULL, NULL, 2, 8, 1),
(208, 3, 'merchant:deposit', '保证金管理', NULL, NULL, 2, 5, 1),
(209, 7, 'marketing:activity', '活动管理', NULL, NULL, 2, 5, 1);

-- ────────────────────────────────────────────────────────────
-- 8. sys_user_role / sys_role_permission（id 显式给出：07 已无 AUTO_INCREMENT）
-- ────────────────────────────────────────────────────────────

INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`) VALUES
(1, 1, 1),
(2, 2, 2);

-- 超级管理员（role_id=1）绑定全量权限：借用 permission.id 作为关联行主键（一对一不冲突）
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`)
SELECT `id`, 1, `id` FROM `sys_permission`;

-- 运营管理员绑定常用权限（id 段 1001+，避开上方借用的 1-94）
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`) VALUES
(1001, 2, 1), (1002, 2, 2), (1003, 2, 20), (1004, 2, 21), (1005, 2, 22),   -- 工作台 + 用户
(1006, 2, 3), (1007, 2, 30), (1008, 2, 31), (1009, 2, 32),                 -- 商户
(1010, 2, 4), (1011, 2, 40), (1012, 2, 41), (1013, 2, 42),                 -- 技师
(1014, 2, 5), (1015, 2, 50), (1016, 2, 51), (1017, 2, 52),                 -- 订单
(1018, 2, 10), (1019, 2, 80), (1020, 2, 81),                               -- 风控
(1021, 2, 11), (1022, 2, 90), (1023, 2, 91), (1024, 2, 92), (1025, 2, 93); -- 系统

-- 客服专员（role_id=4 · 34 §C2 收口）
-- 绑定客服中心全部子菜单 + 常用上下文权限（用户/技师/订单只读 + 风控只读）
-- permission_id 对照：150=menu:cs · 151=cs:ticket · 152=cs:agent · 153=cs:ivr
-- 154=cs:call-search · 155=cs:quality · 156=cs:dashboard · 157=cs:outbound
-- 90=system:view:dashboard · 1=user:view · 3=merchant:view · 4=therapist:view · 5=order:view
INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`) VALUES
(1026, 4, 150), (1027, 4, 151), (1028, 4, 152), (1029, 4, 153), (1030, 4, 154),
(1031, 4, 155), (1032, 4, 156), (1033, 4, 157),
(1034, 4, 90), (1035, 4, 1), (1036, 4, 3), (1037, 4, 4), (1038, 4, 5);

-- ────────────────────────────────────────────────────────────
-- 9. commission_tier_rule 平台默认抽佣档（05 §1.3 阶梯：50/45/40%）
--    档界单位=分；边界归属（07 §2.6 v1.3）：min 不含、max 含 →
--    (0, 650000] → 50%，即月 GMV ≤ 6500 元抽 50%；
--    (650000, 950000] → 45%；> 950000 分（9500 元）→ 40%。
--    抽佣唯一真源（07 v1.2 删除 merchant.commission_rate 后）。
-- ────────────────────────────────────────────────────────────

INSERT INTO `commission_tier_rule` (`id`, `scope_type`, `merchant_id`, `tier_min_gmv`, `tier_max_gmv`, `platform_rate`, `stat_period`, `status`) VALUES
(1, 1, NULL, 0,      650000, 50.00, 1, 1),
(2, 1, NULL, 650000, 950000, 45.00, 1, 1),
(3, 1, NULL, 950000, NULL,   40.00, 1, 1);

-- ────────────────────────────────────────────────────────────
-- 10. travel_fee_rule JSON 示例（service.travel_fee_rule 字段参考；金额=分）
-- ────────────────────────────────────────────────────────────

-- 按距离阶梯示例：起步 5km 内 ￥5（500 分），5-10km 每公里 ￥2（200 分），>10km 每公里 ￥1.5（150 分）
-- 写入方式（更新 service/id=1 的出行费规则）：
-- UPDATE `service` SET `travel_fee_type` = 1,
--   `travel_fee_rule` = '{"base_fee":500,"base_km":5,"tier1_perkm":200,"tier1_max_km":10,"tier2_perkm":150}'
-- WHERE id = 1;

-- ────────────────────────────────────────────────────────────
-- 11. sys_config 系统配置中心种子（本文件落地 53 条 = 30 业务参数 + HOMEPAGE 运营组 2（v1.6 补录）+ SAFETY 安全组 5（v1.7 补录 3 + v1.9 补录 2）+ 履约/拒单阈值 6（v1.11 第 48 批 O-28/O-29 补录：ORDER id 105-109 五键 + GEO id 604 一键）+ 服务时长动态系数 1（v1.12 第 49 批 O-47 补录：ORDER id 110，全库首个 value_type=4 DECIMAL）+ 拒单质控/申诉时效 2（v1.13 第 50 批 O-48 补录：RISK id1003 月拒单率 DECIMAL + COMPLAINT id803 申诉裁决时限 INT）+ 留存归档 5（v1.14 第 55 批 O-50 补录：SYSTEM id1202-1206，录音 3 + 审计 2）+ 用户地址簿上限 1（v1.15 第 61 批 O-55 补录：USER id1501，value_type=2 INT）+ 用户足迹保留天数 1（v1.16 第 62 批 O-61 补录：USER id1502，value_type=2 INT）；全量项数以 35 头部为准）
--     config_value 以字符串存储 + type 驱动校验（07 §6.2）
--     config_group 对齐运营后台 11 个菜单分区
--     id 固定为小整数以便开发（生产走雪花 ID；部署前安全审查）
-- ────────────────────────────────────────────────────────────
-- ⚠️ ./sys_config 5min TTL 热更新；应用通过 ConfigService.get() 读取
-- ⚠️ 默认值来源：需求(01)/状态机(25)/派单(30-33)/分账(29)权威讨论共识

INSERT INTO `sys_config`
  (`id`, `config_key`, `config_name`, `config_value`, `value_type`, `allowed_range`, `default_value`, `config_group`, `description`, `is_hot_reload`)
VALUES
  -- ---------- ORDER 订单 ----------
  (101, 'order.pay_timeout_minutes',          '待支付取消超时(分钟)',      '15',     2, '5-60',    '15',   'ORDER',     '待支付(0)超时自动取消→12；运营可按城市/活动调整（如大促期间放宽至 30）', 1),
  (102, 'order.auto_cancel_coupon_id',       '超时取消补偿券ID',          '2',       2, '≥1',      '2',    'ORDER',     '自动取消后发放的赠券ID（01 §4.4：¥20 赠券）；0=不发', 1),
  (103, 'order.seconds_to_auto_complete',    '用户验收确认(G9)超时自动通过(秒)','86400',  2, '0-259200','86400','ORDER',    '进入待用户确认态(6/6a)后 N 秒未操作，系统自动 confirm-end 默认通过（6a→7、confirm_status→3）；默认 86400=24h（05 第7批终裁，旧 60s 自动 confirm-start 提案已作废）；0=不自动、需用户手动 confirm-end', 1),
  (104, 'order.dispatch_timeout_minutes',    '派单超时自动取消(分钟)',    '10',      2, '1-30',    '10',   'ORDER',     '派单(2)超时未接单自动取消→10(退款中)+¥20 赠券补偿', 1),
  -- v1.11 第 48 批 O-28/O-29 补录（35 #38-42，value_type=2 INT，config_group=ORDER；默认值采 01 现行阈值，运营热更=改业务规则）
  (105, 'order.max_daily_reject_count',           '技师日拒单上限(次)',        '5',    2, '1-20',    '5',    'ORDER',     'O-28：技师单日拒单达该次数触发禁接（01 §4.5.3/§4.9 #26 原 N=5 参数化）；禁接时长见 id106', 1),
  (106, 'order.reject_ban_hours',                 '拒单超限禁接时长(小时)',    '1',    2, '1-24',    '1',    'ORDER',     'O-28：触达 id105 日拒单上限后禁止接单的小时数（01 §4.5.3 原「禁 1h」参数化）', 1),
  (107, 'order.service_min_duration_minutes',     '单次服务最短时长(分钟)',    '15',   2, '5-120',   '15',   'ORDER',     'O-29：单次服务实际时长低于该值标记异常·运营核查（01 §4.3/§4.9 #16 原 15min 参数化）', 1),
  (108, 'order.arrival_timeout_minutes',          '出发到到达超时(分钟)',      '60',   2, '10-240',  '60',   'ORDER',     'O-29：技师出发(status3)后超过该分钟未到达，自动进售后 status 3→9（01 §4.3/§4.9 #17 原 60min 参数化）', 1),
  (109, 'order.service_max_duration_minutes',     '单次服务最长时限标量(分钟)', '120',  2, '30-480',  '120',  'ORDER',     'O-29：单次服务最长时限的绝对标量上限，超限暂停分派+告警（01 §4.3/§4.9 #19 原 120min 参数化）；复合规则另受 duration×1.5 动态系数约束（OR 关系），系数见 id110 order.service_max_duration_ratio（O-47 已于 v1.12 关闭、value_type=4 DECIMAL）', 1),
  -- v1.12 第 49 批 O-47 补录（35 #44，value_type=4 DECIMAL，config_group=ORDER；全库首个 DECIMAL 键，经 ConfigService.getDecimal() 读取，热更=1）
  (110, 'order.service_max_duration_ratio',       '单次服务最长时限动态系数',   '1.5',  4, '1.00-3.00','1.5', 'ORDER',     'O-47：实际服务时长 ≥ 下单 service.duration × 该系数即触发运营核查，与 id109 标量上限构成 OR 复合规则（01 §4.3/§4.9 #19 原 duration×1.5 参数化）；全库首个 value_type=4 DECIMAL，经 ConfigService.getDecimal() 读取，默认 1.5 采 01 现行阈值不臆造', 1),

  -- ---------- REFUND 退款/退款后策略 ----------
  (201, 'refund.coupon_return_policy',       '退款后优惠券策略',          'RETURN',  6, 'RETURN/EXPIRE', 'RETURN', 'REFUND', '退款发起后券如何处理；RETURN=退回用户券包，EXPIRE=随订单作废', 1),
  (202, 'refund.evidence_timeout_hours',     '退款举证超时(小时)',         '48',      2, '1-168',   '48',   'REFUND',    '退款/售后投诉举证阶段，超时未举证自动推进（0=不自动推进，走 complaint.auto_advance_enabled）', 1),
  (203, 'refund.auto_advance_enabled',       '售后举证超时自动推进',      'false',   3, 'true/false', 'false', 'REFUND', '举证超时后是否自动推进到下一阶段（投诉提交→客服受理→运营裁决→执行/关闭）', 1),

  -- ---------- EVALUATION 评价 ----------
  (301, 'evaluation.default_rating',         '超时默认评价星级',          '5',       2, '1-5',     '5',    'EVALUATION','用户超时未评价时的默认星级（01 §4.4：平台默认 5 星）', 1),
  (302, 'evaluation.default_text',           '超时默认评价文案',          '系统默认好评', 1, '≤200字', '系统默认好评', 'EVALUATION','默认评价显示文案；空=不显示', 1),
  (303, 'evaluation.timeout_hours',          '评价超时时长(小时)',         '48',      2, '1-168',   '48',   'EVALUATION','评价窗口超时小时数（25 §2.1：自服务完成/status=7 起 48h）', 1),
  (304, 'evaluation.min_length_for_text',    '有文字评价最短字符',         '5',       2, '0-500',   '5',    'EVALUATION','有文字评价最少字符数（0=不允许空文案）', 1),

  -- ---------- SETTLEMENT 分账/佣金 ----------
  (401, 'settlement.retry_max',              '分账最大重试次数',          '3',       2, '1-10',    '3',    'SETTLEMENT','分账通道失败后最大重试次数；超过后→P1 告警 + 进人工 MANUAL 队列', 1),
  (402, 'settlement.retry_interval_minutes', '分账重试间隔(分钟)',         '5',       2, '1-60',    '5',    'SETTLEMENT','分账重试间隔（指数退避基数：2^n × interval）', 1),
  (403, 'commission.travel_fee_exempt',     '出行费不计佣金基数',        'true',    3, 'true/false', 'true', 'SETTLEMENT','出行费是否计入佣金基数与 GMV 阶梯统计（05 §1.3/03 §7.2.1：true=不计，100% 归技师）', 1),
  (404, 'commission.settlement_hours_after_complete', '完成后 T+N 小时分账', '24',     2, '1-168',   '24',   'SETTLEMENT','用户确认服务完成/默认评价后触发分账的延迟小时数', 1),

  -- ---------- DISPATCH 派单 ----------
  (501, 'dispatch.retry_count',              '派单重试次数(改派前)',      '3',       2, '1-10',    '3',    'DISPATCH',  '当前技师拒单后的重试次数；超过后走超时取消', 1),
  (502, 'dispatch.radius_km',                '派单召回半径(km)',           '5',       2, '1-50',    '5',    'DISPATCH',  '派单召回技师最大半径；覆盖 30/31 角色手册 §召回策略', 1),

  -- ---------- GEO 位置/围栏 ----------
  (601, 'geo.arrival_radius_meters',        '到达围栏半径(米)',           '300',     2, '50-1000', '300',  'GEO',       '技师 GPS 打卡与订单地址距离 ≤ 该值才认定「已到达」(0=关闭围栏)', 1),
  (602, 'geo.therapist_heartbeat_interval',  '技师心跳上报间隔(秒)',       '30',      2, '10-120',  '30',   'GEO',       '技师端心跳上报 Redis GEOADD 间隔（影响实时位置精度 vs 流量）', 1),
  (603, 'geo.therapist_heartbeat_ttl',      '技师心跳 TTL(秒)',           '90',      2, '60-300',  '90',   'GEO',       '技师心跳过期时长；TTL 内无上报=离线（10 §5.4 对齐）', 1),
  -- v1.11 第 48 批 O-29 补录（35 #43，value_type=2 INT，config_group=GEO）
  (604, 'geo.gps_jump_alert_minutes',       'GPS跳帧告警阈值(分钟)',      '30',      2, '5-120',   '30',   'GEO',       'O-29：技师位置上报出现≥该分钟空档判 GPS 跳帧，运营告警弹窗+生成工单 status=92 举证（01 §4.3/§4.9 #18 原「≥30min」参数化）', 1),

  -- ---------- PAYMENT 支付 ----------
  (701, 'payment.fallback_channel',         '支付降级通道',               'NONE',   6, 'NONE/ALIPAY', 'NONE', 'PAYMENT', '主支付通道故障时的降级方案；NONE=不降级仅提示稍后重试', 1),
  (702, 'payment.channel_timeout_ms',       '支付通道调用超时(毫秒)',     '8000',   2, '1000-30000', '8000', 'PAYMENT', '支付下单/查询调微信 API 超时（含重试）', 1),

  -- ---------- COMPLAINT 投诉/售后 ----------
  (801, 'complaint.max_attachments',         '投诉最大附件数',             '9',       2, '0-20',   '9',    'COMPLAINT', '用户投诉允许上传最大图片数', 1),
  (802, 'complaint.auto_close_hours',       '售后超时自动关闭(小时)',      '168',     2, '1-720',  '168',  'COMPLAINT', '售后工单超时未操作自动关闭（7 天）；0=不自动关闭', 1),
  -- v1.13 第 50 批 O-48 补录（35 #46，value_type=2 INT，config_group=COMPLAINT；单位天，热更=1）
  (803, 'complaint.reject_appeal_decision_days', '拒单申诉裁决时限(天)',    '3',       2, '1-30',   '3',    'COMPLAINT', 'O-48：技师拒绝申诉经 IM→运营仲裁的裁决时限，超期按客服 SLA 升级（01 §4.5.3/§4.9 #28 原「3 日内裁决」参数化）；默认 3 采 01 现行阈值不臆造', 1),

  -- ---------- IM 即时通讯 ----------
  (901, 'im.phase1_scope',                   'IM一期范围',                  'STUB',   6, 'FULL/STUB', 'STUB', 'IM',       'IM 一期建设范围：STUB=建表+桩 CorpService，FULL=完整 IM 链路（08/15 引用）', 1),
  (902, 'im.session_expire_days',           'IM 会话过期天数',            '30',      2, '1-90',   '30',    'IM',        '订单履约结束后的会话保留天数（15 §3.2 对齐）', 1),

  -- ---------- RISK 风控/诚信分 ----------
  (1001,'risk.freeze_threshold_score',      '诚信分冻结阈值',              '60',      2, '0-100',  '60',    'RISK',      '商户/技师诚信分低于该阈值触发冻结（01 §5 / 33 §2.5 引用）', 1),
  (1002,'risk.max_login_failures',          '连续登录失败锁定次数',       '5',       2, '1-20',   '5',     'RISK',      '连续登录失败超该次数锁定账号 30 分钟', 1),
  -- v1.13 第 50 批 O-48 补录（35 #45，value_type=4 DECIMAL，config_group=RISK；百分数口径，经 ConfigService.getDecimal() 读取，热更=1）
  (1003,'risk.monthly_reject_rate_threshold','月拒单率阈值(百分比)',      '30.00',   4, '0.00-100.00','30.00','RISK',   'O-48：技师月拒单率（月拒单数/月派单推送数）超该百分比触发复训/降级（01 §4.5.3/§4.9 #27 原「>30%」参数化）；value_type=4 DECIMAL，默认 30.00 采 01 现行阈值不臆造', 1),

  -- ---------- EDI 合规 ----------
  (1101,'edi.license_required',              'EDI经营许可证是否必需',       'false',  3, 'true/false', 'false', 'EDI',    '是否校验 EDI 经营许可证（一期收付通二级商户直达可豁免；05/11 引用）', 1),

  -- ---------- SYSTEM 系统级 ----------
  (1201,'system.config_cache_ttl_seconds',  '配置缓存TTL(秒)',           '300',     2, '60-3600','300',   'SYSTEM',    'sys_config Redis 缓存 TTL；变更后 ≤ TTL 时间全节点可见', 1),
  -- v1.14 第 55 批 O-50 补录（35 #47-51，全 value_type=2 INT 单位天，config_group=SYSTEM；留存/归档周期参数化，经 ConfigService.getInt() 读取，热更=1；默认值全采文档明文不臆造）
  (1202,'recording.hot_retention_days',     '录音热数据保留天数',    '90',    2, '30-365',   '90',    'SYSTEM',  'O-50：call_record 录音文件 OSS Standard 热层保留天数（33 §5.8.3/41 §2.3 原「热 90 天」参数化）；超期转温层，温档须≥热档', 1),
  (1203,'recording.warm_retention_days',    '录音温数据保留天数',    '365',   2, '90-1095',  '365',   'SYSTEM',  'O-50：录音 OSS IA 温层保留天数（原「温 1 年」=365 天）；超期转归档，归档须≥温档', 1),
  (1204,'recording.archive_retention_days', '录音归档保留天数',      '1095',  2, '365-3650', '1095',  'SYSTEM',  'O-50：录音 Glacier 归档保留天数（原「归档 3 年」=1095 天，合规要求）', 1),
  (1205,'audit.hot_retention_days',         '审计日志在线保留天数',  '180',   2, '90-365',   '180',   'SYSTEM',  'O-50：audit_log 表 MySQL 在线（热）保留天数（01 §5.4/03 §6.9/19 §6.1 原「留痕 180 天」参数化；第55批裁决热档统一 90→180）；超期由月度 XXL-Job 转 OSS 温层', 1),
  (1206,'audit.warm_retention_days',        '审计日志温存储保留天数','365',   2, '180-1095', '365',   'SYSTEM',  'O-50：audit_log OSS 温层可查保留天数（33 §8.4.3 原「温 90 天-1 年」上限 1 年=365 天）；冷档 Glacier「>1 年」无明文上限不入键；温档须≥热档', 1);

-- ---------- HOMEPAGE 首页运营（第 8 批补录：结构定稿于 35 §3.13.1，关闭 45 §8.2 O-2；id 顺延 1301/1302，value_type=5 JSON） ----------
INSERT INTO `sys_config`
  (`id`, `config_key`, `config_name`, `config_value`, `value_type`, `allowed_range`, `default_value`, `config_group`, `description`, `is_hot_reload`)
VALUES
  (1301,'homepage.kingkong_slots',        '首页服务金刚区配置',
   '[{"id":1,"icon":"肩颈","badge":"🔥热","title":"肩颈推拿","subtitle":"30分钟解乏","route":"/pages/therapist/list?tag=shoulder","enabled":true},{"id":2,"icon":"全身","badge":"","title":"全身中式","subtitle":"60分钟深透","route":"/pages/therapist/list?tag=fullbody","enabled":true},{"id":3,"icon":"足疗","badge":"","title":"足疗按摩","subtitle":"45分钟足底","route":"/pages/therapist/list?tag=foot","enabled":true},{"id":4,"icon":"腰部","badge":"","title":"腰椎调理","subtitle":"45分钟护腰","route":"/pages/therapist/list?tag=waist","enabled":true},{"id":5,"icon":"特色","badge":"","title":"精油SPA","subtitle":"60分钟放松","route":"/pages/therapist/list?tag=spa","enabled":true},{"id":6,"icon":"券包","badge":"即将","title":"我的卡券","subtitle":"次卡/优惠券","route":"/pages/coupon/list","enabled":false}]',
   5, '数组≤6；必填id/icon/title/route/enabled（35 §3.13.1）', '[]', 'HOMEPAGE',
   '服务金刚区六项可配（36 §2.3）；#6 卡券位 enabled=false=M3 启用口径（37 裁决④/40 §15）；⚠ route ?tag= 筛选参数无 08 契约（缺口登记 45 §8.2 O-10，前端路由层消化，禁后端发明 tag）', 1),
  (1302,'homepage.scene_operation_slots', '首页场景运营位配置',
   '[{"id":1,"type":"solar_term","label":"🍂霜降护腰季","title":"腰椎调理45min","cta":"立即预约","route":"/pages/therapist/list?tag=waist","start_date":"2026-10-23","end_date":"2026-11-06","enabled":true},{"id":2,"type":"audience","label":"💻程序员肩颈","title":"30min速查","cta":"立即预约","route":"/pages/therapist/list?tag=shoulder","start_date":null,"end_date":null,"enabled":true}]',
   5, '数组≤3；type∈solar_term/audience/hot_event(M2)（35 §3.13.1）', '[]', 'HOMEPAGE',
   '场景运营位卡片可配（36 §2.6）；M1 两张=节气+人群；hot_event 枚举 M2 第 3 张预留，M1 种子不得出现；日期为演示值，运营改值=改业务规则', 1);

-- ---------- SAFETY 安全（O-11 补录 1401-1403；O-12 补录 1404-1405；40 §25.3 安全规则参数入册，value_type=2 INT，config_group=SAFETY） ----------
INSERT INTO `sys_config`
  (`id`, `config_key`, `config_name`, `config_value`, `value_type`, `allowed_range`, `default_value`, `config_group`, `description`, `is_hot_reload`)
VALUES
  (1401,'safety.sos_cooldown_seconds',   '一键报警冷却期(秒)',  '120', 2, '60-600',   '120', 'SAFETY',
   '报警冷却防连击（40 §25.3 / 08 §5.28 sos-alert）；冷却期内重复 sos-alert 拒绝并提示', 1),
  (1402,'safety.sos_grace_seconds',      '长按触发秒数(秒)',    '3',   2, '1-5',      '3',   'SAFETY',
   '一键报警长按触发时长——秒数归属统一 3s（对齐 01 §4.9 #33/§2.1、09、40 §25.3 示例文案；原 40 参数值 2 已 v1.7 纠偏）', 1),
  (1403,'safety.share_interval_seconds', '行程分享间隔(秒)',    '300', 2, '60-1800',  '300', 'SAFETY',
   '行程分享轨迹推送间隔（08 §5.28 share-trip）；推送默认联系人含实时位置短链', 1),
  (1404,'safety.auto_alert_radius_m',    'GPS漂移去重半径(米)', '500', 2, '100-2000', '500', 'SAFETY',
   '距离上次上报 <500m 不重复报警，抑制轨迹抖动误报（40 §25.3 / 08 §5.29 off-route-alert）；O-12 补录', 1),
  (1405,'safety.off_route_threshold_m',  '偏离路线告警阈值(米)', '2000', 2, '500-5000', '2000', 'SAFETY',
   '订单轨迹 vs 服务地址距离 > 阈值 → P1 安全工单 + WS 告警（01 §4.3/§4.9 #40 · 08 §5.29）；O-12 补录', 1);

-- ---------- USER 用户（第 61 批 O-59 补录：地址簿上限参数化，35 §3.15，value_type=2 INT，config_group=USER） ----------
INSERT INTO `sys_config`
  (`id`, `config_key`, `config_name`, `config_value`, `value_type`, `allowed_range`, `default_value`, `config_group`, `description`, `is_hot_reload`)
VALUES
  (1501,'user.address_max_count', '用户地址簿上限(条)', '10', 2, '1-50', '10', 'USER',
   'O-55：用户地址簿上限条数（07 user_address 表注「每用户上限 10 条」应用层约束、24 错误码 20023「地址簿已达上限（{max} 条）」带占位，二者参数化）；地址创建接口经 ConfigService.getInt 读取校验，超限抛 20023', 1),
  (1502,'user.footprint_retention_days', '用户浏览足迹保留天数', '30', 2, '1-365', '30', 'USER',
   'O-61：用户浏览足迹保留天数（08 §2.9 足迹「30 天 TTL」清理阈值，07 user_footprint 持久表应用层据此定时清理过期记录）；足迹上报/列表接口经 ConfigService.getInt 读取', 1);

-- ────────────────────────────────────────────────────────────
-- 12. refund_audit_rule 退款审批金额档位种子（v1.8 新增 · 05 §7 第 12 批 · close 45 §8.2 O-13）
--     区间语义（07 v1.15 §2.14.4）：min_fen 开 / max_fen 闭，末档 max_fen=NULL 无上限；
--     (0, 20000] 自动即时 / (20000, 100000] L1 2h / (100000, 499999] L2 8h / (499999, NULL) 运营主管 24h
--     → ≤¥200 自动 / ¥200<X≤¥1000 L1 / ¥1000<X<¥5000 L2 / ≥¥5000 运营主管；
--     audit_level 对齐 sys_dict refund_audit_level(0-3)；运营可热更新，退款单申请时快照 rule_id+audit_level。
-- ────────────────────────────────────────────────────────────

INSERT INTO `refund_audit_rule` (`id`, `rule_code`, `rule_name`, `min_fen`, `max_fen`, `audit_level`, `sla_hours`, `is_active`) VALUES
(1, 'RAR_200',     '≤¥200 自动审核',            0,      20000,  0, 0,  1),
(2, 'RAR_1000',    '¥200<X≤¥1000 L1 主管审核',  20000,  100000, 1, 2,  1),
(3, 'RAR_5000',    '¥1000<X<¥5000 L2 经理审核', 100000, 499999, 2, 8,  1),
(4, 'RAR_5000_UP', '≥¥5000 运营主管审核',       499999, NULL,   3, 24, 1);

-- ────────────────────────────────────────────────────────────
-- 版本历史（Changelog）
-- ────────────────────────────────────────────────────────────
-- v1.1 2026-10-26 初始版本（region/city_open/sys_dict/category/RBAC/抽佣档/业务参数）
-- v1.2 2026-10-27 B1/C2 补齐：9 类字典种子（G10/G14/工单优先级等）+ 全量权限树（CS菜单150-157 + AI反作弊195）
--             + 客服专员 role_id=4 绑定权限10条（1026-1038 · C2 收口 · 34 §C2 闭环）
-- v1.3 2026-10-27 B15 收口：notification_type 字典 6→5 类（1=售后/2=系统/3=活动/4=工单/5=退款）对齐 G14 五类 Tab 真源
--             （移除「技师相关」「财务通知」两类 · 与 07 DDL notification.type + 08 §2.9 + 30 §9.9 保持一致）
-- v1.4 2026-10-29 列集与 07 对齐刷新
-- 2026-11-04 第 6 批交叉审查修复（仅注释级审计，未增删数据行）：
--   ①§11 sys_config 头注「全量 22 项」计数勘误——本文件实际落地 **30 条种子**；参数中心 35 的全量口径为 **32 项**（= 本 30 项 + 首页运营组 2 项：homepage.kingkong_slots / homepage.scene_operation_slots，此 2 键 35 已标「待补录种子」，本文件暂未落，见 §11 尾注）；全量项数以 35 头部为准。
--   ②运行态业务表 safety_event / insurance_policy / merchant_contract **确认无表行种子**（本文件仅登记其 sys_dict 枚举字典：safety_event_type/safety_priority/insurance_type/insurance_status）——此为**有意设计**（业务事件/保单/合同为运行态数据，非初始化种子），见 §3 尾注；如后续文档声称本文件含这三表种子，属误述。
--   ③头部「依赖 07 v1.13」写死版本改为「07 版本号以其头部为准」（07 正被并行批次修订）。
-- v1.6 2026-11-04 第 8 批体系补缺（关闭 45 §8.2 O-2）：HOMEPAGE 两条种子补录（id 1301 homepage.kingkong_slots / 1302 homepage.scene_operation_slots，
--             value_type=5，JSON 结构定稿于 35 §3.13.1，逐项对齐 36 §2.3/§2.6）；sys_config 种子 30→**32 条**，与 35 全量口径对合；
--             ⚠ route ?tag= 筛选参数无 08 therapist/list 契约，登记 45 §8.2 O-10（前端路由层消化，禁后端发明 tag）。
-- v1.7 2026-11-08 O-11 闭环（安全参数补录，关闭 45 §8.2 O-11）：SAFETY 组 3 条种子（id 1401 safety.sos_cooldown_seconds=120 /
--             1402 safety.sos_grace_seconds=3 / 1403 safety.share_interval_seconds=300，value_type=2，40 §25.3 为口径来源）；
--             sys_config 种子 32→**35 条**，与 35 v1.3 全量口径对合；sos_grace_seconds 秒数归属统一 3s（40 v1.7 参数值 2→3 纠偏）。
-- v1.7 补录 2026-11-08 第 10 批（仅注释级，未增删数据行）：①头部版本号由 v1.6 补登为 v1.7（与 O-11 闭环批次对齐）；
--             ②refund_audit_level 字典上方补 O-13 注（45 §8.2 第 10 批登记：07 refund_rule 无 audit_level/金额边界列载体，
--             ¥5000 双属边界；M1 退款审批实现前须 05 裁决，禁编码期加列/硬编码）；数据行一字未动。
-- v1.8 2026-11-09 O-13 闭环（退款审批载体落地，关闭 45 §8.2 O-13）：新增 §12 `refund_audit_rule` 四行种子
--             （id 1-4：RAR_200/RAR_1000/RAR_5000/RAR_5000_UP；金额单位分，min 开/max 闭、末档 NULL 无上限；
--             ¥5000 唯一归运营主管）；refund_audit_level 字典上方 O-13 注转已闭环；表结构见 07 v1.15 §2.14.4。
-- v1.9 2026-11-09 O-12 闭环（G21 GPS 阈值入册，关闭 45 §8.2 O-12）：SAFETY 组补录 2 行
--             （id 1404 safety.auto_alert_radius_m=500 / 1405 safety.off_route_threshold_m=2000，value_type=2，
--             40 §25.3 为口径来源）；sys_config 种子 35→**37 条**，与 35 v1.4 全量口径对合。
-- 基线勘误 2026-11-10（O-35/O-36 闭环，对齐 05 第 7 批 G9 终裁）：id103 order.seconds_to_auto_complete
--             由作废的「60s 自动 confirm-start」纠正为 G9 验收超时 86400s(24h) 自动 confirm-end，
--             allowed_range 0-3600→0-259200、名称/描述同步；与 14-初始化数据.sql v1.10 同源一致。
--             本脚本 Flyway 尚未在任何环境实跑（库未初始化），无 checksum 历史负担，文件名 V1_1 维持不变；
--             #13 retry_interval 仅文档语义修订，种子值 5 不变；参数总数仍 37 条。
-- 基线勘误 2026-11-11（O-28/O-29 闭环，对齐 05 v3.27 终裁、与 14-初始化数据.sql v1.11 同源一致）：sys_config 补录 6 行
--             ORDER 组 id105-109（35 #38-42）：105 order.max_daily_reject_count=5 / 106 order.reject_ban_hours=1（O-28，01 §4.5.3 N=5/禁 1h）、
--             107 order.service_min_duration_minutes=15（服务最短时长）、108 order.arrival_timeout_minutes=60（出发→到达超时 3→9）、
--             109 order.service_max_duration_minutes=120（单次最长时限标量部分）；GEO 组 id604（35 #43）geo.gps_jump_alert_minutes=30（GPS 跳帧告警、工单 status=92）。
--             全部 value_type=2、is_hot_reload=1，默认值采 01 现行阈值不臆造；参数总数 37→43 条，与 35 v1.7 全量口径对合。
--             O-29④ 复合规则 duration×1.5 系数承载转 45 O-47 待裁（sys_config 无小数 value_type，不发明类型、补裁前禁硬编码 1.5）。
--             本脚本 Flyway 尚未在任何环境实跑（库未初始化），无 checksum 历史负担，文件名 V1_1 维持不变。
-- 基线勘误 2026-11-11（O-47 闭环，对齐 05 v3.28 终裁、与 14-初始化数据.sql v1.12 同源一致）：
--             更正第 48 批 O-47 登记取证遗漏——07 §6.2/35 §1.2 字典本注册 value_type=4 DECIMAL（ConfigService 有 getDecimal()），仅此前零使用，「无小数类型」前提不成立。
--             sys_config 补录 1 行：ORDER 组 id110（35 #44）order.service_max_duration_ratio=1.5，value_type=4（全库首个 DECIMAL）、allowed_range 1.00-3.00、is_hot_reload=1，
--             承载 01 §4.3「单次时长 ≥120min 或 duration×1.5」动态系数，与 id109 标量 OR 协同；同步更新 id109 描述（O-47 待裁注→指向 id110）。参数总数 43→44 条，与 35 v1.8 对合。
--             本脚本 Flyway 尚未在任何环境实跑（库未初始化），无 checksum 历史负担，文件名 V1_1 维持不变。
-- 基线勘误 2026-11-11（O-48 闭环，对齐 05 v3.29 终裁、与 14-初始化数据.sql v1.13 同源一致）：
--             01 §4.5.3 拒单处罚表另两个相邻硬编码参数化，用户拍板按语义域归口，sys_config 补 2 行：
--             RISK 组 id1003（35 #45）risk.monthly_reject_rate_threshold=30.00，value_type=4 DECIMAL（百分数、range 0.00-100.00），月拒单率超该值触发复训/降级（01 §4.9 #27 原 >30%）；
--             COMPLAINT 组 id803（35 #46）complaint.reject_appeal_decision_days=3，value_type=2 INT（天、range 1-30），拒单申诉 IM→运营仲裁裁决时限（01 §4.9 #28 原 3 日）。
--             参数总数 44→46 条，与 35 v1.9 对合；DECIMAL 承载沿用 O-47 已启用的 value_type=4。
--             本脚本 Flyway 尚未在任何环境实跑（库未初始化），无 checksum 历史负担，文件名 V1_1 维持不变。
-- 基线勘误 2026-11-20（第 156 批 O-98 闭环，对齐 05 v3.95 裁决、与 14-初始化数据.sql v1.17 同源一致）：
--             ①sys_permission 补注册 10 码（id 200-209 集中段）：therapist:punish / cs:sos-handle / finance:invoice / risk:l3-data /
--             risk:sensitive-word / system:feature-flag / system:notify-template / system:rate-limit / merchant:deposit / marketing:activity；
--             前 8 项为 33 §11 无已注册码的独立资源，后 2 项修正「挂错牌」（原复用 merchant:rate / marketing:seckill）。
--             ②7 个菜单 path 对齐 admin 已施工路由（menu:user→/user/list、menu:order→/order/list、menu:finance→/finance/payments、
--             menu:marketing→/coupon/list、menu:content→/review/list、menu:cs→/ticket/list、menu:system→/sys/user）。
--             权限码 60→70 条（15 菜单 + 55 按钮）；零 DDL、不发明接口/表/枚举；调研依据若依 RuoYi / Ant Design Pro 通行 RBAC 口径。
--             本脚本 Flyway 尚未在任何环境实跑（库未初始化），无 checksum 历史负担，文件名 V1_1 维持不变。

-- ────────────────────────────────────────────────────────────
-- END OF FILE
-- ============================================================
