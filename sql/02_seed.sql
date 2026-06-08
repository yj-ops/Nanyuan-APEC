-- ============================================================
-- 智慧街区数字导览平台 - 种子数据
-- 包含：南园街道 CMS 基础数据、5 个标签、21 个 APEC 经济体、20 个南园锦囊、3 条推荐路线
-- ============================================================

SET NAMES utf8mb4;

-- ----------- 多街道基础数据 -----------
INSERT INTO cms_street (id, street_code, street_name, short_name, path_prefix, status, sort_order, remark) VALUES
(1, 'nanyuan', '南园街道', '南园', '/nanyuan', 1, 1, '首期默认街道');

INSERT INTO cms_user_street_rel (user_id, street_id, role_type) VALUES
(1, 1, 'admin');

INSERT INTO cms_site_config (
  street_id, site_name_zh, site_name_en, site_slogan, home_title, home_subtitle, home_intro,
  logo_url, share_title, share_desc, share_image, default_theme, theme_config,
  default_lng, default_lat, default_zoom, enable_theme_switch, enable_language_switch,
  footer_text, status, publish_status, published_snapshot, published_time, remark
) VALUES
(
  1,
  '南园街道数字导览',
  'Nanyuan Digital Guide',
  '在南园，遇见亚太',
  '南园街道数字导览',
  '以 iN 城市广场为中心入口',
  '从 iN 城市广场出发，串联南园街区与 APEC 21 个经济体的数字文化体验。',
  '',
  '南园街道数字导览',
  '从 iN 城市广场出发，连接南园与亚太文化体验。',
  '',
  'liquid-light',
  JSON_OBJECT('primaryColor', '#2BB6A6', 'accentColor', '#F7B500'),
  114.062000,
  22.540500,
  14,
  1,
  1,
  '智慧街区数字导览平台',
  1,
  'published',
  JSON_OBJECT(
    'streetId', 1,
    'streetCode', 'nanyuan',
    'streetName', '南园街道',
    'shortName', '南园',
    'siteNameZh', '南园街道数字导览',
    'siteNameEn', 'Nanyuan Digital Guide',
    'siteSlogan', '在南园，遇见亚太',
    'homeTitle', '南园街道数字导览',
    'homeSubtitle', '以 iN 城市广场为中心入口',
    'homeIntro', '从 iN 城市广场出发，串联南园街区与 APEC 21 个经济体的数字文化体验。',
    'logoUrl', '',
    'faviconUrl', NULL,
    'shareTitle', '南园街道数字导览',
    'shareDesc', '从 iN 城市广场出发，连接南园与亚太文化体验。',
    'shareImage', '',
    'defaultTheme', 'liquid-light',
    'themeConfig', JSON_OBJECT('primaryColor', '#2BB6A6', 'accentColor', '#F7B500'),
    'defaultLng', 114.062000,
    'defaultLat', 22.540500,
    'defaultZoom', 14,
    'enableThemeSwitch', true,
    'enableLanguageSwitch', true,
    'footerText', '智慧街区数字导览平台',
    'icpText', NULL
  ),
  NOW(),
  '南园街道首期发布配置'
);

-- ----------- 标签 -----------
INSERT INTO t_tag (street_id, code, name_zh, name_en, color, sort_order) VALUES
(1, 'culture',  '文化', 'Culture',  '#F7B500', 1),
(1, 'food',     '美食', 'Food',     '#FF6B9D', 2),
(1, 'nature',   '自然', 'Nature',   '#3DDC97', 3),
(1, 'shopping', '消费', 'Shopping', '#4DD8C8', 4),
(1, 'heritage', '非遗', 'Heritage', '#F7B500', 5);

-- ----------- APEC 21 经济体 -----------
-- 注：中国点位坐标直接指向深圳南园
INSERT INTO t_poi (code, category, country_code, lat, lng, icon_emoji, theme_color, recommend_time, sort_order, enabled, publish_status) VALUES
('APEC-AU', 'apec', 'AU', -35.2820,  149.1286, '🏖', '#2BB6A6', '全天', 1,  1, 'published'),
('APEC-BN', 'apec', 'BN',   4.9031,  114.9398, '🕌', '#F7B500', '全天', 2,  1, 'published'),
('APEC-CA', 'apec', 'CA',  45.4215,  -75.6972, '🍁', '#FF6B9D', '全天', 3,  1, 'published'),
('APEC-CL', 'apec', 'CL', -33.4489,  -70.6693, '⛰', '#2BB6A6', '全天', 4,  1, 'published'),
('APEC-CN', 'apec', 'CN',  22.5418,  114.0634, '🏙', '#F7B500', '09:00-22:00', 5, 1, 'published'),
('APEC-HK', 'apec', 'HK',  22.3193,  114.1694, '🌆', '#F7B500', '全天', 6,  1, 'published'),
('APEC-ID', 'apec', 'ID',  -6.2088,  106.8456, '🌴', '#3DDC97', '全天', 7,  1, 'published'),
('APEC-JP', 'apec', 'JP',  35.6762,  139.6503, '🗻', '#FF6B9D', '全天', 8,  1, 'published'),
('APEC-KR', 'apec', 'KR',  37.5665,  126.9780, '🏯', '#2BB6A6', '全天', 9,  1, 'published'),
('APEC-MY', 'apec', 'MY',   3.1390,  101.6869, '🕌', '#4DD8C8', '全天', 10, 1, 'published'),
('APEC-MX', 'apec', 'MX',  19.4326,  -99.1332, '🎉', '#FF6B9D', '全天', 11, 1, 'published'),
('APEC-NZ', 'apec', 'NZ', -41.2865,  174.7762, '🏔', '#3DDC97', '全天', 12, 1, 'published'),
('APEC-PG', 'apec', 'PG',  -9.4438,  147.1803, '🌺', '#F7B500', '全天', 13, 1, 'published'),
('APEC-PE', 'apec', 'PE', -12.0464,  -77.0428, '🏛', '#F7B500', '全天', 14, 1, 'published'),
('APEC-PH', 'apec', 'PH',  14.5995,  120.9842, '🏝', '#4DD8C8', '全天', 15, 1, 'published'),
('APEC-RU', 'apec', 'RU',  55.7558,   37.6173, '❄', '#2BB6A6', '全天', 16, 1, 'published'),
('APEC-SG', 'apec', 'SG',   1.3521,  103.8198, '🦁', '#3DDC97', '全天', 17, 1, 'published'),
('APEC-TW', 'apec', 'TW',  25.0330,  121.5654, '🏮', '#F7B500', '全天', 18, 1, 'published'),
('APEC-TH', 'apec', 'TH',  13.7563,  100.5018, '🐘', '#FF6B9D', '全天', 19, 1, 'published'),
('APEC-US', 'apec', 'US',  38.8951,  -77.0364, '🗽', '#2BB6A6', '全天', 20, 1, 'published'),
('APEC-VN', 'apec', 'VN',  21.0285,  105.8542, '🌊', '#4DD8C8', '全天', 21, 1, 'published');

