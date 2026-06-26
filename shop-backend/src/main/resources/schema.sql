-- ========================================
-- 购物网站数据库建表SQL
-- 数据库名: shop_db
-- 请先执行: CREATE DATABASE shop_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- ========================================

SET NAMES utf8mb4;
USE shop_db;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`     VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`     VARCHAR(255) NOT NULL COMMENT '加密密码',
    `email`        VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    `phone`        VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `nickname`     VARCHAR(200)  DEFAULT NULL COMMENT '昵称',
    `avatar`       VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `role`         TINYINT      NOT NULL DEFAULT 0 COMMENT '角色: 0-普通用户 1-管理员',
    `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    `deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除',
    `created_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`         VARCHAR(50) NOT NULL COMMENT '分类名称',
    `description`  VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `icon`         VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
    `sort`         INT         NOT NULL DEFAULT 0 COMMENT '排序',
    `deleted`      TINYINT     NOT NULL DEFAULT 0,
    `created_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id`           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `category_id`  BIGINT         NOT NULL COMMENT '分类ID',
    `name`         VARCHAR(200)   NOT NULL COMMENT '商品名称',
    `description`  TEXT           DEFAULT NULL COMMENT '商品描述',
    `price`        DECIMAL(10,2)  NOT NULL COMMENT '价格',
    `stock`        INT            NOT NULL DEFAULT 0 COMMENT '库存',
    `image`        VARCHAR(255)   DEFAULT NULL COMMENT '主图URL',
    `status`       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态: 0-下架 1-上架',
    `sales`        INT            NOT NULL DEFAULT 0 COMMENT '销量',
    `deleted`      TINYINT        NOT NULL DEFAULT 0,
    `created_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_time` DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 购物车表
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
    `id`           BIGINT  NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
    `user_id`      BIGINT  NOT NULL COMMENT '用户ID',
    `product_id`   BIGINT  NOT NULL COMMENT '商品ID',
    `quantity`     INT     NOT NULL DEFAULT 1 COMMENT '数量',
    `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 地址表
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id`      BIGINT       NOT NULL COMMENT '用户ID',
    `receiver`     VARCHAR(50)  NOT NULL COMMENT '收货人',
    `phone`        VARCHAR(20)  NOT NULL COMMENT '手机号',
    `province`     VARCHAR(50)  NOT NULL COMMENT '省',
    `city`         VARCHAR(50)  NOT NULL COMMENT '市',
    `district`     VARCHAR(50)  NOT NULL COMMENT '区',
    `detail`       VARCHAR(200) NOT NULL COMMENT '详细地址',
    `is_default`   TINYINT      NOT NULL DEFAULT 0 COMMENT '是否默认: 0-否 1-是',
    `created_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 订单表
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`      VARCHAR(50)    NOT NULL UNIQUE COMMENT '订单号',
    `user_id`       BIGINT         NOT NULL COMMENT '用户ID',
    `total_amount`  DECIMAL(10,2)  NOT NULL COMMENT '订单总金额',
    `status`        TINYINT        NOT NULL DEFAULT 0 COMMENT '状态: 0-待付款 1-待发货 2-待收货 3-已完成 4-已取消',
    `receiver`      VARCHAR(50)    NOT NULL COMMENT '收货人',
    `phone`         VARCHAR(20)    NOT NULL COMMENT '手机号',
    `address`       VARCHAR(300)   NOT NULL COMMENT '收货地址',
    `remark`        VARCHAR(200)   DEFAULT NULL COMMENT '备注',
    `pay_time`      DATETIME       DEFAULT NULL COMMENT '支付时间',
    `deleted`       TINYINT        NOT NULL DEFAULT 0,
    `created_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_time`  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_user` (`user_id`),
    INDEX `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS `order_item` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    `order_id`     BIGINT        NOT NULL COMMENT '订单ID',
    `product_id`   BIGINT        NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200)  NOT NULL COMMENT '商品名称快照',
    `product_image`VARCHAR(255)  DEFAULT NULL COMMENT '商品图片快照',
    `price`        DECIMAL(10,2) NOT NULL COMMENT '购买单价快照',
    `quantity`     INT           NOT NULL COMMENT '数量',
    PRIMARY KEY (`id`),
    INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ========================================
