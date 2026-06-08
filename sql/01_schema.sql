-- ============================================================
-- 智慧街区数字导览平台 - 业务表结构
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4 / utf8mb4_0900_ai_ci
-- 用法：在 RuoYi-Vue-Plus 自带的 ry-vue 库内执行
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 0. 多街道 CMS 基础表（非多租户：使用 street_id 做内容分组）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `cms_street`;
CREATE TABLE `cms_street` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `street_code` VARCHAR(64) NOT NULL COMMENT '街道编码，如 nanyuan',
  `street_name` VARCHAR(128) NOT NULL COMMENT '街道名称，如南园街道',
  `short_name` VARCHAR(64) DEFAULT NULL COMMENT '简称',
  `domain` VARCHAR(255) DEFAULT NULL COMMENT '绑定域名',
  `path_prefix` VARCHAR(64) DEFAULT NULL COMMENT '路径前缀，如 /nanyuan',
  `logo_url` VARCHAR(500) DEFAULT NULL COMMENT '街道Logo',
  `contact_name` VARCHAR(64) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(64) DEFAULT NULL COMMENT '联系电话',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序',
  `create_by` BIGINT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` BIGINT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` VARCHAR(500) DEFAULT NULL,
  `del_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_street_code` (`street_code`),
  KEY `idx_street_status` (`status`),
  KEY `idx_street_domain` (`domain`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='CMS街道表';

DROP TABLE IF EXISTS `cms_user_street_rel`;
CREATE TABLE `cms_user_street_rel` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID',
  `role_type` VARCHAR(64) DEFAULT NULL COMMENT '街道内角色：admin/editor/viewer',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_street` (`user_id`, `street_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_street_id` (`street_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户街道授权表';

DROP TABLE IF EXISTS `cms_site_config`;
CREATE TABLE `cms_site_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID',
  `site_name_zh` VARCHAR(128) NOT NULL COMMENT '站点中文名',
  `site_name_en` VARCHAR(128) DEFAULT NULL COMMENT '站点英文名',
  `site_slogan` VARCHAR(255) DEFAULT NULL COMMENT '站点口号',
  `home_title` VARCHAR(255) DEFAULT NULL COMMENT '首页标题',
  `home_subtitle` VARCHAR(255) DEFAULT NULL COMMENT '首页副标题',
  `home_intro` TEXT COMMENT '首页介绍',
  `logo_url` VARCHAR(500) DEFAULT NULL COMMENT 'Logo',
  `favicon_url` VARCHAR(500) DEFAULT NULL COMMENT '浏览器图标',
  `share_title` VARCHAR(255) DEFAULT NULL COMMENT '分享标题',
  `share_desc` VARCHAR(500) DEFAULT NULL COMMENT '分享描述',
  `share_image` VARCHAR(500) DEFAULT NULL COMMENT '分享图',
  `default_theme` VARCHAR(64) DEFAULT 'liquid-light' COMMENT '默认主题',
  `theme_config` JSON DEFAULT NULL COMMENT '主题配置JSON',
  `default_lng` DECIMAL(10,6) DEFAULT NULL COMMENT '默认经度',
  `default_lat` DECIMAL(10,6) DEFAULT NULL COMMENT '默认纬度',
  `default_zoom` DECIMAL(5,2) DEFAULT 14 COMMENT '默认地图缩放',
  `enable_theme_switch` TINYINT DEFAULT 1 COMMENT '是否允许切换主题',
  `enable_language_switch` TINYINT DEFAULT 0 COMMENT '是否允许切换语言',
  `footer_text` VARCHAR(500) DEFAULT NULL COMMENT '页脚文字',
  `icp_text` VARCHAR(255) DEFAULT NULL COMMENT '备案信息',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `publish_status` VARCHAR(32) DEFAULT 'draft' COMMENT '发布状态：draft/published/offline',
  `published_snapshot` JSON DEFAULT NULL COMMENT '已发布快照，前台只读取此字段',
  `published_time` DATETIME DEFAULT NULL COMMENT '发布时间',
  `create_by` BIGINT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` BIGINT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` VARCHAR(500) DEFAULT NULL,
  `del_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_street_site` (`street_id`),
  KEY `idx_street_status` (`street_id`, `status`),
  KEY `idx_publish_status` (`publish_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='CMS站点配置表';

-- ------------------------------------------------------------
-- 1. t_poi 点位主表（APEC 21 + 南园 20）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_poi`;
CREATE TABLE `t_poi` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `code` VARCHAR(32) NOT NULL COMMENT '业务编码（如 APEC-CN / NY-INGUANGCHANG）',
  `category` VARCHAR(16) NOT NULL COMMENT '分类：apec / nanyuan',
  `country_code` VARCHAR(8) NULL COMMENT 'APEC 经济体 ISO 代码（仅 category=apec）',
  `lat` DECIMAL(10,7) NOT NULL COMMENT '纬度 WGS84',
  `lng` DECIMAL(10,7) NOT NULL COMMENT '经度 WGS84',
  `altitude` INT NOT NULL DEFAULT 0 COMMENT '海拔（米）',
  `rotation_y` DECIMAL(6,2) NOT NULL DEFAULT 0 COMMENT 'GLB Y 轴旋转',
  `scale` DECIMAL(6,3) NOT NULL DEFAULT 1 COMMENT 'GLB 缩放',
  `glb_media_id` BIGINT UNSIGNED NULL COMMENT '关联 GLB 模型',
  `cover_media_id` BIGINT UNSIGNED NULL COMMENT '封面图',
  `cover_video_id` BIGINT UNSIGNED NULL COMMENT '封面视频',
  `panorama_id` BIGINT UNSIGNED NULL COMMENT 'VR 全景',
  `icon_emoji` VARCHAR(8) NULL COMMENT '点位小图标 emoji',
  `theme_color` CHAR(7) NULL COMMENT '主题色 #RRGGBB',
  `recommend_time` VARCHAR(32) NULL COMMENT '推荐时段',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '列表排序',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '前台开关',
  `publish_status` VARCHAR(32) NOT NULL DEFAULT 'draft' COMMENT '发布状态：draft/published/offline',
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '软删除',
  `street_id` BIGINT UNSIGNED NULL COMMENT '街道ID，多街道模式使用',
  `tenant_id` VARCHAR(20) NULL DEFAULT '000000' COMMENT '历史字段，不作为多街道隔离依据',
  `create_dept` BIGINT NULL COMMENT '创建部门',
  `create_by` BIGINT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` BIGINT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_poi_street_code` (`street_id`, `code`),
  KEY `idx_poi_category` (`category`, `enabled`, `publish_status`, `del_flag`),
  KEY `idx_poi_street` (`street_id`, `enabled`, `publish_status`, `del_flag`),
  KEY `idx_poi_country` (`country_code`),
  KEY `idx_poi_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='点位主表';

-- ------------------------------------------------------------
-- 2. t_poi_i18n 点位三语字段
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_poi_i18n`;
CREATE TABLE `t_poi_i18n` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `poi_id` BIGINT UNSIGNED NOT NULL COMMENT '关联 t_poi.id',
  `locale` VARCHAR(16) NOT NULL COMMENT 'zh-CN / en-US / local',
  `lang_code` VARCHAR(16) NULL COMMENT '具体语种',
  `name` VARCHAR(128) NOT NULL COMMENT '点位名',
  `subtitle` VARCHAR(255) NULL COMMENT '副标题',
  `keyword` VARCHAR(64) NULL COMMENT '关键词',
  `desc_plain` VARCHAR(1000) NULL COMMENT '纯文本简介',
  `desc_rich` MEDIUMTEXT NULL COMMENT '富文本 HTML',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_poi_locale` (`poi_id`, `locale`),
  KEY `idx_i18n_name` (`name`(32))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='点位三语字段';

-- ------------------------------------------------------------
-- 3. t_tag / t_poi_tag
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_tag`;
CREATE TABLE `t_tag` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID，多街道模式使用',
  `code` VARCHAR(32) NOT NULL COMMENT '英文编码',
  `name_zh` VARCHAR(32) NOT NULL,
  `name_en` VARCHAR(32) NOT NULL,
  `color` CHAR(7) NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tag_street_code` (`street_id`, `code`),
  KEY `idx_tag_street` (`street_id`, `del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='标签字典';

DROP TABLE IF EXISTS `t_poi_tag`;
CREATE TABLE `t_poi_tag` (
  `poi_id` BIGINT UNSIGNED NOT NULL,
  `tag_id` BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (`poi_id`, `tag_id`),
  KEY `idx_pt_tag` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='点位-标签关联';

-- ------------------------------------------------------------
-- 4. t_route / t_route_stop 推荐路线
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_route`;
CREATE TABLE `t_route` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(32) NOT NULL,
  `name_zh` VARCHAR(64) NOT NULL,
  `name_en` VARCHAR(64) NOT NULL,
  `duration_min` INT NOT NULL DEFAULT 0,
  `desc_zh` VARCHAR(500) NULL,
  `desc_en` VARCHAR(500) NULL,
  `enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `publish_status` VARCHAR(32) NOT NULL DEFAULT 'draft' COMMENT '发布状态：draft/published/offline',
  `sort_order` INT NOT NULL DEFAULT 0,
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0,
  `street_id` BIGINT UNSIGNED NULL COMMENT '街道ID，多街道模式使用',
  `tenant_id` VARCHAR(20) NULL DEFAULT '000000',
  `create_by` BIGINT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` BIGINT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_route_street_code` (`street_id`, `code`),
  KEY `idx_route_street` (`street_id`, `enabled`, `publish_status`, `del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='推荐路线';

DROP TABLE IF EXISTS `t_route_stop`;
CREATE TABLE `t_route_stop` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `route_id` BIGINT UNSIGNED NOT NULL,
  `poi_id` BIGINT UNSIGNED NOT NULL,
  `stop_order` INT NOT NULL,
  `stay_seconds` INT NOT NULL DEFAULT 10,
  `flight_duration_ms` INT NOT NULL DEFAULT 4500,
  `flight_max_lift` DECIMAL(6,2) NOT NULL DEFAULT 25,
  `flight_skipable` TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_route_stop` (`route_id`, `stop_order`),
  KEY `idx_rs_poi` (`poi_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='路线途经点';

-- ------------------------------------------------------------
-- 5. t_activity 活动 / 横幅
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_activity`;
CREATE TABLE `t_activity` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `title_zh` VARCHAR(128) NOT NULL,
  `title_en` VARCHAR(128) NULL,
  `type` VARCHAR(16) NOT NULL COMMENT 'banner / card / popup',
  `cover_media_id` BIGINT UNSIGNED NULL,
  `link_url` VARCHAR(255) NULL,
  `poi_id` BIGINT UNSIGNED NULL,
  `start_time` DATETIME NOT NULL,
  `end_time` DATETIME NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'draft',
  `sort_order` INT NOT NULL DEFAULT 0,
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0,
  `street_id` BIGINT UNSIGNED NULL COMMENT '街道ID，多街道模式使用',
  `tenant_id` VARCHAR(20) NULL DEFAULT '000000',
  `create_by` BIGINT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_by` BIGINT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_activity_time` (`status`, `start_time`, `end_time`),
  KEY `idx_activity_street` (`street_id`, `status`, `del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动 / 横幅';

-- ------------------------------------------------------------
-- 6. t_media / t_media_poi
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_media`;
CREATE TABLE `t_media` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `type` VARCHAR(16) NOT NULL COMMENT 'image/video/glb/panorama/audio',
  `title` VARCHAR(255) NULL,
  `oss_key` VARCHAR(512) NOT NULL,
  `vod_id` VARCHAR(64) NULL,
  `hls_url` VARCHAR(512) NULL,
  `cover_url` VARCHAR(512) NULL,
  `width` INT NULL,
  `height` INT NULL,
  `duration_ms` INT NULL,
  `size_bytes` BIGINT NULL,
  `mime` VARCHAR(64) NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'uploading',
  `copyright` VARCHAR(255) NULL,
  `source_url` VARCHAR(512) NULL,
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0,
  `street_id` BIGINT UNSIGNED NULL COMMENT '街道ID，多街道模式使用',
  `tenant_id` VARCHAR(20) NULL DEFAULT '000000',
  `create_by` BIGINT NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_media_type_status` (`type`, `status`, `del_flag`),
  KEY `idx_media_vod` (`vod_id`),
  KEY `idx_media_street` (`street_id`, `type`, `status`, `del_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='媒体库';

DROP TABLE IF EXISTS `t_media_poi`;
CREATE TABLE `t_media_poi` (
  `media_id` BIGINT UNSIGNED NOT NULL,
  `poi_id` BIGINT UNSIGNED NOT NULL,
  `usage_type` VARCHAR(16) NOT NULL COMMENT 'cover/gallery/video/glb/pano',
  `sort_order` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`media_id`, `poi_id`, `usage_type`),
  KEY `idx_mp_poi` (`poi_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='媒体-点位关联';

-- ------------------------------------------------------------
-- 7. t_panorama 全景扩展
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_panorama`;
CREATE TABLE `t_panorama` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `street_id` BIGINT UNSIGNED NULL COMMENT '街道ID，多街道模式使用',
  `media_id` BIGINT UNSIGNED NOT NULL,
  `type` VARCHAR(16) NOT NULL DEFAULT 'equirect',
  `initial_yaw` DECIMAL(6,2) NOT NULL DEFAULT 0,
  `initial_pitch` DECIMAL(6,2) NOT NULL DEFAULT 0,
  `hotspots_json` JSON NULL,
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_pano_street` (`street_id`),
  KEY `idx_pano_media` (`media_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='VR 全景';

-- ------------------------------------------------------------
-- 8. t_qrcode 二维码
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_qrcode`;
CREATE TABLE `t_qrcode` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID，多街道模式使用',
  `biz_type` VARCHAR(16) NOT NULL,
  `biz_id` BIGINT UNSIGNED NOT NULL,
  `url` VARCHAR(512) NOT NULL,
  `png_oss_key` VARCHAR(512) NULL,
  `has_logo` TINYINT(1) NOT NULL DEFAULT 1,
  `version` INT NOT NULL DEFAULT 1,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_qr_street_biz` (`street_id`, `biz_type`, `biz_id`, `version`),
  KEY `idx_qr_street` (`street_id`, `biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='二维码记录';

-- ------------------------------------------------------------
-- 9. t_stat_event / t_stat_daily 统计
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_stat_event`;
CREATE TABLE `t_stat_event` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID，多街道模式使用',
  `event` VARCHAR(32) NOT NULL,
  `biz_type` VARCHAR(16) NULL,
  `biz_id` BIGINT UNSIGNED NULL,
  `session_id` VARCHAR(64) NULL,
  `device` VARCHAR(16) NULL,
  `locale` VARCHAR(16) NULL,
  `ip` VARCHAR(45) NULL,
  `ua` VARCHAR(255) NULL,
  `payload_json` JSON NULL,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ev_street_biz` (`street_id`, `biz_type`, `biz_id`, `create_time`),
  KEY `idx_ev_street_event` (`street_id`, `event`, `create_time`),
  KEY `idx_ev_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户行为事件';

DROP TABLE IF EXISTS `t_stat_daily`;
CREATE TABLE `t_stat_daily` (
  `stat_date` DATE NOT NULL,
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID，多街道模式使用',
  `biz_type` VARCHAR(16) NOT NULL,
  `biz_id` BIGINT UNSIGNED NOT NULL,
  `pv` INT NOT NULL DEFAULT 0,
  `uv` INT NOT NULL DEFAULT 0,
  `share_cnt` INT NOT NULL DEFAULT 0,
  `vr_duration_ms` BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`stat_date`, `street_id`, `biz_type`, `biz_id`),
  KEY `idx_daily_street` (`street_id`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='按日聚合统计';

-- ------------------------------------------------------------
-- 9.1 cms_publish_record 发布记录
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `cms_publish_record`;
CREATE TABLE `cms_publish_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `street_id` BIGINT UNSIGNED NOT NULL COMMENT '街道ID',
  `biz_type` VARCHAR(64) NOT NULL COMMENT '业务类型：site/poi/route/activity/bigscreen',
  `biz_id` BIGINT UNSIGNED NOT NULL COMMENT '业务ID',
  `publish_action` VARCHAR(64) NOT NULL COMMENT '动作：publish/offline/rollback',
  `snapshot_json` JSON NULL COMMENT '发布快照',
  `version_no` INT NOT NULL DEFAULT 1 COMMENT '版本号',
  `publish_by` BIGINT NULL COMMENT '发布人',
  `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `remark` VARCHAR(500) NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_publish_record_street_biz` (`street_id`, `biz_type`, `biz_id`),
  KEY `idx_publish_record_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='CMS发布记录';

-- ------------------------------------------------------------
-- 10. t_config 运营配置
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_config`;
CREATE TABLE `t_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `street_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '街道ID，0表示全局兜底配置',
  `cfg_key` VARCHAR(64) NOT NULL,
  `cfg_value` TEXT NULL,
  `cfg_type` VARCHAR(16) NOT NULL DEFAULT 'string',
  `scope` VARCHAR(16) NOT NULL DEFAULT 'global',
  `remark` VARCHAR(255) NULL,
  `update_by` BIGINT NULL,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cfg_street_key` (`street_id`, `cfg_key`),
  KEY `idx_cfg_street_scope` (`street_id`, `scope`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='运营配置';

-- ------------------------------------------------------------
-- 11. t_decoration 地球装饰物
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_decoration`;
CREATE TABLE `t_decoration` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `type` VARCHAR(16) NOT NULL COMMENT 'landmark / geo-feature / animal / weather',
  `code` VARCHAR(64) NOT NULL,
  `country_code` VARCHAR(8) NULL,
  `lat` DECIMAL(10,7) NOT NULL,
  `lng` DECIMAL(10,7) NOT NULL,
  `scale` DECIMAL(6,3) NOT NULL DEFAULT 1,
  `glb_media_id` BIGINT UNSIGNED NULL,
  `sprite_url` VARCHAR(512) NULL,
  `category` VARCHAR(16) NULL,
  `enabled` TINYINT(1) NOT NULL DEFAULT 1,
  `del_flag` TINYINT(1) NOT NULL DEFAULT 0,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_dec_type` (`type`, `enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='地球装饰物';

SET FOREIGN_KEY_CHECKS = 1;