-- APEC 三语（中/英 核心示例 + 重点国家代表性条目）
INSERT INTO t_poi_i18n (poi_id, locale, name, subtitle, keyword, desc_plain)
SELECT p.id, 'zh-CN', n.name_zh, n.subtitle_zh, n.keyword_zh, n.desc_zh FROM t_poi p JOIN (
  SELECT 'APEC-AU' AS code, '澳大利亚' AS name_zh, '大堡礁与悉尼歌剧院' AS subtitle_zh, '海洋与葡园' AS keyword_zh, '从大堡礁的珊瑚到悉尼歌剧院的帆影，澳大利亚是海洋与艺术的交汇之地。' AS desc_zh UNION ALL
  SELECT 'APEC-BN', '文莱',           '水上村落与黄金清真寺',   '热带风情', '文莱的金色清真寺与水上村落述说着热带王国的悠远气象。' UNION ALL
  SELECT 'APEC-CA', '加拿大',         '班夫国家公园',           '枫叶之国', '枫叶、冰川、湖泊交织而成的自然画卷。' UNION ALL
  SELECT 'APEC-CL', '智利',           '安第斯山与复活节岛',     '太平洋边境', '沿着太平洋的漫长海岸与神秘的石像对望。' UNION ALL
  SELECT 'APEC-CN', '中国 · 深圳南园', '世界的南园窗口',         '花园城市', '从南园出发，遇见亚太。南园街道连接着深圳的活力与世界的视野。' UNION ALL
  SELECT 'APEC-HK', '中国香港',       '维多利亚港与中西交融',   '东方之珠', '维港灯火，中西交融，璀璨的东方之珠。' UNION ALL
  SELECT 'APEC-ID', '印度尼西亚',     '巴厘岛与婆罗浮屠',       '千岛之国', '热带岛屿与古老佛寺的相映成趣。' UNION ALL
  SELECT 'APEC-JP', '日本',           '富士山与樱花',           '匠心文化', '富士山下的樱花雨与千年匠心传承。' UNION ALL
  SELECT 'APEC-KR', '韩国',           '景福宫与首尔',           '韩屋文化', '千年古宫与现代都市的和谐并存。' UNION ALL
  SELECT 'APEC-MY', '马来西亚',       '吉隆坡双子塔',           '多元文化', '双子塔的光辉与雨林深处的神秘。' UNION ALL
  SELECT 'APEC-MX', '墨西哥',         '奇琴伊察与彩色街区',     '古文明之光', '玛雅金字塔与色彩斑斓的节庆文化。' UNION ALL
  SELECT 'APEC-NZ', '新西兰',         '米尔福德峡湾',           '山海秘境', '峡湾、羊群与毛利文化的原乡。' UNION ALL
  SELECT 'APEC-PG', '巴布亚新几内亚', '部落图腾与珊瑚海',       '热带秘境', '部落文化与珊瑚海共同守护的原始之地。' UNION ALL
  SELECT 'APEC-PE', '秘鲁',           '马丘比丘',               '印加传奇', '高原之上的失落之城，印加文明的见证。' UNION ALL
  SELECT 'APEC-PH', '菲律宾',         '长滩岛与梯田',           '千岛风情', '白沙海岛与山地梯田的并存奇观。' UNION ALL
  SELECT 'APEC-RU', '俄罗斯',         '贝加尔湖与红场',         '冰雪与建筑', '贝加尔湖的深邃与红场的宏伟相互呼应。' UNION ALL
  SELECT 'APEC-SG', '新加坡',         '滨海湾花园',             '花园城市', '城市就是花园，花园就是城市。' UNION ALL
  SELECT 'APEC-TW', '中国台北',       '台北 101 与夜市',         '山海夜市', '摩天楼与夜市烟火的奇妙并置。' UNION ALL
  SELECT 'APEC-TH', '泰国',           '大皇宫与水上市场',       '微笑之国', '金碧辉煌的皇宫与热情的水上生活。' UNION ALL
  SELECT 'APEC-US', '美国',           '大峡谷与都市',           '自然之巨', '大峡谷的壮阔与国家公园的辽远。' UNION ALL
  SELECT 'APEC-VN', '越南',           '下龙湾与会安古城',       '诗意山水', '翠色山水间的古城记忆。'
) n ON p.code = n.code;