-- 初始数据
-- ========================================

-- 初始管理员账号 (密码: admin123，启动时由 PasswordInitRunner 自动加密)
INSERT INTO `user` (`username`, `password`, `email`, `nickname`, `role`, `status`) VALUES
('admin', 'admin123', 'admin@shop.com', 'Admin', 1, 1);

-- 商品分类
INSERT INTO `category` (`name`, `description`, `icon`, `sort`) VALUES
('手机', '各大品牌智能手机', '📱', 1),
('电脑', '笔记本电脑、台式机、显示器', '💻', 2),
('耳机', '有线耳机、无线蓝牙耳机', '🎧', 3),
('手表', '智能手表、运动手环', '⌚', 4),
('运动鞋', '跑步鞋、篮球鞋、休闲运动鞋', '👟', 5);

-- 商品数据（每类5个）
INSERT INTO `product` (`category_id`, `name`, `description`, `price`, `stock`, `image`, `status`, `sales`) VALUES
-- 手机 (category_id=1)
(1, 'Pro Max 5G 旗舰手机', '搭载A18仿生芯片，6.7英寸超视网膜XDR显示屏，4800万像素三摄系统，支持5G网络，钛金属边框设计，续航持久', 6999.00, 200, '/images/手机1.png', 1, 326),
(1, 'Neo 16 Pro 影像旗舰', '1亿像素四摄系统，骁龙8 Gen2处理器，6.78英寸2K AMOLED曲面屏，100W超级快充，5000mAh大电池', 3999.00, 350, '/images/手机2.png', 1, 518),
(1, 'Ultra Turbo 性能怪兽', '骁龙8 Gen3旗舰芯片，16GB+512GB超大存储，144Hz高刷电竞屏，120W闪充，游戏散热系统', 5499.00, 180, '/images/手机3.png', 1, 215),
(1, 'Lite SE 轻薄手机', '6.1英寸OLED屏幕，仅重168g超轻机身，A16芯片，双1200万像素，全系列配色可选', 1999.00, 500, '/images/手机4.png', 1, 872),
(1, 'Fold Z 折叠旗舰', '7.6英寸大屏折叠设计，旗舰芯片加持，多窗口分屏办公，5000万像素折叠态也能拍，钛合金铰链', 9999.00, 80, '/images/手机5.png', 1, 98),

-- 电脑 (category_id=2)
(2, 'MacBook Pro 16英寸', 'M3 Max芯片，36GB统一内存，1TB SSD，Liquid Retina XDR显示屏，长达22小时续航，专业级创作工具', 15999.00, 100, '/images/电脑1.png', 1, 156),
(2, 'ThinkPad X1 Carbon 商务本', 'i7-1365U处理器，16GB LPDDR5，512GB SSD，14英寸2.8K OLED屏，仅重1.12kg，通过MIL-STD-810H军规认证', 8999.00, 150, '/images/电脑2.png', 1, 203),
(2, 'ROG Strix 游戏本', 'i9-13980HX处理器，RTX 4060 8GB显卡，16英寸2560x1600 240Hz电竞屏，32GB DDR5内存，冰川散热系统', 7999.00, 120, '/images/电脑3.png', 1, 189),
(2, 'Surface Pro 9 二合一', '12代酷睿i5处理器，8GB+256GB，13英寸PixelSense Flow触控屏，支持手写笔，Windows 11系统', 6999.00, 200, '/images/电脑4.png', 1, 145),
(2, 'Dell U2723QE 27英寸4K显示器', '27英寸IPS Black面板，4K(3840x2160)分辨率，HDR600认证，98% DCI-P3色域，Type-C 90W供电，旋转升降支架', 3299.00, 300, '/images/电脑5.png', 1, 267),

