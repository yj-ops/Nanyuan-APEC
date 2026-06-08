import { createRouter, createWebHistory } from 'vue-router';

const ImmersivePage = () => import('@/pages/ImmersivePage.vue');
const HomePage = () => import('@/pages/HomePage.vue');
const GardenPage = () => import('@/pages/GardenPage.vue');
const NanyuanPage = () => import('@/pages/NanyuanPage.vue');
const PoiDetailPage = () => import('@/pages/PoiDetailPage.vue');

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/',          name: 'home',      component: ImmersivePage },
    { path: '/welcome',   name: 'welcome',   component: HomePage },
    { path: '/garden',    name: 'garden',    component: GardenPage },
    { path: '/nanyuan',   name: 'nanyuan',   component: NanyuanPage },
    { path: '/poi/:id',   name: 'poi',       component: PoiDetailPage, props: true },
    { path: '/:streetCode', name: 'street-home', component: ImmersivePage },
    { path: '/:streetCode/welcome', name: 'street-welcome', component: HomePage },
    { path: '/:streetCode/garden', name: 'street-garden', component: GardenPage },
    { path: '/:streetCode/nanyuan', name: 'street-nanyuan', component: NanyuanPage },
    { path: '/:streetCode/poi/:id', name: 'street-poi', component: PoiDetailPage, props: true },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
});

export default router;
