<template>
  <div class="immersive" ref="hostRef">
    <!-- 主 3D 画布挂载点 -->
    <div class="stage" ref="stageRef"></div>

    <!-- 高德 3D 地图挂载点（仅南园场景显示） -->
    <div
      class="amap-stage"
      ref="amapRef"
      :class="{ visible: showAmap }"
    ></div>

    <!-- 顶部 HUD -->
    <div class="hud-top glass-card">
      <div class="hud-title">
        <span class="dot-gold"></span>
        <span>{{ sceneLabel }}</span>
      </div>
      <div class="hud-stats">
        <span>{{ apecCount }} {{ tr('经济体', 'Economies') }}</span>
        <span class="sep">·</span>
        <span>{{ nanyuanCount }} {{ tr('南园点位', 'POIs') }}</span>
        <span class="sep">·</span>
        <span class="hl">{{ tr('真实坐标', 'Real coords') }}</span>
      </div>
    </div>

    <!-- 右侧场景切换 -->
    <div class="hud-right">
      <button
        :class="['scene-btn', { active: currentScene === 'nanyuan' || currentScene === 'descending' }]"
        :disabled="busy"
        @click="goNanyuan"
      >
        <span class="ico">🏙</span>
        <span>{{ tr('南园街区', 'Nanyuan') }}</span>
      </button>
      <button
        :class="['scene-btn', { active: currentScene === 'earth' || currentScene === 'ascending' }]"
        :disabled="busy"
        @click="goEarth"
      >
        <span class="ico">🌍</span>
        <span>{{ tr('三维地球', 'Earth') }}</span>
      </button>
    </div>

    <!-- 底部筛选条（仅 earth 场景可见） -->
    <div v-if="currentScene === 'earth'" class="hud-bottom glass-card">
      <span class="filter-label">{{ tr('筛选', 'Filter') }}：</span>
      <button
        v-for="f in filterTabs" :key="f.code"
        :class="['chip', { active: activeFilter === f.code }]"
        @click="activeFilter = f.code"
      >{{ locale === 'zh-CN' ? f.zh : f.en }}</button>
    </div>

    <!-- 加载遮罩 -->
    <div v-if="loading" class="loading-mask">
      <div class="loader"></div>
      <div class="loader-text">{{ tr('加载中…', 'Loading…') }}</div>
    </div>

    <!-- 错误提示 -->
    <div v-if="apiError" class="error-banner">
      <span>⚠ {{ apiError }}</span>
      <button class="retry" @click="loadData">{{ tr('重试', 'Retry') }}</button>
    </div>

    <!-- POI 信息卡（打开后 overlay） -->
    <transition name="slide-up">
      <div v-if="activePoi" class="poi-card glass-card">
        <button class="close-btn" @click="closeCard">✕</button>
        <div class="card-head">
          <span class="emoji">{{ activePoi.iconEmoji || '📍' }}</span>
          <div class="head-text">
            <div class="name">{{ displayName(activePoi) }}</div>
            <div v-if="displayKeyword(activePoi)" class="kw">{{ displayKeyword(activePoi) }}</div>
          </div>
        </div>
        <p v-if="displayDesc(activePoi)" class="card-desc">{{ displayDesc(activePoi) }}</p>
        <div class="card-actions">
          <button class="btn-vr" disabled>🥽 {{ tr('VR 全景（开发中）', 'VR (WIP)') }}</button>
          <router-link :to="`/poi/${activePoi.id}`" class="btn-detail">
            {{ tr('查看详情 →', 'Details →') }}
          </router-link>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, shallowRef, watch } from 'vue';
import * as THREE from 'three';
import { EffectComposer } from 'three/examples/jsm/postprocessing/EffectComposer.js';
import { RenderPass } from 'three/examples/jsm/postprocessing/RenderPass.js';
import { UnrealBloomPass } from 'three/examples/jsm/postprocessing/UnrealBloomPass.js';
import { OutputPass } from 'three/examples/jsm/postprocessing/OutputPass.js';
import gsap from 'gsap';
import AMapLoader from '@amap/amap-jsapi-loader';
import { useThemeStore } from '@/stores/theme';
import { useLocaleStore } from '@/stores/locale';
import { listPoi, type PoiVo } from '@/api/poi';
import { NanyuanScene } from '@/scene/NanyuanScene';
import { EarthScene } from '@/scene/EarthScene';
import { FlightAnim } from '@/scene/FlightAnim';
import { Starfield } from '@/scene/Starfield';

