-- V1_1__seed_base.sql splits sys_permission into invalid fragments; replay all seeds without changing executed history.
-- Duplicate keys are no-ops so this also repairs databases where V1_1 was skipped by repair.
INSERT INTO `region` (`id`, `parent_id`, `level`, `name`, `postal_code`, `is_active`) VALUES
(110000, 0, 1, '北京市', NULL, 1),
(310000, 0, 1, '上海市', NULL, 1),
(420000, 0, 1, '湖北省', NULL, 1),
(440000, 0, 1, '广东省', NULL, 1),
(510000, 0, 1, '四川省', NULL, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `region` (`id`, `parent_id`, `level`, `name`, `postal_code`, `is_active`) VALUES
(420100, 420000, 2, '武汉市', NULL, 1),
(420500, 420000, 2, '宜昌市', NULL, 1),
(420600, 420000, 2, '襄阳市', NULL, 1),
(440100, 440000, 2, '广州市', NULL, 1),
(440300, 440000, 2, '深圳市', NULL, 1),
(510100, 510000, 2, '成都市', NULL, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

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
(420116, 420100, 3, '新洲区', NULL, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `city_open` (`id`, `city_id`, `open_status`, `open_time`) VALUES
(1, 420100, 1, '2026-11-01 00:00:00'),
(2, 440100, 0, NULL),
(3, 440300, 0, NULL),
(4, 510100, 0, NULL),
(5, 420500, 0, NULL) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(1, 'merchant_type', '1', '个体商户', 1, 1),
(2, 'merchant_type', '2', '企业商户', 2, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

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
(33, 'order_status', '13', '已分账', 13, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(40, 'audit_status', '0', '待审核', 0, 1),
(41, 'audit_status', '1', '审核通过', 1, 1),
(42, 'audit_status', '2', '审核驳回', 2, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(50, 'travel_fee_type', '0', '免费', 0, 1),
(51, 'travel_fee_type', '1', '按距离计算', 1, 1),
(52, 'travel_fee_type', '2', '固定收费', 2, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(60, 'technician_level', '1', 'C1 实习技师', 1, 1),
(61, 'technician_level', '2', 'C2 初级技师', 2, 1),
(62, 'technician_level', '3', 'C3 中级技师', 3, 1),
(63, 'technician_level', '4', 'B1 高级技师', 4, 1),
(64, 'technician_level', '5', 'B2 资深技师', 5, 1),
(65, 'technician_level', '6', 'A1 专家技师', 6, 1),
(66, 'technician_level', '7', 'A2 首席技师', 7, 1),
(67, 'technician_level', '8', 'S1 品牌技师', 8, 1),
(68, 'technician_level', '9', 'S2 明星技师', 9, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(70, 'gender', '0', '未知', 0, 1),
(71, 'gender', '1', '男', 1, 1),
(72, 'gender', '2', '女', 2, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(80, 'service_scene', '1', '家庭', 1, 1),
(81, 'service_scene', '2', '酒店', 2, 1),
(82, 'service_scene', '3', '写字楼', 3, 1),
(83, 'service_scene', '4', '医院', 4, 1),
(84, 'service_scene', '5', '其他', 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(90, 'refund_reason', '1', '服务时长不足', 1, 1),
(91, 'refund_reason', '2', '技师未按约定时间到达', 2, 1),
(92, 'refund_reason', '3', '技师服务态度差', 3, 1),
(93, 'refund_reason', '4', '服务效果不满意', 4, 1),
(94, 'refund_reason', '5', '技师推销/过度营销', 5, 1),
(95, 'refund_reason', '6', '技师多收费', 6, 1),
(96, 'refund_reason', '7', '技师人身/财产安全隐患', 7, 1),
(97, 'refund_reason', '8', '更换技师', 8, 1),
(98, 'refund_reason', '9', '其他（文字说明）', 9, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(100, 'ticket_type', '1', '投诉工单', 1, 1),
(101, 'ticket_type', '2', '退款工单', 2, 1),
(102, 'ticket_type', '3', '紧急工单（安全/报警关联）', 3, 1),
(103, 'ticket_type', '4', '咨询工单', 4, 1),
(104, 'ticket_type', '5', '建议工单', 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(110, 'ticket_priority', '0', 'P0 紧急（安全/人身）', 0, 1),
(111, 'ticket_priority', '1', 'P1 严重（资金/合规）', 1, 1),
(112, 'ticket_priority', '2', 'P2 一般（服务争议）', 2, 1),
(113, 'ticket_priority', '3', 'P3 轻微（咨询建议）', 3, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(120, 'notification_type', '1', '售后通知（投诉/退款/工单/评价）', 1, 1),
(121, 'notification_type', '2', '系统通知（版本/维护/公告）', 2, 1),
(122, 'notification_type', '3', '活动通知（营销/优惠/套餐）', 3, 1),
(123, 'notification_type', '4', '工单通知（投诉/咨询/建议）', 4, 1),
(124, 'notification_type', '5', '退款通知（退款进度/到账/拒绝）', 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(130, 'content_type', '1', '图文资讯', 1, 1),
(131, 'content_type', '2', '短视频', 2, 1),
(132, 'content_type', '3', '技师服务案例', 3, 1),
(133, 'content_type', '4', '营销活动公告', 4, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(140, 'order_source', '1', '小程序', 1, 1),
(141, 'order_source', '2', 'H5 公众号', 2, 1),
(142, 'order_source', '3', 'App', 3, 1),
(143, 'order_source', '4', '运营后台人工创建', 4, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(150, 'safety_event_type', '0', 'SOS一键报警', 0, 1),
(151, 'safety_event_type', '1', 'GPS跳帧≥30min', 1, 1),
(152, 'safety_event_type', '2', 'GPS偏离>2000m', 2, 1),
(153, 'safety_event_type', '3', '到达超60min', 3, 1),
(154, 'safety_event_type', '4', '用户投诉安全', 4, 1),
(155, 'safety_event_type', '5', '技师异常上报', 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(156, 'safety_priority', '0', 'P0 紧急', 0, 1),
(157, 'safety_priority', '1', 'P1 高度', 1, 1),
(158, 'safety_priority', '2', 'P2 一般', 2, 1),
(159, 'safety_priority', '3', 'P3 低', 3, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(160, 'insurance_type', 'SERVICE_LIABILITY', '服务责任险', 0, 1),
(161, 'insurance_type', 'ACCIDENT', '意外伤害险', 1, 1),
(162, 'insurance_type', 'PROPERTY', '财产损失险', 2, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(163, 'insurance_status', '0', '核保中', 0, 1),
(164, 'insurance_status', '1', '生效', 1, 1),
(165, 'insurance_status', '2', '到期', 2, 1),
(166, 'insurance_status', '3', '理赔中', 3, 1),
(167, 'insurance_status', '4', '已赔付', 4, 1),
(168, 'insurance_status', '5', '拒赔', 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_dict` (`id`, `dict_type`, `dict_code`, `dict_value`, `sort_order`, `is_active`) VALUES
(169, 'refund_audit_level', '0', '自动审核', 0, 1),
(170, 'refund_audit_level', '1', 'L1 主管审核', 1, 1),
(171, 'refund_audit_level', '2', 'L2 经理审核', 2, 1),
(172, 'refund_audit_level', '3', '运营主管审核', 3, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `category` (`id`, `parent_id`, `name`, `icon`, `sort_order`, `is_active`) VALUES
(1, 0, '中式推拿', 'icon-zhong.png', 1, 1),
(2, 0, '泰式SPA', 'icon-thai.png', 2, 1),
(3, 0, '足疗', 'icon-foot.png', 3, 1),
(4, 0, '运动康复', 'icon-sport.png', 4, 1),
(5, 0, '产后调理', 'icon-post.png', 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_user` (`id`, `username`, `password_hash`, `real_name`, `mobile`, `email`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '超级管理员', '13800000000', 'admin@itxinfei-onsite.com', 1),
(2, 'operation', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '运营主管', '13800000001', 'ops@itxinfei-onsite.com', 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `is_system`) VALUES
(1, 'SUPER_ADMIN', '超级管理员', 1),
(2, 'OPERATION', '运营管理员', 1),
(3, 'FINANCE', '财务审核', 1),
(4, 'CS', '客服专员', 1),
(5, 'RISK', '风控专员', 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_permission` (`id`, `parent_id`, `perm_code`, `perm_name`, `path`, `method`, `type`, `sort_order`, `is_active`) VALUES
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
(20, 2, 'user:list', '用户列表查询', NULL, NULL, 2, 1, 1),
(21, 2, 'user:detail', '用户详情', NULL, NULL, 2, 2, 1),
(22, 2, 'user:freeze', '用户冻结', NULL, NULL, 2, 3, 1),
(30, 3, 'merchant:list', '商户列表', NULL, NULL, 2, 1, 1),
(31, 3, 'merchant:audit', '商户审核', NULL, NULL, 2, 2, 1),
(32, 3, 'merchant:freeze', '商户冻结', NULL, NULL, 2, 3, 1),
(33, 3, 'merchant:rate', '抽佣比例调整', NULL, NULL, 2, 4, 1),
(40, 4, 'therapist:list', '技师列表', NULL, NULL, 2, 1, 1),
(41, 4, 'therapist:audit', '技师审核', NULL, NULL, 2, 2, 1),
(42, 4, 'therapist:level', '技师等级', NULL, NULL, 2, 3, 1),
(50, 5, 'order:list', '订单列表', NULL, NULL, 2, 1, 1),
(51, 5, 'order:dispatch', '订单调度', NULL, NULL, 2, 2, 1),
(52, 5, 'order:force-cancel', '订单强制取消', NULL, NULL, 2, 3, 1),
(60, 6, 'finance:split', '分账管理', NULL, NULL, 2, 1, 1),
(61, 6, 'finance:tier-rule', '佣金档管理', NULL, NULL, 2, 2, 1),
(62, 6, 'finance:reconcile', '对账', NULL, NULL, 2, 3, 1),
(70, 7, 'marketing:coupon', '优惠券管理', NULL, NULL, 2, 1, 1),
(71, 7, 'marketing:seckill', '秒杀活动', NULL, NULL, 2, 2, 1),
(80, 10, 'risk:rule', '风险规则', NULL, NULL, 2, 1, 1),
(81, 10, 'risk:abnormal', '异常订单', NULL, NULL, 2, 2, 1),
(90, 11, 'system:role', '角色管理', NULL, NULL, 2, 1, 1),
(91, 11, 'system:user', '用户管理（后台）', NULL, NULL, 2, 2, 1),
(92, 11, 'system:dict', '字典管理', NULL, NULL, 2, 3, 1),
(93, 11, 'system:audit-log', '审计日志', NULL, NULL, 2, 4, 1),
(94, 11, 'system:city', '城市开通', NULL, NULL, 2, 5, 1),

(150, 0, 'menu:cs', '客服中心', '/ticket/list', NULL, 1, 12, 1),
(151, 150, 'cs:ticket', '工单中心', '/cs/ticket', NULL, 2, 1, 1),
(152, 150, 'cs:agent', '客服坐席', '/cs/agent', NULL, 2, 2, 1),
(153, 150, 'cs:ivr', 'IVR配置', '/cs/ivr-editor', NULL, 2, 3, 1),
(154, 150, 'cs:call-search', '录音检索', '/cs/call-search', NULL, 2, 4, 1),
(155, 150, 'cs:quality', 'AI质检', '/cs/quality', NULL, 2, 5, 1),
(156, 150, 'cs:dashboard', '实时大屏', '/cs/dashboard', NULL, 2, 6, 1),
(157, 150, 'cs:outbound', '外呼管理', '/cs/outbound', NULL, 2, 7, 1),

(160, 0, 'menu:training', '培训管理', '/training', NULL, 1, 13, 1),
(161, 160, 'training:course', '课程管理', '/training/course', NULL, 2, 1, 1),
(162, 160, 'training:exam', '考试管理', '/training/exam', NULL, 2, 2, 1),
(163, 160, 'training:progress', '学员进度', '/training/progress', NULL, 2, 3, 1),

(170, 0, 'menu:insurance', '保险管理', '/insurance', NULL, 1, 14, 1),
(171, 170, 'insurance:policy', '保单管理', '/insurance/policy', NULL, 2, 1, 1),
(172, 170, 'insurance:claim', '理赔管理', '/insurance/claim', NULL, 2, 2, 1),

(175, 0, 'menu:outbound', '回访任务', '/outbound', NULL, 1, 15, 1),
(176, 175, 'outbound:task', '任务管理', '/outbound/task', NULL, 2, 1, 1),
(177, 175, 'outbound:audience', '人群圈选', '/outbound/audience', NULL, 2, 2, 1),

(180, 7, 'marketing:banner', 'Banner管理', NULL, NULL, 2, 3, 1),
(181, 7, 'marketing:report', '自定义报表', NULL, NULL, 2, 4, 1),

(185, 9, 'content:audit', '评价审核', NULL, NULL, 2, 1, 1),
(186, 9, 'content:review', '内容审核', NULL, NULL, 2, 2, 1),

(190, 4, 'therapist:qualifying-expire', '资质到期预警', NULL, NULL, 2, 4, 1),

(195, 10, 'risk:cheat-detection', 'AI反作弊', NULL, NULL, 2, 3, 1),

(200, 4, 'therapist:punish', '处罚执行', NULL, NULL, 2, 5, 1),
(201, 150, 'cs:sos-handle', '一键报警处置', NULL, NULL, 2, 8, 1),
(202, 6, 'finance:invoice', '发票管理', NULL, NULL, 2, 4, 1),
(203, 10, 'risk:l3-data', 'L3+ 数据访问', NULL, NULL, 2, 4, 1),
(204, 10, 'risk:sensitive-word', '敏感词库', NULL, NULL, 2, 5, 1),
(205, 11, 'system:feature-flag', 'Feature Flag', NULL, NULL, 2, 6, 1),
(206, 11, 'system:notify-template', '通知模板', NULL, NULL, 2, 7, 1),
(207, 11, 'system:rate-limit', '接口限流', NULL, NULL, 2, 8, 1),
(208, 3, 'merchant:deposit', '保证金管理', NULL, NULL, 2, 5, 1),
(209, 7, 'marketing:activity', '活动管理', NULL, NULL, 2, 5, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`) VALUES
(1, 1, 1),
(2, 2, 2) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`)
SELECT `id`, 1, `id` FROM `sys_permission` ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`) VALUES
(1001, 2, 1), (1002, 2, 2), (1003, 2, 20), (1004, 2, 21), (1005, 2, 22),
(1006, 2, 3), (1007, 2, 30), (1008, 2, 31), (1009, 2, 32),
(1010, 2, 4), (1011, 2, 40), (1012, 2, 41), (1013, 2, 42),
(1014, 2, 5), (1015, 2, 50), (1016, 2, 51), (1017, 2, 52),
(1018, 2, 10), (1019, 2, 80), (1020, 2, 81),
(1021, 2, 11), (1022, 2, 90), (1023, 2, 91), (1024, 2, 92), (1025, 2, 93) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_role_permission` (`id`, `role_id`, `permission_id`) VALUES
(1026, 4, 150), (1027, 4, 151), (1028, 4, 152), (1029, 4, 153), (1030, 4, 154),
(1031, 4, 155), (1032, 4, 156), (1033, 4, 157),
(1034, 4, 90), (1035, 4, 1), (1036, 4, 3), (1037, 4, 4), (1038, 4, 5) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `commission_tier_rule` (`id`, `scope_type`, `merchant_id`, `tier_min_gmv`, `tier_max_gmv`, `platform_rate`, `stat_period`, `status`) VALUES
(1, 1, NULL, 0,      650000, 50.00, 1, 1),
(2, 1, NULL, 650000, 950000, 45.00, 1, 1),
(3, 1, NULL, 950000, NULL,   40.00, 1, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_config`
  (`id`, `config_key`, `config_name`, `config_value`, `value_type`, `allowed_range`, `default_value`, `config_group`, `description`, `is_hot_reload`)
VALUES
  (101, 'order.pay_timeout_minutes',          '待支付取消超时(分钟)',      '15',     2, '5-60',    '15',   'ORDER',     '待支付(0)超时自动取消→12；运营可按城市/活动调整（如大促期间放宽至 30）', 1),
  (102, 'order.auto_cancel_coupon_id',       '超时取消补偿券ID',          '2',       2, '≥1',      '2',    'ORDER',     '自动取消后发放的赠券ID（01 §4.4：¥20 赠券）；0=不发', 1),
  (103, 'order.seconds_to_auto_complete',    '用户验收确认(G9)超时自动通过(秒)','86400',  2, '0-259200','86400','ORDER',    '进入待用户确认态(6/6a)后 N 秒未操作，系统自动 confirm-end 默认通过（6a→7、confirm_status→3）；默认 86400=24h（05 第7批终裁，旧 60s 自动 confirm-start 提案已作废）；0=不自动、需用户手动 confirm-end', 1),
  (104, 'order.dispatch_timeout_minutes',    '派单超时自动取消(分钟)',    '10',      2, '1-30',    '10',   'ORDER',     '派单(2)超时未接单自动取消→10(退款中)+¥20 赠券补偿', 1),
  (105, 'order.max_daily_reject_count',           '技师日拒单上限(次)',        '5',    2, '1-20',    '5',    'ORDER',     'O-28：技师单日拒单达该次数触发禁接（01 §4.5.3/§4.9 #26 原 N=5 参数化）；禁接时长见 id106', 1),
  (106, 'order.reject_ban_hours',                 '拒单超限禁接时长(小时)',    '1',    2, '1-24',    '1',    'ORDER',     'O-28：触达 id105 日拒单上限后禁止接单的小时数（01 §4.5.3 原「禁 1h」参数化）', 1),
  (107, 'order.service_min_duration_minutes',     '单次服务最短时长(分钟)',    '15',   2, '5-120',   '15',   'ORDER',     'O-29：单次服务实际时长低于该值标记异常·运营核查（01 §4.3/§4.9 #16 原 15min 参数化）', 1),
  (108, 'order.arrival_timeout_minutes',          '出发到到达超时(分钟)',      '60',   2, '10-240',  '60',   'ORDER',     'O-29：技师出发(status3)后超过该分钟未到达，自动进售后 status 3→9（01 §4.3/§4.9 #17 原 60min 参数化）', 1),
  (109, 'order.service_max_duration_minutes',     '单次服务最长时限标量(分钟)', '120',  2, '30-480',  '120',  'ORDER',     'O-29：单次服务最长时限的绝对标量上限，超限暂停分派+告警（01 §4.3/§4.9 #19 原 120min 参数化）；复合规则另受 duration×1.5 动态系数约束（OR 关系），系数见 id110 order.service_max_duration_ratio（O-47 已于 v1.12 关闭、value_type=4 DECIMAL）', 1),
  (110, 'order.service_max_duration_ratio',       '单次服务最长时限动态系数',   '1.5',  4, '1.00-3.00','1.5', 'ORDER',     'O-47：实际服务时长 ≥ 下单 service.duration × 该系数即触发运营核查，与 id109 标量上限构成 OR 复合规则（01 §4.3/§4.9 #19 原 duration×1.5 参数化）；全库首个 value_type=4 DECIMAL，经 ConfigService.getDecimal() 读取，默认 1.5 采 01 现行阈值不臆造', 1),

  (201, 'refund.coupon_return_policy',       '退款后优惠券策略',          'RETURN',  6, 'RETURN/EXPIRE', 'RETURN', 'REFUND', '退款发起后券如何处理；RETURN=退回用户券包，EXPIRE=随订单作废', 1),
  (202, 'refund.evidence_timeout_hours',     '退款举证超时(小时)',         '48',      2, '1-168',   '48',   'REFUND',    '退款/售后投诉举证阶段，超时未举证自动推进（0=不自动推进，走 complaint.auto_advance_enabled）', 1),
  (203, 'refund.auto_advance_enabled',       '售后举证超时自动推进',      'false',   3, 'true/false', 'false', 'REFUND', '举证超时后是否自动推进到下一阶段（投诉提交→客服受理→运营裁决→执行/关闭）', 1),

  (301, 'evaluation.default_rating',         '超时默认评价星级',          '5',       2, '1-5',     '5',    'EVALUATION','用户超时未评价时的默认星级（01 §4.4：平台默认 5 星）', 1),
  (302, 'evaluation.default_text',           '超时默认评价文案',          '系统默认好评', 1, '≤200字', '系统默认好评', 'EVALUATION','默认评价显示文案；空=不显示', 1),
  (303, 'evaluation.timeout_hours',          '评价超时时长(小时)',         '48',      2, '1-168',   '48',   'EVALUATION','评价窗口超时小时数（25 §2.1：自服务完成/status=7 起 48h）', 1),
  (304, 'evaluation.min_length_for_text',    '有文字评价最短字符',         '5',       2, '0-500',   '5',    'EVALUATION','有文字评价最少字符数（0=不允许空文案）', 1),

  (401, 'settlement.retry_max',              '分账最大重试次数',          '3',       2, '1-10',    '3',    'SETTLEMENT','分账通道失败后最大重试次数；超过后→P1 告警 + 进人工 MANUAL 队列', 1),
  (402, 'settlement.retry_interval_minutes', '分账重试间隔(分钟)',         '5',       2, '1-60',    '5',    'SETTLEMENT','分账重试间隔（指数退避基数：2^n × interval）', 1),
  (403, 'commission.travel_fee_exempt',     '出行费不计佣金基数',        'true',    3, 'true/false', 'true', 'SETTLEMENT','出行费是否计入佣金基数与 GMV 阶梯统计（05 §1.3/03 §7.2.1：true=不计，100% 归技师）', 1),
  (404, 'commission.settlement_hours_after_complete', '完成后 T+N 小时分账', '24',     2, '1-168',   '24',   'SETTLEMENT','用户确认服务完成/默认评价后触发分账的延迟小时数', 1),

  (501, 'dispatch.retry_count',              '派单重试次数(改派前)',      '3',       2, '1-10',    '3',    'DISPATCH',  '当前技师拒单后的重试次数；超过后走超时取消', 1),
  (502, 'dispatch.radius_km',                '派单召回半径(km)',           '5',       2, '1-50',    '5',    'DISPATCH',  '派单召回技师最大半径；覆盖 30/31 角色手册 §召回策略', 1),

  (601, 'geo.arrival_radius_meters',        '到达围栏半径(米)',           '300',     2, '50-1000', '300',  'GEO',       '技师 GPS 打卡与订单地址距离 ≤ 该值才认定「已到达」(0=关闭围栏)', 1),
  (602, 'geo.therapist_heartbeat_interval',  '技师心跳上报间隔(秒)',       '30',      2, '10-120',  '30',   'GEO',       '技师端心跳上报 Redis GEOADD 间隔（影响实时位置精度 vs 流量）', 1),
  (603, 'geo.therapist_heartbeat_ttl',      '技师心跳 TTL(秒)',           '90',      2, '60-300',  '90',   'GEO',       '技师心跳过期时长；TTL 内无上报=离线（10 §5.4 对齐）', 1),
  (604, 'geo.gps_jump_alert_minutes',       'GPS跳帧告警阈值(分钟)',      '30',      2, '5-120',   '30',   'GEO',       'O-29：技师位置上报出现≥该分钟空档判 GPS 跳帧，运营告警弹窗+生成工单 status=92 举证（01 §4.3/§4.9 #18 原「≥30min」参数化）', 1),

  (701, 'payment.fallback_channel',         '支付降级通道',               'NONE',   6, 'NONE/ALIPAY', 'NONE', 'PAYMENT', '主支付通道故障时的降级方案；NONE=不降级仅提示稍后重试', 1),
  (702, 'payment.channel_timeout_ms',       '支付通道调用超时(毫秒)',     '8000',   2, '1000-30000', '8000', 'PAYMENT', '支付下单/查询调微信 API 超时（含重试）', 1),

  (801, 'complaint.max_attachments',         '投诉最大附件数',             '9',       2, '0-20',   '9',    'COMPLAINT', '用户投诉允许上传最大图片数', 1),
  (802, 'complaint.auto_close_hours',       '售后超时自动关闭(小时)',      '168',     2, '1-720',  '168',  'COMPLAINT', '售后工单超时未操作自动关闭（7 天）；0=不自动关闭', 1),
  (803, 'complaint.reject_appeal_decision_days', '拒单申诉裁决时限(天)',    '3',       2, '1-30',   '3',    'COMPLAINT', 'O-48：技师拒绝申诉经 IM→运营仲裁的裁决时限，超期按客服 SLA 升级（01 §4.5.3/§4.9 #28 原「3 日内裁决」参数化）；默认 3 采 01 现行阈值不臆造', 1),

  (901, 'im.phase1_scope',                   'IM一期范围',                  'STUB',   6, 'FULL/STUB', 'STUB', 'IM',       'IM 一期建设范围：STUB=建表+桩 CorpService，FULL=完整 IM 链路（08/15 引用）', 1),
  (902, 'im.session_expire_days',           'IM 会话过期天数',            '30',      2, '1-90',   '30',    'IM',        '订单履约结束后的会话保留天数（15 §3.2 对齐）', 1),

  (1001,'risk.freeze_threshold_score',      '诚信分冻结阈值',              '60',      2, '0-100',  '60',    'RISK',      '商户/技师诚信分低于该阈值触发冻结（01 §5 / 33 §2.5 引用）', 1),
  (1002,'risk.max_login_failures',          '连续登录失败锁定次数',       '5',       2, '1-20',   '5',     'RISK',      '连续登录失败超该次数锁定账号 30 分钟', 1),
  (1003,'risk.monthly_reject_rate_threshold','月拒单率阈值(百分比)',      '30.00',   4, '0.00-100.00','30.00','RISK',   'O-48：技师月拒单率（月拒单数/月派单推送数）超该百分比触发复训/降级（01 §4.5.3/§4.9 #27 原「>30%」参数化）；value_type=4 DECIMAL，默认 30.00 采 01 现行阈值不臆造', 1),

  (1101,'edi.license_required',              'EDI经营许可证是否必需',       'false',  3, 'true/false', 'false', 'EDI',    '是否校验 EDI 经营许可证（一期收付通二级商户直达可豁免；05/11 引用）', 1),

  (1201,'system.config_cache_ttl_seconds',  '配置缓存TTL(秒)',           '300',     2, '60-3600','300',   'SYSTEM',    'sys_config Redis 缓存 TTL；变更后 ≤ TTL 时间全节点可见', 1),
  (1202,'recording.hot_retention_days',     '录音热数据保留天数',    '90',    2, '30-365',   '90',    'SYSTEM',  'O-50：call_record 录音文件 OSS Standard 热层保留天数（33 §5.8.3/41 §2.3 原「热 90 天」参数化）；超期转温层，温档须≥热档', 1),
  (1203,'recording.warm_retention_days',    '录音温数据保留天数',    '365',   2, '90-1095',  '365',   'SYSTEM',  'O-50：录音 OSS IA 温层保留天数（原「温 1 年」=365 天）；超期转归档，归档须≥温档', 1),
  (1204,'recording.archive_retention_days', '录音归档保留天数',      '1095',  2, '365-3650', '1095',  'SYSTEM',  'O-50：录音 Glacier 归档保留天数（原「归档 3 年」=1095 天，合规要求）', 1),
  (1205,'audit.hot_retention_days',         '审计日志在线保留天数',  '180',   2, '90-365',   '180',   'SYSTEM',  'O-50：audit_log 表 MySQL 在线（热）保留天数（01 §5.4/03 §6.9/19 §6.1 原「留痕 180 天」参数化；第55批裁决热档统一 90→180）；超期由月度 XXL-Job 转 OSS 温层', 1),
  (1206,'audit.warm_retention_days',        '审计日志温存储保留天数','365',   2, '180-1095', '365',   'SYSTEM',  'O-50：audit_log OSS 温层可查保留天数（33 §8.4.3 原「温 90 天-1 年」上限 1 年=365 天）；冷档 Glacier「>1 年」无明文上限不入键；温档须≥热档', 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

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
   '场景运营位卡片可配（36 §2.6）；M1 两张=节气+人群；hot_event 枚举 M2 第 3 张预留，M1 种子不得出现；日期为演示值，运营改值=改业务规则', 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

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
   '订单轨迹 vs 服务地址距离 > 阈值 → P1 安全工单 + WS 告警（01 §4.3/§4.9 #40 · 08 §5.29）；O-12 补录', 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `sys_config`
  (`id`, `config_key`, `config_name`, `config_value`, `value_type`, `allowed_range`, `default_value`, `config_group`, `description`, `is_hot_reload`)
VALUES
  (1501,'user.address_max_count', '用户地址簿上限(条)', '10', 2, '1-50', '10', 'USER',
   'O-55：用户地址簿上限条数（07 user_address 表注「每用户上限 10 条」应用层约束、24 错误码 20023「地址簿已达上限（{max} 条）」带占位，二者参数化）；地址创建接口经 ConfigService.getInt 读取校验，超限抛 20023', 1),
  (1502,'user.footprint_retention_days', '用户浏览足迹保留天数', '30', 2, '1-365', '30', 'USER',
   'O-61：用户浏览足迹保留天数（08 §2.9 足迹「30 天 TTL」清理阈值，07 user_footprint 持久表应用层据此定时清理过期记录）；足迹上报/列表接口经 ConfigService.getInt 读取', 1) ON DUPLICATE KEY UPDATE id=VALUES(id);

INSERT INTO `refund_audit_rule` (`id`, `rule_code`, `rule_name`, `min_fen`, `max_fen`, `audit_level`, `sla_hours`, `is_active`) VALUES
(1, 'RAR_200',     '≤¥200 自动审核',            0,      20000,  0, 0,  1),
(2, 'RAR_1000',    '¥200<X≤¥1000 L1 主管审核',  20000,  100000, 1, 2,  1),
(3, 'RAR_5000',    '¥1000<X<¥5000 L2 经理审核', 100000, 499999, 2, 8,  1),
(4, 'RAR_5000_UP', '≥¥5000 运营主管审核',       499999, NULL,   3, 24, 1) ON DUPLICATE KEY UPDATE id=VALUES(id);
