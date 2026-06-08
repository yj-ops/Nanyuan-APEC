<template>
  <div class="home">
    <section class="hero glass-card">
      <div class="hero-bg">
        <div class="orb orb-a"></div>
        <div class="orb orb-b"></div>
        <div class="star" v-for="i in 56" :key="i" :style="starStyle(i)"></div>
      </div>

      <div class="hero-copy">
        <h1 class="hero-title">
          <span class="line-1">{{ heroTitle }}</span>
          <span class="line-2">{{ brandTitle }}</span>
        </h1>

        <p class="hero-sub">
          {{ heroSubtitle }}
        </p>

        <div class="hero-meta">
          <span class="hero-chip">{{ tr('中心定位', 'Center') }} · {{ centerName }}</span>
          <span class="hero-chip">{{ tr('布局风格', 'UI Style') }} · {{ siteConfig.uiStyle }}</span>
        </div>

        <div class="hero-stats">
          <div class="stat-pane">
            <div class="num">{{ poiStats.apec }}</div>
            <div class="lbl">{{ tr('APEC 经济体', 'Economies') }}</div>
          </div>
          <div class="stat-pane">
            <div class="num">{{ poiStats.nanyuan }}</div>
            <div class="lbl">{{ tr('南园点位', 'Nanyuan POIs') }}</div>
          </div>
          <div class="stat-pane">
            <div class="num">{{ poiStats.total }}</div>
            <div class="lbl">{{ tr('真实坐标', 'Real coords') }}</div>
          </div>
        </div>

        <div class="hero-actions">
          <router-link :to="gardenPath" class="btn btn-primary">
            {{ tr('探索 APEC 花园', 'Explore APEC Garden') }}
          </router-link>
          <router-link :to="nanyuanPath" class="btn btn-ghost">
            {{ tr('查看南园指南', 'Open Nanyuan Guide') }}
          </router-link>
        </div>
      </div>
    </section>

    <section class="api-status">
      <div class="status-card glass-card">
        <div class="status-row">
          <strong>{{ tr('后端状态', 'Backend Status') }}</strong>
          <span :class="['status-dot', apiOk ? 'ok' : (apiOk === false ? 'fail' : 'wait')]"></span>
          <span class="status-text">{{ apiText }}</span>
          <button class="status-retry" @click="checkApi">{{ tr('重试', 'Retry') }}</button>
        </div>
        <div v-if="apiHint" class="status-hint">{{ apiHint }}</div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useLocaleStore } from '@/stores/locale';
import { listPoi, ping } from '@/api/poi';
import { useSiteConfigStore } from '@/stores/siteConfig';
import { withStreetPath } from '@/api/client';

const localeStore = useLocaleStore();
const siteConfig = useSiteConfigStore();
const locale = computed(() => localeStore.locale);
const brandTitle = computed(() => (locale.value === 'zh-CN' ? siteConfig.brandTitleZh : siteConfig.brandTitleEn));
const heroTitle = computed(() => (locale.value === 'zh-CN' ? siteConfig.heroTitleZh : siteConfig.heroTitleEn));
const heroSubtitle = computed(() => (locale.value === 'zh-CN' ? siteConfig.heroSubtitleZh : siteConfig.heroSubtitleEn));
const centerName = computed(() => (locale.value === 'zh-CN' ? siteConfig.centerNameZh : siteConfig.centerNameEn));
const gardenPath = computed(() => withStreetPath('/garden'));
const nanyuanPath = computed(() => withStreetPath('/nanyuan'));

function tr(zh: string, en: string) {
  return locale.value === 'zh-CN' ? zh : en;
}

const poiStats = ref({ apec: 21, nanyuan: 20, total: 41 });
const apiOk = ref<boolean | null>(null);
const apiHint = ref('');

const apiText = computed(() => {
  if (apiOk.value === null) return tr('检测中…', 'Checking…');
  if (apiOk.value) return tr('已连接', 'Connected');
  return tr('未连接', 'Disconnected');
});

async function checkApi() {
  apiOk.value = null;
  apiHint.value = '';

  try {
    await ping();
    const r = await listPoi();
    poiStats.value.apec = r.data.filter((p) => p.category === 'apec').length;
    poiStats.value.nanyuan = r.data.filter((p) => p.category === 'nanyuan').length;
    poiStats.value.total = r.data.length;
    apiOk.value = true;
  } catch (e: any) {
    apiOk.value = false;
    apiHint.value = tr(
      `请确认后端已在 8080 端口启动，并已执行 sql/01_schema.sql 与 sql/02_seed.sql。错误：${e?.message || e}`,
      `Please make sure the backend is running on :8080 and the SQL has been imported. Error: ${e?.message || e}`
    );
  }
}

onMounted(() => {
  siteConfig.load();
  checkApi();
});

