<template>
  <div id="tags-view-container" class="tags-view-container">
    <scroll-pane ref="scrollPaneRef" class="tags-view-wrapper" @scroll="handleScroll">
      <router-link
        v-for="tag in visitedViews"
        :key="tag.path"
        :data-path="tag.path"
        :class="{ active: isActive(tag), 'has-icon': tagsIcon }"
        :to="{ path: tag.path ? tag.path : '', query: tag.query, fullPath: tag.fullPath ? tag.fullPath : '' }"
        class="tags-view-item"
        :style="activeStyle(tag)"
        @click.middle="!isAffix(tag) ? closeSelectedTag(tag) : ''"
        @contextmenu.prevent="openMenu(tag, $event)"
      >
        <svg-icon v-if="tagsIcon && tag.meta && tag.meta.icon && tag.meta.icon !== '#'" :icon-class="tag.meta.icon" />
        <span class="tags-view-item-title">{{ tag.title }}</span>
        <span v-if="!isAffix(tag)" @click.prevent.stop="closeSelectedTag(tag)">
          <close class="el-icon-close" style="width: 1em; height: 1em; vertical-align: middle" />
        </span>
      </router-link>
    </scroll-pane>
    <ul v-show="visible" :style="{ left: left + 'px', top: top + 'px' }" class="contextmenu">
      <li @click="refreshSelectedTag(selectedTag)"><refresh-right style="width: 1em; height: 1em" /> 刷新页面</li>
      <li v-if="!isAffix(selectedTag)" @click="closeSelectedTag(selectedTag)"><close style="width: 1em; height: 1em" /> 关闭当前</li>
      <li @click="closeOthersTags"><circle-close style="width: 1em; height: 1em" /> 关闭其他</li>
      <li v-if="!isFirstView()" @click="closeLeftTags"><back style="width: 1em; height: 1em" /> 关闭左侧</li>
      <li v-if="!isLastView()" @click="closeRightTags"><right style="width: 1em; height: 1em" /> 关闭右侧</li>
      <li @click="closeAllTags(selectedTag)"><circle-close style="width: 1em; height: 1em" /> 全部关闭</li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import ScrollPane from './ScrollPane.vue';
import { getNormalPath } from '@/utils/ruoyi';
import { useSettingsStore } from '@/store/modules/settings';
import { usePermissionStore } from '@/store/modules/permission';
import { useTagsViewStore } from '@/store/modules/tagsView';
import { RouteRecordRaw, RouteLocationNormalized } from 'vue-router';

const visible = ref(false);
const top = ref(0);
const left = ref(0);
const selectedTag = ref<RouteLocationNormalized>();
const affixTags = ref<RouteLocationNormalized[]>([]);
const scrollPaneRef = ref<InstanceType<typeof ScrollPane>>();

const { proxy } = getCurrentInstance() as ComponentInternalInstance;
const route = useRoute();
const router = useRouter();

const visitedViews = computed(() => useTagsViewStore().getVisitedViews());
const routes = computed(() => usePermissionStore().getRoutes());
const tagsIcon = computed(() => useSettingsStore().tagsIcon);

watch(route, () => {
  addTags();
  moveToCurrentTag();
});

watch(visible, (value) => {
  if (value) {
    document.body.addEventListener('click', closeMenu);
  } else {
    document.body.removeEventListener('click', closeMenu);
  }
});

const isActive = (r: RouteLocationNormalized): boolean => r.path === route.path;

const activeStyle = (tag: RouteLocationNormalized) => {
  if (!isActive(tag)) return {};
  return {
    background: 'var(--tags-view-active-bg)',
    borderColor: 'var(--tags-view-active-border-color)'
  };
};

const isAffix = (tag: RouteLocationNormalized | undefined) => tag?.meta && tag.meta.affix;

const isFirstView = () => {
  try {
    return selectedTag.value?.fullPath === '/index' || selectedTag.value?.fullPath === visitedViews.value[1].fullPath;
  } catch {
    return false;
  }
};