INSERT INTO t_poi_i18n (poi_id, locale, name, subtitle, keyword, desc_plain)
SELECT p.id, 'en-US', n.name_en, n.subtitle_en, n.keyword_en, n.desc_en FROM t_poi p JOIN (
  SELECT 'APEC-AU' AS code, 'Australia' AS name_en, 'Great Barrier Reef & Sydney Opera House' AS subtitle_en, 'Ocean & Vineyard' AS keyword_en, 'From coral reefs to operatic sails, Australia is where ocean meets art.' AS desc_en UNION ALL
  SELECT 'APEC-BN', 'Brunei',          'Water Villages & Golden Mosques',     'Tropical Kingdom',  'Golden mosques and stilt villages tell tales of a tropical kingdom.' UNION ALL
  SELECT 'APEC-CA', 'Canada',          'Banff & Maple Country',               'Maple Nation',      'A tapestry of maples, glaciers, and pristine lakes.' UNION ALL
  SELECT 'APEC-CL', 'Chile',           'Andes & Easter Island',               'Pacific Frontier',  'The long Pacific coast meets the silent stone guardians of Easter Island.' UNION ALL
  SELECT 'APEC-CN', 'China · Shenzhen Nanyuan', 'The Nanyuan Window to the World', 'Garden City',   'From Nanyuan we meet Asia-Pacific. This district links Shenzhen vitality to a global vision.' UNION ALL
  SELECT 'APEC-HK', 'Hong Kong, China', 'Victoria Harbour & East-meets-West', 'Pearl of the East', 'A harbour of lights and a crossroads of East and West.' UNION ALL
  SELECT 'APEC-ID', 'Indonesia',       'Bali & Borobudur',                    'Thousand Islands',  'Tropical isles and ancient Buddhist temples in harmony.' UNION ALL
  SELECT 'APEC-JP', 'Japan',           'Mount Fuji & Cherry Blossoms',        'Craft Culture',     'Cherry rain at the foot of Fuji and a millennium of craft.' UNION ALL
  SELECT 'APEC-KR', 'Korea',           'Gyeongbokgung & Seoul',               'Hanok Living',      'Ancient palace and modern metropolis in quiet coexistence.' UNION ALL
  SELECT 'APEC-MY', 'Malaysia',        'Petronas Twin Towers',                'Multicultural',     'Gleaming twin towers and mysterious rainforest depths.' UNION ALL
  SELECT 'APEC-MX', 'Mexico',          'Chichen Itza & Color Districts',      'Ancient Light',     'Mayan pyramids and a riot of festival colour.' UNION ALL
  SELECT 'APEC-NZ', 'New Zealand',     'Milford Sound',                       'Mountain & Sea',    'Fjords, sheep, and the spiritual home of the Maori.' UNION ALL
  SELECT 'APEC-PG', 'Papua New Guinea','Tribal Totems & Coral Sea',           'Tropical Wild',     'A primeval land kept by tribal culture and coral seas.' UNION ALL
  SELECT 'APEC-PE', 'Peru',            'Machu Picchu',                        'Inca Legend',       'The lost city in the highlands — testament to the Incas.' UNION ALL
  SELECT 'APEC-PH', 'Philippines',     'Boracay & Rice Terraces',             'Archipelago',       'White-sand isles meet ancient mountain terraces.' UNION ALL
  SELECT 'APEC-RU', 'Russia',          'Lake Baikal & Red Square',            'Ice & Architecture','Baikal''s depth echoed by Red Square''s grandeur.' UNION ALL
  SELECT 'APEC-SG', 'Singapore',       'Gardens by the Bay',                  'Garden City',       'The city is a garden, and the garden is the city.' UNION ALL
  SELECT 'APEC-TW', 'Chinese Taipei',  'Taipei 101 & Night Markets',          'Peaks & Markets',   'Skyscraper meets the bustle of night-market fires.' UNION ALL
  SELECT 'APEC-TH', 'Thailand',        'Grand Palace & Floating Market',      'Land of Smiles',    'Golden palaces and warm waters of the floating markets.' UNION ALL
  SELECT 'APEC-US', 'United States',   'Grand Canyon & Cities',               'Natural Grandeur',  'The Grand Canyon''s majesty and boundless national parks.' UNION ALL
  SELECT 'APEC-VN', 'Vietnam',         'Ha Long Bay & Hoi An',                'Poetic Landscape',  'Ancient towns nestled in emerald karst scenery.'
) n ON p.code = n.code;

