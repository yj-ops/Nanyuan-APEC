<template>
  <div class="list-page">
    <div class="page-header glass-card">
      <div class="copy">
        <h2>{{ title }}</h2>
        <p class="sub">{{ subtitle }}</p>
      </div>
      <div class="count-badge">
        {{ pois.length }} {{ tr('个点位', 'POIs') }}
      </div>
    </div>

    <div v-if="loading" class="state glass-card">{{ tr('加载中…', 'Loading…') }}</div>

    <div v-else-if="error" class="state state-error glass-card">
      {{ error }}
      <button class="btn-retry" @click="load">{{ tr('重试', 'Retry') }}</button>
    </div>

    <div v-else-if="pois.length === 0" class="state glass-card">
      {{ tr('暂无数据。请确认后端已启动并导入 SQL。', 'No data yet. Please start backend and import SQL.') }}
    </div>

    <div v-else class="poi-grid">
      <router-link
        v-for="p in pois"
        :key="p.id"
        :to="poiPath(p.id)"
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
          <span v-if="p.recommendTime" class="time">{{ p.recommendTime }}</span>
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
import { withStreetPath } from '@/api/client';

const props = defineProps<{ category: 'apec' | 'nanyuan' }>();

const route = useRoute();
const localeStore = useLocaleStore();
const locale = computed(() => localeStore.locale);

function tr(zh: string, en: string) {
  return locale.value === 'zh-CN' ? zh : en;
}

const pois = ref<PoiVo[]>([]);
const loading = ref(false);
const error = ref('');

const title = computed(() => (
  props.category === 'apec'
    ? tr('国际风情街 · VR 数字文化图谱', 'World Vista · VR Cultural Atlas')
    : tr('南园生活指南', 'Nanyuan Life Guide')
));

const subtitle = computed(() => (
  props.category === 'apec'
    ? tr('精选 APEC 21 个经济体的文化与旅行线索，以更轻盈的液态玻璃界面展开。', 'An airy liquid-glass atlas for all 21 APEC economies.')
    : tr('围绕 iN 城市广场与南园街区的商业、文化与在地体验信息。', 'Commercial, cultural, and neighborhood scenes around iN City Plaza and Nanyuan.')
));

function displayName(p: PoiVo): string {
  return p.i18n?.[locale.value]?.name || p.i18n?.['zh-CN']?.name || p.code;
}

function displayKeyword(p: PoiVo): string {
  return p.i18n?.[locale.value]?.keyword || p.i18n?.['zh-CN']?.keyword || '';
}

function displayDesc(p: PoiVo): string {
  return p.i18n?.[locale.value]?.descPlain || p.i18n?.['zh-CN']?.descPlain || '';
}

function categoryLabel(category: string) {
  return category === 'apec' ? 'APEC' : (category === 'nanyuan' ? tr('南园', 'Nanyuan') : category);
}

function poiPath(id: string | number) {
  return withStreetPath(`/poi/${id}`);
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
watch(() => route.fullPath, load);
onMounted(load);
</script>

<style scoped>
.list-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  flex-wrap: wrap;
}

.copy {
  max-width: 760px;
}

.page-header h2 {
  font-size: clamp(26px, 3.2vw, 38px);
  font-weight: 700;
  letter-spacing: -0.04em;
}

.sub {
  margin-top: 8px;
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.7;
}

.count-badge {
  min-height: 42px;
  padding: 0 16px;
  border-radius: 999px;
  display: inline-flex;
  align-items: center;
  color: var(--text-primary);
  font-size: 13px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  background: rgba(255, 255, 255, 0.08);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.18);
}

.state {
  min-height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  text-align: center;
  color: var(--text-secondary);
}

.state-error {
  color: var(--danger);
}

.btn-retry {
  min-height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-primary);
}

.poi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 18px;
}

.poi-card {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 220px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  text-decoration: none;
  color: inherit;
}

.poi-card::before {
  content: '';
  position: absolute;
  inset: 0 auto auto 0;
  width: 100%;
  height: 72px;
  background:
    linear-gradient(135deg, color-mix(in srgb, var(--accent) 42%, transparent), transparent 72%);
  opacity: 0.9;
}

.poi-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  position: relative;
  z-index: 1;
}

.emoji {
  font-size: 32px;
  line-height: 1;
}

.poi-title {
  flex: 1;
  min-width: 0;
}

.name {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.kw {
  font-size: 12px;
  color: var(--accent, var(--apec-gold));
  font-weight: 600;
}

.poi-desc {
  position: relative;
  z-index: 1;
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.poi-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  flex-wrap: wrap;
  margin-top: auto;
  position: relative;
  z-index: 1;
}

.time {
  margin-left: auto;
  color: var(--text-hint);
  font-size: 12px;
}

@media (max-width: 768px) {
  .page-header {
    align-items: flex-start;
  }

  .poi-grid {
    grid-template-columns: 1fr;
  }
}
</style>
