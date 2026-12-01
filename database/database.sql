-- ============================================
-- NexSphere 智慧空间综合运营平台 - 数据库全量结构定义
-- 文档版本: V-1.5-DB
-- 最后更新: 2026-06-08
-- 维护规范（强制）:
--   1. 每次涉及后端数据库变更时，必须先检查表结构与字段是否满足实体需求
--   2. 变更表结构时，必须同步修改本文件，并给出 ALTER TABLE 操作脚本
--   3. 每次变更脚本前必须标注更新日期和版本号，格式如下：
--      -- ============================================
--      -- V-x.x 数据库变更脚本（YYYY-MM-DD）
--      -- 说明: 本次变更的具体内容
--      -- ============================================
--   4. 每个表必须有表名注释和字段注释
--   5. 关联表字段必须注明关联关系（外键逻辑关联）
--   6. 禁止直接修改已部署环境的表结构而不记录变更历史
--   7. ALTER TABLE 增量脚本禁止使用 `IF NOT EXISTS`（MySQL 不支持此语法）
-- 支持数据库: MySQL 8.0 / 金仓 KingbaseES / 达梦 DM
-- 字符集: utf8mb4（MySQL）/ UTF8（国产库）
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `nexsphere`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `nexsphere`;

-- ============================================
-- 1. 会员模块
-- ============================================

-- 会员表
DROP TABLE IF EXISTS `sp_member`;
-- 说明: 存储会员基础信息、账户余额、积分及关联的微信OpenID
CREATE TABLE IF NOT EXISTS `sp_member` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成，全局唯一）',
    `member_no` VARCHAR(32) NOT NULL COMMENT '会员编号（业务唯一标识，对外展示）',
    `name` VARCHAR(64) DEFAULT NULL COMMENT '会员姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（登录账号，全表唯一）',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL（存储OSS或本地路径）',
    `birthday` DATE DEFAULT NULL COMMENT '生日',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女',
    `balance` DECIMAL(10,2) DEFAULT '0.00' COMMENT '当前余额（单位:元，禁止内存计算后更新）',
    `total_recharge` DECIMAL(10,2) DEFAULT '0.00' COMMENT '累计充值金额（单位:元）',
    `total_consume` DECIMAL(10,2) DEFAULT '0.00' COMMENT '累计消费金额（单位:元）',
    `points` INT DEFAULT 0 COMMENT '当前积分',
    `level` TINYINT DEFAULT 1 COMMENT '会员等级: 1-普通会员, 2-银卡会员, 3-金卡会员',
    `status` TINYINT DEFAULT 1 COMMENT '账号状态: 0-注销, 1-在用',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `wx_open_id` VARCHAR(64) DEFAULT NULL COMMENT '微信OpenID（小程序/公众号用户标识）',
    `wx_union_id` VARCHAR(64) DEFAULT NULL COMMENT '微信UnionID（跨应用统一标识）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_no` (`member_no`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_wx_open_id` (`wx_open_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 会员交易流水表
DROP TABLE IF EXISTS `sp_member_transaction`;
-- 说明: 记录会员每一笔余额变动（充值、消费、退款、赠送），形成完整审计链条
-- 关联关系:
--   - member_id 关联 sp_member.id（逻辑外键）
--   - order_no  关联 sp_order.order_no（逻辑外键，可为空）
--   - create_user/update_user 关联 sp_staff.id（逻辑外键）
CREATE TABLE IF NOT EXISTS `sp_member_transaction` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `member_id` BIGINT NOT NULL COMMENT '会员ID（关联sp_member.id，逻辑外键）',
    `type` TINYINT NOT NULL COMMENT '交易类型: 1-充值, 2-消费, 3-退款, 4-赠送',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '变动金额（单位:元，正数增加/负数减少）',
    `balance_before` DECIMAL(10,2) NOT NULL COMMENT '变动前余额（单位:元）',
    `balance_after` DECIMAL(10,2) NOT NULL COMMENT '变动后余额（单位:元）',
    `order_no` VARCHAR(64) DEFAULT NULL COMMENT '关联订单号（关联sp_order.order_no，可为空）',
    `pay_channel` VARCHAR(32) DEFAULT NULL COMMENT '支付渠道: WECHAT/ALIPAY/CASH/BALANCE',
    `points_change` INT DEFAULT 0 COMMENT '积分变动（正数增加/负数减少）',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '交易备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员交易流水表';

-- ============================================
-- 2. 支付模块
-- ============================================