const themeStore = useThemeStore();
const localeStore = useLocaleStore();
const locale = computed(() => localeStore.locale);
function tr(zh: string, en: string) { return locale.value === 'zh-CN' ? zh : en; }

const hostRef = ref<HTMLElement | null>(null);
const stageRef = ref<HTMLElement | null>(null);
const amapRef = ref<HTMLElement | null>(null);

// ---------- 状态 ----------
type SceneKey = 'nanyuan' | 'ascending' | 'descending' | 'earth' | 'flying';
const currentScene = ref<SceneKey>('nanyuan');
const busy = ref(false);
const loading = ref(true);
const apiError = ref('');
const activePoi = ref<PoiVo | null>(null);
const pois = ref<PoiVo[]>([]);
const activeFilter = ref<string>('all');

const apecCount = computed(() => pois.value.filter(p => p.category === 'apec').length);
const nanyuanCount = computed(() => pois.value.filter(p => p.category === 'nanyuan').length);

// 高德地图仅在南园场景可见（动画中的 'descending' 阶段也显示，避免黑屏）
const showAmap = computed(() =>
  currentScene.value === 'nanyuan' || currentScene.value === 'descending'
);

const filterTabs = [
  { code: 'all',     zh: '全球',       en: 'Global' },
  { code: 'ea',      zh: '东亚',       en: 'East Asia' },
  { code: 'sea',     zh: '东南亚',     en: 'SE Asia' },
  { code: 'oceania', zh: '大洋洲',     en: 'Oceania' },
  { code: 'na',      zh: '北美',       en: 'N. America' },
  { code: 'sa',      zh: '南美',       en: 'S. America' }
];

const sceneLabel = computed(() => {
  if (currentScene.value === 'nanyuan') return tr('南园街区 · 数字入口', 'Nanyuan District · Entry');
  if (currentScene.value === 'ascending') return tr('俯视上升中…', 'Ascending…');
  if (currentScene.value === 'descending') return tr('返回南园中…', 'Descending…');
  if (currentScene.value === 'earth') return tr('国际风情志 · 三维地球', 'World Vista · Earth');
  return tr('飞往目的地…', 'Flying…');
});

// ---------- Three.js 基础 ----------
const renderer = shallowRef<THREE.WebGLRenderer | null>(null);
const composer = shallowRef<EffectComposer | null>(null);
const bloomPass = shallowRef<UnrealBloomPass | null>(null);
const scene = shallowRef<THREE.Scene | null>(null);
const camera = shallowRef<THREE.PerspectiveCamera | null>(null);
const starfield = shallowRef<Starfield | null>(null);
const nanyuan = shallowRef<NanyuanScene | null>(null);
const earth = shallowRef<EarthScene | null>(null);
const flight = shallowRef<FlightAnim | null>(null);

let amapInstance: any = null;
let amapMarkers: any[] = [];

let frameId = 0;
const clock = new THREE.Clock();

