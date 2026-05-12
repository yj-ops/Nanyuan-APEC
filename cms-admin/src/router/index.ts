import { createWebHistory, createRouter, RouteRecordRaw } from 'vue-router';
import Layout from '@/layout/index.vue';

export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue')
      }
    ]
  },
  {
    path: '/social-callback',
    hidden: true,
    component: () => import('@/layout/components/SocialCallback/index.vue')
  },
  {
    path: '/login',
    component: () => import('@/views/login.vue'),
    hidden: true
  },
  {
    path: '/register',
    component: () => import('@/views/register.vue'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401.vue'),
    hidden: true
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error/404.vue'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: '/index',
    children: [
      {
        path: '/index',
        component: () => import('@/views/index.vue'),
        name: 'Dashboard',
        meta: { title: '控制台', icon: 'dashboard', affix: true }
      }
    ]
  },
  {
    path: '/content',
    component: Layout,
    redirect: '/content/config',
    name: 'Content',
    meta: { title: '内容管理', icon: 'content' },
    children: [
      {
        path: 'config',
        component: () => import('@/views/content/config/index.vue'),
        name: 'ContentConfig',
        meta: { title: '站点配置', icon: 'edit' }
      },
      {
        path: 'poi',
        component: () => import('@/views/content/poi/index.vue'),
        name: 'ContentPoi',
        meta: { title: '点位管理', icon: 'poi' }
      },
      {
        path: 'route',
        component: () => import('@/views/content/route/index.vue'),
        name: 'ContentRoute',
        meta: { title: '路线管理', icon: 'guide' }
      },
      {
        path: 'media',
        component: () => import('@/views/content/media/index.vue'),
        name: 'ContentMedia',
        meta: { title: '素材与视频', icon: 'media' }
      },
      {
        path: 'activity',
        component: () => import('@/views/content/activity/index.vue'),
        name: 'ContentActivity',
        meta: { title: '活动横幅', icon: 'date' }
      },
      {
        path: 'stat',
        component: () => import('@/views/content/stat/index.vue'),
        name: 'ContentStat',
        meta: { title: '数据看板', icon: 'chart' }
      }
    ]
  },
  {
    path: '/user',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'profile',
        component: () => import('@/views/system/user/profile/index.vue'),
        name: 'Profile',
        meta: { title: '个人中心', icon: 'user' }
      }
    ]
  }
];

export const dynamicRoutes: RouteRecordRaw[] = [];

const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_APP_CONTEXT_PATH),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    }
    return { top: 0 };
  }
});

export default router;
