<template>
  <div class="detail-page">
    <button class="back-btn" @click="$router.back()">{{ tr('返回', 'Back') }}</button>

    <div v-if="loading" class="state glass-card">{{ tr('加载中…', 'Loading…') }}</div>
    <div v-else-if="error" class="state state-error glass-card">{{ error }}</div>

    <div v-else-if="poi" class="poi-detail">
      <div class="cover glass-card" :style="{ background: gradientFor(poi) }">
        <video
          v-if="poi.video?.url"
          class="cover-media"
          :src="poi.video.url"
          :poster="poi.video.coverUrl || poi.cover?.url || poi.cover?.coverUrl"
          controls
          playsinline
        ></video>
        <img
          v-else-if="coverImage"
          class="cover-media"
          :src="coverImage"
          :alt="name"
        />
        <span v-else class="big-emoji">{{ poi.iconEmoji || '📍' }}</span>
      </div>

      <div class="content glass-card">
        <div class="title-row">
          <div>
            <h1>{{ name }}</h1>
            <div v-if="subtitle" class="subtitle">{{ subtitle }}</div>
          </div>

          <div class="locale-tabs">
            <button
              v-for="loc in availableLocales"
              :key="loc"
              :class="['tab', { active: tab === loc }]"
              @click="tab = loc === 'zh-CN' ? 'zh-CN' : 'en-US'"
            >
              {{ loc === 'zh-CN' ? '中文' : (loc === 'en-US' ? 'English' : loc) }}
            </button>
          </div>
        </div>

        <div v-if="keyword" class="kw-row">
          <span class="kw-chip">{{ keyword }}</span>
        </div>

        <div v-if="descHtml" class="desc rich-desc" v-html="descHtml"></div>
        <p v-else-if="desc" class="desc">{{ desc }}</p>

        <div v-if="poi.tags?.length" class="tag-row">
          <span
            v-for="tag in poi.tags"
            :key="tag.code"
            class="tag-chip"
            :style="{ '--tag-color': tag.color || poi.themeColor || '#F7B500' }"
          >
            {{ tag.name }}
          </span>
        </div>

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

        <div class="media-grid">
          <a v-if="poi.cover?.url" class="media-item" :href="poi.cover.url" target="_blank" rel="noreferrer">
            <span class="media-lbl">{{ tr('封面素材', 'Cover') }}</span>
            <span class="media-val">{{ poi.cover.title || tr('查看图片', 'Open image') }}</span>
          </a>
          <a v-if="poi.video?.url" class="media-item" :href="poi.video.url" target="_blank" rel="noreferrer">
            <span class="media-lbl">{{ tr('视频素材', 'Video') }}</span>
            <span class="media-val">{{ poi.video.title || tr('播放视频', 'Play video') }}</span>
          </a>
          <a v-if="poi.glb?.url" class="media-item" :href="poi.glb.url" target="_blank" rel="noreferrer">
            <span class="media-lbl">{{ tr('三维模型', '3D Model') }}</span>
            <span class="media-val">{{ poi.glb.title || tr('打开 GLB', 'Open GLB') }}</span>
          </a>
          <a v-if="poi.panorama?.url" class="media-item" :href="poi.panorama.url" target="_blank" rel="noreferrer">
            <span class="media-lbl">{{ tr('全景素材', 'Panorama') }}</span>
            <span class="media-val">{{ poi.panorama.title || tr('打开全景', 'Open panorama') }}</span>
          </a>
        </div>

        <div v-if="siteConfig.shareEnabled" class="share-box">
          <div class="share-copy">
            <span class="meta-lbl">{{ tr('分享二维码', 'Share QR Code') }}</span>
            <strong>{{ shareTitle }}</strong>
            <p>{{ shareDesc }}</p>
            <button class="btn btn-primary" @click="copyShareLink">{{ copyText }}</button>
            <span v-if="wxHint" class="wx-hint">{{ wxHint }}</span>
          </div>
          <img class="qr-img" :src="qrcodeUrl" :alt="tr('点位二维码', 'POI QR code')" />
        </div>

        <div class="actions">
          <a v-if="poi.panorama?.url" class="btn btn-primary" :href="poi.panorama.url" target="_blank" rel="noreferrer">
            {{ tr('打开 VR 全景', 'Open VR Panorama') }}
          </a>
          <button v-else class="btn btn-disabled" disabled>{{ tr('暂无全景素材', 'No panorama yet') }}</button>
          <button class="btn btn-disabled" disabled>{{ tr('飞往此地开发中', 'Fly Here (WIP)') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useLocaleStore } from '@/stores/locale';
import { getPoi, getPoiQrcodeUrl, type PoiVo } from '@/api/poi';
import { useSiteConfigStore } from '@/stores/siteConfig';
import { getWxJssdkConfig } from '@/api/wx';

const props = defineProps<{ id: string }>();
const route = useRoute();
const localeStore = useLocaleStore();
const siteConfig = useSiteConfigStore();
const locale = computed(() => localeStore.locale);

function tr(zh: string, en: string) {
  return locale.value === 'zh-CN' ? zh : en;
}

const poi = ref<PoiVo | null>(null);
const loading = ref(false);
const error = ref('');
const tab = ref<'zh-CN' | 'en-US'>(locale.value);
const copyText = ref('');
const wxHint = ref('');

const availableLocales = computed(() => poi.value ? Object.keys(poi.value.i18n) : []);
const i18nField = computed(() => poi.value?.i18n?.[tab.value] || poi.value?.i18n?.['zh-CN']);
const name = computed(() => i18nField.value?.name || poi.value?.code || '');
const subtitle = computed(() => i18nField.value?.subtitle || '');
const keyword = computed(() => i18nField.value?.keyword || '');
const desc = computed(() => i18nField.value?.descPlain || '');
const descHtml = computed(() => i18nField.value?.descRich || '');
const coverImage = computed(() => poi.value?.cover?.url || poi.value?.cover?.coverUrl || poi.value?.video?.coverUrl || '');
const qrcodeUrl = computed(() => poi.value ? getPoiQrcodeUrl(poi.value.id, 360) : '');
const shareTitle = computed(() => locale.value === 'zh-CN' ? siteConfig.shareTitleZh : siteConfig.shareTitleEn);
const shareDesc = computed(() => locale.value === 'zh-CN' ? siteConfig.shareDescZh : siteConfig.shareDescEn);

function gradientFor(p: PoiVo) {
  const c = p.themeColor || '#F7B500';
  return `radial-gradient(circle at top left, ${c}55, transparent 34%), linear-gradient(160deg, rgba(255,255,255,0.16), rgba(255,255,255,0.04)), var(--bg-elevated)`;
}

async function load() {
  loading.value = true;
  error.value = '';
  poi.value = null;
  wxHint.value = '';
  copyText.value = tr('复制分享链接', 'Copy share link');

  try {
    await siteConfig.load();
    const r = await getPoi(Number(props.id));
    poi.value = r.data;
    if (poi.value && !poi.value.i18n[tab.value]) {
      tab.value = (Object.keys(poi.value.i18n)[0] as 'zh-CN' | 'en-US') || 'zh-CN';
    }
    await loadWxConfig();
  } catch (e: any) {
    error.value = tr(`加载失败：${e?.message || e}`, `Failed: ${e?.message || e}`);
  } finally {
    loading.value = false;
  }
}

async function loadWxConfig() {
  if (!siteConfig.shareEnabled) {
    return;
  }
  try {
    const r = await getWxJssdkConfig(window.location.href);
    wxHint.value = r.data?.enabled ? tr('微信分享签名已就绪', 'WeChat share ready') : tr('微信配置待完善', 'WeChat config pending');
  } catch {
    wxHint.value = tr('微信配置待完善', 'WeChat config pending');
  }
}

async function copyShareLink() {
  const url = window.location.href;
  try {
    await navigator.clipboard.writeText(url);
    copyText.value = tr('已复制', 'Copied');
  } catch {
    copyText.value = url;
  }
}

watch(() => route.params.id, load);
watch(locale, (value) => {
  if (poi.value && poi.value.i18n[value]) tab.value = value;
});
onMounted(load);
</script>

<style scoped>
.detail-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.back-btn {
  align-self: flex-start;
  min-height: 40px;
  padding: 0 16px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.14);
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-secondary);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.16);
}