-- ----------- 南园 20 锦囊点位 -----------
INSERT INTO t_poi (code, category, lat, lng, icon_emoji, theme_color, recommend_time, sort_order, enabled, publish_status) VALUES
('NY-GJWHZX',       'nanyuan', 22.5423, 114.0631, '🎭', '#F7B500', '09:00-18:00', 101, 1, 'published'),
('NY-TAOCI',        'nanyuan', 22.5432, 114.0645, '🏺', '#FF6B9D', '10:00-17:00', 102, 1, 'published'),
('NY-INPLAZA',      'nanyuan', 22.5405, 114.0620, '🛍', '#4DD8C8', '10:00-22:00', 103, 1, 'published'),
('NY-XINYUEHUI',    'nanyuan', 22.5398, 114.0608, '🏬', '#2BB6A6', '10:00-22:00', 104, 1, 'published'),
('NY-WALMART',      'nanyuan', 22.5386, 114.0595, '🛒', '#3DDC97', '08:00-22:00', 105, 1, 'published'),
('NY-LIANGLIANG',   'nanyuan', 22.5412, 114.0637, '🦀', '#FF6B9D', '11:00-22:00', 106, 1, 'published'),
('NY-APEC-MARKET',  'nanyuan', 22.5417, 114.0628, '🎪', '#F7B500', '活动期间',   107, 1, 'published'),
('NY-YUANCHUANG',   'nanyuan', 22.5428, 114.0615, '💡', '#4DD8C8', '09:00-18:00', 108, 1, 'published'),
('NY-BIDAO',        'nanyuan', 22.5370, 114.0680, '🌿', '#3DDC97', '全天',       109, 1, 'published'),
('NY-2NDHAND',      'nanyuan', 22.5401, 114.0662, '📱', '#2BB6A6', '10:00-20:00', 110, 1, 'published'),
('NY-BADENG',       'nanyuan', 22.5395, 114.0601, '🏘', '#F7B500', '全天',       111, 1, 'published'),
('NY-SHAPUTOU',     'nanyuan', 22.5389, 114.0589, '🏮', '#FF6B9D', '全天',       112, 1, 'published'),
('NY-CHIWEI',       'nanyuan', 22.5358, 114.0652, '🏘', '#4DD8C8', '全天',       113, 1, 'published'),
('NY-YUTIAN',       'nanyuan', 22.5441, 114.0658, '🏯', '#F7B500', '全天',       114, 1, 'published'),
('NY-PARTY-SERVICE','nanyuan', 22.5420, 114.0625, '🤝', '#2BB6A6', '09:00-18:00', 115, 1, 'published'),
('NY-SHANGBU',      'nanyuan', 22.5437, 114.0612, '🏫', '#3DDC97', '上学时段',   116, 1, 'published'),
('NY-HEALTH',       'nanyuan', 22.5408, 114.0623, '🏥', '#FF6B9D', '09:00-17:00', 117, 1, 'published'),
('NY-NIGHT',        'nanyuan', 22.5392, 114.0633, '🌃', '#F7B500', '18:00-02:00', 118, 1, 'published'),
('NY-FESTIVAL',     'nanyuan', 22.5415, 114.0630, '🎊', '#4DD8C8', '节庆',       119, 1, 'published'),
('NY-GATEWAY',      'nanyuan', 22.5403, 114.0645, '🛣', '#2BB6A6', '全天',       120, 1, 'published');

INSERT INTO t_poi_i18n (poi_id, locale, name, keyword, desc_plain)
SELECT p.id, 'zh-CN', n.name_zh, n.keyword_zh, n.desc_zh FROM t_poi p JOIN (
  SELECT 'NY-GJWHZX'       AS code, '国际文化交流中心'           AS name_zh, 'APEC 文化交流'     AS keyword_zh, '双语服务与国际活动的汇聚点，APEC 文化序曲在此奏响。'             AS desc_zh UNION ALL
  SELECT 'NY-TAOCI',        '陶瓷艺术工作室',             '非遗体验',         '粉彩瓷、拉坯、彩绘——用手感受亚太瓷艺的温度。' UNION ALL
  SELECT 'NY-INPLAZA',      'iN 城市广场',                '年轻潮流',         '年轻、时尚、潮流消费的街区地标。' UNION ALL
  SELECT 'NY-XINYUEHUI',    '信悦汇商场',                 '社区商业',         '贴近生活的社区商业综合体，承载社区活动。' UNION ALL
  SELECT 'NY-WALMART',      '沃尔玛社区店',               '便民生活',         '一刻钟便民生活圈，精准补位便民消费。' UNION ALL
  SELECT 'NY-LIANGLIANG',   '靓靓的海 · 深圳首店',         '海洋餐饮',         '以海洋为灵感的 APEC 迎宾餐饮场景。' UNION ALL
  SELECT 'NY-APEC-MARKET',  '南园好市 · 共迎 APEC',        '亚太市集',         '亚太咖啡、美食、好物、文创齐聚的主题市集。' UNION ALL
  SELECT 'NY-YUANCHUANG',   '园创空间',                   '协同创新',         '街道级商协会协同创新中心，企业服务窗口。' UNION ALL
  SELECT 'NY-BIDAO',        '深圳河碧道（南园段）',       '城市生态',         '慢行绿道，聆听城市与自然的呼吸。' UNION ALL
  SELECT 'NY-2NDHAND',      '消费电子二手商品集聚区',     '商贸特色',         '老商业城区延续下来的电子商贸活力。' UNION ALL
  SELECT 'NY-BADENG',       '巴登社区 · 埔尾片区',         '城市记忆',         '老村记忆、邻里温情与民族团结场景。' UNION ALL
  SELECT 'NY-SHAPUTOU',     '沙埔头社区',                 '街巷烟火',         '传统节庆与社区生活的烟火气息。' UNION ALL
  SELECT 'NY-CHIWEI',       '赤尾社区',                   '深港邻里',         '城中村更新中的邻里生活与深港故事。' UNION ALL
  SELECT 'NY-YUTIAN',       '玉田 / 向东围历史片区',       '岭南肌理',         '街区变迁中的岭南生活肌理。' UNION ALL
  SELECT 'NY-PARTY-SERVICE','党群服务 · 公共文化空间',     '外籍友好',         '社区服务与外籍友好指引的一站式窗口。' UNION ALL
  SELECT 'NY-SHANGBU',      '上步中小学片区',             '教育人文',         '上步中学、上步小学、南园小学构成的教育氛围。' UNION ALL
  SELECT 'NY-HEALTH',       '社康健康服务',               '便民医疗',         '国际友好便民医疗与健康咨询。' UNION ALL
  SELECT 'NY-NIGHT',        '南园路夜间经济带',           '夜食咖啡',         '夜食、咖啡、休闲的夜间经济生活带。' UNION ALL
  SELECT 'NY-FESTIVAL',     '节庆活动广场',               '民俗互动',         '元宵、五一、APEC 主题的民俗互动场景。' UNION ALL
  SELECT 'NY-GATEWAY',      '城市门户',                   '区位形象',         '深南中路、华强南路、滨河路交汇的城市形象门面。'
) n ON p.code = n.code;

