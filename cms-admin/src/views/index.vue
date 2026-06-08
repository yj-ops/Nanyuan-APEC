<template>
  <div class="app-container cms-dashboard">
    <section class="overview-strip">
      <div class="workspace-title">
        <p>Smart Block Console</p>
        <h1>智慧街区数字导览平台</h1>
        <span>统一管理多街道站点配置、点位、路线、活动、素材和前台发布内容。</span>
      </div>
      <div class="workspace-actions">
        <el-button type="primary" icon="Edit" @click="go('/content/config')">配置站点</el-button>
        <el-button icon="Plus" @click="go('/content/poi')">新增点位</el-button>
      </div>
    </section>

    <el-row :gutter="14" class="metric-row">
      <el-col v-for="item in metrics" :key="item.label" :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="metric-card">
          <div class="metric-icon">
            <svg-icon :icon-class="item.icon" />
          </div>
          <div>
            <span>{{ item.label }}</span>
            <strong>{{ item.value }}</strong>
            <p>{{ item.hint }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="14">
      <el-col :xs="24" :lg="15">
        <el-card shadow="hover" class="panel-card">
          <template #header>
            <div class="panel-head">
              <div>
                <strong>常用管理</strong>
                <span>最常用的内容后台入口</span>
              </div>
            </div>
          </template>

          <div class="action-grid">
            <button v-for="item in quickActions" :key="item.path" class="action-card" type="button" @click="go(item.path)">
              <span class="action-icon"><svg-icon :icon-class="item.icon" /></span>
              <strong>{{ item.title }}</strong>
              <p>{{ item.desc }}</p>
            </button>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="9">
        <el-card shadow="hover" class="panel-card">
          <template #header>
            <div class="panel-head">
              <div>
                <strong>当前重点</strong>
                <span>按开发文档继续推进</span>
              </div>
              <el-tag round type="success">CMS 一期</el-tag>
            </div>
          </template>

          <el-timeline class="task-line">
            <el-timeline-item v-for="task in tasks" :key="task.title" :type="task.type" :hollow="task.hollow">
              <strong>{{ task.title }}</strong>
              <p>{{ task.desc }}</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="14">
      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="panel-card">
          <template #header>
            <div class="panel-head">
              <div>
                <strong>前台展示开关</strong>
                <span>给运营同学看的通俗入口</span>
              </div>
              <el-button link type="primary" @click="go('/content/config')">去配置</el-button>
            </div>
          </template>
          <div class="switch-preview">
            <div v-for="item in switches" :key="item.title" class="switch-row">
              <div>
                <strong>{{ item.title }}</strong>
                <p>{{ item.desc }}</p>
              </div>
              <el-switch :model-value="true" disabled />
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card shadow="hover" class="panel-card">
          <template #header>
            <div class="panel-head">
              <div>
                <strong>后台能力</strong>
                <span>已经接入的后端接口模块</span>
              </div>
            </div>
          </template>
          <div class="capability-list">
            <el-tag v-for="item in capabilities" :key="item" size="large" effect="plain">{{ item }}</el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="Index" lang="ts">
import { getStatOverview } from '@/api/content/stat';
import { listManageableStreet } from '@/api/content/street';
import { useRouter } from 'vue-router';

const router = useRouter();

const stat = reactive({
  totalEvents: 0,
  pageViews: 0,
  shares: 0,
  uniqueSessions: 0
});

const metrics = computed(() => [
  { label: '总事件', value: stat.totalEvents, hint: '前台累计上报', icon: 'chart' },
  { label: '浏览量', value: stat.pageViews, hint: '页面与点位访问', icon: 'eye-open' },
  { label: '分享次数', value: stat.shares, hint: '传播分享行为', icon: 'link' },
  { label: '访客会话', value: stat.uniqueSessions, hint: '去重访问会话', icon: 'people' }
]);

const quickActions = [
  { title: '街道管理', desc: '维护街道档案、路径和管理授权', icon: 'company', path: '/content/street' },
  { title: '站点配置', desc: '按街道保存草稿、发布和下架前台配置', icon: 'edit', path: '/content/config' },
  { title: '点位管理', desc: '维护 APEC 与南园点位、多语言和坐标', icon: 'poi', path: '/content/poi' },
  { title: '路线管理', desc: '配置推荐游览路线和飞行顺序', icon: 'guide', path: '/content/route' },
  { title: '素材与视频', desc: '管理图片、视频、模型和全景资源', icon: 'media', path: '/content/media' },
  { title: '活动横幅', desc: '控制首页 Banner、卡片和弹窗活动', icon: 'date', path: '/content/activity' },
  { title: '数据看板', desc: '查看浏览、分享和热门点位数据', icon: 'chart', path: '/content/stat' }
];

const tasks = [
  { title: '多街道站点配置闭环', desc: '街道管理、站点草稿、发布快照和公开接口已接入。', type: 'success', hollow: false },
  { title: '继续扩展内容隔离', desc: '点位、路线、素材等模块后续按 street_id 过滤。', type: 'primary', hollow: false },
  { title: '公开前台识别街道', desc: '前台可按 X-Street-Code 读取 /public/site/config。', type: 'info', hollow: true }
];

const switches = [
  { title: '首页展示', desc: '控制公开前台首页模块是否显示' },
  { title: '点位地图', desc: '控制地图和点位入口是否显示' },
  { title: '分享入口', desc: '控制二维码与分享卡片是否启用' }
];

const capabilities = ['街道管理', '街道授权', '站点草稿', '发布快照', '公开接口', '点位 CRUD', '路线管理', '素材登记'];

const go = (path: string) => {
  router.push(path);
};

const loadStats = async () => {
  try {
    const streetRes = await listManageableStreet();
    const streetId = streetRes.data?.[0]?.id;
    const res = await getStatOverview({ streetId });
    Object.assign(stat, res.data || {});
  } catch {
    // 控制台数据只是辅助展示，接口不可用时保持 0，不影响后台入口使用。
  }
};

onMounted(loadStats);
</script>

<style lang="scss" scoped>
.cms-dashboard {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.overview-strip,
.metric-card,
.panel-card {
  border: 1px solid rgba(255, 255, 255, 0.74);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.76);
  box-shadow: 0 18px 42px rgba(49, 86, 128, 0.12);
  backdrop-filter: blur(18px);
}

.overview-strip {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  padding: 24px 28px;
}

.workspace-title p {
  margin: 0 0 8px;
  color: #5d7393;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.workspace-title h1 {
  margin: 0;
  color: #10213b;
  font-size: clamp(30px, 3vw, 44px);
  line-height: 1.05;
}

.workspace-title span {
  display: block;
  margin-top: 10px;
  color: #536985;
}

.workspace-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.metric-card {
  display: flex;
  gap: 14px;
  min-height: 126px;
}

.metric-icon,
.action-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 auto;
  border-radius: 18px;
  color: #3b6fb6;
  background: rgba(120, 167, 255, 0.14);
}