.back-btn:hover {
  color: var(--text-primary);
}

.state {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: var(--text-secondary);
}

.state-error {
  color: var(--danger);
}

.poi-detail {
  display: grid;
  grid-template-columns: minmax(320px, 0.9fr) minmax(0, 1.4fr);
  gap: 22px;
}

.cover {
  min-height: 360px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-card-lg);
  overflow: hidden;
}

.big-emoji {
  font-size: 128px;
  line-height: 1;
  filter: drop-shadow(0 18px 30px rgba(0, 0, 0, 0.25));
}

.cover-media {
  width: 100%;
  height: 100%;
  min-height: 360px;
  object-fit: cover;
  border-radius: inherit;
}

.content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.title-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}

.title-row h1 {
  font-size: clamp(28px, 3vw, 40px);
  line-height: 1.04;
  letter-spacing: -0.04em;
}

.subtitle {
  margin-top: 10px;
  color: var(--text-secondary);
  font-size: 15px;
  line-height: 1.65;
}

.locale-tabs {
  display: inline-flex;
  padding: 4px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.18);
}

.tab {
  min-height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  font-size: 12px;
  color: var(--text-secondary);
}

.tab.active {
  background: var(--grad-gold);
  color: var(--apec-deep);
  font-weight: 600;
}

.kw-row {
  margin-top: -4px;
}

