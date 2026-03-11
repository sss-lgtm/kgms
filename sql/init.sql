-- MySQL 5.7.35
CREATE DATABASE IF NOT EXISTS kgms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE kgms;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS kg_favorite;
DROP TABLE IF EXISTS kg_resource_tag;
DROP TABLE IF EXISTS kg_resource_theme;
DROP TABLE IF EXISTS kg_resource_class;
DROP TABLE IF EXISTS kg_resource;
DROP TABLE IF EXISTS kg_tag;
DROP TABLE IF EXISTS kg_theme;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS kg_class;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE kg_class (
    id BIGINT NOT NULL AUTO_INCREMENT,
    class_name VARCHAR(64) NOT NULL,
    grade VARCHAR(32) DEFAULT NULL,
    description VARCHAR(255) DEFAULT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_class_name (class_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(32) NOT NULL,
    role_name VARCHAR(64) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(64) NOT NULL,
    class_id BIGINT DEFAULT NULL,
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_user_class_id (class_id),
    CONSTRAINT fk_user_class FOREIGN KEY (class_id) REFERENCES kg_class(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sys_user_role (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_sur_user_id (user_id),
    KEY idx_sur_role_id (role_id),
    CONSTRAINT fk_sur_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sur_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_theme (
    id BIGINT NOT NULL AUTO_INCREMENT,
    theme_name VARCHAR(64) NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_theme_name (theme_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_tag (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tag_name VARCHAR(64) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_resource (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    object_key VARCHAR(255) NOT NULL,
    storage_provider VARCHAR(16) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    file_type VARCHAR(32) NOT NULL,
    mime_type VARCHAR(128) DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    uploader_id BIGINT NOT NULL,
    visibility VARCHAR(32) NOT NULL,
    activity_date DATE DEFAULT NULL,
    extracted_metadata TEXT,
    searchable_text LONGTEXT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_resource_uploader (uploader_id),
    KEY idx_resource_visibility (visibility),
    KEY idx_resource_activity_date (activity_date),
    KEY idx_resource_file_type (file_type),
    FULLTEXT KEY ft_resource_text (title, original_filename, description, searchable_text),
    CONSTRAINT fk_resource_uploader FOREIGN KEY (uploader_id) REFERENCES sys_user(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_resource_class (
    id BIGINT NOT NULL AUTO_INCREMENT,
    resource_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_resource_class (resource_id, class_id),
    KEY idx_rc_class_id (class_id),
    CONSTRAINT fk_rc_resource FOREIGN KEY (resource_id) REFERENCES kg_resource(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rc_class FOREIGN KEY (class_id) REFERENCES kg_class(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_resource_theme (
    id BIGINT NOT NULL AUTO_INCREMENT,
    resource_id BIGINT NOT NULL,
    theme_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_resource_theme (resource_id, theme_id),
    KEY idx_rt_theme_id (theme_id),
    CONSTRAINT fk_rt_resource FOREIGN KEY (resource_id) REFERENCES kg_resource(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rt_theme FOREIGN KEY (theme_id) REFERENCES kg_theme(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_resource_tag (
    id BIGINT NOT NULL AUTO_INCREMENT,
    resource_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_resource_tag (resource_id, tag_id),
    KEY idx_rtag_tag_id (tag_id),
    CONSTRAINT fk_rtag_resource FOREIGN KEY (resource_id) REFERENCES kg_resource(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rtag_tag FOREIGN KEY (tag_id) REFERENCES kg_tag(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kg_favorite (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    resource_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_favorite_user_resource (user_id, resource_id),
    KEY idx_fav_resource_id (resource_id),
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_fav_resource FOREIGN KEY (resource_id) REFERENCES kg_resource(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO kg_class (id, class_name, grade, description, created_at, updated_at) VALUES
(1, '向日葵班', '小班', '小班一班', NOW(), NOW()),
(2, '星星班', '中班', '中班一班', NOW(), NOW()),
(3, '彩虹班', '大班', '大班一班', NOW(), NOW());

INSERT INTO sys_role (id, role_code, role_name) VALUES
(1, 'PRINCIPAL', '园长'),
(2, 'TEACHER', '教师'),
(3, 'NURSE', '保育员');

-- 默认密码均为 123456
INSERT INTO sys_user (id, username, password, real_name, class_id, enabled, created_at, updated_at) VALUES
(1, 'principal', '{noop}123456', '王园长', NULL, 1, NOW(), NOW()),
(2, 'teacher_a', '{noop}123456', '李老师', 1, 1, NOW(), NOW()),
(3, 'nurse_a', '{noop}123456', '张保育员', 1, 1, NOW(), NOW()),
(4, 'teacher_b', '{noop}123456', '陈老师', 2, 1, NOW(), NOW());

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 2);

INSERT INTO kg_theme (id, theme_name, description, created_at, updated_at) VALUES
(1, '春季活动', '春季主题教学活动', NOW(), NOW()),
(2, '安全教育', '校园安全主题', NOW(), NOW()),
(3, '亲子互动', '亲子课程与活动', NOW(), NOW());

INSERT INTO kg_tag (id, tag_name, created_at, updated_at) VALUES
(1, '户外', NOW(), NOW()),
(2, '手工', NOW(), NOW()),
(3, '音乐', NOW(), NOW()),
(4, '教案', NOW(), NOW());

INSERT INTO kg_resource (id, title, original_filename, object_key, storage_provider, file_url, file_size, file_type, mime_type, description, uploader_id, visibility, activity_date, extracted_metadata, searchable_text, created_at, updated_at) VALUES
(1, '春游活动照片', 'spring-trip.jpg', '2026/03/12/springtrip.jpg', 'LOCAL', '/storage/2026/03/12/springtrip.jpg', 204800, 'IMAGE', 'image/jpeg', '春游活动留存照片', 2, 'PUBLIC', '2026-03-01', '{"camera":"demo"}', '春游 活动 照片 幼儿园', NOW(), NOW()),
(2, '安全教育教案', 'safety-plan.docx', '2026/03/12/safety-plan.docx', 'LOCAL', '/storage/2026/03/12/safety-plan.docx', 102400, 'DOCUMENT', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '中班安全教育教案', 4, 'CLASS_ONLY', '2026-03-05', '{"author":"陈老师"}', '安全 教育 教案 消防 演练', NOW(), NOW()),
(3, '班级内活动视频', 'class-video.mp4', '2026/03/12/class-video.mp4', 'LOCAL', '/storage/2026/03/12/class-video.mp4', 4096000, 'VIDEO', 'video/mp4', '班级内部活动记录', 3, 'PRIVATE', '2026-03-06', '{}', '活动 视频 班级 记录', NOW(), NOW());

INSERT INTO kg_resource_class (resource_id, class_id) VALUES
(1, 1),
(2, 2),
(3, 1);

INSERT INTO kg_resource_theme (resource_id, theme_id) VALUES
(1, 1),
(2, 2),
(3, 3);

INSERT INTO kg_resource_tag (resource_id, tag_id) VALUES
(1, 1),
(1, 3),
(2, 4),
(3, 3);

INSERT INTO kg_favorite (user_id, resource_id, created_at) VALUES
(2, 1, NOW()),
(3, 1, NOW());
