-- 智慧街区数字导览平台 - 发布记录表迁移

CREATE TABLE IF NOT EXISTS `cms_publish_record` (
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

INSERT IGNORE INTO sys_menu (
  menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
  menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark
) VALUES
(9064, '素材上传', 9006, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:upload', '#', 103, 1, NOW(), NULL, NULL, '');