.metric-icon {
  width: 48px;
  height: 48px;
}

.metric-card span,
.panel-head span,
.action-card p,
.task-line p,
.switch-row p {
  color: #60728e;
}

.metric-card strong {
  display: block;
  margin-top: 4px;
  color: #10213b;
  font-size: 30px;
}

.metric-card p,
.action-card p,
.task-line p,
.switch-row p {
  margin: 6px 0 0;
  line-height: 1.6;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.panel-head strong {
  display: block;
  color: #10213b;
  font-size: 18px;
}

.panel-head span {
  display: block;
  margin-top: 4px;
  font-size: 13px;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.action-card {
  min-height: 150px;
  padding: 18px;
  text-align: left;
  cursor: pointer;
  border: 1px solid rgba(154, 177, 206, 0.28);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.7);
  transition:
    transform 0.18s ease,
    box-shadow 0.18s ease;
}

.action-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 30px rgba(49, 86, 128, 0.16);
}

.action-icon {
  width: 40px;
  height: 40px;
}

.action-card strong {
  display: block;
  margin-top: 14px;
  color: #142540;
  font-size: 18px;
}

.task-line {
  padding-top: 4px;
}

.switch-preview {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.switch-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.62);
}

.switch-row strong {
  color: #142540;
}

.capability-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

@media (max-width: 1080px) {
  .overview-strip {
    flex-direction: column;
  }

  .workspace-actions {
    justify-content: flex-start;
  }

  .action-grid {
    grid-template-columns: 1fr;
  }
}
</style>
