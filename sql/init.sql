-- 校园二手交易平台初始化脚本
-- 在 MySQL 8.x 中执行：source 本文件，或复制到 Navicat/DBeaver 中运行

DROP DATABASE IF EXISTS second_hand_trade;
CREATE DATABASE second_hand_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE second_hand_trade;

CREATE TABLE `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(128) NOT NULL COMMENT '密码（SHA-256加密）',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    role VARCHAR(20) NOT NULL DEFAULT 'buyer' COMMENT '角色：buyer买家/seller卖家',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='用户表';

CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    seller_id BIGINT NOT NULL COMMENT '卖家用户ID',
    title VARCHAR(100) NOT NULL COMMENT '商品标题',
    description VARCHAR(1000) DEFAULT NULL COMMENT '商品描述',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存',
    cover VARCHAR(255) DEFAULT NULL COMMENT '封面图URL',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0下架/1上架',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_seller (seller_id),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='商品表';

CREATE TABLE `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(40) NOT NULL UNIQUE COMMENT '订单号',
    buyer_id BIGINT NOT NULL COMMENT '买家用户ID',
    seller_id BIGINT NOT NULL COMMENT '卖家用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待发货/1已发货/2已完成/3已取消',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_buyer (buyer_id),
    KEY idx_seller (seller_id)
) ENGINE=InnoDB COMMENT='订单主表';

CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_title VARCHAR(100) NOT NULL COMMENT '商品标题快照',
    price DECIMAL(10,2) NOT NULL COMMENT '成交单价',
    quantity INT NOT NULL COMMENT '购买数量',
    total_price DECIMAL(10,2) NOT NULL COMMENT '明细总价',
    KEY idx_order (order_id)
) ENGINE=InnoDB COMMENT='订单明细表';

CREATE TABLE message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    from_user_id BIGINT NOT NULL COMMENT '发送人用户ID',
    to_user_id BIGINT NOT NULL COMMENT '接收人用户ID',
    type VARCHAR(30) NOT NULL COMMENT '消息类型：new_order新订单/shipped已发货/completed已完成',
    content VARCHAR(255) NOT NULL COMMENT '消息内容',
    order_id BIGINT DEFAULT NULL COMMENT '关联订单ID',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0未读/1已读',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_to_user (to_user_id),
    KEY idx_order (order_id)
) ENGINE=InnoDB COMMENT='消息通知表';

-- 演示账号：密码均为 123456（数据库内为 SHA-256 加密结果）
INSERT INTO `user` (id, username, password, nickname, role) VALUES
(1, 'seller', '2dd56835560d205bf015e2f126d7d5d3f8765710c910dea36939db10fca192b3', '卖家小张', 'seller'),
(2, 'buyer', '2dd56835560d205bf015e2f126d7d5d3f8765710c910dea36939db10fca192b3', '买家小李', 'buyer');

INSERT INTO product (id, seller_id, title, description, price, stock, cover, status) VALUES
(1, 1, '九成新《数据结构》教材', '计算机专业考研/期末复习用，无笔记无缺页', 25.00, 3, '', 1),
(2, 1, '罗技无线鼠标 M330', '静音款，正常使用痕迹，送一节电池', 39.90, 2, '', 1),
(3, 1, '宿舍小台灯', '暖光护眼，可调三档亮度，毕业闲置', 15.50, 5, '', 1);