function initThree() {
  if (!stageRef.value) return;
  const w = stageRef.value.clientWidth;
  const h = stageRef.value.clientHeight;

  const r = new THREE.WebGLRenderer({ antialias: true, alpha: true });
  r.setPixelRatio(Math.min(window.devicePixelRatio, 2));
  r.setSize(w, h);
  r.outputColorSpace = THREE.SRGBColorSpace;
  r.toneMapping = THREE.ACESFilmicToneMapping;
  r.toneMappingExposure = 1.1;
  stageRef.value.appendChild(r.domElement);
  renderer.value = r;

  const s = new THREE.Scene();
  scene.value = s;

  const c = new THREE.PerspectiveCamera(55, w / h, 0.1, 10000);
  // 初始：南园俯视
  c.position.set(0, 650, 800);
  c.lookAt(0, 0, 0);
  camera.value = c;

  // Bloom 后处理：让地球辉光、金色光柱、极光都发光
  const comp = new EffectComposer(r);
  comp.addPass(new RenderPass(s, c));
  const bloom = new UnrealBloomPass(new THREE.Vector2(w, h), 0.35, 0.8, 0.85);
  comp.addPass(bloom);
  comp.addPass(new OutputPass());
  composer.value = comp;
  bloomPass.value = bloom;

  // 星空（双场景共用）
  const stars = new Starfield(6000, 1200);
  stars.setTheme(themeStore.theme);
  s.add(stars.group);
  starfield.value = stars;

  // 南园
  const ny = new NanyuanScene();
  ny.setTheme(themeStore.theme);
  ny.group.visible = false; // 高德地图接管南园视图
  s.add(ny.group);
  nanyuan.value = ny;

  // 地球（先放远处隐藏，切换时再显示）
  const e = new EarthScene();
  e.group.visible = false;
  e.setTheme(themeStore.theme);
  s.add(e.group);
  earth.value = e;

  // 飞行
  const fl = new FlightAnim();
  s.add(fl.group);
  flight.value = fl;

  window.addEventListener('resize', onResize);
  r.domElement.addEventListener('click', onCanvasClick);
  r.domElement.addEventListener('wheel', onWheel, { passive: true });

  // 触屏手势：双指/滚动上升
  animate();
}

function onResize() {
  if (!stageRef.value || !renderer.value || !camera.value || !composer.value) return;
  const w = stageRef.value.clientWidth;
  const h = stageRef.value.clientHeight;
  renderer.value.setSize(w, h);
  composer.value.setSize(w, h);
  camera.value.aspect = w / h;
  camera.value.updateProjectionMatrix();
}

function animate() {
  const delta = clock.getDelta();
  if (starfield.value) starfield.value.update(delta);
  if (nanyuan.value && currentScene.value !== 'earth' && currentScene.value !== 'flying') {
    nanyuan.value.update(delta);
  }
  if (earth.value && (currentScene.value === 'earth' || currentScene.value === 'flying' || currentScene.value === 'ascending')) {
    earth.value.update(delta);
  }
  if (renderer.value && scene.value && camera.value) {
    if (composer.value) composer.value.render();
    else renderer.value.render(scene.value, camera.value);
  }
  frameId = requestAnimationFrame(animate);
}

// ---------- 交互 ----------
const raycaster = new THREE.Raycaster();
const mouse = new THREE.Vector2();

function onCanvasClick(ev: MouseEvent) {
  if (busy.value) return;
  if (!renderer.value || !camera.value) return;
  const rect = renderer.value.domElement.getBoundingClientRect();
  mouse.x = ((ev.clientX - rect.left) / rect.width) * 2 - 1;
  mouse.y = -((ev.clientY - rect.top) / rect.height) * 2 + 1;
  raycaster.setFromCamera(mouse, camera.value);

  if (currentScene.value === 'nanyuan' && nanyuan.value) {
    const hit = nanyuan.value.pickPoi(raycaster);
    if (hit) openPoiById(hit.id);
  } else if (currentScene.value === 'earth' && earth.value) {
    const hit = earth.value.pickPoi(raycaster);
    if (hit) flyToPoi(hit.id);
  }
}

let wheelCooldown = 0;
function onWheel(ev: WheelEvent) {
  // 在南园场景大幅度上滚 → 升到地球
  if (currentScene.value !== 'nanyuan' || busy.value) return;
  const now = performance.now();
  if (now - wheelCooldown < 800) return;
  if (ev.deltaY < -40) {
    wheelCooldown = now;
    goEarth();
  }
}

