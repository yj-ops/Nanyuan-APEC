# 南园 APEC 国际风情数字花园 · MVP 骨架

> 基于项目计划书与开发文档 v1.0，当前交付为 **MVP 骨架**：前后端结构完整、数据库可初始化、前后端已连通，点位列表与详情可正常访问。三维地球、Mapbox 南园、VR/WebXR、视频上传、CMS 运营端、推荐路线飞行动画等在开发文档规划内的高级能力待后续迭代。

## 目录结构

```
Nanyuan-APEC-Digital-Garden/
├── backend/                  # RuoYi-Vue-Plus（Gitee dromara 官方源码 · 已注入 ruoyi-apec 业务模块）
│   └── ruoyi-modules/ruoyi-apec/       # 本项目新增的业务模块
├── frontend/                 # Vue 3 + Vite + TypeScript（前台 H5/桌面）
├── sql/
│   ├── 01_schema.sql         # 建表（t_poi / t_poi_i18n / t_route / t_media 等 15 张业务表）
│   └── 02_seed.sql           # 种子数据（21 个 APEC 经济体 + 20 个南园锦囊 + 3 条推荐路线）
├── docs/                     # 预留文档目录
└── README.md
```

## 本次已实现

- ✅ RuoYi-Vue-Plus（Spring Boot 3 / JDK 17 / Sa-Token / MyBatis-Plus）全量源码
- ✅ 新增 `ruoyi-apec` 业务模块并挂到 `ruoyi-modules/pom.xml` 与 `ruoyi-admin/pom.xml`
- ✅ 业务表 DDL 与种子数据 SQL
- ✅ 前台免登录公开接口：
  - `GET /public/ping` 健康检查
  - `GET /public/poi?category=apec|nanyuan` 点位列表
  - `GET /public/poi/{id}` 点位详情（含三语字段）
- ✅ Vue 3 前端：首页、APEC 花园列表、南园锦囊列表、POI 详情、双主题（暗/明）、中英文切换
- ✅ 前后端连通：Vite 开发代理 `/api → :8080`，首页展示后端连通状态

## 启动步骤

### 一、初始化数据库（本地 MySQL 8.0）

```sql
-- 1. 用 RuoYi 官方的 ry-vue.sql 初始化若依系统库（位于 backend/script/sql/ry_vue_*.sql）
--    先跑 ry_vue_5.X.sql（根据下载版本），再跑各功能模块 sql。
-- 2. 导入本项目业务表
source D:/协会/Nanyuan-APEC-Digital-Garden/sql/01_schema.sql;
source D:/协会/Nanyuan-APEC-Digital-Garden/sql/02_seed.sql;
```

> 若依自带 SQL 位置：`backend/script/sql/`。首次启动请先跑它们再跑本项目的 `01_schema.sql / 02_seed.sql`。

### 二、启动后端（:8080）

编辑 `backend/ruoyi-admin/src/main/resources/application-dev.yml` 中的 MySQL / Redis 连接信息（host / port / user / password / database）。

```bash
cd backend
# 用 IDE (IDEA) 打开，以 DromaraApplication 为主类，profile=dev 启动
# 或命令行：
mvn clean install -DskipTests
cd ruoyi-admin && mvn spring-boot:run
```

启动成功后访问健康检查：

```
GET http://localhost:8080/public/ping   →   { "code": 200, "msg": "OK", "data": "pong" }
GET http://localhost:8080/public/poi    →   41 条点位
```

### 三、启动前端（:5173）

```bash
cd frontend
npm install          # 或 pnpm install / yarn
npm run dev
```

打开浏览器访问 `http://localhost:5173`，首页右下「后端连通状态」应显示绿点「已连通」，并可点击进入 APEC 花园 / 南园锦囊 / 点位详情。

## 配置要点

### 后端放行前台公开接口

文件：`backend/ruoyi-admin/src/main/resources/application.yml`

```yaml
security:
  excludes:
    # ...（若依原有）
    - /public/**   # 新增：前台公开接口免登录
```

控制器同时加了 `@SaIgnore` 注解（`ruoyi-apec/.../controller/PublicPoiController.java`）双重保险。

### 前端代理

`frontend/vite.config.ts` 已配置 `/api → http://localhost:8080`，前端所有 `axios` 请求都走 `/api` 前缀。
部署生产时，由 Nginx 反代替代（见开发文档 12.3）。

## 下一步建议（按开发文档 v1.0 里程碑）

| 周 | 下一步 |
|---|---|
| W3 | Three.js 三维地球 + 双主题星空层（`src/scene/Earth/*`、`src/scene/Starfield.ts`） |
| W4 | CMS 端：POI 管理 / 三语编辑（RuoYi Vue-Plus 管理端 `ruoyi-ui-plus` 新增菜单） |
| W5 | 大圆飞机航线 + GSAP 镜头 Timeline（`src/scene/Flight/*`） |
| W6 | WebXR VR 会话 + 全景浏览（Pannellum / 自研 WebGL 球面） |
| W7 | 阿里云 OSS 直传 + VOD 转码链路（STS 接口、`/content/media/callback`） |
| W8 | 富文本 WangEditor + 机器翻译预填 |
| W9 | 数据看板（Grafana / 前端 ECharts） |
| W10 | 首屏 LCP 达标 + 微信 JSSDK 分享 |

## 关键决策记录

- **选型**：严格按开发文档第 3 章，RuoYi-Vue-Plus 5.2.x / Spring Boot 3 / JDK 17 / MySQL 8 / Vue 3 / Vite 5 / TS 5。
- **模块划分**：不拆多个业务模块，首期只用一个 `ruoyi-apec`，等边界清晰后再按文档 6.2 拆分 `apec-admin / apec-content / apec-media / apec-stat` 等子模块。
- **鉴权**：前台 `/public/**` 免登录（文档 8.2）；CMS 走 RuoYi 原生 Sa-Token 体系。
- **三语**：后端返回全部语言版本，前端按用户选择显示；避免每次切语言重新请求。

## 冲突协调

| 情况 | 处理 |
|---|---|
| 计划书与开发文档冲突 | 技术实现细节以开发文档第 2/5/6/7/8 章为准；交付范围以计划书为补充。 |
| 暂未实现的文档能力（三维地球 / VR / CMS / 视频上传等）| 保留在骨架未落地，README 下一步建议中列明。 |
