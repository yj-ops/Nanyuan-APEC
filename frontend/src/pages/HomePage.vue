<template>
  <div class="home">
    <section class="hero">
      <div class="hero-bg">
        <div class="star" v-for="i in 80" :key="i" :style="starStyle(i)"></div>
      </div>
      <div class="hero-content">
        <h1 class="hero-title">
          <span class="line-1">{{ tr('在南园，遇见亚太', 'In Nanyuan, meet Asia-Pacific') }}</span>
          <span class="line-2">Nanyuan APEC Digital Garden</span>
        </h1>
        <p class="hero-sub">
          {{ tr('从南园出发，飞向亚太 21 个合作经济体；让世界看见南园。',
                'Depart from Nanyuan, fly across 21 APEC economies; let the world see Nanyuan.') }}
        </p>
        <div class="hero-stats glass-card">
          <div class="stat">
            <div class="num">{{ poiStats.apec }}</div>
            <div class="lbl">{{ tr('APEC 经济体', 'Economies') }}</div>
          </div>
          <div class="dot">·</div>
          <div class="stat">
            <div class="num">{{ poiStats.nanyuan }}</div>
            <div class="lbl">{{ tr('南园锦囊', 'Nanyuan POIs') }}</div>
          </div>
          <div class="dot">·</div>
          <div class="stat">
            <div class="num">{{ poiStats.total }}</div>
            <div class="lbl">{{ tr('真实坐标', 'Real coords') }}</div>
          </div>
        </div>
        <div class="hero-actions">
          <router-link to="/garden" class="btn btn-primary">
            {{ tr('探索 APEC 花园 →', 'Explore APEC Garden →') }}
          </router-link>
          <router-link to="/nanyuan" class="btn btn-ghost">
            {{ tr('南园生活锦囊', 'Nanyuan Life Guide') }}
          </router-link>
        </div>
      </div>
    </section>

    <section class="api-status">
      <div class="glass-card status-card">
        <div class="status-row">
          <strong>{{ tr('后端连通状态', 'Backend Status') }}：</strong>
          <span :class="['status-dot', apiOk ? 'ok' : (apiOk === false ? 'fail' : 'wait')]"></span>
          <span class="status-text">{{ apiText }}</span>
          <button class="status-retry" @click="checkApi">↻ {{ tr('重试', 'Retry') }}</button>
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

const localeStore = useLocaleStore();
const locale = computed(() => localeStore.locale);
function tr(zh: string, en: string) { return locale.value === 'zh-CN' ? zh : en; }

const poiStats = ref({ apec: 21, nanyuan: 20, total: 41 });
const apiOk = ref<boolean | null>(null);
const apiHint = ref('');
const apiText = computed(() => {
  if (apiOk.value === null) return tr('检测中…', 'Checking…');
  if (apiOk.value) return tr('已连通', 'Connected');
  return tr('未连通', 'Disconnected');
});

async function checkApi() {
  apiOk.value = null;
  apiHint.value = '';
  try {
    await ping();
    const r = await listPoi();
    poiStats.value.apec = r.data.filter(p => p.category === 'apec').length;
    poiStats.value.nanyuan = r.data.filter(p => p.category === 'nanyuan').length;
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

onMounted(checkApi);

function starStyle(i: number) {
  const x = (i * 53.7) % 100;
  const y = (i * 31.3) % 100;
  const s = 1 + ((i * 7) % 3);
  const o = 0.4 + ((i * 11) % 60) / 100;
  return {
    left: `${x}%`,
    top: `${y}%`,
    width: `${s}px`,
    height: `${s}px`,
    opacity: o,
    animationDelay: `${(i * 0.1) % 4}s`
  };
}
</script>

<style scoped>
.home { display: flex; flex-direction: column; gap: 28px; }

.hero {
  position: relative;
  min-height: 480px;
  border-radius: 24px;
  overflow: hidden;
  background: var(--grad-night);
  border: 1px solid var(--glass-border-color);
  display: flex;
  align-items: center;
  justify-content: center;
}
.hero-bg { position: absolute; inset: 0; pointer-events: none; }
.star {
  position: absolute;
  background: #fff;
  border-radius: 50%;
  animation: twinkle 4s ease-in-out infinite;
}
@keyframes twinkle {
  0%, 100% { opacity: var(--o, 0.6); }
  50% { opacity: 0.15; }
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  padding: 60px 24px;
  max-width: 880px;
}

.hero-title {
  font-size: clamp(28px, 4vw, 48px);
  font-weight: 700;
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
}
.line-1 {
  background: var(--grad-gold);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}
.line-2 {
  font-size: 0.5em;
  font-weight: 400;
  color: var(--text-secondary);
  letter-spacing: 0.06em;
}

.hero-sub {
  color: var(--text-secondary);
  margin-bottom: 32px;
  font-size: 15px;
  line-height: 1.7;
}

.hero-stats {
  display: inline-flex;
  align-items: center;
  gap: 22px;
  margin-bottom: 28px;
}
.stat .num {
  font-size: 32px;
  font-weight: 700;
  color: var(--apec-gold);
  font-family: 'DIN Alternate', monospace;
}
.stat .lbl {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}
.dot { color: var(--apec-gold); font-size: 24px; }

.hero-actions {
  display: flex;
  gap: 14px;
  justify-content: center;
  flex-wrap: wrap;
}
.btn {
  padding: 12px 28px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 600;
  transition: all .2s;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: 1px solid transparent;
}
.btn-primary {
  background: var(--grad-gold);
  color: var(--apec-deep);
  box-shadow: 0 6px 20px rgba(247, 181, 0, 0.35);
}
.btn-primary:hover { transform: translateY(-2px); box-shadow: 0 10px 28px rgba(247, 181, 0, 0.55); }
.btn-ghost {
  background: transparent;
  color: var(--apec-teal);
  border-color: var(--apec-teal);
}
.btn-ghost:hover { background: rgba(43, 182, 166, 0.1); }

.api-status .status-card { padding: 16px 20px; }
.status-row { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.status-dot {
  width: 10px; height: 10px; border-radius: 50%;
  display: inline-block;
  background: var(--text-hint);
}
.status-dot.ok { background: var(--success); box-shadow: 0 0 8px var(--success); }
.status-dot.fail { background: var(--danger); box-shadow: 0 0 8px var(--danger); }
.status-dot.wait { background: var(--warning); animation: pulse 1.2s infinite; }
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.3; } }
.status-text { color: var(--text-primary); font-weight: 500; }
.status-retry {
  margin-left: auto;
  color: var(--apec-gold);
  font-size: 13px;
  padding: 4px 10px;
  border-radius: 6px;
  border: 1px solid var(--apec-gold);
}
.status-hint {
  margin-top: 8px;
  font-size: 12px;
  color: var(--text-secondary);
  line-height: 1.6;
}
</style>