// ---------- 数据加载 ----------
async function loadData() {
  loading.value = true;
  apiError.value = '';
  try {
    const r = await listPoi();
    pois.value = r.data || [];
    applyPoisToScenes();
    applyAmapMarkers();
  } catch (e: any) {
    apiError.value = tr(
      `加载失败：${e?.message || e}。请确认后端已启动并导入 SQL。`,
      `Failed: ${e?.message || e}. Start backend & import SQL.`
    );
  } finally {
    loading.value = false;
  }
}

function applyPoisToScenes() {
  // 南园点位：直接用数据库经纬度，由 NanyuanScene 内部映射到平面坐标
  if (nanyuan.value) {
    const nyMarkers = pois.value
      .filter(p => p.category === 'nanyuan')
      .map(p => ({
        id: p.id, code: p.code, name: displayName(p),
        lat: Number(p.lat), lng: Number(p.lng),
        iconEmoji: p.iconEmoji, themeColor: p.themeColor
      }));
    nanyuan.value.setPoiMarkers(nyMarkers);
  }

  // 地球：APEC 21 + 南园 hub（仅放南园街道坐标）
  if (earth.value) {
    const earthPois = pois.value.map(p => ({
      id: p.id, code: p.code, name: displayName(p),
      lat: Number(p.lat), lng: Number(p.lng),
      iconEmoji: p.iconEmoji, themeColor: p.themeColor,
      category: p.category
    }));
    earth.value.setPois(earthPois);
  }
}

// ---------- 状态切换 ----------
/**
 * 南园 → 地球：
 *   - 高德地图 div 通过 CSS opacity 淡出（由 showAmap 计算属性驱动）
 *   - Three.js 地球 scale 从 0.001 放大到 1
 *   - 相机从初始位插值到地球轨道视角 (0, 60, 280)
 */
async function goEarth() {
  if (busy.value) return;
  if (currentScene.value === 'earth') return;
  busy.value = true;
  currentScene.value = 'ascending'; // 过渡中：高德地图开始淡出（showAmap=false）
  closeCard();

  const c = camera.value!;
  const e = earth.value!;

  e.group.position.set(0, 0, 0);
  e.group.visible = true;
  e.group.scale.setScalar(0.001);

  const DURATION = 1.8;
  const tl = gsap.timeline({
    onComplete: () => {
      currentScene.value = 'earth';
      busy.value = false;
    }
  });

  // 相机平滑插值到地球轨道（始终看原点）
  tl.to(c.position, { x: 0, y: 60, z: 280, duration: DURATION, ease: 'power2.inOut' }, 0);
  tl.to({}, { duration: DURATION, onUpdate: () => c.lookAt(0, 0, 0) }, 0);
  // 地球放大（稍滞后，等地图淡出一部分再放大）
  tl.to(e.group.scale, { x: 1, y: 1, z: 1, duration: DURATION * 0.8, ease: 'power3.out' }, DURATION * 0.2);
}

async function goNanyuan() {
  if (busy.value) return;
  if (currentScene.value === 'nanyuan') return;
  busy.value = true;
  currentScene.value = 'descending'; // 立即触发高德地图淡入
  closeCard();
  flight.value?.clear();

  // 地图大小可能在隐藏时未更新，强制 resize
  if (amapInstance) amapInstance.resize();

  const c = camera.value!;
  const e = earth.value!;

  const DURATION = 1.8;
  const tl = gsap.timeline({
    onComplete: () => {
      e.group.visible = false;
      e.group.scale.setScalar(1);
      currentScene.value = 'nanyuan'; // 高德地图淡入（showAmap=true）
      busy.value = false;
    }
  });

  // 相机平滑回到初始位
  tl.to(c.position, { x: 0, y: 650, z: 800, duration: DURATION, ease: 'power2.inOut' }, 0);
  tl.to({}, { duration: DURATION, onUpdate: () => c.lookAt(0, 0, 0) }, 0);
  // 地球缩小
  tl.to(e.group.scale, { x: 0.001, y: 0.001, z: 0.001, duration: DURATION * 0.7, ease: 'power2.in' }, 0);
}

