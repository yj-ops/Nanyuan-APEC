<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand" @click="$router.push(homePath)">
        <span class="brand-orb"></span>
        <div class="brand-copy">
          <span class="brand-title">{{ brandTitle }}</span>
          <span class="brand-sub">{{ brandSubtitle }}</span>
        </div>
      </div>

      <nav class="nav">
        <router-link :to="homePath">{{ tr('沉浸入口', 'Immersive') }}</router-link>
        <router-link :to="gardenPath">{{ tr('风情花园', 'World Vista') }}</router-link>
        <router-link :to="nanyuanPath">{{ tr('南园指南', 'Nanyuan Guide') }}</router-link>
      </nav>

      <div class="actions">
        <button class="locale-btn" @click="toggleLocale">
          {{ locale === 'zh-CN' ? 'EN' : '中' }}
        </button>
        <button class="theme-btn" :title="tr('切换主题', 'Toggle theme')" :disabled="siteConfig.themeLocked" @click="themeStore.toggle()">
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
      <span class="footer-tagline">{{ heroTitle }}</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useThemeStore } from '@/stores/theme';
import { useLocaleStore } from '@/stores/locale';
import { useSiteConfigStore } from '@/stores/siteConfig';
import { withStreetPath } from '@/api/client';

const themeStore = useThemeStore();
const localeStore = useLocaleStore();
const siteConfig = useSiteConfigStore();
const locale = computed(() => localeStore.locale);
const brandTitle = computed(() => (locale.value === 'zh-CN' ? siteConfig.brandTitleZh : siteConfig.brandTitleEn));
const brandSubtitle = computed(() => (locale.value === 'zh-CN' ? siteConfig.brandSubtitleZh : siteConfig.brandSubtitleEn));
const heroTitle = computed(() => (locale.value === 'zh-CN' ? siteConfig.heroTitleZh : siteConfig.heroTitleEn));
const homePath = computed(() => withStreetPath('/'));
const gardenPath = computed(() => withStreetPath('/garden'));
const nanyuanPath = computed(() => withStreetPath('/nanyuan'));

function tr(zh: string, en: string) {
  return locale.value === 'zh-CN' ? zh : en;
}

function toggleLocale() {
  localeStore.setLocale(locale.value === 'zh-CN' ? 'en-US' : 'zh-CN');
}

onMounted(async () => {
  await siteConfig.load();
  if (siteConfig.defaultTheme === 'light' || siteConfig.defaultTheme === 'dark') {
    themeStore.setTheme(siteConfig.defaultTheme);
  }
});
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
  background: transparent;
}

.app-header {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin: 18px auto 0;
  width: min(1440px, calc(100% - 28px));
  padding: 14px 18px;
  background: var(--bg-shell);
  background-image: var(--glass-bg-soft);
  border: 1px solid var(--glass-border-color);
  border-radius: 28px;
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  box-shadow: var(--shadow-elev);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  user-select: none;
}

.brand-orb {
  width: 42px;
  height: 42px;
  border-radius: 16px;
  background:
    radial-gradient(circle at 30% 30%, rgba(255, 255, 255, 0.76), transparent 36%),
    linear-gradient(145deg, rgba(247, 181, 0, 0.92), rgba(82, 212, 205, 0.88));
  box-shadow:
    0 10px 24px rgba(84, 148, 255, 0.28),
    inset 0 1px 0 rgba(255, 255, 255, 0.45);
  flex: none;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.brand-title {
  font-size: 16px;
  font-weight: 600;
  background: var(--grad-gold);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.brand-sub {
  font-size: 11px;
  color: var(--text-hint);
  letter-spacing: 0.04em;
}

.nav {
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 6px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.14);
}

.nav a {
  color: var(--text-secondary);
  font-size: 13px;
  font-weight: 500;
  padding: 10px 16px;
  border-radius: 999px;
  transition: color 0.25s ease, background 0.25s ease, box-shadow 0.25s ease;
}

.nav a:hover {
  color: var(--text-primary);
  background: rgba(255, 255, 255, 0.08);
}

.nav a.router-link-active {
  color: var(--apec-deep);
  background: var(--grad-gold);
  box-shadow:
    0 8px 18px rgba(247, 181, 0, 0.28),
    inset 0 1px 0 rgba(255, 255, 255, 0.35);
}

.actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.locale-btn,
.theme-btn {
  min-width: 44px;
  height: 44px;
  padding: 0 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.14);
  color: var(--text-primary);
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.18);
  transition: transform 0.25s ease, background 0.25s ease, border-color 0.25s ease;
}

.locale-btn:hover,
.theme-btn:hover {
  background: rgba(255, 255, 255, 0.14);
  border-color: rgba(255, 255, 255, 0.26);
  transform: translateY(-1px);
}

.app-main {
  flex: 1;
  padding: 24px 24px 28px;
  max-width: 1480px;
  width: 100%;
  margin: 0 auto;
}

.app-shell:has(.immersive) .app-main {
  padding: 12px 18px 24px;
  max-width: none;
}

.app-footer {
  display: flex;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  width: min(1440px, calc(100% - 28px));
  margin: 0 auto 18px;
  padding: 16px 22px;
  color: var(--text-hint);
  font-size: 12px;
  border: 1px solid var(--glass-border-color);
  border-radius: 24px;
  background: var(--bg-shell);
  background-image: var(--glass-bg-soft);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  box-shadow: var(--shadow-elev);
}

.footer-tagline {
  color: var(--apec-gold);
}

@media (max-width: 768px) {
  .app-header {
    width: calc(100% - 20px);
    margin-top: 10px;
    padding: 12px;
    flex-wrap: wrap;
    gap: 10px;
    border-radius: 24px;
  }

  .brand-title {
    font-size: 13px;
  }

  .brand-sub {
    font-size: 10px;
  }

  .nav {
    width: 100%;
    order: 3;
    justify-content: center;
    flex-wrap: wrap;
  }

  .nav a {
    flex: 1 1 auto;
    text-align: center;
    padding: 9px 12px;
  }

  .actions {
    margin-left: auto;
  }

  .app-main {
    padding: 16px 10px 20px;
  }

  .app-shell:has(.immersive) .app-main {
    padding: 8px 0 18px;
  }

  .app-footer {
    width: calc(100% - 20px);
    margin-bottom: 10px;
    gap: 10px;
    padding: 14px 16px;
  }
}
</style>
