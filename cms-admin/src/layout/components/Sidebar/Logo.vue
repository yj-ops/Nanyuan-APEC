<template>
  <div class="sidebar-logo-container" :class="{ collapse }">
    <transition :enter-active-class="proxy?.animate.logoAnimate.enter" mode="out-in">
      <router-link :key="collapse ? 'collapse' : 'expand'" class="sidebar-logo-link" to="/">
        <span class="sidebar-logo-badge">
          <img :src="logo" class="sidebar-logo" />
        </span>
        <span v-if="!collapse" class="sidebar-title">{{ title }}</span>
      </router-link>
    </transition>
  </div>
</template>

<script setup lang="ts">
import logo from '@/assets/logo/apec-garden-mark.svg';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

defineProps({
  collapse: {
    type: Boolean,
    required: true
  }
});

const title = '南园APEC后台管理';
</script>

<style lang="scss" scoped>
.sidebar-logo-container {
  position: relative;
  height: 72px;
  padding: 12px 12px 8px;
  overflow: hidden;
}

.sidebar-logo-container .sidebar-logo-link {
  display: flex !important;
  align-items: center;
  justify-content: flex-start;
  gap: 8px;
  width: 100%;
  height: 100%;
  padding: 8px 12px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  overflow: hidden;
}

.sidebar-logo-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  flex: 0 0 38px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.08);
}

.sidebar-logo {
  width: 31px;
  height: 31px;
  flex-shrink: 0;
}

.sidebar-title {
  display: block;
  flex: 1;
  min-width: 0;
  color: #f4f8ff;
  font-size: 14px;
  line-height: 1.2;
  font-weight: 700;
  text-align: left;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.collapse {
  padding: 12px 10px 8px;

  .sidebar-logo-link {
    padding: 8px;
    justify-content: center;
  }

  .sidebar-logo-badge {
    width: 40px;
    height: 40px;
    flex-basis: 40px;
  }
}
</style>