.kw-chip {
  display: inline-flex;
  align-items: center;
  min-height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: var(--apec-gold-soft);
}

.desc {
  line-height: 1.85;
  color: var(--text-primary);
  font-size: 15px;
}

.rich-desc :deep(p) {
  margin: 0 0 10px;
}

.tag-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag-chip {
  display: inline-flex;
  align-items: center;
  min-height: 30px;
  padding: 0 12px;
  border-radius: 999px;
  color: var(--text-primary);
  font-size: 12px;
  background: color-mix(in srgb, var(--tag-color) 20%, transparent);
  border: 1px solid color-mix(in srgb, var(--tag-color) 36%, rgba(255, 255, 255, 0.12));
}

.meta-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

.meta-item {
  padding: 16px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.16);
}

.meta-lbl {
  display: block;
  font-size: 11px;
  color: var(--text-hint);
  text-transform: uppercase;
  letter-spacing: 0.08em;
  margin-bottom: 6px;
}

.meta-val {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.5;
}

.media-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

.media-item {
  padding: 14px 16px;
  border-radius: 20px;
  text-decoration: none;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: inherit;
}

.media-item:hover {
  border-color: rgba(255, 255, 255, 0.28);
}

.media-lbl,
.media-val {
  display: block;
}

.media-lbl {
  font-size: 11px;
  color: var(--text-hint);
  margin-bottom: 6px;
}

.media-val {
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.5;
}

.share-box {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 16px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.12);
}

.share-copy {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.share-copy strong {
  color: var(--text-primary);
  font-size: 17px;
}

.share-copy p {
  color: var(--text-secondary);
  font-size: 13px;
  line-height: 1.65;
}

.qr-img {
  width: 118px;
  height: 118px;
  padding: 8px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  flex: none;
}

.wx-hint {
  color: var(--text-hint);
  font-size: 12px;
}

.actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.btn {
  min-height: 44px;
  padding: 0 18px;
  border-radius: 999px;
  font-size: 13px;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  background: var(--grad-gold);
  color: var(--apec-deep);
  font-weight: 700;
  box-shadow: 0 10px 22px rgba(247, 181, 0, 0.22);
}

.btn-disabled {
  background: rgba(255, 255, 255, 0.08);
  color: var(--text-hint);
  border: 1px dashed rgba(255, 255, 255, 0.16);
  cursor: not-allowed;
}

@media (max-width: 900px) {
  .poi-detail {
    grid-template-columns: 1fr;
  }

  .cover {
    min-height: 280px;
  }

  .cover-media {
    min-height: 280px;
  }

  .share-box {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