INSERT INTO t_poi_i18n (poi_id, locale, name, keyword, desc_plain)
SELECT p.id, 'en-US', n.name_en, n.keyword_en, n.desc_en FROM t_poi p JOIN (
  SELECT 'NY-GJWHZX'       AS code, 'Intl. Cultural Exchange Center'   AS name_en, 'APEC Exchange'       AS keyword_en, 'Bilingual services and international gatherings — the prelude of APEC culture plays here.' AS desc_en UNION ALL
  SELECT 'NY-TAOCI',        'Ceramics Studio',                 'Heritage',            'Famille-rose porcelain, throwing, and painting — feel the warmth of Asia-Pacific ceramics with your hands.' UNION ALL
  SELECT 'NY-INPLAZA',      'iN Plaza',                        'Urban Trend',         'A youthful, trendy landmark for urban consumption.' UNION ALL
  SELECT 'NY-XINYUEHUI',    'Xinyuehui Mall',                  'Community Retail',    'A community complex close to everyday life.' UNION ALL
  SELECT 'NY-WALMART',      'Walmart Community Store',         'Convenient Living',   'A 15-minute convenience-living circle.' UNION ALL
  SELECT 'NY-LIANGLIANG',   'Liangliang-no-umi (1st store)',   'Ocean Cuisine',       'Ocean-inspired dining for the APEC welcome.' UNION ALL
  SELECT 'NY-APEC-MARKET',  'Nanyuan APEC Market',             'Pan-Pacific Fair',    'Asia-Pacific coffee, food, goods and creatives gather here.' UNION ALL
  SELECT 'NY-YUANCHUANG',   'Yuanchuang Co-Creation Space',    'Innovation',          'District-level co-innovation center for associations and enterprises.' UNION ALL
  SELECT 'NY-BIDAO',        'Shenzhen River Greenway',         'Urban Ecology',       'A slow-lane greenway for the city''s breathing.' UNION ALL
  SELECT 'NY-2NDHAND',      'Electronics Second-hand Market',  'Trade Heritage',      'A living legacy of the district''s legacy electronics trade.' UNION ALL
  SELECT 'NY-BADENG',       'Badeng Community',                'Old-town Memory',     'Village memories, neighborhood warmth and unity.' UNION ALL
  SELECT 'NY-SHAPUTOU',     'Shaputou Community',              'Alley Life',          'Traditional festivals and day-to-day alley life.' UNION ALL
  SELECT 'NY-CHIWEI',       'Chiwei Community',                'SZ-HK Neighborhood',  'Renewed urban village life along the SZ-HK border.' UNION ALL
  SELECT 'NY-YUTIAN',       'Yutian & Xiangdongwei',           'Lingnan Fabric',      'The Lingnan urban fabric through changing times.' UNION ALL
  SELECT 'NY-PARTY-SERVICE','Party & Community Service',       'Foreigner-Friendly',  'One-stop community service with foreigner-friendly guidance.' UNION ALL
  SELECT 'NY-SHANGBU',      'Shangbu School Cluster',          'Education',           'A humanistic atmosphere built by nearby schools.' UNION ALL
  SELECT 'NY-HEALTH',       'Community Health Service',        'Public Health',       'Convenient community health and international-friendly referrals.' UNION ALL
  SELECT 'NY-NIGHT',        'Nanyuan Rd. Nightlife Belt',      'Night Coffee',        'Late-night food, coffee and leisure.' UNION ALL
  SELECT 'NY-FESTIVAL',     'Festival Square',                 'Folk Events',         'Folk events for Lantern, May-Day and APEC themes.' UNION ALL
  SELECT 'NY-GATEWAY',      'City Gateway',                    'District Facade',     'The gateway along Shennan Mid, Huaqiang S. and Binhe Road.'
) n ON p.code = n.code;

-- 标签关联：APEC 全部打 culture；南园按示例
INSERT INTO t_poi_tag (poi_id, tag_id)
SELECT p.id, (SELECT id FROM t_tag WHERE street_id = 1 AND code = 'culture') FROM t_poi p WHERE p.category = 'apec';

INSERT INTO t_poi_tag (poi_id, tag_id)
SELECT p.id, t.id FROM t_poi p, t_tag t WHERE
  t.street_id = 1 AND (
    (p.code IN ('NY-INPLAZA','NY-XINYUEHUI','NY-WALMART','NY-2NDHAND','NY-NIGHT') AND t.code='shopping')
    OR (p.code IN ('NY-LIANGLIANG','NY-APEC-MARKET','NY-NIGHT') AND t.code='food')
    OR (p.code IN ('NY-BIDAO') AND t.code='nature')
    OR (p.code IN ('NY-TAOCI','NY-GJWHZX','NY-FESTIVAL','NY-BADENG','NY-SHAPUTOU','NY-CHIWEI','NY-YUTIAN') AND t.code='culture')
    OR (p.code IN ('NY-TAOCI') AND t.code='heritage')
  );

