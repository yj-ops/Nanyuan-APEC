<template>
  <div class="list-page">
    <div class="page-header">
      <div>
        <h2>{{ title }}</h2>
        <p class="sub">{{ subtitle }}</p>
      </div>
      <div class="count-badge">
        {{ pois.length }} {{ tr('个点位', 'POIs') }}
      </div>
    </div>

    <div v-if="loading" class="state">{{ tr('加载中…', 'Loading…') }}</div>
    <div v-else-if="error" class="state state-error">
      {{ error }}
      <button class="btn-retry" @click="load">↻ {{ tr('重试', 'Retry') }}</button>
    </div>
    <div v-else-if="pois.length === 0" class="state">
      {{ tr('暂无数据。请确认后端已启动并导入 SQL。', 'No data yet. Please start backend and import SQL.') }}
    </div>
    <div v-else class="poi-grid">
      <router-link
        v-for="p in pois" :key="p.id"
        :to="`/poi/${p.id}`"
        class="poi-card glass-card"
        :style="{ '--accent': p.themeColor || '#F7B500' }"
      >
        <div class="poi-head">
          <span class="emoji">{{ p.iconEmoji || '📍' }}</span>
          <div class="poi-title">
            <div class="name">{{ displayName(p) }}</div>
            <div v-if="displayKeyword(p)" class="kw">{{ displayKeyword(p) }}</div>
          </div>
        </div>
        <div v-if="displayDesc(p)" class="poi-desc">{{ displayDesc(p) }}</div>
        <div class="poi-meta">
          <span class="chip">{{ categoryLabel(p.category) }}</span>
          <span v-if="p.countryCode" class="chip">{{ p.countryCode }}</span>
          <span v-if="p.recommendTime" class="time">⏱ {{ p.recommendTime }}</span>
        </div>
      </router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useLocaleStore } from '@/stores/locale';
import { listPoi, type PoiVo } from '@/api/poi';

const props = defineProps<{ category: 'apec' | 'nanyuan' }>();

const route = useRoute();
const localeStore = useLocaleStore();
const locale = computed(() => localeStore.locale);
function tr(zh: string, en: string) { return locale.value === 'zh-CN' ? zh : en; }

const pois = ref<PoiVo[]>([]);
const loading = ref(false);
const error = ref('');

const title = computed(() => props.category === 'apec'
  ? tr('国际风情志 · VR 数字文化图谱', 'World Vista · VR Cultural Atlas')
  : tr('南园生活锦囊', 'Nanyuan Life Guide'));

const subtitle = computed(() => props.category === 'apec'
  ? tr('精选 APEC 21 个合作经济体的文旅场景，可视化还原与沉浸式体验。', '21 APEC economies — visualised and immersive.')
  : tr('南园街道 20 个商业、文旅与特色文化场景。', '20 commercial, cultural, and heritage scenes in Nanyuan.'));

function displayName(p: PoiVo): string {
  return p.i18n?.[locale.value]?.name || p.i18n?.['zh-CN']?.name || p.code;
}
function displayKeyword(p: PoiVo): string {
  return p.i18n?.[locale.value]?.keyword || p.i18n?.['zh-CN']?.keyword || '';
}
function displayDesc(p: PoiVo): string {
  return p.i18n?.[locale.value]?.descPlain || p.i18n?.['zh-CN']?.descPlain || '';
}
function categoryLabel(c: string) {
  return c === 'apec' ? 'APEC' : (c === 'nanyuan' ? tr('南园', 'Nanyuan') : c);
}

async function load() {
  loading.value = true;
  error.value = '';
  try {
    const r = await listPoi(props.category);
    pois.value = r.data || [];
  } catch (e: any) {
    error.value = tr(
      `加载失败：${e?.message || e}。请确认后端已启动并导入 SQL。`,
      `Failed to load: ${e?.message || e}. Please start backend and import SQL.`
    );
  } finally {
    loading.value = false;
  }
}

watch(() => props.category, load);
watch(() => route.fullPath, () => load());
onMounted(load);
</script>

<style scoped>
.list-page { display: flex; flex-direction: column; gap: 24px; }

.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}
.page-header h2 {
  font-size: 28px;
  font-weight: 700;
  background: var(--grad-gold);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 6px;
}
.sub { color: var(--text-secondary); font-size: 14px; }
.count-badge {
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(43, 182, 166, 0.15);
  color: var(--apec-teal);
  font-size: 13px;
  border: 1px solid rgba(43, 182, 166, 0.35);
}

.state {
  padding: 60px 20px;
  text-align: center;
  color: var(--text-secondary);
  border: 1px dashed var(--divider);
  border-radius: 16px;
}
.state-error { color: var(--danger); border-color: var(--danger); }
.btn-retry {
  margin-left: 10px;
  padding: 4px 12px;
  border: 1px solid var(--apec-gold);
  color: var(--apec-gold);
  border-radius: 999px;
  font-size: 13px;
}

.poi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.poi-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 18px 20px;
  position: relative;
  overflow: hidden;
  text-decoration: none;
  color: inherit;
  transition: transform .25s, box-shadow .25s;
}
.poi-card::before {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0;
  height: 3px;
  background: linear-gradient(90deg, transparent, var(--accent), transparent);
}

.poi-head { display: flex; align-items: flex-start; gap: 12px; }
.emoji { font-size: 32px; line-height: 1; }
.poi-title { flex: 1; min-width: 0; }
.name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.kw {
  font-size: 12px;
  color: var(--accent, var(--apec-gold));
  font-weight: 500;
}

.poi-desc {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.poi-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  flex-wrap: wrap;
  margin-top: auto;
}
.time {
  margin-left: auto;
  color: var(--text-hint);
  font-size: 12px;
}
</style>