function flyToPoi(id: number) {
  if (busy.value) return;
  const poi = pois.value.find(p => p.id === id);
  if (!poi || !earth.value || !flight.value) return;
  const nanyuanPoi = pois.value.find(p => p.code === 'APEC-CN') || pois.value.find(p => p.category === 'nanyuan');
  if (!nanyuanPoi) return;
  if (poi.code === 'APEC-CN') { openPoi(poi); return; }

  busy.value = true;
  currentScene.value = 'flying';
  flight.value.fly({
    from: { lat: Number(nanyuanPoi.lat), lng: Number(nanyuanPoi.lng) },
    to:   { lat: Number(poi.lat),        lng: Number(poi.lng) },
    duration: 4200,
    maxLift: 22,
    onComplete: () => {
      currentScene.value = 'earth';
      busy.value = false;
      openPoi(poi);
    }
  });
}

function openPoiById(id: number) {
  const p = pois.value.find(x => x.id === id);
  if (p) openPoi(p);
}
function openPoi(p: PoiVo) { activePoi.value = p; }
function closeCard() { activePoi.value = null; }

function displayName(p: PoiVo) { return p.i18n?.[locale.value]?.name || p.i18n?.['zh-CN']?.name || p.code; }
function displayKeyword(p: PoiVo) { return p.i18n?.[locale.value]?.keyword || p.i18n?.['zh-CN']?.keyword || ''; }
function displayDesc(p: PoiVo) { return p.i18n?.[locale.value]?.descPlain || p.i18n?.['zh-CN']?.descPlain || ''; }

// ---------- 生命周期 ----------
watch(() => themeStore.theme, (v) => {
  starfield.value?.setTheme(v);
  nanyuan.value?.setTheme(v);
  earth.value?.setTheme(v);
});

onMounted(async () => {
  initThree();
  await Promise.all([loadData(), initAmap()]);
  // loadData 已经调了 applyAmapMarkers，但如果 initAmap 较晚完成则需要重跑一次
  applyAmapMarkers();
});

// 高德地图可见性：用 watch 直接控制 inline style，避免和初始化期 inline style 冲突
watch(showAmap, (visible) => {
  if (!amapRef.value) return;
  amapRef.value.style.opacity = visible ? '1' : '0';
  amapRef.value.style.pointerEvents = visible ? 'auto' : 'none';
  if (visible && amapInstance) {
    // 切回时强制 resize 修正布局
    setTimeout(() => amapInstance.resize(), 100);
  }
});

async function initAmap() {
  if (!amapRef.value || amapInstance) return;
  try {
    (window as any)._AMapSecurityConfig = {
      securityJsCode: '7a440b5a3b9b8bb1fd6ae85505bc4ac0',
    };
    // 清理可能存在的旧 key 缓存（开发时热更新场景）
    try { (AMapLoader as any).reset?.(); } catch {}
    const AMap = await AMapLoader.load({
      key: '06676984c90b809e503023c6f8c29baf',
      version: '2.0',
      plugins: ['AMap.ControlBar']
    });

    // 临时显示容器让地图初始化（否则检测到不可见会不渲染）
    if (amapRef.value) {
      amapRef.value.style.opacity = '1';
      amapRef.value.style.pointerEvents = 'auto';
    }

    amapInstance = new AMap.Map(amapRef.value, {
      viewMode: '3D',
      pitch: 55,
      rotation: 0,
      zoom: 17,
      zooms: [15, 20],
      center: [114.0620, 22.5405], // iN 城市广场
      features: ['bg', 'road', 'building', 'point'],
      showBuildingBlock: true,
      buildingAnimation: true
    });
    amapInstance.addControl(new AMap.ControlBar({ position: { right: '12px', top: '12px' } }));

    // 等地图完全加载后再根据 showAmap 控制可见性
    amapInstance.on('complete', () => {
      console.log('[AMap] map complete');
      // 强制 resize 一次，避免初始化时容器尺寸还没 layout 好
      amapInstance.resize();
      // 初始场景是 nanyuan，保持显示；如果不是则隐藏
      if (currentScene.value !== 'nanyuan' && currentScene.value !== 'descending') {
        if (amapRef.value) {
          amapRef.value.style.opacity = '0';
          amapRef.value.style.pointerEvents = 'none';
        }
      }
    });

    // 多次延迟 resize，确保 canvas 尺寸跟上容器
    setTimeout(() => amapInstance?.resize(), 200);
    setTimeout(() => amapInstance?.resize(), 800);
    setTimeout(() => amapInstance?.resize(), 1500);

    console.log('[AMap] map ready', amapInstance);
  } catch (e) {
    console.error('[AMap] load failed:', e);
  }
}