-- ----------- 推荐路线 -----------
INSERT INTO t_route (street_id, code, name_zh, name_en, duration_min, desc_zh, desc_en, enabled, publish_status, sort_order) VALUES
(1, 'foreign',  '国际友人半日',     'Half-day for Foreigners', 180, '文化中心-非遗-商圈-美食-碧道',          'Culture Center - Heritage - Mall - Food - Greenway',       1, 'published', 1),
(1, 'family',   '社区居民亲子',     'Family Route',            120, 'APEC数字花园-陶瓷-市集-碧道',           'Digital Garden - Ceramics - Market - Greenway',            1, 'published', 2),
(1, 'business', '商务访客',         'Business Visitor',         90, '园创空间-商圈商业-南园锦囊-国际友好点',  'Co-creation - Malls - Nanyuan Guide - Intl. friendly points',1, 'published', 3);

-- 路线站点（仅示例：foreign 路线 5 站）
INSERT INTO t_route_stop (route_id, poi_id, stop_order, stay_seconds, flight_duration_ms)
SELECT r.id, p.id, x.stop_order, 10, 4500 FROM t_route r JOIN (
  SELECT 'foreign' AS rc, 'NY-GJWHZX'    AS pc, 1 AS stop_order UNION ALL
  SELECT 'foreign', 'NY-TAOCI', 2 UNION ALL
  SELECT 'foreign', 'NY-INPLAZA', 3 UNION ALL
  SELECT 'foreign', 'NY-LIANGLIANG', 4 UNION ALL
  SELECT 'foreign', 'NY-BIDAO', 5 UNION ALL
  SELECT 'family',  'APEC-CN', 1 UNION ALL
  SELECT 'family',  'NY-TAOCI', 2 UNION ALL
  SELECT 'family',  'NY-APEC-MARKET', 3 UNION ALL
  SELECT 'family',  'NY-BIDAO', 4 UNION ALL
  SELECT 'business','NY-YUANCHUANG', 1 UNION ALL
  SELECT 'business','NY-INPLAZA', 2 UNION ALL
  SELECT 'business','NY-PARTY-SERVICE', 3
) x ON r.code = x.rc
JOIN t_poi p ON p.code = x.pc;

-- ----------- 示例素材与全景绑定（用于前台详情页立刻可见） -----------
INSERT INTO t_media (street_id, type, title, oss_key, source_url, cover_url, mime, status, copyright) VALUES
(1, 'image', 'iN 城市广场示例封面', '/nanyuan-map.png', '/nanyuan-map.png', '/nanyuan-map.png', 'image/png', 'ready', 'demo'),
(1, 'panorama', '南园示例全景入口', '/nanyuan-map.png', '/nanyuan-map.png', '/nanyuan-map.png', 'image/png', 'ready', 'demo');

INSERT INTO t_panorama (street_id, media_id, type, initial_yaw, initial_pitch, hotspots_json)
SELECT street_id, id, 'equirect', 0, 0, JSON_ARRAY()
FROM t_media
WHERE title = '南园示例全景入口';

UPDATE t_poi
SET cover_media_id = (SELECT id FROM t_media WHERE title = 'iN 城市广场示例封面' LIMIT 1),
    panorama_id = (SELECT id FROM t_panorama ORDER BY id DESC LIMIT 1)
WHERE code IN ('NY-INPLAZA', 'APEC-CN');

-- ----------- 基础配置 -----------
INSERT INTO t_config (street_id, cfg_key, cfg_value, cfg_type, scope, remark) VALUES
(0, 'bigscreen.ticker', '国际风情志 · VR 数字文化图谱 · 在南园遇见亚太', 'string', 'bigscreen', '大屏滚动横幅'),
(0, 'theme.default',    'dark',          'string', 'frontend', '默认主题'),
(0, 'theme.lock',       'false',         'bool',   'frontend', '是否锁定主题'),
(0, 'brand.title_zh',   '智慧街区数字导览平台', 'string', 'frontend', '前台中文标题'),
(0, 'brand.title_en',   'Smart Block Digital Guide Platform', 'string', 'frontend', '前台英文标题'),
(0, 'brand.subtitle_zh','以 iN 城市广场为中心入口', 'string', 'frontend', '前台中文副标题'),
(0, 'brand.subtitle_en','Centered on iN City Plaza', 'string', 'frontend', '前台英文副标题'),
(0, 'hero.title_zh',    '在南园，遇见亚太', 'string', 'frontend', '首页主标题'),
(0, 'hero.title_en',    'In Nanyuan, meet Asia-Pacific', 'string', 'frontend', '首页英文主标题'),
(0, 'hero.subtitle_zh', '从 iN 城市广场出发，串联南园街区与 APEC 21 个经济体的数字文化体验。', 'string', 'frontend', '首页中文简介'),
(0, 'hero.subtitle_en', 'Start from iN City Plaza and connect Nanyuan with immersive stories from all 21 APEC economies.', 'string', 'frontend', '首页英文简介'),
(0, 'project.center_zh','iN 城市广场', 'string', 'frontend', '中心定位中文'),
(0, 'project.center_en','iN City Plaza', 'string', 'frontend', '中心定位英文'),
(0, 'ui.style',         'Liquid Glass', 'string', 'frontend', '前台视觉风格'),
(0, 'project.code',     'NY-WV-2026', 'string', 'global', '项目编号');

