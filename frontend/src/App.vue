<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand" @click="$router.push('/')">
        <span class="brand-icon">🌐</span>
        <span class="brand-title">{{ locale === 'zh-CN' ? '国际风情志 · VR 数字文化图谱' : 'World Vista · VR Cultural Atlas' }}</span>
      </div>
      <nav class="nav">
        <router-link to="/">{{ tr('沉浸入口', 'Immersive') }}</router-link>
        <router-link to="/garden">{{ tr('风情志', 'World Vista') }}</router-link>
        <router-link to="/nanyuan">{{ tr('南园锦囊', 'Nanyuan Guide') }}</router-link>
      </nav>
      <div class="actions">
        <button class="locale-btn" @click="toggleLocale">
          {{ locale === 'zh-CN' ? 'EN' : '中' }}
        </button>
        <button class="theme-btn" :title="tr('切换主题', 'Toggle theme')" @click="themeStore.toggle()">
          <span v-if="themeStore.theme === 'dark'">☾</span>
          <span v-else>☀</span>
        </button>
      </div>
    </header>

    <main class="app-main">
      <router-view />
    </main>

    <footer class="app-footer">
      <span>© 2026 {{ tr('深圳市福田区南园街道', 'Nanyuan Sub-district, Futian, Shenzhen') }}</span>
      <span class="footer-tagline">{{ tr('在南园，遇见亚太', 'In Nanyuan, meet Asia-Pacific') }}</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useThemeStore } from '@/stores/theme';
import { useLocaleStore } from '@/stores/locale';

const themeStore = useThemeStore();
const localeStore = useLocaleStore();
const locale = computed(() => localeStore.locale);

function tr(zh: string, en: string) {
  return locale.value === 'zh-CN' ? zh : en;
}

function toggleLocale() {
  localeStore.setLocale(locale.value === 'zh-CN' ? 'en-US' : 'zh-CN');
}
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-base);
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 32px;
  background: var(--glass-bg);
  border-bottom: 1px solid var(--glass-border-color);
  backdrop-filter: var(--glass-blur);
  position: sticky;
  top: 0;
  z-index: 100;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  user-select: none;
}
.brand-icon { font-size: 22px; }
.brand-title {
  font-size: 16px;
  font-weight: 600;
  background: var(--grad-gold);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.nav {
  display: flex;
  gap: 28px;
}
.nav a {
  color: var(--text-secondary);
  font-size: 14px;
  position: relative;
  padding: 4px 0;
  transition: color .2s;
}
.nav a:hover { color: var(--apec-gold); }
.nav a.router-link-active {
  color: var(--apec-gold);
}
.nav a.router-link-active::after {
  content: '';
  position: absolute;
  left: 0; right: 0; bottom: -4px;
  height: 2px;
  background: var(--grad-gold);
}

.actions { display: flex; gap: 12px; align-items: center; }
.locale-btn, .theme-btn {
  width: 36px; height: 36px;
  border-radius: 50%;
  background: rgba(247, 181, 0, 0.08);
  border: 1px solid rgba(247, 181, 0, 0.3);
  color: var(--apec-gold);
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all .2s;
}
.locale-btn:hover, .theme-btn:hover {
  background: rgba(247, 181, 0, 0.18);
  transform: rotate(15deg);
}

.app-main {
  flex: 1;
  padding: 24px 32px;
  max-width: 1440px;
  width: 100%;
  margin: 0 auto;
}
/* 沉浸式主页吃满宽度，去除 padding */
.app-shell:has(.immersive) .app-main {
  padding: 0;
  max-width: none;
}

.app-footer {
  text-align: center;
  padding: 18px;
  color: var(--text-hint);
  font-size: 12px;
  border-top: 1px solid var(--divider);
  display: flex;
  justify-content: center;
  gap: 20px;
}
.footer-tagline { color: var(--apec-gold); }

@media (max-width: 768px) {
  .app-header { padding: 12px 16px; flex-wrap: wrap; gap: 8px; }
  .brand-title { font-size: 13px; }
  .nav { gap: 16px; order: 3; flex-basis: 100%; justify-content: center; }
  .app-main { padding: 16px; }
}
</style>