function applyAmapMarkers() {
  if (!amapInstance) return;
  const AMap = (window as any).AMap;
  if (!AMap) return;

  for (const m of amapMarkers) m.setMap(null);
  amapMarkers = [];

  const nanyuanPois = pois.value.filter(p => p.category === 'nanyuan');
  for (const p of nanyuanPois) {
    const content = `
      <div class="amap-poi-marker" style="
        background: linear-gradient(135deg, ${p.themeColor || '#F7B500'}, #fff0b5);
        color: #0a1628;
        padding: 4px 10px;
        border-radius: 14px;
        font-size: 12px;
        font-weight: 600;
        white-space: nowrap;
        box-shadow: 0 2px 12px ${p.themeColor || '#F7B500'}aa;
        border: 2px solid rgba(255,255,255,0.6);
        cursor: pointer;
      ">${p.iconEmoji || '📍'} ${displayName(p)}</div>`;
    const marker = new AMap.Marker({
      position: [Number(p.lng), Number(p.lat)],
      content,
      anchor: 'bottom-center',
      offset: new AMap.Pixel(0, 0)
    });
    marker.on('click', () => openPoi(p));
    marker.setMap(amapInstance);
    amapMarkers.push(marker);
  }
}

onBeforeUnmount(() => {
  cancelAnimationFrame(frameId);
  window.removeEventListener('resize', onResize);
  renderer.value?.domElement.removeEventListener('click', onCanvasClick);
  renderer.value?.domElement.removeEventListener('wheel', onWheel);
  nanyuan.value?.dispose();
  earth.value?.dispose();
  flight.value?.dispose();
  renderer.value?.dispose();
  renderer.value?.domElement.remove();
  if (amapInstance) {
    amapInstance.destroy();
    amapInstance = null;
  }
});
</script>

<style scoped>
.immersive {
  position: relative;
  width: 100%;
  height: calc(100vh - 60px - 60px);
  min-height: 540px;
  overflow: hidden;
  background: radial-gradient(ellipse at center, #101d36 0%, #04080f 80%);
  border-radius: 18px;
}
.stage { position: absolute; inset: 0; }
.stage :deep(canvas) { display: block; }

.amap-stage {
  position: absolute;
  inset: 0;
  z-index: 1;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.6s ease;
  border-radius: 18px;
  overflow: hidden;
}
.amap-stage :deep(.amap-logo),
.amap-stage :deep(.amap-copyright) {
  opacity: 0.5;
}

.hud-top {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 10px 16px !important;
  display: flex;
  gap: 18px;
  align-items: center;
  font-size: 13px;
  z-index: 2;
}
.hud-title { display: flex; align-items: center; gap: 8px; font-weight: 600; }
.dot-gold {
  width: 8px; height: 8px; border-radius: 50%;
  background: var(--apec-gold);
  box-shadow: 0 0 8px var(--apec-gold);
  animation: pulse 1.6s ease-in-out infinite;
}
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.4; } }
.hud-stats { color: var(--text-secondary); display: flex; gap: 8px; align-items: center; }
.hud-stats .sep { opacity: 0.5; }
.hud-stats .hl { color: var(--apec-gold); }