-- ----------- 分享与微信基础配置 -----------
INSERT INTO t_config (street_id, cfg_key, cfg_value, cfg_type, scope, remark) VALUES
(0, 'share.enabled',    'true', 'bool', 'frontend', '是否开启前台分享入口'),
(0, 'share.title_zh',   '智慧街区数字导览平台', 'string', 'frontend', '分享中文标题'),
(0, 'share.title_en',   'Smart Block Digital Guide Platform', 'string', 'frontend', '分享英文标题'),
(0, 'share.desc_zh',    '从 iN 城市广场出发，连接南园与亚太文化体验。', 'string', 'frontend', '分享中文描述'),
(0, 'share.desc_en',    'Start from iN City Plaza and explore Asia-Pacific stories in Nanyuan.', 'string', 'frontend', '分享英文描述'),
(0, 'share.cover_url',  '', 'string', 'frontend', '默认分享封面图地址'),
(0, 'wx.app_id',        '', 'string', 'wechat', '微信公众号 AppID'),
(0, 'wx.jsapi_ticket',  '', 'string', 'wechat', '微信 JS-SDK ticket，由后续服务刷新');

-- ----------- 前台 UI 词条（可由后台配置管理覆盖） -----------
INSERT INTO t_config (street_id, cfg_key, cfg_value, cfg_type, scope, remark) VALUES
(0, 'zh-CN.nav.immersive', '沉浸入口', 'string', 'i18n', '前台导航'),
(0, 'zh-CN.nav.garden', '风情花园', 'string', 'i18n', '前台导航'),
(0, 'zh-CN.nav.nanyuan', '南园指南', 'string', 'i18n', '前台导航'),
(0, 'en-US.nav.immersive', 'Immersive', 'string', 'i18n', 'Frontend navigation'),
(0, 'en-US.nav.garden', 'World Vista', 'string', 'i18n', 'Frontend navigation'),
(0, 'en-US.nav.nanyuan', 'Nanyuan Guide', 'string', 'i18n', 'Frontend navigation');

-- ----------- 旧业务数据默认归属南园街道 -----------
UPDATE t_poi SET street_id = 1 WHERE street_id IS NULL;
UPDATE t_route SET street_id = 1 WHERE street_id IS NULL;
UPDATE t_activity SET street_id = 1 WHERE street_id IS NULL;
UPDATE t_media SET street_id = 1 WHERE street_id IS NULL;
UPDATE t_panorama p JOIN t_media m ON p.media_id = m.id SET p.street_id = m.street_id WHERE p.street_id IS NULL;

-- ----------- 后台菜单与按钮权限（可重复执行） -----------
INSERT IGNORE INTO sys_menu (
  menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
  menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark
) VALUES
(9000, '街道 CMS', 0, 8, 'content', NULL, '', 1, 0, 'M', '1', '0', '', 'content', 103, 1, NOW(), NULL, NULL, '智慧街区数字导览平台内容管理'),
(9001, '街道管理', 9000, 1, 'street', 'content/street/index', '', 1, 0, 'C', '1', '0', 'cms:street:list', 'company', 103, 1, NOW(), NULL, NULL, '街道管理'),
(9015, '街道人员管理', 9000, 2, 'street-user', 'street-cms/street-user/index', '', 1, 0, 'C', '1', '0', 'cms:streetUser:list', 'user', 103, 1, NOW(), NULL, NULL, '兼容旧街道人员授权入口，前端菜单隐藏'),
(9016, '街道授权管理', 9000, 3, 'street-auth', 'street-cms/street-auth/index', '', 1, 0, 'C', '0', '0', 'cms:streetAuth:list', 'peoples', 103, 1, NOW(), NULL, NULL, '按人员/按街道查看和维护街道授权'),
(9002, '站点配置', 9000, 4, 'config', 'content/config/index', '', 1, 0, 'C', '1', '0', 'cms:siteConfig:query', 'edit', 103, 1, NOW(), NULL, NULL, '站点配置'),
(9003, '标签管理', 9000, 5, 'tag', 'content/tag/index', '', 1, 0, 'C', '1', '0', 'content:tag:list', 'category', 103, 1, NOW(), NULL, NULL, '标签管理'),
(9004, '点位管理', 9000, 6, 'poi', 'content/poi/index', '', 1, 0, 'C', '1', '0', 'content:poi:list', 'poi', 103, 1, NOW(), NULL, NULL, '点位管理'),
(9005, '路线管理', 9000, 7, 'route', 'content/route/index', '', 1, 0, 'C', '1', '0', 'content:route:list', 'guide', 103, 1, NOW(), NULL, NULL, '路线管理'),
(9006, '素材与视频', 9000, 8, 'media', 'content/media/index', '', 1, 0, 'C', '1', '0', 'content:media:list', 'media', 103, 1, NOW(), NULL, NULL, '素材与视频'),
(9007, '活动横幅', 9000, 9, 'activity', 'content/activity/index', '', 1, 0, 'C', '1', '0', 'content:activity:list', 'date', 103, 1, NOW(), NULL, NULL, '活动横幅'),
(9008, '二维码管理', 9000, 10, 'qrcode', 'content/qrcode/index', '', 1, 0, 'C', '1', '0', 'content:qrcode:list', 'qrcode', 103, 1, NOW(), NULL, NULL, '二维码管理'),
(9009, '数据看板', 9000, 11, 'stat', 'content/stat/index', '', 1, 0, 'C', '1', '0', 'content:stat:query', 'chart', 103, 1, NOW(), NULL, NULL, '数据看板');

UPDATE sys_menu SET visible = '0' WHERE menu_id BETWEEN 9000 AND 9016;
UPDATE sys_menu SET visible = '1' WHERE menu_id = 9015;
UPDATE sys_menu SET visible = '1' WHERE menu_id IN (101, 103, 104, 130, 131);
UPDATE sys_menu SET visible = '1' WHERE parent_id IN (101, 103, 104);

