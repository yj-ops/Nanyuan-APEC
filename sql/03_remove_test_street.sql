-- ============================================================
-- 清理旧库中的“测试街道”
-- 只删除 street_code = 'test' 的街道及其关联内容。
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

SET @remove_street_id := (
  SELECT id
  FROM cms_street
  WHERE street_code = 'test'
  LIMIT 1
);

DELETE FROM t_media_poi
WHERE @remove_street_id IS NOT NULL
  AND (
    poi_id IN (SELECT id FROM t_poi WHERE street_id = @remove_street_id)
    OR media_id IN (SELECT id FROM t_media WHERE street_id = @remove_street_id)
  );

DELETE FROM t_poi_tag
WHERE @remove_street_id IS NOT NULL
  AND (
    poi_id IN (SELECT id FROM t_poi WHERE street_id = @remove_street_id)
    OR tag_id IN (SELECT id FROM t_tag WHERE street_id = @remove_street_id)
  );

DELETE FROM t_route_stop
WHERE @remove_street_id IS NOT NULL
  AND (
    route_id IN (SELECT id FROM t_route WHERE street_id = @remove_street_id)
    OR poi_id IN (SELECT id FROM t_poi WHERE street_id = @remove_street_id)
  );

DELETE FROM t_poi_i18n
WHERE @remove_street_id IS NOT NULL
  AND poi_id IN (SELECT id FROM t_poi WHERE street_id = @remove_street_id);

DELETE FROM t_panorama
WHERE @remove_street_id IS NOT NULL
  AND (
    street_id = @remove_street_id
    OR media_id IN (SELECT id FROM t_media WHERE street_id = @remove_street_id)
  );

DELETE FROM t_qrcode WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_stat_daily WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_stat_event WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_activity WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_config WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_route WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_media WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_tag WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM t_poi WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM cms_site_config WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM cms_user_street_rel WHERE @remove_street_id IS NOT NULL AND street_id = @remove_street_id;
DELETE FROM cms_street WHERE @remove_street_id IS NOT NULL AND id = @remove_street_id;

SET FOREIGN_KEY_CHECKS = 1;
