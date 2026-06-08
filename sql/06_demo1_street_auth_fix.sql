-- ============================================================
-- demo1 测试街道与街道人员/授权管理修复
-- 用法：在当前 RuoYi 数据库 ry-vue 中执行。
-- 作用：
-- 1. 确保 demo1 是启用的业务街道。
-- 2. 给 demo1 补一份已发布站点配置，避免 demo1 前端报“街道不存在/站点配置未发布”。
-- 3. 给 admin/test 绑定 demo1 街道，test 在 demo1 内为街道管理员。
-- 4. 只显示“街道授权管理”，隐藏重复的“街道人员管理”入口。
-- 5. 给已经拥有“街道 CMS”菜单的角色补 9015-9019 菜单/按钮权限，9015 仅作为隐藏权限节点。
-- 6. 隐藏若依角色/部门/岗位入口，业务授权统一走“街道人员身份”。
-- ============================================================

SET NAMES utf8mb4;

INSERT INTO cms_street (
  street_code, street_name, short_name, path_prefix, status, sort_order, remark, del_flag
) VALUES (
  'demo1', 'demo1 测试街道', 'demo1', '/demo1', 1, 2, '用于其他街道前端 demo 和后台街道授权测试', 0
) ON DUPLICATE KEY UPDATE
  street_name = VALUES(street_name),
  short_name = VALUES(short_name),
  path_prefix = VALUES(path_prefix),
  status = 1,
  del_flag = 0,
  remark = VALUES(remark);

SET @demo1_street_id := (
  SELECT id FROM cms_street WHERE street_code = 'demo1' LIMIT 1
);

INSERT INTO cms_site_config (
  street_id, site_name_zh, site_name_en, site_slogan, home_title, home_subtitle, home_intro,
  logo_url, share_title, share_desc, share_image, default_theme, theme_config,
  default_lng, default_lat, default_zoom, enable_theme_switch, enable_language_switch,
  footer_text, status, publish_status, published_snapshot, published_time, remark, del_flag
) VALUES (
  @demo1_street_id,
  'demo1 测试街道数字导览',
  'Demo1 Digital Guide',
  '测试街道管理与前端接入',
  'demo1 测试街道数字导览',
  '用于验证多街道 CMS 的街道授权、内容管理和前端 demo',
  '这是 demo1 测试街道。后台创建并发布内容后，这里会展示该街道自己的点位、标签、路线和活动。',
  '',
  'demo1 测试街道数字导览',
  '用于验证多街道 CMS 的街道授权、内容管理和前端 demo',
  '',
  'liquid-light',
  JSON_OBJECT('primaryColor', '#1A9C92', 'accentColor', '#E9B44C'),
  114.062000,
  22.540500,
  14,
  1,
  1,
  '多街道 CMS 测试街道',
  1,
  'published',
  JSON_OBJECT(
    'streetId', @demo1_street_id,
    'streetCode', 'demo1',
    'streetName', 'demo1 测试街道',
    'shortName', 'demo1',
    'siteNameZh', 'demo1 测试街道数字导览',
    'siteNameEn', 'Demo1 Digital Guide',
    'siteSlogan', '测试街道管理与前端接入',
    'homeTitle', 'demo1 测试街道数字导览',
    'homeSubtitle', '用于验证多街道 CMS 的街道授权、内容管理和前端 demo',
    'homeIntro', '这是 demo1 测试街道。后台创建并发布内容后，这里会展示该街道自己的点位、标签、路线和活动。',
    'logoUrl', '',
    'faviconUrl', NULL,
    'shareTitle', 'demo1 测试街道数字导览',
    'shareDesc', '用于验证多街道 CMS 的街道授权、内容管理和前端 demo',
    'shareImage', '',
    'defaultTheme', 'liquid-light',
    'themeConfig', JSON_OBJECT('primaryColor', '#1A9C92', 'accentColor', '#E9B44C'),
    'defaultLng', 114.062000,
    'defaultLat', 22.540500,
    'defaultZoom', 14,
    'enableThemeSwitch', true,
    'enableLanguageSwitch', true,
    'footerText', '多街道 CMS 测试街道',
    'icpText', NULL
  ),
  NOW(),
  'demo1 测试街道默认发布配置',
  0
) ON DUPLICATE KEY UPDATE
  site_name_zh = VALUES(site_name_zh),
  site_name_en = VALUES(site_name_en),
  site_slogan = VALUES(site_slogan),
  home_title = VALUES(home_title),
  home_subtitle = VALUES(home_subtitle),
  home_intro = VALUES(home_intro),
  default_theme = VALUES(default_theme),
  theme_config = VALUES(theme_config),
  default_lng = VALUES(default_lng),
  default_lat = VALUES(default_lat),
  default_zoom = VALUES(default_zoom),
  enable_theme_switch = VALUES(enable_theme_switch),
  enable_language_switch = VALUES(enable_language_switch),
  footer_text = VALUES(footer_text),
  status = 1,
  publish_status = 'published',
  published_snapshot = VALUES(published_snapshot),
  published_time = NOW(),
  remark = VALUES(remark),
  del_flag = 0;

INSERT INTO cms_user_street_rel (user_id, street_id, role_type)
SELECT user_id, @demo1_street_id, 'admin'
FROM sys_user
WHERE user_name IN ('admin', 'test')
ON DUPLICATE KEY UPDATE role_type = VALUES(role_type);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT rm.role_id, m.menu_id
FROM sys_role_menu rm
JOIN sys_menu m ON m.menu_id BETWEEN 9015 AND 9019
WHERE rm.menu_id = 9000;

UPDATE sys_menu
SET visible = '1',
    remark = '兼容旧街道人员授权入口，前端菜单隐藏'
WHERE menu_id = 9015;

UPDATE sys_menu
SET menu_name = '街道授权管理',
    order_num = 2,
    path = 'street-auth',
    component = 'street-cms/street-auth/index',
    visible = '0',
    status = '0',
    perms = 'cms:streetAuth:list',
    icon = 'peoples',
    remark = '按人员/按街道查看和维护街道授权'
WHERE menu_id = 9016;

UPDATE sys_menu SET visible = '1' WHERE menu_id IN (101, 103, 104, 130, 131);
UPDATE sys_menu SET visible = '1' WHERE parent_id IN (101, 103, 104);