INSERT IGNORE INTO sys_menu (
  menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache,
  menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark
) VALUES
(9010, '街道查询', 9001, 1, '#', '', '', 1, 0, 'F', '0', '0', 'cms:street:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9011, '街道新增', 9001, 2, '#', '', '', 1, 0, 'F', '0', '0', 'cms:street:add', '#', 103, 1, NOW(), NULL, NULL, ''),
(9012, '街道修改', 9001, 3, '#', '', '', 1, 0, 'F', '0', '0', 'cms:street:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9013, '街道删除', 9001, 4, '#', '', '', 1, 0, 'F', '0', '0', 'cms:street:remove', '#', 103, 1, NOW(), NULL, NULL, ''),
(9014, '街道授权', 9001, 5, '#', '', '', 1, 0, 'F', '0', '0', 'cms:street:auth', '#', 103, 1, NOW(), NULL, NULL, ''),
(9017, '街道人员详情', 9015, 1, '#', '', '', 1, 0, 'F', '0', '0', 'cms:streetUser:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9018, '街道人员授权', 9015, 2, '#', '', '', 1, 0, 'F', '0', '0', 'cms:streetUser:auth', '#', 103, 1, NOW(), NULL, NULL, ''),
(9019, '街道授权维护', 9016, 1, '#', '', '', 1, 0, 'F', '0', '0', 'cms:streetAuth:auth', '#', 103, 1, NOW(), NULL, NULL, ''),
(9020, '站点保存', 9002, 1, '#', '', '', 1, 0, 'F', '0', '0', 'cms:siteConfig:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9021, '站点发布', 9002, 2, '#', '', '', 1, 0, 'F', '0', '0', 'cms:siteConfig:publish', '#', 103, 1, NOW(), NULL, NULL, ''),
(9030, '标签查询', 9003, 1, '#', '', '', 1, 0, 'F', '0', '0', 'content:tag:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9031, '标签新增', 9003, 2, '#', '', '', 1, 0, 'F', '0', '0', 'content:tag:add', '#', 103, 1, NOW(), NULL, NULL, ''),
(9032, '标签修改', 9003, 3, '#', '', '', 1, 0, 'F', '0', '0', 'content:tag:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9033, '标签删除', 9003, 4, '#', '', '', 1, 0, 'F', '0', '0', 'content:tag:remove', '#', 103, 1, NOW(), NULL, NULL, ''),
(9040, '点位查询', 9004, 1, '#', '', '', 1, 0, 'F', '0', '0', 'content:poi:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9041, '点位新增', 9004, 2, '#', '', '', 1, 0, 'F', '0', '0', 'content:poi:add', '#', 103, 1, NOW(), NULL, NULL, ''),
(9042, '点位修改', 9004, 3, '#', '', '', 1, 0, 'F', '0', '0', 'content:poi:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9043, '点位删除', 9004, 4, '#', '', '', 1, 0, 'F', '0', '0', 'content:poi:remove', '#', 103, 1, NOW(), NULL, NULL, ''),
(9050, '路线查询', 9005, 1, '#', '', '', 1, 0, 'F', '0', '0', 'content:route:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9051, '路线新增', 9005, 2, '#', '', '', 1, 0, 'F', '0', '0', 'content:route:add', '#', 103, 1, NOW(), NULL, NULL, ''),
(9052, '路线修改', 9005, 3, '#', '', '', 1, 0, 'F', '0', '0', 'content:route:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9053, '路线删除', 9005, 4, '#', '', '', 1, 0, 'F', '0', '0', 'content:route:remove', '#', 103, 1, NOW(), NULL, NULL, ''),
(9060, '素材查询', 9006, 1, '#', '', '', 1, 0, 'F', '0', '0', 'content:media:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9061, '素材新增', 9006, 2, '#', '', '', 1, 0, 'F', '0', '0', 'content:media:add', '#', 103, 1, NOW(), NULL, NULL, ''),
(9062, '素材修改', 9006, 3, '#', '', '', 1, 0, 'F', '0', '0', 'content:media:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9063, '素材删除', 9006, 4, '#', '', '', 1, 0, 'F', '0', '0', 'content:media:remove', '#', 103, 1, NOW(), NULL, NULL, ''),
(9064, '素材上传', 9006, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:upload', '#', 103, 1, NOW(), NULL, NULL, ''),
(9070, '活动查询', 9007, 1, '#', '', '', 1, 0, 'F', '0', '0', 'content:activity:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9071, '活动新增', 9007, 2, '#', '', '', 1, 0, 'F', '0', '0', 'content:activity:add', '#', 103, 1, NOW(), NULL, NULL, ''),
(9072, '活动修改', 9007, 3, '#', '', '', 1, 0, 'F', '0', '0', 'content:activity:edit', '#', 103, 1, NOW(), NULL, NULL, ''),
(9073, '活动删除', 9007, 4, '#', '', '', 1, 0, 'F', '0', '0', 'content:activity:remove', '#', 103, 1, NOW(), NULL, NULL, ''),
(9080, '二维码查询', 9008, 1, '#', '', '', 1, 0, 'F', '0', '0', 'content:qrcode:query', '#', 103, 1, NOW(), NULL, NULL, ''),
(9081, '二维码生成', 9008, 2, '#', '', '', 1, 0, 'F', '0', '0', 'content:qrcode:add', '#', 103, 1, NOW(), NULL, NULL, '');