const isLastView = () => {
  try {
    return selectedTag.value?.fullPath === visitedViews.value[visitedViews.value.length - 1].fullPath;
  } catch {
    return false;
  }
};

const filterAffixTags = (routeList: RouteRecordRaw[], basePath = '') => {
  let tags: RouteLocationNormalized[] = [];

  routeList.forEach((routeItem) => {
    if (routeItem.meta && routeItem.meta.affix) {
      const tagPath = getNormalPath(basePath + '/' + routeItem.path);
      tags.push({
        hash: '',
        matched: [],
        params: undefined,
        query: undefined,
        redirectedFrom: undefined,
        fullPath: tagPath,
        path: tagPath,
        name: routeItem.name as string,
        meta: { ...routeItem.meta }
      });
    }
    if (routeItem.children) {
      const tempTags = filterAffixTags(routeItem.children, routeItem.path);
      if (tempTags.length >= 1) {
        tags = [...tags, ...tempTags];
      }
    }
  });
  return tags;
};

const initTags = () => {
  const res = filterAffixTags(routes.value);
  affixTags.value = res;
  for (const tag of res) {
    if (tag.name) {
      useTagsViewStore().addVisitedView(tag);
    }
  }
};

const addTags = () => {
  const { name } = route;
  if (route.query.title) {
    route.meta.title = route.query.title as string;
  }
  if (name) {
    useTagsViewStore().addView(route as any);
  }
};

const moveToCurrentTag = () => {
  nextTick(() => {
    for (const item of visitedViews.value) {
      if (item.path === route.path) {
        scrollPaneRef.value?.moveToTarget(item);
        if (item.fullPath !== route.fullPath) {
          useTagsViewStore().updateVisitedView(route);
        }
      }
    }
  });
};

const refreshSelectedTag = (view: RouteLocationNormalized | undefined) => {
  if (!view) return;
  proxy?.$tab.refreshPage(view);
  if (route.meta.link) {
    useTagsViewStore().delIframeView(route);
  }
};

const closeSelectedTag = (view: RouteLocationNormalized | undefined) => {
  if (!view) return;
  proxy?.$tab.closePage(view).then(({ visitedViews }: any) => {
    if (isActive(view)) {
      toLastView(visitedViews, view);
    }
  });
};

const closeRightTags = () => {
  proxy?.$tab.closeRightPage(selectedTag.value).then((visited: RouteLocationNormalized[]) => {
    if (!visited.find((item: RouteLocationNormalized) => item.fullPath === route.fullPath)) {
      toLastView(visited);
    }
  });
};

const closeLeftTags = () => {
  proxy?.$tab.closeLeftPage(selectedTag.value).then((visited: RouteLocationNormalized[]) => {
    if (!visited.find((item: RouteLocationNormalized) => item.fullPath === route.fullPath)) {
      toLastView(visited);
    }
  });
};

const closeOthersTags = () => {
  router.push(selectedTag.value).catch(() => {});
  proxy?.$tab.closeOtherPage(selectedTag.value).then(() => {
    moveToCurrentTag();
  });
};

const closeAllTags = (view: RouteLocationNormalized | undefined) => {
  proxy?.$tab.closeAllPage().then(({ visitedViews }) => {
    if (affixTags.value.some((tag) => tag.path === route.path)) {
      return;
    }
    toLastView(visitedViews, view);
  });
};

const toLastView = (visited: RouteLocationNormalized[], view?: RouteLocationNormalized) => {
  const latestView = visited.slice(-1)[0];
  if (latestView) {
    router.push(latestView.fullPath as string);
  } else if (view?.name === 'Dashboard') {
    router.replace({ path: '/redirect' + view.fullPath });
  } else {
    router.push('/');
  }
};

