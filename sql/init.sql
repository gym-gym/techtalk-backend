-- ============================================
-- TechTalk 技术社区数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS techtalk
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE techtalk;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT  COMMENT '用户ID',
    username    VARCHAR(32)  NOT NULL UNIQUE       COMMENT '用户名',
    password    VARCHAR(128) NOT NULL               COMMENT '密码(BCrypt加密)',
    email       VARCHAR(64)                        COMMENT '邮箱',
    avatar_url  VARCHAR(256)                       COMMENT '头像URL',
    bio         VARCHAR(256)                       COMMENT '个人简介',
    status      TINYINT DEFAULT 0                  COMMENT '0正常 1禁用',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_email (email),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS t_category (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(32) NOT NULL UNIQUE COMMENT '分类名',
    sort_order INT DEFAULT 0                     COMMENT '排序',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- 标签表
CREATE TABLE IF NOT EXISTS t_tag (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(32) NOT NULL UNIQUE COMMENT '标签名',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- 文章表
CREATE TABLE IF NOT EXISTS t_article (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT   COMMENT '文章ID',
    user_id       BIGINT NOT NULL                     COMMENT '作者ID',
    title         VARCHAR(128) NOT NULL               COMMENT '标题',
    summary       VARCHAR(256)                        COMMENT '摘要',
    content       LONGTEXT NOT NULL                   COMMENT 'Markdown正文',
    content_html  LONGTEXT                            COMMENT '渲染后的HTML',
    category_id   INT                                 COMMENT '分类ID',
    view_count    INT DEFAULT 0                       COMMENT '浏览量',
    like_count    INT DEFAULT 0                       COMMENT '点赞数(冗余)',
    comment_count INT DEFAULT 0                       COMMENT '评论数(冗余)',
    status        TINYINT DEFAULT 0                   COMMENT '0草稿 1已发布',
    is_top        TINYINT DEFAULT 0                   COMMENT '0否 1置顶',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX ft_title_content (title, content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 文章标签关联表
CREATE TABLE IF NOT EXISTS t_article_tag (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    article_id BIGINT NOT NULL,
    tag_id     INT NOT NULL,
    UNIQUE KEY uk_article_tag (article_id, tag_id),
    INDEX idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';

-- 评论表
CREATE TABLE IF NOT EXISTS t_comment (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    article_id     BIGINT NOT NULL                    COMMENT '文章ID',
    user_id        BIGINT NOT NULL                    COMMENT '评论者ID',
    parent_id      BIGINT DEFAULT 0                   COMMENT '父评论ID(0=一级评论)',
    reply_to_id    BIGINT DEFAULT 0                   COMMENT '回复的目标评论ID',
    reply_to_uid   BIGINT                             COMMENT '回复的目标用户ID',
    content        VARCHAR(512) NOT NULL              COMMENT '评论内容',
    like_count     INT DEFAULT 0,
    status         TINYINT DEFAULT 0                  COMMENT '0正常 1删除',
    created_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_article_id (article_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 用户行为记录表
CREATE TABLE IF NOT EXISTS t_user_action (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    target_id   BIGINT NOT NULL                       COMMENT '目标ID',
    target_type TINYINT NOT NULL                      COMMENT '1文章点赞 2文章收藏 3评论点赞',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_target (user_id, target_id, target_type),
    INDEX idx_target (target_id, target_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为记录表';

-- 初始化分类数据
INSERT INTO t_category (name, sort_order) VALUES
    ('后端开发', 1),
    ('前端开发', 2),
    ('移动开发', 3),
    ('数据科学', 4),
    ('人工智能', 5),
    ('开发工具', 6);
