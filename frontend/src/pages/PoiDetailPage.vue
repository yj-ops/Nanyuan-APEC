<template>
  <div class="detail-page">
    <button class="back-btn" @click="$router.back()">← {{ tr('返回', 'Back') }}</button>

    <div v-if="loading" class="state">{{ tr('加载中…', 'Loading…') }}</div>
    <div v-else-if="error" class="state state-error">{{ error }}</div>
    <div v-else-if="poi" class="poi-detail">
      <div class="cover glass-card" :style="{ background: gradientFor(poi) }">
        <span class="big-emoji">{{ poi.iconEmoji || '📍' }}</span>
      </div>

      <div class="content">
        <div class="title-row">
          <h1>{{ name }}</h1>
          <div class="locale-tabs">
            <button
              v-for="loc in availableLocales" :key="loc"
              :class="['tab', { active: tab === loc }]"
              @click="tab = loc"
            >{{ loc === 'zh-CN' ? '中文' : (loc === 'en-US' ? 'English' : loc) }}</button>
          </div>
        </div>

        <div v-if="subtitle" class="subtitle">{{ subtitle }}</div>
        <div v-if="keyword" class="kw-row"><span class="kw-chip">{{ keyword }}</span></div>

        <p v-if="desc" class="desc">{{ desc }}</p>

        <div class="meta-grid">
          <div class="meta-item">
            <span class="meta-lbl">{{ tr('编码', 'Code') }}</span>
            <span class="meta-val">{{ poi.code }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-lbl">{{ tr('分类', 'Category') }}</span>
            <span class="meta-val">{{ poi.category === 'apec' ? 'APEC' : tr('南园', 'Nanyuan') }}</span>
          </div>
          <div v-if="poi.countryCode" class="meta-item">
            <span class="meta-lbl">{{ tr('国家/地区', 'Country/Region') }}</span>
            <span class="meta-val">{{ poi.countryCode }}</span>
          </div>
          <div class="meta-item">
            <span class="meta-lbl">{{ tr('坐标', 'Coords') }}</span>
            <span class="meta-val">{{ Number(poi.lat).toFixed(4) }}, {{ Number(poi.lng).toFixed(4) }}</span>
          </div>
          <div v-if="poi.recommendTime" class="meta-item">
            <span class="meta-lbl">{{ tr('推荐时段', 'Recommended Time') }}</span>
            <span class="meta-val">{{ poi.recommendTime }}</span>
          </div>
        </div>

        <div class="actions">
          <button class="btn btn-disabled" disabled>🥽 {{ tr('VR 全景（开发中）', 'VR Panorama (WIP)') }}</button>
          <button class="btn btn-disabled" disabled>✈️ {{ tr('飞往此地（开发中）', 'Fly here (WIP)') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useLocaleStore } from '@/stores/locale';
import { getPoi, type PoiVo } from '@/api/poi';

const props = defineProps<{ id: string }>();
const route = useRoute();
const localeStore = useLocaleStore();
const locale = computed(() => localeStore.locale);
function tr(zh: string, en: string) { return locale.value === 'zh-CN' ? zh : en; }

const poi = ref<PoiVo | null>(null);
const loading = ref(false);
const error = ref('');
const tab = ref<'zh-CN' | 'en-US'>(locale.value);

const availableLocales = computed(() => poi.value ? Object.keys(poi.value.i18n) : []);

const i18nField = computed(() => poi.value?.i18n?.[tab.value] || poi.value?.i18n?.['zh-CN']);
const name = computed(() => i18nField.value?.name || poi.value?.code || '');
const subtitle = computed(() => i18nField.value?.subtitle || '');
const keyword = computed(() => i18nField.value?.keyword || '');
const desc = computed(() => i18nField.value?.descPlain || '');

function gradientFor(p: PoiVo) {
  const c = p.themeColor || '#F7B500';
  return `linear-gradient(135deg, ${c}33 0%, ${c}11 60%, transparent 100%), var(--bg-surface)`;
}

async function load() {
  loading.value = true;
  error.value = '';
  poi.value = null;
  try {
    const r = await getPoi(Number(props.id));
    poi.value = r.data;
    if (poi.value && !poi.value.i18n[tab.value]) {
      tab.value = (Object.keys(poi.value.i18n)[0] as any) || 'zh-CN';
    }
  } catch (e: any) {
    error.value = tr(`加载失败：${e?.message || e}`, `Failed: ${e?.message || e}`);
  } finally {
    loading.value = false;
  }
}

watch(() => route.params.id, load);
watch(locale, (v) => { if (poi.value && poi.value.i18n[v]) tab.value = v as any; });
onMounted(load);
</script>

<style scoped>
.detail-page { display: flex; flex-direction: column; gap: 18px; }

.back-btn {
  align-self: flex-start;
  padding: 6px 14px;
  border-radius: 999px;
  border: 1px solid var(--divider);
  color: var(--text-secondary);
  font-size: 13px;
}
.back-btn:hover { color: var(--apec-gold); border-color: var(--apec-gold); }

.state { padding: 60px 20px; text-align: center; color: var(--text-secondary); }
.state-error { color: var(--danger); }

.poi-detail {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 2fr);
  gap: 24px;
}
@media (max-width: 768px) {
  .poi-detail { grid-template-columns: 1fr; }
}

.cover {
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 24px;
}
.big-emoji { font-size: 120px; line-height: 1; filter: drop-shadow(0 8px 24px rgba(0,0,0,0.35)); }

.content { padding: 6px 4px; }

.title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
.title-row h1 {
  font-size: clamp(24px, 3vw, 36px);
  background: var(--grad-gold);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.locale-tabs { display: inline-flex; background: var(--glass-bg); border-radius: 999px; padding: 4px; border: 1px solid var(--glass-border-color); }
.tab {
  padding: 4px 14px;
  border-radius: 999px;
  font-size: 12px;
  color: var(--text-secondary);
}
.tab.active { background: var(--grad-gold); color: var(--apec-deep); font-weight: 600; }

.subtitle { color: var(--text-secondary); margin-top: 8px; font-size: 15px; }
.kw-row { margin-top: 10px; }
.kw-chip { display: inline-block; padding: 4px 12px; border-radius: 999px; background: rgba(247, 181, 0, 0.12); color: var(--apec-gold); border: 1px solid rgba(247, 181, 0, 0.35); font-size: 13px; }

.desc {
  margin-top: 18px;
  line-height: 1.85;
  color: var(--text-primary);
  font-size: 15px;
}

.meta-grid {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
  padding: 16px;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border-color);
  border-radius: 12px;
}
.meta-item { display: flex; flex-direction: column; gap: 2px; }
.meta-lbl { font-size: 11px; color: var(--text-hint); text-transform: uppercase; letter-spacing: 0.05em; }
.meta-val { font-size: 14px; color: var(--text-primary); }

.actions { margin-top: 22px; display: flex; gap: 10px; flex-wrap: wrap; }
.btn { padding: 10px 20px; border-radius: 999px; font-size: 13px; }
.btn-disabled { background: var(--glass-bg); color: var(--text-hint); border: 1px dashed var(--divider); cursor: not-allowed; }
</style>
