-- 创建数据库
CREATE DATABASE IF NOT EXISTS product_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE product_db;

-- 创建用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建商品表
CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `image_url` VARCHAR(500) DEFAULT NULL COMMENT '图片地址',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 插入测试数据
INSERT INTO `product` (`name`, `image_url`, `create_time`) VALUES
('iPhone 15 Pro', 'https://via.placeholder.com/300x300?text=iPhone+15+Pro', NOW()),
('MacBook Pro', 'https://via.placeholder.com/300x300?text=MacBook+Pro', NOW()),
('iPad Air', 'https://via.placeholder.com/300x300?text=iPad+Air', NOW()),
('AirPods Pro', 'https://via.placeholder.com/300x300?text=AirPods+Pro', NOW()),
('Apple Watch', 'https://via.placeholder.com/300x300?text=Apple+Watch', NOW());
