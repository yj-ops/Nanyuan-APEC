<template>
  <div class="navbar" :class="'nav' + navType">
    <div class="navbar-left">
      <hamburger id="hamburger-container" :is-active="appStore.sidebar.opened" class="hamburger-container" @toggle-click="toggleSideBar" />

      <template v-if="navType == NavTypeEnum.LEFT">
        <div class="project-pill">
          <span class="project-name">{{ appTitle }}</span>
        </div>
        <div class="page-meta">
          <span class="page-title">{{ currentTitle }}</span>
          <span class="page-note">后台管理</span>
        </div>
      </template>

      <top-nav v-if="navType == NavTypeEnum.MIX" id="topmenu-container" class="topmenu-container" />

      <template v-if="navType == NavTypeEnum.TOP">
        <logo v-show="showLogo" :collapse="false" />
        <top-bar id="topbar-container" class="topbar-container" />
      </template>
    </div>

    <div class="right-menu flex align-center">
      <template v-if="appStore.device !== 'mobile'">
        <search-menu ref="searchMenuRef" />
        <div class="right-menu-item hover-effect" @click="openSearchMenu">
          <svg-icon class-name="search-icon" icon-class="search" />
        </div>
        <screenfull id="screenfull" class="right-menu-item hover-effect" />
        <lang-select id="lang-select" class="right-menu-item hover-effect" />
        <size-select id="size-select" class="right-menu-item hover-effect" />
      </template>

      <div class="avatar-container">
        <el-dropdown class="right-menu-item hover-effect" trigger="click" @command="handleCommand">
          <div class="avatar-wrapper">
            <img :src="userStore.avatar" class="user-avatar" />
            <div class="avatar-copy">
              <span class="avatar-name">{{ userStore.nickname || '管理员' }}</span>
              <span class="avatar-role">后台管理</span>
            </div>
            <el-icon><caret-bottom /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/user/profile">
                <el-dropdown-item>{{ proxy.$t('navbar.personalCenter') }}</el-dropdown-item>
              </router-link>
              <el-dropdown-item divided command="logout">
                <span>{{ proxy.$t('navbar.logout') }}</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import SearchMenu from './TopBar/search.vue';
import { useAppStore } from '@/store/modules/app';
import { useUserStore } from '@/store/modules/user';
import { useSettingsStore } from '@/store/modules/settings';
import router from '@/router';
import type { ElMessageBoxOptions } from 'element-plus/es/components/message-box/src/message-box.type';
import { NavTypeEnum } from '@/enums/NavTypeEnum';
import Logo from '@/layout/components/Sidebar/Logo.vue';
import TopBar from './TopBar';

const appStore = useAppStore();
const userStore = useUserStore();
const settingsStore = useSettingsStore();

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const route = useRoute();

const navType = computed(() => settingsStore.navType);
const showLogo = computed(() => settingsStore.sidebarLogo);
const appTitle = '智慧街区数字导览平台';
const currentTitle = computed(() => String(route.meta.title || '控制台'));
const searchMenuRef = ref<InstanceType<typeof SearchMenu>>();

const openSearchMenu = () => {
  searchMenuRef.value?.openSearch();
};

const toggleSideBar = () => {
  appStore.toggleSideBar(false);
};

const logout = async () => {
  await ElMessageBox.confirm('确定注销并退出当前后台吗？', '退出确认', {
    confirmButtonText: '退出',
    cancelButtonText: '取消',
    type: 'warning'
  } as ElMessageBoxOptions);
  userStore.logout().then(() => {
    router.replace({
      path: '/login',
      query: {
        redirect: encodeURIComponent(router.currentRoute.value.fullPath || '/')
      }
    });
    proxy?.$tab.closeAllPage();
  });
};

const emits = defineEmits(['setLayout']);
const setLayout = () => {
  emits('setLayout');
};

const commandMap: Record<string, () => void | Promise<void>> = {
  setLayout,
  logout
};

const handleCommand = (command: string) => {
  if (commandMap[command]) {
    commandMap[command]();
  }
};
</script>

<style lang="scss" scoped>
.navbar.navtop {
  .hamburger-container {
    display: none !important;
  }
}

.flex {
  display: flex;
}

.align-center {
  align-items: center;
}

.navbar {
  height: 68px;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px 0 14px;
  border-radius: 28px;
  background: var(--app-glass-bg);
  border: 1px solid var(--app-glass-border);
  box-shadow:
    var(--app-shadow-md),
    inset 0 1px 0 var(--app-glass-highlight);
  backdrop-filter: var(--app-glass-blur);
  -webkit-backdrop-filter: var(--app-glass-blur);
}

.navbar-left {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 14px;
}

.hamburger-container {
  width: 44px;
  height: 44px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  transition: background 0.2s ease;

  &:hover {
    background: rgba(255, 255, 255, 0.58);
  }
}

.project-pill {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  min-width: 184px;
  justify-content: center;
  padding: 10px 18px;
  border-radius: 18px;
  background: linear-gradient(135deg, rgba(12, 22, 40, 0.88), rgba(31, 55, 89, 0.74));
  color: #f6f9ff;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.14);
}

.project-name {
  display: block;
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
}

.page-meta {
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.page-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--app-shell-text);
  line-height: 1.2;
}

.page-note {
  margin-top: 3px;
  font-size: 12px;
  color: var(--app-shell-subtle);
}

.topmenu-container {
  position: absolute;
  left: 50px;
}

.topbar-container {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  overflow: hidden;
  margin-left: 8px;
}

.right-menu {
  height: 100%;
  display: flex;
  align-items: center;
  margin-left: auto;
  gap: 10px;

  &:focus {
    outline: none;
  }
}

.right-menu-item {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 42px;
  height: 42px;
  font-size: 18px;
  color: var(--app-shell-subtle);
  border-radius: 16px;

  &.hover-effect {
    cursor: pointer;
    transition:
      background 0.2s ease,
      color 0.2s ease,
      transform 0.2s ease;

    &:hover {
      background: rgba(255, 255, 255, 0.58);
      color: var(--el-color-primary);
      transform: translateY(-1px);
    }
  }
}

.avatar-container {
  margin-left: 4px;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 8px 6px 6px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.46);
  border: 1px solid rgba(255, 255, 255, 0.64);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.88);
}

.user-avatar {
  cursor: pointer;
  width: 38px;
  height: 38px;
  border-radius: 14px;
  display: block;
  object-fit: cover;
}

.avatar-copy {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  min-width: 0;
}

.avatar-name {
  max-width: 140px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
  font-weight: 600;
  color: var(--app-shell-text);
}

.avatar-role {
  margin-top: 2px;
  font-size: 11px;
  color: var(--app-shell-subtle);
}

@media (max-width: 992px) {
  .navbar {
    height: 60px;
    border-radius: 22px;
    padding: 0 10px;
  }

  .project-pill,
  .page-meta,
  .avatar-copy {
    display: none;
  }

  .avatar-wrapper {
    gap: 0;
    padding-right: 6px;
  }
}
</style>