.hud-right {
  position: absolute;
  right: 16px;
  top: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  z-index: 2;
}
.scene-btn {
  padding: 10px 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  background: var(--glass-bg);
  border: 1px solid var(--glass-border-color);
  border-radius: 12px;
  color: var(--text-secondary);
  font-size: 13px;
  backdrop-filter: var(--glass-blur);
  transition: all .2s;
}
.scene-btn .ico { font-size: 18px; }
.scene-btn:hover:not(:disabled) {
  border-color: var(--apec-gold);
  color: var(--apec-gold);
}
.scene-btn.active {
  border-color: var(--apec-gold);
  color: var(--apec-gold);
  background: rgba(247, 181, 0, 0.12);
  box-shadow: 0 0 12px rgba(247, 181, 0, 0.35);
}
.scene-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.hud-bottom {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  bottom: 16px;
  padding: 8px 14px !important;
  display: flex;
  gap: 6px;
  align-items: center;
  z-index: 2;
  max-width: 90%;
  flex-wrap: wrap;
}
.filter-label { font-size: 12px; color: var(--text-secondary); margin-right: 6px; }
.chip {
  padding: 4px 12px;
  font-size: 12px;
  border-radius: 999px;
  color: var(--text-secondary);
  background: rgba(255,255,255,0.04);
  border: 1px solid var(--glass-border-color);
}
.chip.active { color: var(--apec-deep); background: var(--grad-gold); border-color: var(--apec-gold); font-weight: 600; }

.loading-mask {
  position: absolute;
  inset: 0;
  background: rgba(10, 22, 40, 0.75);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  z-index: 5;
  backdrop-filter: blur(4px);
}
.loader {
  width: 42px; height: 42px;
  border: 3px solid rgba(247,181,0,0.2);
  border-top-color: var(--apec-gold);
  border-radius: 50%;
  animation: spin .9s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
.loader-text { color: var(--text-secondary); font-size: 13px; }

.error-banner {
  position: absolute;
  top: 72px;
  left: 50%;
  transform: translateX(-50%);
  padding: 10px 18px;
  background: rgba(255, 107, 157, 0.15);
  border: 1px solid var(--danger);
  color: var(--danger);
  border-radius: 12px;
  font-size: 13px;
  display: flex;
  gap: 12px;
  align-items: center;
  z-index: 4;
  max-width: 90%;
}
.retry { color: var(--apec-gold); text-decoration: underline; font-size: 12px; }

.poi-card {
  position: absolute;
  right: 20px;
  bottom: 70px;
  width: 360px;
  padding: 20px 22px !important;
  z-index: 3;
  border: 1px solid rgba(247,181,0,0.4) !important;
  box-shadow: 0 10px 40px rgba(247,181,0,0.18) !important;
}
.close-btn {
  position: absolute;
  top: 10px;
  right: 14px;
  color: var(--text-hint);
  font-size: 16px;
}
.close-btn:hover { color: var(--apec-gold); }
.card-head { display: flex; gap: 12px; align-items: flex-start; }
.card-head .emoji { font-size: 32px; }
.name { font-size: 17px; font-weight: 600; color: var(--text-primary); margin-bottom: 2px; }
.kw {
  font-size: 12px;
  color: var(--apec-gold);
  font-weight: 500;
}
.card-desc { margin-top: 12px; font-size: 13px; color: var(--text-secondary); line-height: 1.7; }
.card-actions { margin-top: 16px; display: flex; gap: 10px; }
.btn-vr, .btn-detail {
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
}
.btn-vr { background: var(--glass-bg); color: var(--text-hint); border: 1px dashed var(--divider); cursor: not-allowed; }
.btn-detail {
  background: var(--grad-gold);
  color: var(--apec-deep);
  text-decoration: none;
}
.btn-detail:hover { transform: translateY(-1px); }

.slide-up-enter-active, .slide-up-leave-active { transition: all .3s cubic-bezier(.22,1.2,.36,1); }
.slide-up-enter-from, .slide-up-leave-to { opacity: 0; transform: translateY(20px); }

@media (max-width: 768px) {
  .immersive { height: calc(100vh - 54px - 60px); border-radius: 0; }
  .poi-card { right: 10px; left: 10px; width: auto; bottom: 80px; }
  .hud-top { top: 8px; left: 8px; padding: 6px 10px !important; font-size: 11px; }
  .hud-stats { display: none; }
  .hud-right { right: 8px; top: 8px; }
}
</style>