const openMenu = (tag: RouteLocationNormalized, e: MouseEvent) => {
  const menuMinWidth = 105;
  const offsetLeft = proxy?.$el.getBoundingClientRect().left;
  const offsetWidth = proxy?.$el.offsetWidth;
  const maxLeft = offsetWidth - menuMinWidth;
  const cursorLeft = e.clientX - offsetLeft + 15;

  left.value = cursorLeft > maxLeft ? maxLeft : cursorLeft;
  top.value = e.clientY;
  visible.value = true;
  selectedTag.value = tag;
};

const closeMenu = () => {
  visible.value = false;
};

const handleScroll = () => {
  closeMenu();
};

onMounted(() => {
  initTags();
  addTags();
});
</script>

<style lang="scss" scoped>
.tags-view-container {
  width: 100%;
  margin-top: 10px;
  padding: 7px 10px;
  border-radius: 24px;
  background: var(--app-glass-bg-soft);
  border: 1px solid var(--app-glass-border);
  box-shadow:
    var(--app-shadow-sm),
    inset 0 1px 0 var(--app-glass-highlight);
  backdrop-filter: var(--app-glass-blur);
  -webkit-backdrop-filter: var(--app-glass-blur);

  .tags-view-wrapper {
    .tags-view-item {
      display: inline-flex;
      align-items: center;
      position: relative;
      cursor: pointer;
      height: 32px;
      line-height: 31px;
      background: rgba(255, 255, 255, 0.42);
      border: 1px solid rgba(255, 255, 255, 0.55);
      color: rgba(25, 43, 74, 0.82);
      padding: 0 12px;
      font-size: 12px;
      margin-left: 6px;
      border-radius: 14px;
      transition:
        box-shadow 0.2s ease,
        transform 0.2s ease,
        border-color 0.2s ease,
        color 0.2s ease,
        background 0.2s ease;

      &:hover {
        color: var(--el-color-primary);
        border-color: rgba(126, 174, 255, 0.72);
        box-shadow: var(--app-shadow-sm);
        transform: translateY(-1px);
      }

      &:first-of-type {
        margin-left: 4px;
      }

      &:last-of-type {
        margin-right: 4px;
      }

      &.active {
        color: #0f1d33;
        box-shadow:
          0 12px 24px rgba(82, 126, 190, 0.18),
          inset 0 1px 0 rgba(255, 255, 255, 0.92);

        &::before {
          content: '';
          background: linear-gradient(135deg, #5e8dff, #46d3c6);
          display: inline-block;
          width: 8px;
          height: 8px;
          border-radius: 50%;
          position: relative;
          margin-right: 6px;
        }
      }
    }
  }

  .tags-view-item.active.has-icon::before {
    content: none !important;
  }

  .tags-view-item-title {
    margin-left: 4px;
    margin-right: 3px;
  }

  .contextmenu {
    margin: 0;
    background: var(--app-glass-bg-strong);
    z-index: 3000;
    position: absolute;
    list-style-type: none;
    padding: 6px 0;
    border-radius: 18px;
    font-size: 12px;
    font-weight: 400;
    border: 1px solid var(--app-glass-border);
    box-shadow: var(--app-shadow-md);
    backdrop-filter: var(--app-glass-blur);
    -webkit-backdrop-filter: var(--app-glass-blur);

    li {
      margin: 0;
      padding: 8px 16px;
      cursor: pointer;

      &:hover {
        background: rgba(255, 255, 255, 0.56);
      }
    }
  }
}
</style>

<style lang="scss">
.tags-view-wrapper {
  .tags-view-item {
    .el-icon-close {
      width: 16px;
      height: 16px;
      vertical-align: 2px;
      border-radius: 50%;
      text-align: center;
      transition: all 0.3s cubic-bezier(0.645, 0.045, 0.355, 1);
      transform-origin: 100% 50%;

      &:before {
        transform: scale(0.6);
        display: inline-block;
        vertical-align: -3px;
      }

      &:hover {
        background-color: rgba(46, 73, 112, 0.18);
        color: #0f1d33;
        width: 12px !important;
        height: 12px !important;
      }
    }
  }
}
</style>
