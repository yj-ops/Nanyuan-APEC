import { defineStore } from 'pinia';
import { ref, watch } from 'vue';

export type ThemeMode = 'dark' | 'light';

export const useThemeStore = defineStore('theme', () => {
  const stored = (localStorage.getItem('apec.theme') as ThemeMode) || 'dark';
  const theme = ref<ThemeMode>(stored);

  function apply(mode: ThemeMode) {
    document.documentElement.setAttribute('data-theme', mode);
  }

  apply(theme.value);

  watch(theme, (v) => {
    apply(v);
    localStorage.setItem('apec.theme', v);
  });

  function setTheme(mode: ThemeMode) {
    theme.value = mode;
  }

  function toggle() {
    setTheme(theme.value === 'dark' ? 'light' : 'dark');
  }

  return { theme, setTheme, toggle };
});