-- 支付订单表
DROP TABLE IF EXISTS `sp_payment_order`;
-- 说明: 存储每一笔支付请求的订单信息，支持多渠道、多业务场景
-- 关联关系:
--   - biz_order_no 关联 sp_order.order_no（逻辑外键，业务订单号）
CREATE TABLE IF NOT EXISTS `sp_payment_order` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `order_no` VARCHAR(64) NOT NULL COMMENT '支付订单号（本系统生成，全局唯一）',
    `biz_order_no` VARCHAR(64) NOT NULL COMMENT '业务订单号（关联sp_order.order_no，逻辑外键）',
    `pay_channel` VARCHAR(32) NOT NULL COMMENT '支付渠道: WECHAT/ALIPAY/CASH',
    `pay_type` VARCHAR(32) DEFAULT NULL COMMENT '支付方式细分: JSAPI/NATIVE/APP/FACE',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额（单位:元）',
    `actual_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '实付金额（单位:元，优惠后）',
    `status` TINYINT DEFAULT 0 COMMENT '支付状态: 0-待支付, 1-已支付, 2-已关闭, 3-已退款',
    `third_trade_no` VARCHAR(128) DEFAULT NULL COMMENT '第三方流水号（微信/支付宝返回）',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付完成时间',
    `payer_id` VARCHAR(64) DEFAULT NULL COMMENT '付款人ID（微信openid/支付宝buyer_id）',
    `idempotent_key` VARCHAR(64) DEFAULT NULL COMMENT '幂等键（防止重复支付）',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_biz_order` (`biz_order_no`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付订单表';

-- 支付渠道配置表
DROP TABLE IF EXISTS `sp_pay_channel_config`;
-- 说明: 存储各支付渠道（微信、支付宝等）的API配置参数
CREATE TABLE IF NOT EXISTS `sp_pay_channel_config` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `channel_code` VARCHAR(32) NOT NULL COMMENT '渠道编码（唯一标识，如wechat/alipay）',
    `channel_name` VARCHAR(64) NOT NULL COMMENT '渠道名称（展示用）',
    `app_id` VARCHAR(128) DEFAULT NULL COMMENT '应用ID（微信AppID/支付宝AppID）',
    `merchant_id` VARCHAR(128) DEFAULT NULL COMMENT '商户号',
    `private_key` TEXT DEFAULT NULL COMMENT '私钥（敏感信息，建议加密存储）',
    `public_key` TEXT DEFAULT NULL COMMENT '公钥/证书',
    `api_url` VARCHAR(255) DEFAULT NULL COMMENT 'API网关地址',
    `notify_url` VARCHAR(255) DEFAULT NULL COMMENT '异步通知回调地址',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_channel_code` (`channel_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付渠道配置表';

-- ============================================
-- 3. 商品模块
-- ============================================

-- 商品表
DROP TABLE IF EXISTS `sp_product`;
-- 说明: 存储商品基础信息、售价、库存、状态
-- 关联关系:
--   - category_id 预留关联商品分类表（待扩展）
--   - create_user/update_user 关联 sp_staff.id（逻辑外键）
CREATE TABLE IF NOT EXISTS `sp_product` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `product_no` VARCHAR(32) NOT NULL COMMENT '商品编号（业务唯一标识）',
    `name` VARCHAR(128) NOT NULL COMMENT '商品名称',
    `category_id` BIGINT NOT NULL COMMENT '分类ID（预留，关联商品分类表）',
    `price` DECIMAL(10,2) NOT NULL COMMENT '售价（单位:元）',
    `cost_price` DECIMAL(10,2) DEFAULT '0.00' COMMENT '成本价（单位:元）',
    `stock` INT DEFAULT 0 COMMENT '当前库存数量',
    `unit` VARCHAR(16) DEFAULT '件' COMMENT '计量单位',
    `barcode` VARCHAR(64) DEFAULT NULL COMMENT '条形码（用于扫码枪识别）',
    `main_image` VARCHAR(255) DEFAULT NULL COMMENT '主图URL',
    `status` TINYINT DEFAULT 1 COMMENT '上架状态: 0-下架, 1-上架',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_no` (`product_no`),
    KEY `idx_category` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ============================================
-- 4. 订单模块
-- ============================================

-- 订单表
DROP TABLE IF EXISTS `sp_order`;
-- 说明: 存储各类业务订单（商品零售、房间计时、团购核销）
-- 关联关系:
--   - member_id 关联 sp_member.id（逻辑外键，可为空表示非会员订单）
--   - room_id   关联 sp_room.id（逻辑外键，仅房间计时订单使用）
--   - create_user 关联 sp_staff.id（逻辑外键）
CREATE TABLE IF NOT EXISTS `sp_order` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（本系统生成，全局唯一）',
    `order_type` TINYINT NOT NULL COMMENT '订单类型: 1-商品零售, 2-房间计时, 3-团购核销',
    `member_id` BIGINT DEFAULT NULL COMMENT '会员ID（关联sp_member.id，非会员订单可为空）',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额（单位:元）',
    `discount_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '优惠金额（单位:元）',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '应付金额（单位:元）',
    `pay_status` TINYINT DEFAULT 0 COMMENT '支付状态: 0-未支付, 1-已支付, 2-已退款',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付完成时间',
    `status` TINYINT DEFAULT 0 COMMENT '订单状态: 0-待处理, 1-处理中, 2-已完成, 3-已取消',
    `source` VARCHAR(32) DEFAULT 'POS' COMMENT '订单来源: POS收银台/MP小程序/WEB网页',
    `room_id` BIGINT DEFAULT NULL COMMENT '房间ID（关联sp_room.id，仅房间计时订单使用）',
    `items` TEXT DEFAULT NULL COMMENT '订单明细JSON（商品列表、数量、单价等）',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_member_id` (`member_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================
-- 5. 房间模块
-- ============================================

-- 房间表
DROP TABLE IF EXISTS `sp_room`;
-- 说明: 存储房间基础信息、计费规则、当前状态
-- 关联关系:
--   - current_order_id 关联 sp_order.id（逻辑外键，表示当前占用该房间的订单）
CREATE TABLE IF NOT EXISTS `sp_room` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `room_no` VARCHAR(32) NOT NULL COMMENT '房间号（业务唯一标识）',
    `name` VARCHAR(64) DEFAULT NULL COMMENT '房间名称',
    `type` VARCHAR(32) DEFAULT NULL COMMENT '房间类型（如: 标准间/大床房/商务套）',
    `price_hour` DECIMAL(10,2) DEFAULT NULL COMMENT '小时价（单位:元/小时）',
    `price_day` DECIMAL(10,2) DEFAULT NULL COMMENT '日租价（单位:元/天）',
    `status` TINYINT DEFAULT 0 COMMENT '房间状态: 0-空闲, 1-使用中, 2-清洁中, 3-维修中',
    `current_order_id` BIGINT DEFAULT NULL COMMENT '当前订单ID（关联sp_order.id，空闲时为NULL）',
    `camera_id` VARCHAR(64) DEFAULT NULL COMMENT '摄像头设备ID（IoT接入用）',
    `door_lock_sn` VARCHAR(64) DEFAULT NULL COMMENT '门锁序列号（IoT接入用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_room_no` (`room_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- ============================================
-- 6. 员工模块
-- ============================================

-- 员工表
DROP TABLE IF EXISTS `sp_staff`;
-- 说明: 存储员工基础信息、岗位、薪资、在职状态
-- 关联关系:
--   - department_id 预留关联部门表（待扩展）
CREATE TABLE IF NOT EXISTS `sp_staff` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `staff_no` VARCHAR(32) NOT NULL COMMENT '工号（业务唯一标识）',
    `name` VARCHAR(64) NOT NULL COMMENT '员工姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `email` VARCHAR(64) DEFAULT NULL COMMENT '邮箱',
    `department_id` BIGINT DEFAULT NULL COMMENT '部门ID（预留，关联部门表）',
    `position` VARCHAR(64) DEFAULT NULL COMMENT '岗位/职位',
    `hire_date` DATE DEFAULT NULL COMMENT '入职日期',
    `base_salary` DECIMAL(10,2) DEFAULT '0.00' COMMENT '基本工资（单位:元）',
    `status` TINYINT DEFAULT 1 COMMENT '在职状态: 0-离职, 1-在职',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_staff_no` (`staff_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- 考勤记录表
DROP TABLE IF EXISTS `sp_attendance`;
-- 说明: 存储员工每日上下班打卡记录
-- 关联关系:
--   - staff_id 关联 sp_staff.id（逻辑外键）
CREATE TABLE IF NOT EXISTS `sp_attendance` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `staff_id` BIGINT NOT NULL COMMENT '员工ID（关联sp_staff.id，逻辑外键）',
    `date` DATE NOT NULL COMMENT '考勤日期',
    `check_in` DATETIME DEFAULT NULL COMMENT '上班打卡时间',
    `check_out` DATETIME DEFAULT NULL COMMENT '下班打卡时间',
    `status` TINYINT DEFAULT 0 COMMENT '考勤状态: 0-正常, 1-迟到, 2-早退, 3-缺卡',
    `work_hours` DECIMAL(4,2) DEFAULT NULL COMMENT '实际工时（单位:小时）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_staff_date` (`staff_id`, `date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- ============================================
-- 7. 系统配置模块
-- ============================================

-- 系统配置表
DROP TABLE IF EXISTS `sp_system_config`;
-- 说明: 存储系统运行参数（支付配置、第三方API密钥、业务开关等）
CREATE TABLE IF NOT EXISTS `sp_system_config` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `config_key` VARCHAR(128) NOT NULL COMMENT '配置键（全局唯一，如wechat.app_id）',
    `config_value` TEXT DEFAULT NULL COMMENT '配置值',
    `category` VARCHAR(32) DEFAULT NULL COMMENT '配置分类: WECHAT/ALIPAY/LOCK/CAMERA/TTS',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '配置项说明',
    `encrypted` TINYINT DEFAULT 0 COMMENT '是否加密存储: 0-明文, 1-加密',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 字典表
DROP TABLE IF EXISTS `sp_dict`;
-- 说明: 存储业务字典分类（如会员等级、订单状态等）
CREATE TABLE IF NOT EXISTS `sp_dict` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `dict_code` VARCHAR(64) NOT NULL COMMENT '字典编码（全局唯一，如member_level）',
    `dict_name` VARCHAR(64) NOT NULL COMMENT '字典名称（展示用）',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '字典说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `sort` INT DEFAULT 0 COMMENT '排序权重',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_code` (`dict_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典表';

-- 字典项表
DROP TABLE IF EXISTS `sp_dict_item`;
-- 说明: 存储字典的具体项（如会员等级中的普通会员、银卡会员等）
-- 关联关系:
--   - dict_id 关联 sp_dict.id（逻辑外键）
CREATE TABLE IF NOT EXISTS `sp_dict_item` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `dict_id` BIGINT NOT NULL COMMENT '字典ID（关联sp_dict.id，逻辑外键）',
    `item_code` VARCHAR(64) NOT NULL COMMENT '项编码（字典内唯一）',
    `item_name` VARCHAR(64) NOT NULL COMMENT '项名称（展示用）',
    `item_value` VARCHAR(255) DEFAULT NULL COMMENT '项值（如金额阈值、颜色值等）',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_item` (`dict_id`, `item_code`),
    KEY `idx_dict_id` (`dict_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典项表';

-- 策略配置表
DROP TABLE IF EXISTS `sp_strategy_config`;
-- 说明: 存储业务策略规则配置（会员编号规则、等级策略、颜色策略、功能开关等）
CREATE TABLE IF NOT EXISTS `sp_strategy_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID（雪花算法生成）',
    `strategy_key` VARCHAR(64) NOT NULL COMMENT '策略键（全局唯一，如member_no_rule）',
    `strategy_name` VARCHAR(64) NOT NULL COMMENT '策略名称（展示用）',
    `strategy_type` VARCHAR(32) NOT NULL COMMENT '策略类型: RULE-规则, SWITCH-开关, COLOR-颜色, LEVEL-等级',
    `category` VARCHAR(32) DEFAULT 'SYSTEM' COMMENT '策略分类: MEMBER-会员, ROOM-房间, PRODUCT-商品, ORDER-订单, PAYMENT-支付, SYSTEM-系统',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `config_value` TEXT NOT NULL COMMENT '策略配置值（JSON格式，根据类型存储不同结构）',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '策略说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_strategy_key` (`strategy_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='策略配置表';

-- ============================================
-- 默认数据初始化
-- ============================================
INSERT INTO `sp_system_config` (`config_key`, `config_value`, `category`, `description`) VALUES
('wechat.app_id', '', 'WECHAT', '微信小程序AppID'),
('wechat.secret', '', 'WECHAT', '微信小程序Secret'),
('alipay.app_id', '', 'ALIPAY', '支付宝应用ID'),
('tts.provider', 'XUNFEI', 'TTS', '语音播报服务商'),
('lock.default_password', '123456', 'LOCK', '门锁默认密码')
ON DUPLICATE KEY UPDATE config_value = config_value;

-- 字典默认数据初始化
INSERT INTO `sp_dict` (`dict_code`, `dict_name`, `description`, `status`, `sort`) VALUES
('member_level', '会员等级', '会员等级字典，通过消费金额自动计算', 1, 1)
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name);

-- 字典项默认数据初始化（示例：可根据策略配置动态调整）
INSERT INTO `sp_dict_item` (`dict_id`, `item_code`, `item_name`, `item_value`, `status`, `sort`) VALUES
((SELECT id FROM `sp_dict` WHERE dict_code = 'member_level'), '1', '普通会员', '0', 1, 1),
((SELECT id FROM `sp_dict` WHERE dict_code = 'member_level'), '2', '银卡会员', '500', 1, 2),
((SELECT id FROM `sp_dict` WHERE dict_code = 'member_level'), '3', '金卡会员', '1000', 1, 3)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name);

-- 策略配置默认数据初始化
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('member_no_rule', '会员编号规则', 'RULE', 'MEMBER', 1, '{"prefix":"HY","startNum":1,"length":4,"allowDuplicate":false}', '会员编号自动生成规则：前缀+序号，序号不足位补0', 1),
('member_level_strategy', '会员等级配置', 'LEVEL', 'MEMBER', 2, '{"levels":[{"code":1,"name":"普通会员","minAmount":0,"gradient":"linear-gradient(135deg, #909399, #C0C4CC)"},{"code":2,"name":"银卡会员","minAmount":500,"gradient":"linear-gradient(135deg, #409EFF, #A0CFFF)"},{"code":3,"name":"金卡会员","minAmount":1000,"gradient":"linear-gradient(135deg, #E6A23C, #F5D78E)"}]}', '会员等级根据累计消费金额自动计算', 1),
('balance_color_strategy', '余额颜色策略', 'COLOR', 'MEMBER', 3, '{"ranges":[{"min":0,"max":100,"color":"#F56C6C"},{"min":100.01,"max":999999.99,"color":"#67C23A"}]}', '余额在不同区间展示不同颜色', 1),
('member_delete_switch', '会员删除按钮开关', 'SWITCH', 'MEMBER', 4, '{"showDeleteButton":false}', '控制会员列表是否显示删除按钮，默认不显示', 1),
('points_rule', '积分计算规则', 'RULE', 'MEMBER', 5, '{"rate":10}', '每消费N元积1分，不足部分不计', 1),
('login_timeout', '登录失效时间', 'SWITCH', 'SYSTEM', 1, '{"enabled":false,"timeout":30}', '定义登录后多久无操作自动退出，关闭则表示长期有效', 1),
('ai_vendor_strategy', '智能体配置', 'CONFIG', 'SYSTEM', 2, '{"enabled":false,"mixedMode":false,"priority":"vendor","vendors":[]}', '配置第三方大模型智能体API，实现更智能的对话能力', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), category = VALUES(category), sort = VALUES(sort);

-- ============================================
-- 表注释及字段注释更新脚本（用于已部署环境）
-- 执行方式: 在MySQL客户端中逐条执行或批量执行
-- ============================================

-- sp_member 表注释更新
ALTER TABLE `sp_member` COMMENT = '会员表';
ALTER TABLE `sp_member` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成，全局唯一）';
ALTER TABLE `sp_member` MODIFY COLUMN `member_no` VARCHAR(32) NOT NULL COMMENT '会员编号（业务唯一标识，对外展示）';
ALTER TABLE `sp_member` MODIFY COLUMN `name` VARCHAR(64) DEFAULT NULL COMMENT '会员姓名';
ALTER TABLE `sp_member` MODIFY COLUMN `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号（登录账号，全表唯一）';
ALTER TABLE `sp_member` MODIFY COLUMN `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL（存储OSS或本地路径）';
ALTER TABLE `sp_member` MODIFY COLUMN `birthday` DATE DEFAULT NULL COMMENT '生日';
ALTER TABLE `sp_member` MODIFY COLUMN `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-未知, 1-男, 2-女';
ALTER TABLE `sp_member` MODIFY COLUMN `balance` DECIMAL(10,2) DEFAULT '0.00' COMMENT '当前余额（单位:元）';
ALTER TABLE `sp_member` MODIFY COLUMN `total_recharge` DECIMAL(10,2) DEFAULT '0.00' COMMENT '累计充值金额（单位:元）';
ALTER TABLE `sp_member` MODIFY COLUMN `total_consume` DECIMAL(10,2) DEFAULT '0.00' COMMENT '累计消费金额（单位:元）';
ALTER TABLE `sp_member` MODIFY COLUMN `points` INT DEFAULT 0 COMMENT '当前积分';
ALTER TABLE `sp_member` MODIFY COLUMN `level` TINYINT DEFAULT 1 COMMENT '会员等级: 1-普通, 2-银卡, 3-金卡';
ALTER TABLE `sp_member` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '账号状态: 0-禁用, 1-正常';
ALTER TABLE `sp_member` MODIFY COLUMN `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注';
ALTER TABLE `sp_member` MODIFY COLUMN `wx_open_id` VARCHAR(64) DEFAULT NULL COMMENT '微信OpenID（小程序/公众号用户标识）';
ALTER TABLE `sp_member` MODIFY COLUMN `wx_union_id` VARCHAR(64) DEFAULT NULL COMMENT '微信UnionID（跨应用统一标识）';
ALTER TABLE `sp_member` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_member` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_member` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_member` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_member` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_member_transaction 表注释更新
ALTER TABLE `sp_member_transaction` COMMENT = '会员交易流水表';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `member_id` BIGINT NOT NULL COMMENT '会员ID（关联sp_member.id，逻辑外键）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `type` TINYINT NOT NULL COMMENT '交易类型: 1-充值, 2-消费, 3-退款, 4-赠送';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `amount` DECIMAL(10,2) NOT NULL COMMENT '变动金额（单位:元）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `balance_before` DECIMAL(10,2) NOT NULL COMMENT '变动前余额（单位:元）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `balance_after` DECIMAL(10,2) NOT NULL COMMENT '变动后余额（单位:元）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `order_no` VARCHAR(64) DEFAULT NULL COMMENT '关联订单号（关联sp_order.order_no，可为空）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `pay_channel` VARCHAR(32) DEFAULT NULL COMMENT '支付渠道: WECHAT/ALIPAY/CASH/BALANCE';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `remark` VARCHAR(255) DEFAULT NULL COMMENT '交易备注';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_member_transaction` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_payment_order 表注释更新
ALTER TABLE `sp_payment_order` COMMENT = '支付订单表';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `order_no` VARCHAR(64) NOT NULL COMMENT '支付订单号（本系统生成，全局唯一）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `biz_order_no` VARCHAR(64) NOT NULL COMMENT '业务订单号（关联sp_order.order_no，逻辑外键）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `pay_channel` VARCHAR(32) NOT NULL COMMENT '支付渠道: WECHAT/ALIPAY/CASH';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `pay_type` VARCHAR(32) DEFAULT NULL COMMENT '支付方式细分: JSAPI/NATIVE/APP/FACE';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额（单位:元）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `actual_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '实付金额（单位:元）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `status` TINYINT DEFAULT 0 COMMENT '支付状态: 0-待支付, 1-已支付, 2-已关闭, 3-已退款';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `third_trade_no` VARCHAR(128) DEFAULT NULL COMMENT '第三方流水号（微信/支付宝返回）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `pay_time` DATETIME DEFAULT NULL COMMENT '支付完成时间';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `payer_id` VARCHAR(64) DEFAULT NULL COMMENT '付款人ID（微信openid/支付宝buyer_id）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `idempotent_key` VARCHAR(64) DEFAULT NULL COMMENT '幂等键（防止重复支付）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_payment_order` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_pay_channel_config 表注释更新
ALTER TABLE `sp_pay_channel_config` COMMENT = '支付渠道配置表';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `channel_code` VARCHAR(32) NOT NULL COMMENT '渠道编码（唯一标识，如wechat/alipay）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `channel_name` VARCHAR(64) NOT NULL COMMENT '渠道名称（展示用）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `app_id` VARCHAR(128) DEFAULT NULL COMMENT '应用ID（微信AppID/支付宝AppID）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `merchant_id` VARCHAR(128) DEFAULT NULL COMMENT '商户号';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `private_key` TEXT DEFAULT NULL COMMENT '私钥（敏感信息，建议加密存储）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `public_key` TEXT DEFAULT NULL COMMENT '公钥/证书';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `api_url` VARCHAR(255) DEFAULT NULL COMMENT 'API网关地址';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `notify_url` VARCHAR(255) DEFAULT NULL COMMENT '异步通知回调地址';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_pay_channel_config` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_product 表注释更新
ALTER TABLE `sp_product` COMMENT = '商品表';
ALTER TABLE `sp_product` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_product` MODIFY COLUMN `product_no` VARCHAR(32) NOT NULL COMMENT '商品编号（业务唯一标识）';
ALTER TABLE `sp_product` MODIFY COLUMN `name` VARCHAR(128) NOT NULL COMMENT '商品名称';
ALTER TABLE `sp_product` MODIFY COLUMN `category_id` BIGINT NOT NULL COMMENT '分类ID（预留，关联商品分类表）';
ALTER TABLE `sp_product` MODIFY COLUMN `price` DECIMAL(10,2) NOT NULL COMMENT '售价（单位:元）';
ALTER TABLE `sp_product` MODIFY COLUMN `cost_price` DECIMAL(10,2) DEFAULT '0.00' COMMENT '成本价（单位:元）';
ALTER TABLE `sp_product` MODIFY COLUMN `stock` INT DEFAULT 0 COMMENT '当前库存数量';
ALTER TABLE `sp_product` MODIFY COLUMN `unit` VARCHAR(16) DEFAULT '件' COMMENT '计量单位';
ALTER TABLE `sp_product` MODIFY COLUMN `barcode` VARCHAR(64) DEFAULT NULL COMMENT '条形码（用于扫码枪识别）';
ALTER TABLE `sp_product` MODIFY COLUMN `main_image` VARCHAR(255) DEFAULT NULL COMMENT '主图URL';
ALTER TABLE `sp_product` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '上架状态: 0-下架, 1-上架';
ALTER TABLE `sp_product` MODIFY COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）';
ALTER TABLE `sp_product` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_product` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_product` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id）';
ALTER TABLE `sp_product` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id）';
ALTER TABLE `sp_product` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_order 表注释更新
ALTER TABLE `sp_order` COMMENT = '订单表';
ALTER TABLE `sp_order` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_order` MODIFY COLUMN `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（本系统生成，全局唯一）';
ALTER TABLE `sp_order` MODIFY COLUMN `order_type` TINYINT NOT NULL COMMENT '订单类型: 1-商品零售, 2-房间计时, 3-团购核销';
ALTER TABLE `sp_order` MODIFY COLUMN `member_id` BIGINT DEFAULT NULL COMMENT '会员ID（关联sp_member.id，非会员订单可为空）';
ALTER TABLE `sp_order` MODIFY COLUMN `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额（单位:元）';
ALTER TABLE `sp_order` MODIFY COLUMN `discount_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '优惠金额（单位:元）';
ALTER TABLE `sp_order` MODIFY COLUMN `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '应付金额（单位:元）';
ALTER TABLE `sp_order` MODIFY COLUMN `pay_status` TINYINT DEFAULT 0 COMMENT '支付状态: 0-未支付, 1-已支付, 2-已退款';
ALTER TABLE `sp_order` MODIFY COLUMN `pay_time` DATETIME DEFAULT NULL COMMENT '支付完成时间';
ALTER TABLE `sp_order` MODIFY COLUMN `status` TINYINT DEFAULT 0 COMMENT '订单状态: 0-待处理, 1-处理中, 2-已完成, 3-已取消';
ALTER TABLE `sp_order` MODIFY COLUMN `source` VARCHAR(32) DEFAULT 'POS' COMMENT '订单来源: POS/MP/WEB';
ALTER TABLE `sp_order` MODIFY COLUMN `room_id` BIGINT DEFAULT NULL COMMENT '房间ID（关联sp_room.id，仅房间计时订单使用）';
ALTER TABLE `sp_order` MODIFY COLUMN `items` TEXT DEFAULT NULL COMMENT '订单明细JSON';
ALTER TABLE `sp_order` MODIFY COLUMN `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注';
ALTER TABLE `sp_order` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_order` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_order` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id）';
ALTER TABLE `sp_order` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_room 表注释更新
ALTER TABLE `sp_room` COMMENT = '房间表';
ALTER TABLE `sp_room` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_room` MODIFY COLUMN `room_no` VARCHAR(32) NOT NULL COMMENT '房间号（业务唯一标识）';
ALTER TABLE `sp_room` MODIFY COLUMN `name` VARCHAR(64) DEFAULT NULL COMMENT '房间名称';
ALTER TABLE `sp_room` MODIFY COLUMN `type` VARCHAR(32) DEFAULT NULL COMMENT '房间类型（如:标准间/大床房/商务套）';
ALTER TABLE `sp_room` MODIFY COLUMN `price_hour` DECIMAL(10,2) DEFAULT NULL COMMENT '小时价（单位:元/小时）';
ALTER TABLE `sp_room` MODIFY COLUMN `price_day` DECIMAL(10,2) DEFAULT NULL COMMENT '日租价（单位:元/天）';
ALTER TABLE `sp_room` MODIFY COLUMN `status` TINYINT DEFAULT 0 COMMENT '房间状态: 0-空闲, 1-使用中, 2-清洁中, 3-维修中';
ALTER TABLE `sp_room` MODIFY COLUMN `current_order_id` BIGINT DEFAULT NULL COMMENT '当前订单ID（关联sp_order.id，空闲时为NULL）';
ALTER TABLE `sp_room` MODIFY COLUMN `camera_id` VARCHAR(64) DEFAULT NULL COMMENT '摄像头设备ID（IoT接入用）';
ALTER TABLE `sp_room` MODIFY COLUMN `door_lock_sn` VARCHAR(64) DEFAULT NULL COMMENT '门锁序列号（IoT接入用）';
ALTER TABLE `sp_room` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_room` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_room` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_staff 表注释更新
ALTER TABLE `sp_staff` COMMENT = '员工表';
ALTER TABLE `sp_staff` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_staff` MODIFY COLUMN `staff_no` VARCHAR(32) NOT NULL COMMENT '工号（业务唯一标识）';
ALTER TABLE `sp_staff` MODIFY COLUMN `name` VARCHAR(64) NOT NULL COMMENT '员工姓名';
ALTER TABLE `sp_staff` MODIFY COLUMN `phone` VARCHAR(20) NOT NULL COMMENT '手机号';
ALTER TABLE `sp_staff` MODIFY COLUMN `email` VARCHAR(64) DEFAULT NULL COMMENT '邮箱';
ALTER TABLE `sp_staff` MODIFY COLUMN `department_id` BIGINT DEFAULT NULL COMMENT '部门ID（预留，关联部门表）';
ALTER TABLE `sp_staff` MODIFY COLUMN `position` VARCHAR(64) DEFAULT NULL COMMENT '岗位/职位';
ALTER TABLE `sp_staff` MODIFY COLUMN `hire_date` DATE DEFAULT NULL COMMENT '入职日期';
ALTER TABLE `sp_staff` MODIFY COLUMN `base_salary` DECIMAL(10,2) DEFAULT '0.00' COMMENT '基本工资（单位:元）';
ALTER TABLE `sp_staff` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '在职状态: 0-离职, 1-在职';
ALTER TABLE `sp_staff` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_staff` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_staff` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_attendance 表注释更新
ALTER TABLE `sp_attendance` COMMENT = '考勤记录表';
ALTER TABLE `sp_attendance` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_attendance` MODIFY COLUMN `staff_id` BIGINT NOT NULL COMMENT '员工ID（关联sp_staff.id，逻辑外键）';
ALTER TABLE `sp_attendance` MODIFY COLUMN `date` DATE NOT NULL COMMENT '考勤日期';
ALTER TABLE `sp_attendance` MODIFY COLUMN `check_in` DATETIME DEFAULT NULL COMMENT '上班打卡时间';
ALTER TABLE `sp_attendance` MODIFY COLUMN `check_out` DATETIME DEFAULT NULL COMMENT '下班打卡时间';
ALTER TABLE `sp_attendance` MODIFY COLUMN `status` TINYINT DEFAULT 0 COMMENT '考勤状态: 0-正常, 1-迟到, 2-早退, 3-缺卡';
ALTER TABLE `sp_attendance` MODIFY COLUMN `work_hours` DECIMAL(4,2) DEFAULT NULL COMMENT '实际工时（单位:小时）';
ALTER TABLE `sp_attendance` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';

-- sp_system_config 表注释更新
ALTER TABLE `sp_system_config` COMMENT = '系统配置表';
ALTER TABLE `sp_system_config` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_system_config` MODIFY COLUMN `config_key` VARCHAR(128) NOT NULL COMMENT '配置键（全局唯一，如wechat.app_id）';
ALTER TABLE `sp_system_config` MODIFY COLUMN `config_value` TEXT DEFAULT NULL COMMENT '配置值';
ALTER TABLE `sp_system_config` MODIFY COLUMN `category` VARCHAR(32) DEFAULT NULL COMMENT '配置分类: WECHAT/ALIPAY/LOCK/CAMERA/TTS';
ALTER TABLE `sp_system_config` MODIFY COLUMN `description` VARCHAR(255) DEFAULT NULL COMMENT '配置项说明';
ALTER TABLE `sp_system_config` MODIFY COLUMN `encrypted` TINYINT DEFAULT 0 COMMENT '是否加密存储: 0-明文, 1-加密';
ALTER TABLE `sp_system_config` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_system_config` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';

-- ============================================
-- V-1.3 数据库变更脚本（2026-06-09）
-- 说明: 为 system 模块下的字典表、策略配置表补全 BaseEntity 缺失字段，
--       为策略配置表增加 category（分类）和 sort（排序）字段
-- ============================================

-- sp_strategy_config 补全 create_user / update_user
ALTER TABLE `sp_strategy_config` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）' AFTER `update_time`;
ALTER TABLE `sp_strategy_config` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）' AFTER `create_user`;

-- sp_strategy_config 增加分类和排序字段
ALTER TABLE `sp_strategy_config` ADD COLUMN `category` VARCHAR(32) DEFAULT 'SYSTEM' COMMENT '策略分类: MEMBER-会员, ROOM-房间, PRODUCT-商品, ORDER-订单, PAYMENT-支付, SYSTEM-系统' AFTER `strategy_type`;
ALTER TABLE `sp_strategy_config` ADD COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）' AFTER `category`;
-- 已部署环境：为现有策略数据补充分类和排序
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 1 WHERE `strategy_key` = 'member_no_rule';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 2 WHERE `strategy_key` = 'member_level_strategy';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 3 WHERE `strategy_key` = 'balance_color_strategy';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 4 WHERE `strategy_key` = 'member_delete_switch';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 5 WHERE `strategy_key` = 'points_rule';
UPDATE `sp_strategy_config` SET `category` = 'SYSTEM', `sort` = 1 WHERE `strategy_key` = 'login_timeout';

-- ============================================
-- V-1.4 数据库变更脚本（2026-06-09）
-- 说明: 为 sp_strategy_config 表 id 字段添加 AUTO_INCREMENT，修复 INSERT 时 1364 报错
-- ============================================
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID（雪花算法生成）';

-- sp_dict 补全 create_user / update_user
ALTER TABLE `sp_dict` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）' AFTER `update_time`;
ALTER TABLE `sp_dict` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）' AFTER `create_user`;

-- sp_dict_item 补全 create_user / update_user
ALTER TABLE `sp_dict_item` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）' AFTER `update_time`;
ALTER TABLE `sp_dict_item` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）' AFTER `create_user`;

-- ============================================
-- V-1.1 数据库变更脚本（2026-06-08）
-- ============================================

-- sp_member 字段变更：status 含义调整
ALTER TABLE `sp_member` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '账号状态: 0-注销, 1-在用';

-- sp_member_transaction 新增积分变动字段
ALTER TABLE `sp_member_transaction` ADD COLUMN `points_change` INT DEFAULT 0 COMMENT '积分变动（正数增加/负数减少）' AFTER `pay_channel`;

-- sp_dict 表注释更新
ALTER TABLE `sp_dict` COMMENT = '字典表';
ALTER TABLE `sp_dict` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_dict` MODIFY COLUMN `dict_code` VARCHAR(64) NOT NULL COMMENT '字典编码（全局唯一，如member_level）';
ALTER TABLE `sp_dict` MODIFY COLUMN `dict_name` VARCHAR(64) NOT NULL COMMENT '字典名称（展示用）';
ALTER TABLE `sp_dict` MODIFY COLUMN `description` VARCHAR(255) DEFAULT NULL COMMENT '字典说明';
ALTER TABLE `sp_dict` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用';
ALTER TABLE `sp_dict` MODIFY COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重';
ALTER TABLE `sp_dict` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_dict` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_dict` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_dict` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_dict` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_dict_item 表注释更新
ALTER TABLE `sp_dict_item` COMMENT = '字典项表';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `dict_id` BIGINT NOT NULL COMMENT '字典ID（关联sp_dict.id，逻辑外键）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `item_code` VARCHAR(64) NOT NULL COMMENT '项编码（字典内唯一）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `item_name` VARCHAR(64) NOT NULL COMMENT '项名称（展示用）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `item_value` VARCHAR(255) DEFAULT NULL COMMENT '项值（如金额阈值、颜色值等）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_dict_item` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_strategy_config 表注释更新
ALTER TABLE `sp_strategy_config` COMMENT = '策略配置表';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `strategy_key` VARCHAR(64) NOT NULL COMMENT '策略键（全局唯一，如member_no_rule）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `strategy_name` VARCHAR(64) NOT NULL COMMENT '策略名称（展示用）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `strategy_type` VARCHAR(32) NOT NULL COMMENT '策略类型: RULE-规则, SWITCH-开关, COLOR-颜色, LEVEL-等级, CONFIG-配置, MENU-菜单';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `category` VARCHAR(32) DEFAULT 'SYSTEM' COMMENT '策略分类: MEMBER-会员, ROOM-房间, PRODUCT-商品, ORDER-订单, PAYMENT-支付, SYSTEM-系统';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `config_value` TEXT NOT NULL COMMENT '策略配置值（JSON格式）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `description` VARCHAR(255) DEFAULT NULL COMMENT '策略说明';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

ALTER TABLE `sp_strategy_config` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID' AFTER `update_time`;
ALTER TABLE `sp_strategy_config` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID' AFTER `create_user`;
ALTER TABLE `sp_dict` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID' AFTER `update_time`;
ALTER TABLE `sp_dict` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID' AFTER `create_user`;
ALTER TABLE `sp_dict_item` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID' AFTER `update_time`;
ALTER TABLE `sp_dict_item` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID' AFTER `create_user`;



ALTER TABLE `sp_strategy_config` ADD COLUMN `category` VARCHAR(32) DEFAULT 'SYSTEM' COMMENT '策略分类' AFTER `strategy_type`;
ALTER TABLE `sp_strategy_config` ADD COLUMN `sort` INT DEFAULT 0 COMMENT '排序权重' AFTER `category`;

UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 1 WHERE `strategy_key` = 'member_no_rule';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 2 WHERE `strategy_key` = 'member_level_strategy';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 3 WHERE `strategy_key` = 'balance_color_strategy';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 4 WHERE `strategy_key` = 'member_delete_switch';
UPDATE `sp_strategy_config` SET `category` = 'MEMBER', `sort` = 5 WHERE `strategy_key` = 'points_rule';

-- 2026-06-08 10:05
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `id` BIGINT NOT NULL AUTO_INCREMENT;

ALTER TABLE `sp_strategy_config` MODIFY COLUMN `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID（雪花算法生成）';

INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
    ('login_timeout', '登录失效时间', 'SWITCH', 'SYSTEM', 1, '{"enabled":false,"timeout":30}', '定义登录后多久无操作自动退出，关闭则表示长期有效', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), category = VALUES(category), sort = VALUES(sort);

-- ============================================
-- V-1.5 数据库变更脚本（2026-06-08）
-- 说明:
--   1. 新增会员卡颜色配置策略 member_card_color
--   2. 会员等级策略更名为会员等级配置，调整数据结构（去掉minAmount、shortName，增加gradient）
--   3. 调整 MEMBER 分类下策略排序
--   4. 同步更新字典项数据结构（item_value改为JSON格式存储gradient）
-- ============================================

-- 1. 新增会员卡颜色配置策略（默认5个常规颜色）
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('member_card_color', '会员等级颜色配置', 'COLOR', 'MEMBER', 2, '{"colors":[{"id":1,"gradient":"linear-gradient(135deg, #909399, #C0C4CC)"},{"id":2,"gradient":"linear-gradient(135deg, #409EFF, #A0CFFF)"},{"id":3,"gradient":"linear-gradient(135deg, #E6A23C, #F5D78E)"},{"id":4,"gradient":"linear-gradient(135deg, #F56C6C, #FAB6B6)"},{"id":5,"gradient":"linear-gradient(135deg, #67C23A, #B3E19D)"}]}', '会员等级颜色预设，供会员等级配置选择', 1)
ON DUPLICATE KEY UPDATE strategy_name = VALUES(strategy_name), strategy_type = VALUES(strategy_type), category = VALUES(category), sort = VALUES(sort), config_value = VALUES(config_value), description = VALUES(description);

-- 2. 会员等级策略更名为会员等级配置，更新数据结构和排序（minAmount 前开后闭区间）
UPDATE `sp_strategy_config` SET
  `strategy_name` = '会员等级配置',
  `strategy_type` = 'LEVEL',
  `sort` = 3,
  `config_value` = '{"levels":[{"code":1,"name":"普通会员","minAmount":0,"gradient":"linear-gradient(135deg, #909399, #C0C4CC)"},{"code":2,"name":"银卡会员","minAmount":500,"gradient":"linear-gradient(135deg, #409EFF, #A0CFFF)"},{"code":3,"name":"金卡会员","minAmount":1000,"gradient":"linear-gradient(135deg, #E6A23C, #F5D78E)"}]}'
WHERE `strategy_key` = 'member_level_strategy';

-- 3. 调整 MEMBER 分类下其他策略排序
UPDATE `sp_strategy_config` SET `sort` = 4 WHERE `strategy_key` = 'balance_color_strategy';
UPDATE `sp_strategy_config` SET `sort` = 5 WHERE `strategy_key` = 'member_delete_switch';
UPDATE `sp_strategy_config` SET `sort` = 6 WHERE `strategy_key` = 'points_rule';

-- 4. 同步更新字典项默认值（item_value 改为 JSON 格式存储 gradient）
UPDATE `sp_dict_item` di
JOIN `sp_dict` d ON di.dict_id = d.id
SET di.item_value = CASE di.item_code
  WHEN '1' THEN '{"gradient":"linear-gradient(135deg, #909399, #C0C4CC)"}'
  WHEN '2' THEN '{"gradient":"linear-gradient(135deg, #409EFF, #A0CFFF)"}'
  WHEN '3' THEN '{"gradient":"linear-gradient(135deg, #E6A23C, #F5D78E)"}'
  ELSE di.item_value
END
WHERE d.dict_code = 'member_level';

-- ============================================
-- V-1.6 数据库变更脚本（2026-06-08）
-- 说明:
--   1. 会员卡颜色配置更名为会员等级颜色
--   2. 会员等级配置数据结构从 maxAmount 改为 minAmount（前开后闭区间）
-- ============================================

-- 1. 更新会员等级颜色策略名称
UPDATE `sp_strategy_config` SET `strategy_name` = '会员等级颜色', `description` = '会员等级颜色预设，供会员等级配置选择' WHERE `strategy_key` = 'member_card_color';

-- 2. 更新会员等级配置策略数据（将 maxAmount 结构迁移为 minAmount 结构）
-- 注意：已部署环境若存在自定义等级配置，需手动确认后执行
UPDATE `sp_strategy_config` SET
  `config_value` = '{"levels":[{"code":1,"name":"普通会员","minAmount":0,"gradient":"linear-gradient(135deg, #909399, #C0C4CC)"},{"code":2,"name":"银卡会员","minAmount":500,"gradient":"linear-gradient(135deg, #409EFF, #A0CFFF)"},{"code":3,"name":"金卡会员","minAmount":1000,"gradient":"linear-gradient(135deg, #E6A23C, #F5D78E)"}]}'
WHERE `strategy_key` = 'member_level_strategy';

-- ============================================
-- V-1.7 数据库变更脚本（2026-06-10）
-- 说明:
--   1. 新增菜单配置策略 menu_config
--   2. 策略类型扩展新增 MENU 类型
--   3. 默认配置所有菜单可见，除工作台外均开启快捷入口
-- ============================================

-- 1. 新增菜单配置策略（默认配置）
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('menu_config', '菜单配置', 'MENU', 'SYSTEM', 2, '{"menus":[{"path":"workbench","visible":true,"quickEntry":false},{"path":"dashboard","visible":true,"quickEntry":true},{"path":"member","visible":true,"quickEntry":true},{"path":"strategy","visible":true,"quickEntry":true}]}', '控制菜单是否回显、排序及工作台快捷入口配置', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), category = VALUES(category), sort = VALUES(sort);

-- ============================================
-- V-1.8 数据库变更脚本（2026-06-12）
-- 说明:
--   1. 新增智能对话记录表 sp_chat_record
--   2. 新增智能对话策略 ai_chat_strategy
-- ============================================

-- 智能对话记录表
DROP TABLE IF EXISTS `sp_chat_record`;
-- 说明: 存储用户与智能助手的对话记录，支持按会话维度查询
-- 关联关系:
--   - user_id 关联 sp_staff.id（逻辑外键）
CREATE TABLE IF NOT EXISTS `sp_chat_record` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（关联sp_staff.id，逻辑外键）',
    `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID（同一次登录期间标识）',
    `role` VARCHAR(16) NOT NULL COMMENT '角色: SYSTEM-系统, USER-用户',
    `content` TEXT NOT NULL COMMENT '对话内容',
    `function_type` VARCHAR(32) DEFAULT NULL COMMENT '功能类型（扩展字段，标记本次对话触发的功能）',
    `extra_data` TEXT DEFAULT NULL COMMENT '扩展数据（JSON格式，存储功能执行结果等）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能对话记录表';

-- 智能对话会话维度表
-- 说明: 管理一次完整对话的元信息，与sp_chat_record一对多关联
CREATE TABLE IF NOT EXISTS `sp_chat_session` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID（与sp_chat_record.session_id一致，业务唯一标识）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（关联sp_staff.id，逻辑外键）',
    `title` VARCHAR(128) DEFAULT NULL COMMENT '会话标题（自动提取用户第一句话）',
    `message_count` INT DEFAULT 0 COMMENT '消息条数',
    `start_time` DATETIME DEFAULT NULL COMMENT '会话开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '会话结束时间（退出登录或关闭对话时更新）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能对话会话表';

-- 新增智能对话策略
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('ai_chat_strategy', '智能对话策略配置', 'SWITCH', 'SYSTEM', 3, '{"enabled":true,"voiceInput":false,"showTraining":true,"functionTraining":true}', '控制智能对话功能的显隐、对话训练及功能训练等', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), category = VALUES(category), sort = VALUES(sort);

-- sp_chat_record 表注释更新
ALTER TABLE `sp_chat_record` COMMENT = '智能对话记录表';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID（关联sp_staff.id，逻辑外键）';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID（同一次登录期间标识）';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `role` VARCHAR(16) NOT NULL COMMENT '角色: SYSTEM-系统, USER-用户';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `content` TEXT NOT NULL COMMENT '对话内容';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `function_type` VARCHAR(32) DEFAULT NULL COMMENT '功能类型（扩展字段，标记本次对话触发的功能）';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `extra_data` TEXT DEFAULT NULL COMMENT '扩展数据（JSON格式，存储功能执行结果等）';
ALTER TABLE `sp_chat_record` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';

-- ============================================
-- V-1.8.3 数据库变更脚本（2026-06-12）
-- 说明:
--   1. 新增智能体配置策略 ai_vendor_strategy
--   2. 策略类型扩展新增 CONFIG 类型
--   3. 更新 strategy_type 字段注释包含 CONFIG、MENU 类型
-- ============================================

-- 新增智能体配置策略（默认关闭，无智能体）
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('ai_vendor_strategy', '智能体配置', 'CONFIG', 'SYSTEM', 4, '{"enabled":false,"mixedMode":false,"priority":"vendor","vendors":[]}', '配置第三方大模型智能体API，实现更智能的对话能力', 1)
ON DUPLICATE KEY UPDATE strategy_name = VALUES(strategy_name), strategy_type = VALUES(strategy_type), category = VALUES(category), sort = VALUES(sort), config_value = VALUES(config_value), description = VALUES(description);

-- ============================================
-- V-1.8.4 数据库变更脚本（2026-06-12）
-- 说明:
--   1. 智能对话策略 ai_chat_strategy 增加 voiceInput 字段，默认 false
--   2. 已部署环境：为现有 ai_chat_strategy 配置补充 voiceInput 字段
-- ============================================

UPDATE `sp_strategy_config`
SET `config_value` = JSON_SET(`config_value`, '$.voiceInput', false)
WHERE `strategy_key` = 'ai_chat_strategy' AND JSON_EXTRACT(`config_value`, '$.voiceInput') IS NULL;

-- ============================================
-- V-2.0 数据库变更脚本（2026-06-14）
-- 说明:
--   1. 主题系统全面迁移至 OKLCH 色彩空间
--   2. 会员等级颜色配置 member_card_color 默认渐变色迁移至 OKLCH
--   3. 会员等级配置 member_level_strategy 默认等级渐变色迁移至 OKLCH
--   4. 余额颜色策略 balance_color_strategy 默认区间颜色迁移至 OKLCH
--   5. 新增智能对话策略 ai_chat_strategy 初始数据（如尚未初始化）
-- ============================================

-- 1. 更新会员等级颜色配置默认颜色为 OKLCH 格式
UPDATE `sp_strategy_config`
SET `config_value` = '{"colors":[{"id":1,"gradient":"linear-gradient(135deg, oklch(68% 0.02 250), oklch(85% 0.015 250))"},{"id":2,"gradient":"linear-gradient(135deg, oklch(70% 0.12 250), oklch(82% 0.08 250))"},{"id":3,"gradient":"linear-gradient(135deg, oklch(75% 0.12 85), oklch(88% 0.08 85))"},{"id":4,"gradient":"linear-gradient(135deg, oklch(65% 0.18 25), oklch(80% 0.12 25))"},{"id":5,"gradient":"linear-gradient(135deg, oklch(70% 0.15 145), oklch(82% 0.10 145))"}]}'
WHERE `strategy_key` = 'member_card_color';

-- 2. 更新会员等级配置默认等级渐变色为 OKLCH 格式
UPDATE `sp_strategy_config`
SET `config_value` = '{"levels":[{"code":1,"name":"普通会员","minAmount":0,"gradient":"linear-gradient(135deg, oklch(68% 0.02 250), oklch(85% 0.015 250))"},{"code":2,"name":"银卡会员","minAmount":500,"gradient":"linear-gradient(135deg, oklch(70% 0.12 250), oklch(82% 0.08 250))"},{"code":3,"name":"金卡会员","minAmount":1000,"gradient":"linear-gradient(135deg, oklch(75% 0.12 85), oklch(88% 0.08 85))"}]}'
WHERE `strategy_key` = 'member_level_strategy';

-- 3. 更新余额颜色策略默认区间颜色为 OKLCH 格式
UPDATE `sp_strategy_config`
SET `config_value` = '{"ranges":[{"min":0,"max":100,"color":"oklch(65% 0.18 25)"},{"min":100.01,"max":999999.99,"color":"oklch(70% 0.15 145)"}]}'
WHERE `strategy_key` = 'balance_color_strategy';

-- 4. 同步更新字典项默认等级颜色为 OKLCH 格式
UPDATE `sp_dict_item` di
JOIN `sp_dict` d ON di.dict_id = d.id
SET di.item_value = CASE di.item_code
  WHEN '1' THEN '{"gradient":"linear-gradient(135deg, oklch(68% 0.02 250), oklch(85% 0.015 250))"}'
  WHEN '2' THEN '{"gradient":"linear-gradient(135deg, oklch(70% 0.12 250), oklch(82% 0.08 250))"}'
  WHEN '3' THEN '{"gradient":"linear-gradient(135deg, oklch(75% 0.12 85), oklch(88% 0.08 85))"}'
  ELSE di.item_value
END
WHERE d.dict_code = 'member_level';

-- ============================================
-- V-2.1 数据库变更脚本（2026-06-14）
-- 说明: 新增 ASR 语音配置策略默认数据
-- ============================================

-- 新增 asr_config 策略配置默认记录
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('asr_config', 'ASR语音配置', 'CONFIG', 'SYSTEM', 5, '{"enabled":false,"providers":[]}', '配置第三方语音识别ASR厂商API，支持多语言/方言识别及语音消费时长统计', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), category = VALUES(category), sort = VALUES(sort);

-- ============================================
-- V-2.2 数据库变更脚本（2026-06-15）
-- 说明:
--   1. 为 sp_chat_record 表补充 BaseEntity 必备字段
--   2. 已部署环境执行以下 ALTER TABLE 语句
-- ============================================

ALTER TABLE `sp_chat_record` ADD COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_chat_record` ADD COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_chat_record` ADD COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_chat_record` ADD COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- ============================================
-- V-2.3 数据库变更脚本（2026-06-15）
-- 说明:
--   1. 余额颜色策略 balance_color_strategy 默认值从 HEX 迁移至 OKLCH
--   2. 与前端默认配置及主题系统 OKLCH 色彩空间规范保持一致
--   3. 已部署环境执行以下 UPDATE 语句
-- ============================================

UPDATE `sp_strategy_config`
SET `config_value` = '{"ranges":[{"min":0,"max":100,"color":"oklch(65% 0.18 25)"},{"min":100.01,"max":999999.99,"color":"oklch(70% 0.15 145)"}]}'
WHERE `strategy_key` = 'balance_color_strategy';

-- ============================================
-- V-2.4 数据库变更脚本（2026-06-15）
-- 说明:
--   1. 智能助手配置 ai_vendor_strategy 策略名称与描述文案修正
--   2. 将用户可见的中文文案由"智能体"统一更正为"智能助手"
--   3. 已部署环境执行以下 UPDATE 语句
-- ============================================

UPDATE `sp_strategy_config`
SET `strategy_name` = '智能助手配置',
    `description` = '配置第三方大模型智能助手API，实现更智能的对话能力'
WHERE `strategy_key` = 'ai_vendor_strategy';

-- ============================================
-- V-2.5 数据库变更脚本（2026-06-15）
-- 说明:
--   1. 智能对话策略配置 ai_chat_strategy 名称与描述文案修正
--   2. 智能助手配置 ai_vendor_strategy 名称与描述文案修正为 AI大模型配置
--   3. 已部署环境执行以下 UPDATE 语句
-- ============================================

UPDATE `sp_strategy_config`
SET `strategy_name` = '智能助手策略配置',
    `description` = '控制智能助手功能的显隐、对话训练及功能训练等'
WHERE `strategy_key` = 'ai_chat_strategy';

UPDATE `sp_strategy_config`
SET `strategy_name` = 'AI大模型配置',
    `description` = '配置第三方AI大模型API，实现更智能的对话能力'
WHERE `strategy_key` = 'ai_vendor_strategy';

-- ============================================
-- V-2.6 数据库变更脚本（2026-06-15）
-- 说明:
--   1. 新增智能对话会话维度表 sp_chat_session
--   2. 会话维度表管理一次完整对话的元信息（标题、消息数、起止时间）
--   3. 与 sp_chat_record 一对多关联，通过 session_id 关联
--   4. 已部署环境执行以下 CREATE TABLE 语句
-- ============================================

CREATE TABLE IF NOT EXISTS `sp_chat_session` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID（与sp_chat_record.session_id一致，业务唯一标识）',
    `user_id` BIGINT NOT NULL COMMENT '用户ID（关联sp_staff.id，逻辑外键）',
    `title` VARCHAR(128) DEFAULT NULL COMMENT '会话标题（自动提取用户第一句话）',
    `message_count` INT DEFAULT 0 COMMENT '消息条数',
    `start_time` DATETIME DEFAULT NULL COMMENT '会话开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '会话结束时间（退出登录或关闭对话时更新）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能对话会话表';

-- sp_chat_session 表注释更新
ALTER TABLE `sp_chat_session` COMMENT = '智能对话会话表';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID（与sp_chat_record.session_id一致，业务唯一标识）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `user_id` BIGINT NOT NULL COMMENT '用户ID（关联sp_staff.id，逻辑外键）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `title` VARCHAR(128) DEFAULT NULL COMMENT '会话标题（自动提取用户第一句话）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `message_count` INT DEFAULT 0 COMMENT '消息条数';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `start_time` DATETIME DEFAULT NULL COMMENT '会话开始时间';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `end_time` DATETIME DEFAULT NULL COMMENT '会话结束时间（退出登录或关闭对话时更新）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_chat_session` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- ============================================
-- V-2.7 数据库变更脚本（2026-06-15）
-- 说明:
--   1. 新增敏感密钥独立存储表 sp_secret_storage
--   2. 实现密钥与业务配置彻底分离，支持多业务扩展
--   3. 迁移现有 ai_vendor_strategy / asr_config 中的密钥到独立表
--   4. 清除 sp_strategy_config JSON 中的 apiKey / apiSecret 字段
-- ============================================

-- 1. 创建敏感密钥存储表
CREATE TABLE IF NOT EXISTS `sp_secret_storage` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `secret_type` VARCHAR(32) NOT NULL COMMENT '密钥类型: apiKey / apiSecret / appId / password / token / clientSecret 等',
    `secret_value` TEXT NOT NULL COMMENT 'AES加密后的密钥密文',
    `ref_type` VARCHAR(32) NOT NULL COMMENT '关联业务类型: ai_vendor / asr_provider / email / sms / video / access_control / lighting / miniprogram / monitor 等',
    `ref_id` VARCHAR(64) NOT NULL COMMENT '业务内唯一标识: vendor.id / provider类型 / 账号标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ref` (`ref_type`, `ref_id`, `secret_type`),
    KEY `idx_ref_type` (`ref_type`),
    KEY `idx_ref_id` (`ref_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感密钥独立存储表';

-- sp_secret_storage 表注释更新
ALTER TABLE `sp_secret_storage` COMMENT = '敏感密钥独立存储表';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `secret_type` VARCHAR(32) NOT NULL COMMENT '密钥类型: apiKey / apiSecret / appId / password / token / clientSecret 等';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `secret_value` TEXT NOT NULL COMMENT 'AES加密后的密钥密文';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `ref_type` VARCHAR(32) NOT NULL COMMENT '关联业务类型: ai_vendor / asr_provider / email / sms / video / access_control / lighting / miniprogram / monitor 等';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `ref_id` VARCHAR(64) NOT NULL COMMENT '业务内唯一标识: vendor.id / provider类型 / 账号标识';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_secret_storage` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- 2. 数据迁移说明（需在应用启动后由后端迁移脚本或手动执行）
-- 注意: 以下迁移依赖 AES 密钥配置，建议在应用启动后通过 SecretMigrationRunner 自动执行，
-- 或手动将现有 sp_strategy_config 中的密钥提取到 sp_secret_storage。
-- 迁移前请备份 sp_strategy_config 表数据。

-- 2.1 AI大模型配置密钥迁移（将 apiKey 从 ai_vendor_strategy JSON 中提取到 sp_secret_storage）
-- 此操作需由后端 Java 迁移脚本执行（因涉及 AES 加密），不建议直接写 SQL 迁移密钥值

-- 2.2 ASR配置密钥迁移（将 apiKey / apiSecret / appId 从 asr_config JSON 中提取到 sp_secret_storage）
-- 此操作需由后端 Java 迁移脚本执行（因涉及 AES 加密），不建议直接写 SQL 迁移密钥值

-- ============================================
-- V-3.0 数据库变更脚本（2026-06-16）
-- 说明:
--   1. 新增设备档案表 sp_device
--   2. 新增设备会话表 sp_device_session
--   3. 新增设备事件日志表 sp_device_event
--   4. 更新菜单配置策略，增加设备中心菜单项
--   5. 所有新表均包含 BaseEntity 完整字段，兼容 MyBatis Plus 自动填充
-- ============================================

-- 1. 设备档案表
CREATE TABLE IF NOT EXISTS `sp_device` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `device_name` VARCHAR(100) NOT NULL COMMENT '设备名称（用户自定义或自动识别）',
    `device_code` VARCHAR(100) NOT NULL COMMENT '设备唯一编码（业务标识，如序列号/MAC/自定义编号）',
    `device_type` VARCHAR(32) NOT NULL COMMENT '设备主类型: MOBILE-移动终端, IOT-空间智控, MEDIA-音视频, PERIPHERAL-外设',
    `sub_type` VARCHAR(32) DEFAULT NULL COMMENT '设备子类型: PHONE/LIGHT/AC/LOCK/CAMERA/SCANNER/PRINTER/PC/SPEAKER 等',
    `os_type` VARCHAR(16) DEFAULT NULL COMMENT '操作系统类型: ANDROID-安卓, IOS-苹果（仅移动终端适用）',
    `connection_type` VARCHAR(32) DEFAULT NULL COMMENT '连接方式: USB/WIFI/BT/ADB/NETWORK/Serial',
    `status` TINYINT DEFAULT 0 COMMENT '设备状态: 0-离线, 1-在线, 2-忙碌, 3-异常',
    `ip_address` VARCHAR(32) DEFAULT NULL COMMENT '设备IP地址（网络设备适用）',
    `port` INT DEFAULT NULL COMMENT '设备端口号',
    `serial_no` VARCHAR(128) DEFAULT NULL COMMENT '硬件序列号或设备标识符',
    `room_id` BIGINT DEFAULT NULL COMMENT '关联房间ID（关联sp_room.id，空间设备适用）',
    `config_json` TEXT DEFAULT NULL COMMENT '设备配置参数（JSON格式，存储亮度/温度/码率等个性化配置）',
    `last_online_time` DATETIME DEFAULT NULL COMMENT '最后一次在线时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_device_code` (`device_code`),
    KEY `idx_device_type` (`device_type`),
    KEY `idx_status` (`status`),
    KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备档案表';

-- 2. 设备会话表
CREATE TABLE IF NOT EXISTS `sp_device_session` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `device_id` BIGINT NOT NULL COMMENT '关联设备ID（关联sp_device.id，逻辑外键）',
    `session_token` VARCHAR(64) NOT NULL COMMENT '会话令牌（WebSocket或长连接会话标识）',
    `session_type` VARCHAR(32) NOT NULL COMMENT '会话类型: MIRROR-屏幕镜像, CONTROL-设备控制, MONITOR-监控预览, FILE-文件传输',
    `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '会话开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '会话结束时间',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID（关联sp_staff.id）',
    `status` TINYINT DEFAULT 1 COMMENT '会话状态: 1-活跃, 0-已关闭',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_token` (`session_token`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备会话表';

-- 3. 设备事件日志表
CREATE TABLE IF NOT EXISTS `sp_device_event` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `device_id` BIGINT NOT NULL COMMENT '关联设备ID（关联sp_device.id，逻辑外键）',
    `event_type` VARCHAR(32) NOT NULL COMMENT '事件类型: CONNECT/DISCONNECT/ERROR/COMMAND/STATUS_CHANGE',
    `event_level` VARCHAR(16) DEFAULT 'INFO' COMMENT '事件级别: INFO/WARN/ERROR',
    `event_content` TEXT DEFAULT NULL COMMENT '事件内容描述（如断开原因、错误堆栈、命令详情）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_device_id` (`device_id`),
    KEY `idx_event_type` (`event_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备事件日志表';

-- ============================================
-- V-3.0 增量脚本（用于已部署环境）
-- ============================================

-- sp_device 表注释更新
ALTER TABLE `sp_device` COMMENT = '设备档案表';
ALTER TABLE `sp_device` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_device` MODIFY COLUMN `device_name` VARCHAR(100) NOT NULL COMMENT '设备名称（用户自定义或自动识别）';
ALTER TABLE `sp_device` MODIFY COLUMN `device_code` VARCHAR(100) NOT NULL COMMENT '设备唯一编码（业务标识，如序列号/MAC/自定义编号）';
ALTER TABLE `sp_device` MODIFY COLUMN `device_type` VARCHAR(32) NOT NULL COMMENT '设备主类型: MOBILE-移动终端, IOT-空间智控, MEDIA-音视频, PERIPHERAL-外设';
ALTER TABLE `sp_device` MODIFY COLUMN `sub_type` VARCHAR(32) DEFAULT NULL COMMENT '设备子类型: PHONE/LIGHT/AC/LOCK/CAMERA/SCANNER/PRINTER/PC/SPEAKER 等';
ALTER TABLE `sp_device` ADD COLUMN `os_type` VARCHAR(16) DEFAULT NULL COMMENT '操作系统类型: ANDROID-安卓, IOS-苹果（仅移动终端适用）' AFTER `sub_type`;
ALTER TABLE `sp_device` MODIFY COLUMN `connection_type` VARCHAR(32) DEFAULT NULL COMMENT '连接方式: USB/WIFI/BT/ADB/NETWORK/Serial';
ALTER TABLE `sp_device` MODIFY COLUMN `status` TINYINT DEFAULT 0 COMMENT '设备状态: 0-离线, 1-在线, 2-忙碌, 3-异常';
ALTER TABLE `sp_device` MODIFY COLUMN `ip_address` VARCHAR(32) DEFAULT NULL COMMENT '设备IP地址（网络设备适用）';
ALTER TABLE `sp_device` MODIFY COLUMN `port` INT DEFAULT NULL COMMENT '设备端口号';
ALTER TABLE `sp_device` MODIFY COLUMN `serial_no` VARCHAR(128) DEFAULT NULL COMMENT '硬件序列号或设备标识符';
ALTER TABLE `sp_device` MODIFY COLUMN `room_id` BIGINT DEFAULT NULL COMMENT '关联房间ID（关联sp_room.id，空间设备适用）';
ALTER TABLE `sp_device` MODIFY COLUMN `config_json` TEXT DEFAULT NULL COMMENT '设备配置参数（JSON格式）';
ALTER TABLE `sp_device` MODIFY COLUMN `last_online_time` DATETIME DEFAULT NULL COMMENT '最后一次在线时间';
ALTER TABLE `sp_device` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_device` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_device` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_device` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_device` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_device_session 表注释更新
ALTER TABLE `sp_device_session` COMMENT = '设备会话表';
ALTER TABLE `sp_device_session` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `device_id` BIGINT NOT NULL COMMENT '关联设备ID（关联sp_device.id，逻辑外键）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `session_token` VARCHAR(64) NOT NULL COMMENT '会话令牌（WebSocket或长连接会话标识）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `session_type` VARCHAR(32) NOT NULL COMMENT '会话类型: MIRROR-屏幕镜像, CONTROL-设备控制, MONITOR-监控预览, FILE-文件传输';
ALTER TABLE `sp_device_session` MODIFY COLUMN `start_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '会话开始时间';
ALTER TABLE `sp_device_session` MODIFY COLUMN `end_time` DATETIME DEFAULT NULL COMMENT '会话结束时间';
ALTER TABLE `sp_device_session` MODIFY COLUMN `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID（关联sp_staff.id）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `status` TINYINT DEFAULT 1 COMMENT '会话状态: 1-活跃, 0-已关闭';
ALTER TABLE `sp_device_session` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_device_session` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- sp_device_event 表注释更新
ALTER TABLE `sp_device_event` COMMENT = '设备事件日志表';
ALTER TABLE `sp_device_event` MODIFY COLUMN `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）';
ALTER TABLE `sp_device_event` MODIFY COLUMN `device_id` BIGINT NOT NULL COMMENT '关联设备ID（关联sp_device.id，逻辑外键）';
ALTER TABLE `sp_device_event` MODIFY COLUMN `event_type` VARCHAR(32) NOT NULL COMMENT '事件类型: CONNECT/DISCONNECT/ERROR/COMMAND/STATUS_CHANGE';
ALTER TABLE `sp_device_event` MODIFY COLUMN `event_level` VARCHAR(16) DEFAULT 'INFO' COMMENT '事件级别: INFO/WARN/ERROR';
ALTER TABLE `sp_device_event` MODIFY COLUMN `event_content` TEXT DEFAULT NULL COMMENT '事件内容描述';
ALTER TABLE `sp_device_event` MODIFY COLUMN `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）';
ALTER TABLE `sp_device_event` MODIFY COLUMN `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）';
ALTER TABLE `sp_device_event` MODIFY COLUMN `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_device_event` MODIFY COLUMN `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（关联sp_staff.id，0表示系统）';
ALTER TABLE `sp_device_event` MODIFY COLUMN `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除';

-- ============================================
-- V-3.1 数据库变更脚本（2026-06-16）
-- 说明:
--   1. 为 sp_device 表增加 os_type 字段，区分 Android / iOS
--   2. 支持移动终端投屏适配器的多系统路由
-- ============================================

ALTER TABLE `sp_device` ADD COLUMN `os_type` VARCHAR(16) DEFAULT NULL COMMENT '操作系统类型: ANDROID-安卓, IOS-苹果（仅移动终端适用）' AFTER `sub_type`;

-- ============================================
-- V-3.2 数据库变更脚本（2026-06-16）
-- 说明:
--   1. 全面移除手机连接与投屏功能，删除 sp_device 表 os_type 字段
--   2. 更新 device_type 枚举: 移除 MOBILE，MEDIA 改为 MONITOR
--   3. 更新 sub_type 枚举: 移除 PHONE，新增 CURTAIN/SENSOR/NVR/CARD_READER
--   4. 更新 connection_type 枚举: 新增 WebSocket/HTTP/MQTT/ONVIF/RTSP
--   5. 更新 session_type 枚举: 移除 MIRROR/FILE，保留 CONTROL/MONITOR
-- ============================================

-- 1. 删除 os_type 字段（手机功能已全面移除）
ALTER TABLE `sp_device` DROP COLUMN `os_type`;

-- 2. 更新 device_type 字段注释
ALTER TABLE `sp_device` MODIFY COLUMN `device_type` VARCHAR(32) NOT NULL COMMENT '设备主类型: IOT-空间智控, MONITOR-监控安防, PERIPHERAL-外设接入';

-- 3. 更新 sub_type 字段注释
ALTER TABLE `sp_device` MODIFY COLUMN `sub_type` VARCHAR(32) DEFAULT NULL COMMENT '设备子类型: LIGHT/AC/LOCK/CURTAIN/SENSOR/CAMERA/NVR/SCANNER/PRINTER/PC/SPEAKER/CARD_READER';

-- 4. 更新 connection_type 字段注释
ALTER TABLE `sp_device` MODIFY COLUMN `connection_type` VARCHAR(32) DEFAULT NULL COMMENT '连接方式: USB/WIFI/BT/NETWORK/Serial/WebSocket/HTTP/MQTT/ONVIF/RTSP';

-- 5. 更新 session_type 字段注释（移除投屏和文件传输会话类型）
ALTER TABLE `sp_device_session` MODIFY COLUMN `session_type` VARCHAR(32) NOT NULL COMMENT '会话类型: CONTROL-设备控制, MONITOR-监控预览';

-- 6. sp_device 表注释更新
ALTER TABLE `sp_device` COMMENT = '设备档案表（V-3.2: 移除移动终端，MEDIA改为MONITOR）';

-- ============================================
-- V-3.3 数据库变更脚本（2026-06-16） 未执行
-- 说明:
--   1. 创建设备子类型字典 device_sub_type
--   2. 更新 sp_device 表 sub_type 字段注释（同步最新子类型枚举）
-- ============================================

-- 1. 插入字典主表（使用变量避免子查询问题，id 使用雪花算法风格避免冲突）
SET @device_sub_type_dict_id = 2063874604917112835;

INSERT INTO `sp_dict` (`id`, `dict_code`, `dict_name`, `description`, `status`, `sort`) VALUES
(@device_sub_type_dict_id, 'device_sub_type', '设备子类型', '设备子类型字典，按主类型分组维护', 1, 10)
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name), description = VALUES(description), status = VALUES(status), sort = VALUES(sort);

-- 2. 插入字典项（sp_dict_item.id 同样无 AUTO_INCREMENT，必须显式指定 id）
INSERT INTO `sp_dict_item` (`id`, `dict_id`, `item_code`, `item_name`, `item_value`, `status`, `sort`) VALUES
(2063874604917113001, @device_sub_type_dict_id, 'LIGHT', '照明', '{"group":"IOT"}', 1, 1),
(2063874604917113002, @device_sub_type_dict_id, 'FRESH_AC', '新风空调', '{"group":"IOT"}', 1, 2),
(2063874604917113003, @device_sub_type_dict_id, 'SMART_DOOR', '智能门窗', '{"group":"IOT"}', 1, 3),
(2063874604917113004, @device_sub_type_dict_id, 'SENSOR', '传感器', '{"group":"IOT"}', 1, 4),
(2063874604917113005, @device_sub_type_dict_id, 'CAMERA', '摄像头', '{"group":"MONITOR"}', 1, 5),
(2063874604917113006, @device_sub_type_dict_id, 'ALARM', '报警', '{"group":"MONITOR"}', 1, 6),
(2063874604917113007, @device_sub_type_dict_id, 'STORAGE', '存储', '{"group":"MONITOR"}', 1, 7),
(2063874604917113008, @device_sub_type_dict_id, 'PRINTER', '打印机', '{"group":"PERIPHERAL"}', 1, 8),
(2063874604917113009, @device_sub_type_dict_id, 'SPEAKER', '语音播报', '{"group":"PERIPHERAL"}', 1, 9),
(2063874604917113010, @device_sub_type_dict_id, 'AIO', '一体机', '{"group":"PERIPHERAL"}', 1, 10),
(2063874604917113011, @device_sub_type_dict_id, 'CARD_READER', '读卡器', '{"group":"PERIPHERAL"}', 1, 11),
(2063874604917113012, @device_sub_type_dict_id, 'SCANNER', '扫码枪', '{"group":"PERIPHERAL"}', 1, 12),
(2063874604917113013, @device_sub_type_dict_id, 'CASHIER', '收银机', '{"group":"PERIPHERAL"}', 1, 13),
(2063874604917113014, @device_sub_type_dict_id, 'TICKET_PRINTER', '小票机', '{"group":"PERIPHERAL"}', 1, 14),
(2063874604917113015, @device_sub_type_dict_id, 'ATTENDANCE', '考勤机', '{"group":"PERIPHERAL"}', 1, 15)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name), item_value = VALUES(item_value), status = VALUES(status), sort = VALUES(sort);

-- 3. 更新 sp_device 表 sub_type 字段注释
ALTER TABLE `sp_device` MODIFY COLUMN `sub_type` VARCHAR(32) DEFAULT NULL COMMENT '设备子类型: LIGHT/FRESH_AC/SMART_DOOR/SENSOR/CAMERA/ALARM/STORAGE/PRINTER/SPEAKER/AIO/CARD_READER/SCANNER/CASHIER/TICKET_PRINTER/ATTENDANCE';

-- ============================================
-- V-4.0 数据库变更脚本（2026-06-20） 未执行
-- 说明:
--   1. 删除员工模块相关表: sp_staff, sp_attendance
--   2. 删除房间模块相关表: sp_room
--   3. 删除商品模块相关表: sp_product
--   4. 删除订单模块相关表: sp_order
--   5. 删除设备中心 room_id 字段（房间模块已移除）
--   6. 更新策略配置表 category 字段注释
-- ============================================

-- 1. 删除设备中心 room_id 字段
ALTER TABLE `sp_device` DROP COLUMN `room_id`;
ALTER TABLE `sp_device` DROP INDEX `idx_room_id`;

-- 2. 删除员工模块表
DROP TABLE IF EXISTS `sp_attendance`;
DROP TABLE IF EXISTS `sp_staff`;

-- 3. 删除房间模块表
DROP TABLE IF EXISTS `sp_room`;

-- 4. 删除商品模块表
DROP TABLE IF EXISTS `sp_product`;

-- 5. 删除订单模块表
DROP TABLE IF EXISTS `sp_order`;

-- 6. 更新策略配置表 category 字段注释
ALTER TABLE `sp_strategy_config` MODIFY COLUMN `category` VARCHAR(32) DEFAULT 'SYSTEM' COMMENT '策略分类: MEMBER-会员, PAYMENT-支付, DEVICE-设备, SYSTEM-系统';


-- ============================================
-- V-5.0 数据库变更脚本（2026-06-21）
-- 说明:
--   1. 新增调度中心模块表: sp_project, sp_project_run_record
--   2. 新增项目相关字典: project_language, project_source, project_status, project_scale
-- ============================================

-- 1. 项目主表
CREATE TABLE IF NOT EXISTS `sp_project` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成，全局唯一）',
    `project_name` VARCHAR(64) NOT NULL COMMENT '项目名称',
    `project_code` VARCHAR(32) NOT NULL COMMENT '项目代号（业务唯一标识）',
    `language` VARCHAR(32) DEFAULT NULL COMMENT '开发语言（字典 project_language）',
    `source` TINYINT DEFAULT NULL COMMENT '项目来源（字典 project_source）: 1-gitlab 2-gitee 3-自研 4-本机 5-公司 6-其他',
    `status` TINYINT DEFAULT 1 COMMENT '项目状态（字典 project_status）: 1-待开发 2-开发中 3-已上线 4-维护中 5-已归档',
    `scale` TINYINT DEFAULT NULL COMMENT '项目规模（字典 project_scale）: 1-微小 2-小 3-中 4-大 5-特大',
    `frontend_arch` VARCHAR(32) DEFAULT NULL COMMENT '前端架构（如 Vue/React/Angular/Thymeleaf）',
    `backend_arch` VARCHAR(32) DEFAULT NULL COMMENT '后端架构（如 Spring Boot/Django/Flask）',
    `database_arch` VARCHAR(32) DEFAULT NULL COMMENT '数据库架构（如 MySQL/PostgreSQL/MongoDB）',
    `local_path` VARCHAR(255) NOT NULL COMMENT '项目在本机中的位置',
    `access_url` VARCHAR(255) DEFAULT NULL COMMENT '启动后访问地址（URL 或 exe 路径）',
    `tools_json` JSON DEFAULT NULL COMMENT '工具配置数组 [{name, path, version, remark}]',
    `steps_json` JSON DEFAULT NULL COMMENT '启动步骤数组 [{name, command, sort, autoRun}]',
    `description` TEXT DEFAULT NULL COMMENT '项目简介',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `verify_status` TINYINT DEFAULT 0 COMMENT '验证状态: 0-未验证 1-验证通过 2-验证失败',
    `verify_msg` VARCHAR(255) DEFAULT NULL COMMENT '验证失败原因',
    `analysis_json` LONGTEXT DEFAULT NULL COMMENT '项目技术画像 JSON（语言、框架、运行时、依赖等）',
    `run_status` TINYINT DEFAULT 0 COMMENT '运行状态: 0-未运行 1-运行中 2-启动中 3-停止中',
    `last_pid` BIGINT DEFAULT NULL COMMENT '最后启动的进程PID',
    `last_start_time` DATETIME DEFAULT NULL COMMENT '最后启动时间',
    `last_stop_time` DATETIME DEFAULT NULL COMMENT '最后停止时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_project_code` (`project_code`),
    KEY `idx_language` (`language`),
    KEY `idx_status` (`status`),
    KEY `idx_run_status` (`run_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目档案表（调度中心）';

-- 2. 项目运行记录表
CREATE TABLE IF NOT EXISTS `sp_project_run_record` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `project_id` BIGINT NOT NULL COMMENT '项目ID（关联 sp_project.id）',
    `action` TINYINT NOT NULL COMMENT '操作类型: 1-启动 2-停止 3-验证',
    `pid` BIGINT DEFAULT NULL COMMENT '进程PID',
    `result` TINYINT DEFAULT NULL COMMENT '结果: 1-成功 2-失败',
    `message` VARCHAR(255) DEFAULT NULL COMMENT '结果信息',
    `duration` INT DEFAULT NULL COMMENT '启动耗时（毫秒）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目运行记录表';

-- 3. 插入项目相关字典（id 使用雪花算法固定值，避免会话变量失效）
INSERT INTO `sp_dict` (`id`, `dict_code`, `dict_name`, `description`, `status`, `sort`) VALUES
(2063874604917114001, 'project_language', '开发语言', '项目开发语言字典', 1, 20)
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name), description = VALUES(description), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict_item` (`id`, `dict_id`, `item_code`, `item_name`, `item_value`, `status`, `sort`) VALUES
(2063874604917114101, 2063874604917114001, 'JAVA', 'Java', '1', 1, 1),
(2063874604917114102, 2063874604917114001, 'PYTHON', 'Python', '2', 1, 2),
(2063874604917114103, 2063874604917114001, 'CPP', 'C++', '3', 1, 3),
(2063874604917114104, 2063874604917114001, 'NODEJS', 'Node.js', '4', 1, 4),
(2063874604917114105, 2063874604917114001, 'GO', 'Go', '5', 1, 5),
(2063874604917114106, 2063874604917114001, 'RUST', 'Rust', '6', 1, 6),
(2063874604917114107, 2063874604917114001, 'CSHARP', 'C#', '7', 1, 7),
(2063874604917114108, 2063874604917114001, 'OTHER', '其他', '8', 1, 8)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name), item_value = VALUES(item_value), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict` (`id`, `dict_code`, `dict_name`, `description`, `status`, `sort`) VALUES
(2063874604917114002, 'project_source', '项目来源', '项目来源字典', 1, 21)
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name), description = VALUES(description), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict_item` (`id`, `dict_id`, `item_code`, `item_name`, `item_value`, `status`, `sort`) VALUES
(2063874604917114201, 2063874604917114002, 'LOCAL', '本机', '1', 1, 1),
(2063874604917114202, 2063874604917114002, 'SELF', '自研', '2', 1, 2),
(2063874604917114203, 2063874604917114002, 'COMPANY', '公司', '3', 1, 3),
(2063874604917114204, 2063874604917114002, 'GITHUB', 'GitHub', '4', 1, 4),
(2063874604917114205, 2063874604917114002, 'GITLAB', 'GitLab', '5', 1, 5),
(2063874604917114206, 2063874604917114002, 'GITEE', 'Gitee', '6', 1, 6),
(2063874604917114207, 2063874604917114002, 'GITCODE', 'GitCode', '7', 1, 7),
(2063874604917114208, 2063874604917114002, 'CODEUP', 'Codeup', '8', 1, 8),
(2063874604917114209, 2063874604917114002, 'MAVEN', 'MAVEN', '9', 1, 9),
(2063874604917114210, 2063874604917114002, 'OTHER', '其他', '10', 1, 10)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name), item_value = VALUES(item_value), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict` (`id`, `dict_code`, `dict_name`, `description`, `status`, `sort`) VALUES
(2063874604917114003, 'project_status', '项目状态', '项目状态字典', 1, 22)
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name), description = VALUES(description), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict_item` (`id`, `dict_id`, `item_code`, `item_name`, `item_value`, `status`, `sort`) VALUES
(2063874604917114301, 2063874604917114003, 'PENDING', '待开发', '1', 1, 1),
(2063874604917114302, 2063874604917114003, 'DEVELOPING', '开发中', '2', 1, 2),
(2063874604917114303, 2063874604917114003, 'ONLINE', '已上线', '3', 1, 3),
(2063874604917114304, 2063874604917114003, 'MAINTENANCE', '维护中', '4', 1, 4),
(2063874604917114305, 2063874604917114003, 'ARCHIVED', '已归档', '5', 1, 5)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name), item_value = VALUES(item_value), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict` (`id`, `dict_code`, `dict_name`, `description`, `status`, `sort`) VALUES
(2063874604917114004, 'project_scale', '项目规模', '项目规模字典', 1, 23)
ON DUPLICATE KEY UPDATE dict_name = VALUES(dict_name), description = VALUES(description), status = VALUES(status), sort = VALUES(sort);

INSERT INTO `sp_dict_item` (`id`, `dict_id`, `item_code`, `item_name`, `item_value`, `status`, `sort`) VALUES
(2063874604917114401, 2063874604917114004, 'TINY', '微小', '1', 1, 1),
(2063874604917114402, 2063874604917114004, 'SMALL', '小', '2', 1, 2),
(2063874604917114403, 2063874604917114004, 'MEDIUM', '中', '3', 1, 3),
(2063874604917114404, 2063874604917114004, 'LARGE', '大', '4', 1, 4),
(2063874604917114405, 2063874604917114004, 'HUGE', '特大', '5', 1, 5)
ON DUPLICATE KEY UPDATE item_name = VALUES(item_name), item_value = VALUES(item_value), status = VALUES(status), sort = VALUES(sort);

-- ============================================
-- V-5.2 数据库变更脚本（2026-06-23）
-- 说明:
--   1. sp_project 表去掉 frontend_arch, backend_arch, database_arch, access_url 字段
--   2. sp_project 表增加 readme 富文本字段
--   3. sp_project 表 source 字段改为 NOT NULL，默认 4（本机）
--   4. 新建 sp_project_attachment 项目附件表
-- ============================================

-- 1. 删除废弃字段
ALTER TABLE `sp_project` DROP COLUMN `frontend_arch`;
ALTER TABLE `sp_project` DROP COLUMN `backend_arch`;
ALTER TABLE `sp_project` DROP COLUMN `database_arch`;
ALTER TABLE `sp_project` DROP COLUMN `access_url`;

-- 2. 增加 README 富文字段
ALTER TABLE `sp_project` ADD COLUMN `readme` TEXT DEFAULT NULL COMMENT 'README 富文本（核心功能、技术栈、启动说明）';

-- 3. source 字段改为非空，默认本机
ALTER TABLE `sp_project` MODIFY COLUMN `source` TINYINT NOT NULL DEFAULT 4 COMMENT '项目来源（字典 project_source）: 1-gitlab 2-gitee 3-自研 4-本机 5-公司 6-其他';

-- 4. 新建通用附件表（支持所有业务模块）
DROP TABLE IF EXISTS `sp_project_attachment`;

CREATE TABLE IF NOT EXISTS `sp_attachment` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成，全局唯一）',
    `biz_id` BIGINT NOT NULL COMMENT '业务ID（关联各业务表主键）',
    `biz_type` VARCHAR(32) NOT NULL COMMENT '业务类型（如 project/member/device 等）',
    `file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_type` VARCHAR(64) DEFAULT NULL COMMENT '文件类型（MIME Type）',
    `file_size` BIGINT DEFAULT 0 COMMENT '文件大小（字节）',
    `file_data` LONGBLOB DEFAULT NULL COMMENT '文件二进制数据（数据库存储时使用）',
    `storage_type` VARCHAR(16) DEFAULT 'db' COMMENT '存储方式: db-数据库, local-本地磁盘, oss-阿里云OSS, minio-MinIO',
    `bucket_name` VARCHAR(64) DEFAULT NULL COMMENT '桶名称（OSS/MinIO 时使用）',
    `object_key` VARCHAR(512) DEFAULT NULL COMMENT '对象键（OSS/MinIO 时使用）',
    `file_path` VARCHAR(512) DEFAULT NULL COMMENT '文件路径或访问URL（本地/OSS/MinIO 时使用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_biz` (`biz_id`, `biz_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通用附件表';

-- ============================================
-- V-5.4 数据库变更脚本（2026-06-24）
-- 说明:
--   1. sp_project 表 steps_json 拆分为 startup_steps_json + stop_steps_json
--   2. sp_project 表恢复 access_url 字段（VARCHAR(500)）
--   3. sp_project 表 local_path 放宽为可选，长度改为 200
--   4. sp_project 表 description 长度改为 200
--   5. 删除已废弃的 steps_json 字段（数据已迁移到 startup_steps_json）
-- ============================================

-- 1. 新增启动步骤和停止步骤独立字段
ALTER TABLE `sp_project` ADD COLUMN `startup_steps_json` TEXT DEFAULT NULL COMMENT '启动步骤 JSON 数组' AFTER `tools_json`;
ALTER TABLE `sp_project` ADD COLUMN `stop_steps_json` TEXT DEFAULT NULL COMMENT '停止步骤 JSON 数组' AFTER `startup_steps_json`;

-- 2. 恢复访问地址字段（V-5.2 误删，V-5.4 恢复并扩宽）
ALTER TABLE `sp_project` ADD COLUMN `access_url` VARCHAR(500) DEFAULT NULL COMMENT '启动后访问地址（URL 或 exe 路径）' AFTER `description`;

-- 3. 调整字段长度限制
ALTER TABLE `sp_project` MODIFY COLUMN `local_path` VARCHAR(200) DEFAULT NULL COMMENT '项目在本机中的位置（可选，为空时回退到当前目录 .）';
ALTER TABLE `sp_project` MODIFY COLUMN `description` VARCHAR(200) DEFAULT NULL COMMENT '项目简介';

-- 4. 更新 verify_status 字段注释（语义细化）
ALTER TABLE `sp_project` MODIFY COLUMN `verify_status` TINYINT DEFAULT 0 COMMENT '验证状态: 0-未配置/待验证, 1-验证通过, 2-验证失败';

-- 5. 删除已废弃的 steps_json 字段（确认 startup_steps_json 已填充后再执行）
-- ALTER TABLE `sp_project` DROP COLUMN `steps_json`;

-- 6. 更新表注释
ALTER TABLE `sp_project` COMMENT = '项目档案表';

-- V-5.1 项目技术画像持久化（对已初始化数据库执行一次）
SET @dbname = DATABASE();
SET @tablename = 'sp_project';
SET @columnname = 'analysis_json';
SET @preparedStatement = (SELECT IF(
  (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE table_name = @tablename AND table_schema = @dbname AND column_name = @columnname) > 0,
  'SELECT 1',
  'ALTER TABLE `sp_project` ADD COLUMN `analysis_json` LONGTEXT DEFAULT NULL COMMENT ''项目技术画像 JSON（语言、框架、运行时、依赖等）'' AFTER `verify_msg`'
));
PREPARE addProjectAnalysisColumn FROM @preparedStatement;
EXECUTE addProjectAnalysisColumn;
DEALLOCATE PREPARE addProjectAnalysisColumn;

-- ============================================
-- V-5.5 数据库变更脚本（2026-06-25）
-- 说明:
--   1. 新增知识宝库模块相关表（sp_knowledge_category、sp_knowledge_item）
--   2. 新增菜单配置策略 menu_config，默认菜单顺序：
--      工作台 → 知识宝库 → 项目总控 → 设备中心 → 会员管理 → 数据看板 → 策略配置
-- ============================================

-- 1. 知识分类表
CREATE TABLE IF NOT EXISTS `sp_knowledge_category` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `category_name` VARCHAR(64) NOT NULL COMMENT '分类名称',
    `category_code` VARCHAR(64) NOT NULL COMMENT '分类编码（业务唯一标识）',
    `theme_tint` VARCHAR(32) DEFAULT NULL COMMENT '领地色调偏移（存储主题变量名，如 primary / accent / secondary）',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `icon` VARCHAR(64) DEFAULT NULL COMMENT 'Element Plus 图标名',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识分类表';

-- 2. 知识条目表
CREATE TABLE IF NOT EXISTS `sp_knowledge_item` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `category_id` BIGINT NOT NULL COMMENT '所属分类ID（关联 sp_knowledge_category.id）',
    `title` VARCHAR(128) NOT NULL COMMENT '知识标题',
    `content` TEXT DEFAULT NULL COMMENT '正文内容（HTML富文本）',
    `item_type` VARCHAR(32) DEFAULT 'NOTE' COMMENT '条目类型：NOTE-文字笔记 / PDF-PDF文档 / IMAGE-图片 / AUDIO-音频 / VIDEO-视频 / LINK-链接',
    `file_url` VARCHAR(500) DEFAULT NULL COMMENT '附件文件URL',
    `thumbnail_url` VARCHAR(500) DEFAULT NULL COMMENT '缩略图URL',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签数组（JSON格式）',
    `is_favorite` TINYINT DEFAULT 0 COMMENT '是否收藏（0-否, 1-是）',
    `is_pinned` TINYINT DEFAULT 0 COMMENT '是否置顶（0-否, 1-是）',
    `note_count` INT DEFAULT 0 COMMENT '批注笔记数量',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-归档, 1-正常）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_item_type` (`item_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识条目表';

-- 3. 菜单配置策略更新（知识宝库入口默认可见并加入快捷入口）
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('menu_config', '菜单配置', 'CONFIG', 'SYSTEM', 3, '{"menus":[{"path":"workbench","visible":true,"quickEntry":false},{"path":"knowledge","visible":true,"quickEntry":true},{"path":"dispatch","visible":true,"quickEntry":true},{"path":"device","visible":true,"quickEntry":true},{"path":"member","visible":true,"quickEntry":true},{"path":"dashboard","visible":true,"quickEntry":true},{"path":"strategy","visible":true,"quickEntry":true}]}', '菜单显隐、排序与快捷入口配置', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), strategy_name = VALUES(strategy_name), sort = VALUES(sort);

-- ============================================
-- V-5.6 数据库变更脚本（2026-06-25）
-- 说明:
--   1. 知识条目表 category_id 放宽为可选，允许未分类条目
-- ============================================

ALTER TABLE `sp_knowledge_item` MODIFY COLUMN `category_id` BIGINT DEFAULT NULL COMMENT '所属分类ID（关联 sp_knowledge_category.id，可选）';

-- ============================================
-- V-5.7 数据库变更脚本（2026-06-25）
-- 说明:
--   1. 知识分类表添加 parent_id 支持层级结构
--   2. 添加索引优化树形查询
-- ============================================

ALTER TABLE `sp_knowledge_category` ADD COLUMN `parent_id` BIGINT DEFAULT NULL COMMENT '父分类ID' AFTER `category_code`;
CREATE INDEX `idx_parent_id` ON `sp_knowledge_category` (`parent_id`);

-- ============================================
-- V-5.8 数据库变更脚本（2026-06-25）
-- 说明:
--   1. 知识条目表新增 cover_id 封面附件 ID 字段
--   2. 用于区分封面图片与普通附件
-- ============================================

ALTER TABLE `sp_knowledge_item` ADD COLUMN `cover_id` BIGINT DEFAULT NULL COMMENT '封面附件ID（关联 sp_attachment.id）' AFTER `thumbnail_url`;

-- ============================================
-- V-5.9 数据库变更脚本（2026-06-25）
-- 说明:
--   1. 新增收藏分类表 sp_knowledge_favorite_category
--   2. 知识条目表新增 favorite_category_id 字段，关联收藏分类
--   3. 支持收藏分类管理（无父子级，扁平结构）
--   4. 收藏分类与目录分类删除策略：物理删除，不保留已删除数据
--   5. 删除校验：收藏分类下有关联条目时禁止删除；目录分类或其子分类下有关联条目时禁止删除；无关联条目时级联删除子分类
-- 注意:
--   已执行过本版本脚本的环境，如 favorite_category_id 字段已存在，跳过 ALTER TABLE 语句即可
-- ============================================

-- 1. 收藏分类表（扁平结构，无父子级）
CREATE TABLE IF NOT EXISTS `sp_knowledge_favorite_category` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `category_name` VARCHAR(64) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识收藏分类表';

-- 2. 知识条目表增加收藏分类关联字段（如字段已存在则跳过）
-- 已部署环境若执行报错 Duplicate column name，说明已执行过，无需重复执行
ALTER TABLE `sp_knowledge_item` ADD COLUMN `favorite_category_id` BIGINT DEFAULT NULL COMMENT '收藏分类ID（关联 sp_knowledge_favorite_category.id）' AFTER `is_favorite`;

-- 3. 插入默认收藏分类「全部收藏」（id=0 表示系统默认，不可删除编辑）
INSERT INTO `sp_knowledge_favorite_category` (`id`, `category_name`, `sort`) VALUES
(0, '全部收藏', 0)
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name), sort = VALUES(sort);

-- ============================================
-- V-6.0 数据库变更脚本（2026-08-07）
-- 说明:
--   1. 新增帕斯沃德（密码管理）表 sp_password_entry
--   2. 新增创意工坊表 sp_creative_work
--   3. 更新菜单配置策略，新增帕斯沃德、创意工坊、智慧空间菜单
--   4. 功能：帕斯沃德用于安全管理各网站/应用账号密码；创意工坊用于创意工具管理
-- 变更人：NexSphere
-- ============================================

-- 1. 帕斯沃德密码管理表
CREATE TABLE IF NOT EXISTS `sp_password_entry` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `app_name` VARCHAR(128) NOT NULL COMMENT '应用/网站名称',
    `app_url` VARCHAR(500) DEFAULT NULL COMMENT '应用/网站地址',
    `login_account` VARCHAR(255) DEFAULT NULL COMMENT '登录账号',
    `login_password` TEXT NOT NULL COMMENT '登录密码（前端AES加密后存储，后端不存储明文）',
    `password_hint` VARCHAR(255) DEFAULT NULL COMMENT '密码提示信息（可选）',
    `status` TINYINT DEFAULT 1 COMMENT '账号状态：1-在用, 2-失效, 3-密码过期, 4-停用',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_app_name` (`app_name`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='帕斯沃德密码管理表';

-- 2. 创意工坊表
CREATE TABLE IF NOT EXISTS `sp_creative_work` (
    `id` BIGINT NOT NULL COMMENT '主键ID（雪花算法生成）',
    `title` VARCHAR(128) NOT NULL COMMENT '创意工具标题',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '创意工具简介',
    `work_type` VARCHAR(32) DEFAULT 'TOOL' COMMENT '类型：TOOL-工具应用, PAGE-页面应用, LINK-外部链接',
    `cover_url` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `file_url` VARCHAR(500) DEFAULT NULL COMMENT '上传文件URL',
    `file_name` VARCHAR(255) DEFAULT NULL COMMENT '上传文件名',
    `content` TEXT DEFAULT NULL COMMENT '工具内容（HTML/JSON等）',
    `tool_key` VARCHAR(64) DEFAULT NULL COMMENT '内置工具标识（如 json-formatter, uuid-generator 等）',
    `sort` INT DEFAULT 0 COMMENT '排序权重（越小越靠前）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用, 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（自动填充）',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动填充）',
    `create_user` BIGINT DEFAULT NULL COMMENT '创建人ID（0表示系统）',
    `update_user` BIGINT DEFAULT NULL COMMENT '更新人ID（0表示系统）',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标志: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_work_type` (`work_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='创意工坊表';

-- 3. 菜单配置策略更新（新增帕斯沃德、创意工坊、智慧空间菜单）
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('menu_config', '菜单配置', 'CONFIG', 'SYSTEM', 3, '{"menus":[{"path":"workbench","visible":true,"quickEntry":false},{"path":"smart-space","visible":true,"quickEntry":false},{"path":"knowledge","visible":true,"quickEntry":true},{"path":"dispatch","visible":true,"quickEntry":true},{"path":"device","visible":true,"quickEntry":true},{"path":"member","visible":true,"quickEntry":true},{"path":"password","visible":true,"quickEntry":false},{"path":"workshop","visible":true,"quickEntry":false},{"path":"dashboard","visible":true,"quickEntry":true},{"path":"strategy","visible":true,"quickEntry":true}]}', '菜单显隐、排序与快捷入口配置', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), strategy_name = VALUES(strategy_name), sort = VALUES(sort);

-- 4. 新增默认创意工具（JSON美化器、UUID生成器、时间戳转换、CRON表达式）
INSERT INTO `sp_creative_work` (`id`, `title`, `description`, `work_type`, `tool_key`, `sort`, `status`) VALUES
(1, 'JSON 美化/格式化', 'JSON 格式美化、压缩与校验工具', 'application', 'json-formatter', 1, 1),
(2, 'UUID 生成器', '批量生成 UUID v4，支持多种格式选项', 'application', 'uuid-generator', 2, 1),
(3, '时间戳转换', '时间戳与日期格式互转，支持快捷操作', 'application', 'timestamp-converter', 3, 1),
(4, 'CRON 表达式构建器', '可视化生成和解析 CRON 表达式', 'application', 'cron-builder', 4, 1);

-- 5. 为现有表添加 tool_key 字段（兼容已存在的表）
SET @dbname = DATABASE();
SET @tablename = 'sp_creative_work';
SET @columnname = 'tool_key';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN `', @columnname, '` VARCHAR(64) DEFAULT NULL COMMENT ''内置工具标识（如 json-formatter, uuid-generator 等）'' AFTER `content`')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- ============================================
-- V-6.2 数据库变更脚本（2026-08-07）
-- 说明:
--   1. 新增帕斯沃德空闲锁定策略 password_idle_timeout
--   2. 新增「智能策略配置」分类 INTELLIGENT，将 AI/ASR 相关策略从 SYSTEM 迁移至 INTELLIGENT
--   3. 涉及策略：ai_chat_strategy、ai_vendor_strategy、asr_config
-- 变更人：NexSphere
-- ============================================

-- 1. 新增帕斯沃德空闲锁定策略
INSERT INTO `sp_strategy_config` (`strategy_key`, `strategy_name`, `strategy_type`, `category`, `sort`, `config_value`, `description`, `status`) VALUES
('password_idle_timeout', '帕斯沃德空闲锁定', 'SWITCH', 'SYSTEM', 3, '{"enabled":true,"timeout":60}', '帕斯沃德密码管理空闲自动锁定时间配置，最小15秒，关闭则不自动锁定', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), strategy_name = VALUES(strategy_name), sort = VALUES(sort);

-- 2. 将 AI/ASR 相关策略从 SYSTEM 分类迁移至 INTELLIGENT（智能策略配置）
UPDATE `sp_strategy_config` SET `category` = 'INTELLIGENT', `sort` = 1 WHERE `strategy_key` = 'ai_chat_strategy';
UPDATE `sp_strategy_config` SET `category` = 'INTELLIGENT', `sort` = 2 WHERE `strategy_key` = 'ai_vendor_strategy';
UPDATE `sp_strategy_config` SET `category` = 'INTELLIGENT', `sort` = 3 WHERE `strategy_key` = 'asr_config';

