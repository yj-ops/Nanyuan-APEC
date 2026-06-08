-- 智慧街区数字导览平台 - 点位/路线发布状态迁移
-- 适用于已导入旧版 01_schema.sql 的本地库，可重复执行。

SET @poi_publish_col_exists := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 't_poi'
    AND COLUMN_NAME = 'publish_status'
);
SET @sql := IF(
  @poi_publish_col_exists = 0,
  'ALTER TABLE t_poi ADD COLUMN publish_status VARCHAR(32) NOT NULL DEFAULT ''draft'' COMMENT ''发布状态：draft/published/offline'' AFTER enabled',
  'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @route_publish_col_exists := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 't_route'
    AND COLUMN_NAME = 'publish_status'
);
SET @sql := IF(
  @route_publish_col_exists = 0,
  'ALTER TABLE t_route ADD COLUMN publish_status VARCHAR(32) NOT NULL DEFAULT ''draft'' COMMENT ''发布状态：draft/published/offline'' AFTER enabled',
  'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE t_poi
SET publish_status = 'published'
WHERE del_flag = 0
  AND enabled = 1
  AND (publish_status IS NULL OR publish_status = 'draft');

UPDATE t_route
SET publish_status = 'published'
WHERE del_flag = 0
  AND enabled = 1
  AND (publish_status IS NULL OR publish_status = 'draft');