-- 耳机 (category_id=3)
(3, 'AirPods Pro 2 主动降噪耳机', 'H3芯片驱动，2倍主动降噪，自适应通透模式，个性化空间音频，MagSafe充电盒，IPX4防水', 1899.00, 400, '/images/耳机1.png', 1, 1205),
(3, 'WH-1000XM5 头戴式降噪耳机', '行业顶级降噪，30小时超长续航，LDAC高解析音频，多点连接，自适应声音控制，仅重250g', 2499.00, 180, '/images/耳机2.png', 1, 432),
(3, 'FreeBuds Pro 3 半入耳式', '麒麟A2芯片，Hi-Res小金标认证，智慧降噪3.0，动态EQ均衡器，26小时总续航', 799.00, 600, '/images/耳机3.png', 1, 1567),
(3, 'QuietMax II 运动蓝牙耳机', 'IPX5级防水，蓝牙5.3低延迟，40dB深度降噪，10mm复合振膜，单次续航8小时', 599.00, 800, '/images/耳机4.png', 1, 2103),
(3, 'Studio3+ 监听级头戴耳机', '40mm铍振膜驱动单元，Hi-Res Audio认证，折叠便携设计，3.5mm+蓝牙双模，专业级监听体验', 1399.00, 250, '/images/耳机5.png', 1, 321),

-- 手表 (category_id=4)
(4, 'Watch Ultra 2 钛金属智能表', '49mm钛金属表壳，S9 SiP芯片，精准双频GPS，水深仪和水温传感器，36小时常规续航，100m防水', 6499.00, 100, '/images/手表1.png', 1, 178),
(4, 'Galaxy Watch 6 Classic 运动手表', '1.5英寸Super AMOLED圆形表盘，Exynos W930芯片，物理旋转表圈，GPS+心率+血氧监测，40小时续航', 2199.00, 250, '/images/手表2.png', 1, 456),
(4, 'Band 8 Pro 智能手环', '1.62英寸AMOLED全面屏，血氧饱和度监测，睡眠呼吸暂停检测，150+运动模式，15天超长续航', 299.00, 1000, '/images/手表3.png', 1, 3456),
(4, 'Watch SE 入门智能手表', '全天候视网膜显示屏，S8 SiP芯片，心率监测、睡眠追踪、跌倒检测，游泳防水50米，18小时续航', 1999.00, 200, '/images/手表4.png', 1, 534),
(4, 'GT 4 Classic 商务智能手表', '46mm不锈钢表壳，蓝宝石玻璃表面，AMOLED常亮屏，14天超长续航，100+运动模式，ECG心电图', 1599.00, 300, '/images/手表5.png', 1, 678),

-- 运动鞋 (category_id=5)
(5, 'Air Max 97 全掌气垫跑步鞋', '经典全掌可视Air气垫，金属银配色，Flyknit编织鞋面，华夫格橡胶外底，全天舒适缓震', 1099.00, 300, '/images/运动鞋1.png', 1, 876),
(5, 'Ultra Boost 23 跑鞋旗舰', 'Boost中底科技，Primeknit+鞋面自适应贴合，Continental橡胶大底，Linear Energy Push推进系统', 1199.00, 250, '/images/运动鞋2.png', 1, 654),
(5, 'AJ1 Retro High OG 经典篮球鞋', '经典高帮设计，皮革+合成材质鞋面，Air Sole气垫缓震，橡胶外底抓地力强，芝加哥配色', 1299.00, 150, '/images/运动鞋3.png', 1, 432),
(5, 'New Balance 990v6 美产休闲鞋', 'FuelCell中底科技，猪巴革+网布鞋面，ENCAP中底稳定支撑，Ortholite鞋垫，美产匠心工艺', 1499.00, 120, '/images/运动鞋4.png', 1, 298),
(5, 'Flyknit Racer 轻量竞速跑鞋', 'Flyknit一体编织鞋面，全掌ZoomX泡棉中底，仅重185g超轻量化，碳纤维板推进，竞速利器', 899.00, 400, '/images/运动鞋5.png', 1, 1123);
