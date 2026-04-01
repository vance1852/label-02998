-- 菜谱网站数据库初始化脚本
CREATE DATABASE IF NOT EXISTS recipe_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE recipe_db;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT '/default-avatar.png' COMMENT '头像',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `bio` VARCHAR(255) COMMENT '个人简介',
    `role` TINYINT DEFAULT 0 COMMENT '角色:0普通用户,1管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(255) COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0禁用,1正常',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 菜谱表
CREATE TABLE IF NOT EXISTS `recipe` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '作者ID',
    `category_id` BIGINT COMMENT '分类ID',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `cover_image` VARCHAR(255) COMMENT '封面图',
    `description` TEXT COMMENT '简介',
    `difficulty` VARCHAR(20) DEFAULT '简单' COMMENT '难度',
    `cook_time` INT DEFAULT 30 COMMENT '烹饪时间(分钟)',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数',
    `avg_rating` DECIMAL(3,2) DEFAULT 0.00 COMMENT '平均评分',
    `rating_count` INT DEFAULT 0 COMMENT '评分人数',
    `status` TINYINT DEFAULT 1 COMMENT '状态:0下架,1正常,2待审核',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_status` (`status`),
    FULLTEXT INDEX `idx_title` (`title`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱表';

-- 菜谱步骤表
CREATE TABLE IF NOT EXISTS `recipe_step` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `recipe_id` BIGINT NOT NULL COMMENT '菜谱ID',
    `step_number` INT NOT NULL COMMENT '步骤序号',
    `description` TEXT NOT NULL COMMENT '步骤描述',
    `image` VARCHAR(255) COMMENT '步骤图片',
    INDEX `idx_recipe_id` (`recipe_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱步骤表';

-- 菜谱食材表
CREATE TABLE IF NOT EXISTS `recipe_ingredient` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `recipe_id` BIGINT NOT NULL COMMENT '菜谱ID',
    `name` VARCHAR(50) NOT NULL COMMENT '食材名称',
    `amount` VARCHAR(50) COMMENT '用量',
    INDEX `idx_recipe_id` (`recipe_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱食材表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recipe_id` BIGINT NOT NULL COMMENT '菜谱ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_recipe` (`user_id`, `recipe_id`),
    INDEX `idx_recipe_id` (`recipe_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recipe_id` BIGINT NOT NULL COMMENT '菜谱ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `image` VARCHAR(255) COMMENT '评论图片',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_recipe_id` (`recipe_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 评分表
CREATE TABLE IF NOT EXISTS `rating` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recipe_id` BIGINT NOT NULL COMMENT '菜谱ID',
    `score` TINYINT NOT NULL COMMENT '评分(1-5)',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_user_recipe` (`user_id`, `recipe_id`),
    INDEX `idx_recipe_id` (`recipe_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评分表';

-- 关注表
CREATE TABLE IF NOT EXISTS `follow` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `follower_id` BIGINT NOT NULL COMMENT '关注者ID',
    `following_id` BIGINT NOT NULL COMMENT '被关注者ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX `idx_follow` (`follower_id`, `following_id`),
    INDEX `idx_following_id` (`following_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT COMMENT '操作用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `module` VARCHAR(50) COMMENT '模块',
    `action` VARCHAR(50) COMMENT '操作',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化数据由 DataInitializer 在应用启动时处理

INSERT INTO `category` (`name`, `icon`, `sort_order`) VALUES
('家常菜', '🍳', 1),
('快手菜', '⚡', 2),
('烘焙', '🍰', 3),
('汤羹', '🍲', 4),
('凉菜', '🥗', 5),
('主食', '🍚', 6),
('小吃', '🥟', 7),
('饮品', '🧃', 8);
