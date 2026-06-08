import { defineStore } from 'pinia';
import { computed, ref } from 'vue';
import { getPublicConfig, getPublicSiteConfig, type PublicConfig } from '@/api/config';
import { getCurrentStreetCode } from '@/api/client';

function asString(value: unknown, fallback: string) {
  return typeof value === 'string' && value.trim() ? value : fallback;
}

function asBool(value: unknown, fallback: boolean) {
  return typeof value === 'boolean' ? value : fallback;
}

export const useSiteConfigStore = defineStore('siteConfig', () => {
  const values = ref<PublicConfig>({});
  const loaded = ref(false);
  const loading = ref(false);

  async function load() {
    if (loading.value || loaded.value) {
      return;
    }
    loading.value = true;
    try {
      const streetCode = getCurrentStreetCode();
      const siteRes = await getPublicSiteConfig(streetCode);
      const site = siteRes.data;
      values.value = site
        ? {
            'brand.title_zh': site.siteNameZh,
            'brand.title_en': site.siteNameEn ?? null,
            'brand.subtitle_zh': site.siteSlogan ?? null,
            'hero.title_zh': site.homeTitle ?? null,
            'hero.subtitle_zh': site.homeIntro || site.homeSubtitle || null,
            'project.center_zh': site.homeSubtitle ?? null,
            'theme.default': site.defaultTheme ?? null,
            'theme.lock': site.enableThemeSwitch === false,
            'share.title_zh': site.shareTitle ?? null,
            'share.desc_zh': site.shareDesc ?? null,
            'share.cover_url': site.shareImage ?? null
          }
        : {};
      loaded.value = true;
    } catch {
      const res = await getPublicConfig('frontend');
      values.value = res.data || {};
      loaded.value = true;
    } finally {
      loading.value = false;
    }
  }

  const brandTitleZh = computed(() => asString(values.value['brand.title_zh'], '智慧街区数字导览平台'));
  const brandTitleEn = computed(() => asString(values.value['brand.title_en'], 'Smart Block Digital Guide Platform'));
  const brandSubtitleZh = computed(() => asString(values.value['brand.subtitle_zh'], '以 iN 城市广场为中心入口'));
  const brandSubtitleEn = computed(() => asString(values.value['brand.subtitle_en'], 'Centered on iN City Plaza'));
  const heroTitleZh = computed(() => asString(values.value['hero.title_zh'], '在南园，遇见亚太'));
  const heroTitleEn = computed(() => asString(values.value['hero.title_en'], 'In Nanyuan, meet Asia-Pacific'));
  const heroSubtitleZh = computed(() =>
    asString(values.value['hero.subtitle_zh'], '从 iN 城市广场出发，串联南园街区与 APEC 21 个经济体的数字文化体验。')
  );
  const heroSubtitleEn = computed(() =>
    asString(
      values.value['hero.subtitle_en'],
      'Start from iN City Plaza and connect Nanyuan with immersive stories from all 21 APEC economies.'
    )
  );
  const centerNameZh = computed(() => asString(values.value['project.center_zh'], 'iN 城市广场'));
  const centerNameEn = computed(() => asString(values.value['project.center_en'], 'iN City Plaza'));
  const uiStyle = computed(() => asString(values.value['ui.style'], 'Liquid Glass'));
  const defaultTheme = computed(() => asString(values.value['theme.default'], 'dark'));
  const themeLocked = computed(() => asBool(values.value['theme.lock'], false));
  const shareEnabled = computed(() => asBool(values.value['share.enabled'], true));
  const shareTitleZh = computed(() => asString(values.value['share.title_zh'], brandTitleZh.value));
  const shareTitleEn = computed(() => asString(values.value['share.title_en'], brandTitleEn.value));
  const shareDescZh = computed(() => asString(values.value['share.desc_zh'], heroSubtitleZh.value));
  const shareDescEn = computed(() => asString(values.value['share.desc_en'], heroSubtitleEn.value));
  const shareCoverUrl = computed(() => asString(values.value['share.cover_url'], ''));

  return {
    values,
    loaded,
    loading,
    load,
    brandTitleZh,
    brandTitleEn,
    brandSubtitleZh,
    brandSubtitleEn,
    heroTitleZh,
    heroTitleEn,
    heroSubtitleZh,
    heroSubtitleEn,
    centerNameZh,
    centerNameEn,
    uiStyle,
    defaultTheme,
    themeLocked,
    shareEnabled,
    shareTitleZh,
    shareTitleEn,
    shareDescZh,
    shareDescEn,
    shareCoverUrl
  };
});