function starStyle(i: number) {
  const x = (i * 53.7) % 100;
  const y = (i * 31.3) % 100;
  const s = 1 + ((i * 7) % 3);
  const o = 0.28 + ((i * 11) % 56) / 100;

  return {
    left: `${x}%`,
    top: `${y}%`,
    width: `${s}px`,
    height: `${s}px`,
    opacity: o,
    animationDelay: `${(i * 0.11) % 4}s`
  };
}
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.hero {
  position: relative;
  min-height: 540px;
  padding: 0;
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.18), transparent 30%),
    radial-gradient(circle at 80% 20%, rgba(77, 216, 200, 0.18), transparent 26%),
    linear-gradient(180deg, rgba(8, 16, 31, 0.8), rgba(14, 24, 41, 0.72));
}

.hero-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.orb {
  position: absolute;
  border-radius: 999px;
  filter: blur(10px);
  opacity: 0.78;
}

.orb-a {
  top: 8%;
  left: 5%;
  width: 280px;
  height: 280px;
  background: radial-gradient(circle at 35% 35%, rgba(255, 255, 255, 0.55), rgba(111, 169, 255, 0.18) 48%, transparent 72%);
}

.orb-b {
  right: 4%;
  bottom: 4%;
  width: 360px;
  height: 360px;
  background: radial-gradient(circle at 35% 35%, rgba(255, 224, 139, 0.34), rgba(77, 216, 200, 0.16) 48%, transparent 72%);
}

.star {
  position: absolute;
  background: rgba(255, 255, 255, 0.88);
  border-radius: 50%;
  box-shadow: 0 0 12px rgba(255, 255, 255, 0.48);
  animation: twinkle 4s ease-in-out infinite;
}

@keyframes twinkle {
  0%,
  100% {
    opacity: var(--o, 0.6);
  }

  50% {
    opacity: 0.15;
  }
}

.hero-copy {
  position: relative;
  z-index: 1;
  max-width: 900px;
  padding: 72px 36px;
  margin: 0 auto;
  text-align: center;
}

.hero-title {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 18px;
}

.line-1 {
  font-size: clamp(32px, 4.6vw, 56px);
  font-weight: 700;
  line-height: 1.04;
  letter-spacing: -0.04em;
}

.line-2 {
  font-size: clamp(15px, 1.8vw, 19px);
  font-weight: 500;
  color: var(--text-secondary);
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.hero-sub {
  max-width: 720px;
  margin: 0 auto;
  color: var(--text-secondary);
  font-size: 16px;
  line-height: 1.75;
}

.hero-meta {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 24px;
}

.hero-chip {
  display: inline-flex;
  align-items: center;
  min-height: 38px;
  padding: 0 16px;
  border-radius: 999px;
  color: var(--text-primary);
  font-size: 12px;
  letter-spacing: 0.02em;
  background: rgba(255, 255, 255, 0.09);
  border: 1px solid rgba(255, 255, 255, 0.16);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.22),
    0 10px 30px rgba(10, 18, 34, 0.16);
  backdrop-filter: blur(18px);
  -webkit-backdrop-filter: blur(18px);
}

.hero-stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 28px;
}

.stat-pane {
  padding: 18px 20px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.18),
    0 12px 28px rgba(10, 18, 34, 0.14);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}

.num {
  font-size: clamp(30px, 4vw, 42px);
  font-weight: 700;
  color: var(--apec-gold-soft);
  line-height: 1;
  letter-spacing: -0.04em;
}

.lbl {
  margin-top: 8px;
  font-size: 12px;
  color: var(--text-secondary);
}

.hero-actions {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.btn {
  min-height: 48px;
  padding: 0 22px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.25s ease, box-shadow 0.25s ease, background 0.25s ease;
}

.btn:hover {
  transform: translateY(-1px);
}

.btn-primary {
  background: var(--grad-gold);
  color: var(--apec-deep);
  box-shadow:
    0 14px 28px rgba(247, 181, 0, 0.26),
    inset 0 1px 0 rgba(255, 255, 255, 0.35);
}

.btn-ghost {
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-primary);
  border: 1px solid rgba(255, 255, 255, 0.16);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.16);
}

.status-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
  background: var(--text-hint);
}

.status-dot.ok {
  background: var(--success);
  box-shadow: 0 0 12px var(--success);
}

.status-dot.fail {
  background: var(--danger);
  box-shadow: 0 0 12px var(--danger);
}

.status-dot.wait {
  background: var(--warning);
  animation: pulse 1.2s infinite;
}

@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.3;
  }
}

.status-text {
  color: var(--text-primary);
  font-weight: 500;
}

.status-retry {
  margin-left: auto;
  min-height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-primary);
}

.status-hint {
  color: var(--text-secondary);
  font-size: 12px;
  line-height: 1.7;
}

@media (max-width: 768px) {
  .hero {
    min-height: 520px;
  }

  .hero-copy {
    padding: 54px 18px;
  }

  .hero-sub {
    font-size: 14px;
  }

  .hero-stats {
    grid-template-columns: 1fr;
  }

  .stat-pane {
    padding: 16px 18px;
  }
}
</style>
