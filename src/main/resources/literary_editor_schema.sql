-- ----------------------------
-- 文学编辑室模块 数据表 TODO:这个是自己启动后,稳定项目之后,新加的
-- 适用数据库：newbee_mall_db_v2 (MySQL 8.x)
-- 使用方式：mysql -h 127.0.0.1 -P 33060 -u root -p newbee_mall_db_v2 < literary_editor_schema.sql
-- ----------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 1. 文稿/稿件表：草稿、正式、归档、回收站（回收站=软删 is_deleted=1，永久删除才删行）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_literary_doc`;

CREATE TABLE `tb_literary_doc` (
  `doc_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文稿id',
  `user_id` int(11) NOT NULL DEFAULT '0' COMMENT '所属用户id，预留多用户',
  `title` varchar(200) NOT NULL DEFAULT '无标题文稿' COMMENT '文稿标题',
  `content` longtext COMMENT 'Markdown 原文',
  `word_count` int(11) NOT NULL DEFAULT '0' COMMENT '字数',
  `doc_type` tinyint(4) NOT NULL DEFAULT '1' COMMENT '1草稿 2正式 3归档',
  `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0正常 1回收站',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`doc_id`) USING BTREE,
  KEY `idx_doc_type` (`doc_type`) USING BTREE,
  KEY `idx_is_deleted` (`is_deleted`) USING BTREE,
  KEY `idx_update_time` (`update_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文学编辑室-文稿表';

-- ------------------------------------------------------------
-- 2. 标签表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_literary_tag`;

CREATE TABLE `tb_literary_tag` (
  `tag_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '标签id',
  `tag_name` varchar(50) NOT NULL COMMENT '标签名称',
  `tag_color` varchar(20) NOT NULL DEFAULT '#409EFF' COMMENT '标签颜色',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`tag_id`) USING BTREE,
  UNIQUE KEY `uk_tag_name` (`tag_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文学编辑室-标签表';

-- ------------------------------------------------------------
-- 3. 文稿-标签关联表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_literary_doc_tag`;

CREATE TABLE `tb_literary_doc_tag` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关联id',
  `doc_id` bigint(20) NOT NULL COMMENT '文稿id',
  `tag_id` bigint(20) NOT NULL COMMENT '标签id',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_doc_tag` (`doc_id`, `tag_id`) USING BTREE,
  KEY `idx_tag_id` (`tag_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文学编辑室-文稿标签关联表';

-- ------------------------------------------------------------
-- 4. 素材表（初版仅文本素材：短句/金句/典故）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_literary_material`;

CREATE TABLE `tb_literary_material` (
  `material_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '素材id',
  `material_type` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0其他 1短句 2金句 3典故',
  `title` varchar(100) NOT NULL DEFAULT '' COMMENT '名称/出处',
  `content` text NOT NULL COMMENT '素材内容',
  `is_deleted` tinyint(4) NOT NULL DEFAULT '0' COMMENT '0正常 1已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`material_id`) USING BTREE,
  KEY `idx_material_type` (`material_type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文学编辑室-素材表';

-- ------------------------------------------------------------
-- 5. 设置表（key-value）
-- 预置 key：editor_font_family / editor_font_size / autosave_enabled / export_format
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_literary_setting`;

CREATE TABLE `tb_literary_setting` (
  `setting_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '设置id',
  `setting_key` varchar(50) NOT NULL COMMENT '设置键',
  `setting_value` varchar(500) NOT NULL DEFAULT '' COMMENT '设置值',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`setting_id`) USING BTREE,
  UNIQUE KEY `uk_setting_key` (`setting_key`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文学编辑室-设置表';

-- 预置默认设置
INSERT INTO `tb_literary_setting` (`setting_key`, `setting_value`) VALUES
  ('editor_font_family', 'sans-serif'),
  ('editor_font_size', '15'),
  ('autosave_enabled', 'true'),
  ('export_format', 'md');

SET FOREIGN_KEY_CHECKS = 1;
