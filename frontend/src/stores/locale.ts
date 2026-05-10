import { defineStore } from 'pinia';
import { ref, watch } from 'vue';

export type Locale = 'zh-CN' | 'en-US';

export const useLocaleStore = defineStore('locale', () => {
  const stored = (localStorage.getItem('apec.locale') as Locale) || 'zh-CN';
  const locale = ref<Locale>(stored);

  watch(locale, (v) => {
    localStorage.setItem('apec.locale', v);
    document.documentElement.setAttribute('lang', v);
  });

  function setLocale(v: Locale) { locale.value = v; }

  return { locale, setLocale };
});
