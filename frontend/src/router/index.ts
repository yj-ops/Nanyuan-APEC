import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/',          name: 'home',      component: () => import('@/pages/ImmersivePage.vue') },
    { path: '/welcome',   name: 'welcome',   component: () => import('@/pages/HomePage.vue') },
    { path: '/garden',    name: 'garden',    component: () => import('@/pages/GardenPage.vue') },
    { path: '/nanyuan',   name: 'nanyuan',   component: () => import('@/pages/NanyuanPage.vue') },
    { path: '/poi/:id',   name: 'poi',       component: () => import('@/pages/PoiDetailPage.vue'), props: true },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
});

export default router;
