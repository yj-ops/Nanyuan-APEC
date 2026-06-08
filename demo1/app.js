(function () {
  const config = window.DEMO1_CONFIG || {};
  const params = new URLSearchParams(window.location.search);
  const state = {
    apiBase: trimSlash(params.get('api') || config.apiBase || 'http://localhost:8080'),
    streetCode: normalizeStreetCode(params.get('street') || config.streetCode || 'demo1'),
    locale: params.get('locale') || config.locale || 'zh-CN',
    pois: [],
    tags: [],
    routes: [],
    activities: []
  };

  const els = {
    siteName: document.getElementById('siteName'),
    siteSlogan: document.getElementById('siteSlogan'),
    streetName: document.getElementById('streetName'),
    homeTitle: document.getElementById('homeTitle'),
    homeIntro: document.getElementById('homeIntro'),
    streetCode: document.getElementById('streetCode'),
    reloadBtn: document.getElementById('reloadBtn'),
    categoryFilter: document.getElementById('categoryFilter'),
    poiCount: document.getElementById('poiCount'),
    tagCount: document.getElementById('tagCount'),
    routeCount: document.getElementById('routeCount'),
    poiList: document.getElementById('poiList'),
    tagList: document.getElementById('tagList'),
    routeList: document.getElementById('routeList'),
    activityList: document.getElementById('activityList'),
    toast: document.getElementById('toast')
  };

  els.streetCode.value = state.streetCode;
  els.reloadBtn.addEventListener('click', reloadWithInput);
  els.streetCode.addEventListener('keydown', (event) => {
    if (event.key === 'Enter') {
      reloadWithInput();
    }
  });
  els.categoryFilter.addEventListener('change', renderPois);

  loadAll();

  function reloadWithInput() {
    const next = normalizeStreetCode(els.streetCode.value);
    if (!next) {
      showToast('请输入街道编码');
      return;
    }
    const url = new URL(window.location.href);
    url.searchParams.set('street', next);
    window.location.href = url.toString();
  }

  async function loadAll() {
    setBusy(true);
    try {
      const [site, pois, tags, routes, activities] = await Promise.all([
        request('/public/site/config'),
        request('/public/poi'),
        request('/public/tag'),
        request('/public/route'),
        request('/public/activity/banner')
      ]);
      applySite(site);
      state.pois = Array.isArray(pois) ? pois : [];
      state.tags = Array.isArray(tags) ? tags : [];
      state.routes = Array.isArray(routes) ? routes : [];
      state.activities = Array.isArray(activities) ? activities : [];
      render();
    } catch (error) {
      renderError(error);
    } finally {
      setBusy(false);
    }
  }

  async function request(path) {
    const response = await fetch(`${state.apiBase}${path}`, {
      headers: {
        'Content-Type': 'application/json',
        'X-Street-Code': state.streetCode
      }
    });
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }
    const body = await response.json();
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 200) {
        return body.data;
      }
      throw new Error(body.msg || `接口错误 ${body.code}`);
    }
    return body;
  }

  function applySite(site) {
    const data = site || {};
    document.title = `${data.siteNameZh || '智慧街区数字导览平台'} · ${state.streetCode}`;
    els.siteName.textContent = data.siteNameZh || '智慧街区数字导览平台';
    els.siteSlogan.textContent = data.siteSlogan || '街道数字导览';
    els.streetName.textContent = `${data.streetName || state.streetCode} / ${data.streetCode || state.streetCode}`;
    els.homeTitle.textContent = data.homeTitle || data.siteNameZh || '其他街道数字导览';
    els.homeIntro.textContent = data.homeIntro || data.homeSubtitle || '暂无发布简介。';
  }

  function render() {
    els.poiCount.textContent = String(state.pois.length);
    els.tagCount.textContent = String(state.tags.length);
    els.routeCount.textContent = String(state.routes.length);
    renderPois();
    renderTags();
    renderRoutes();
    renderActivities();
  }

  function renderPois() {
    const category = els.categoryFilter.value;
    const list = category ? state.pois.filter((item) => item.category === category) : state.pois;
    if (!list.length) {
      els.poiList.innerHTML = `<p class="empty">${category ? '当前分类暂无点位' : '暂无点位'}</p>`;
      return;
    }
    els.poiList.innerHTML = list.map((poi) => {
      const i18n = pickI18n(poi.i18n);
      const name = escapeHtml(i18n.name || poi.code || '未命名点位');
      const desc = escapeHtml(i18n.descPlain || i18n.subtitle || '暂无简介');
      const categoryText = poi.category === 'apec' ? 'APEC' : '街区';
      const time = poi.recommendTime ? `<span>${escapeHtml(poi.recommendTime)}</span>` : '';
      return `
        <article class="poi-card">
          <strong>${name}</strong>
          <p>${desc}</p>
          <div class="poi-meta">
            <span>${escapeHtml(categoryText)}</span>
            <span>${escapeHtml(poi.code || '')}</span>
            ${time}
          </div>
        </article>
      `;
    }).join('');
  }

  function renderTags() {
    if (!state.tags.length) {
      els.tagList.innerHTML = '<p class="empty">暂无标签</p>';
      return;
    }
    els.tagList.innerHTML = state.tags.map((tag) => {
      const name = tag.nameZh || tag.nameEn || tag.code;
      const color = /^#[0-9a-f]{6}$/i.test(tag.color || '') ? tag.color : '#1a9c92';
      return `<span class="tag" style="background:${hexToSoft(color)}">${escapeHtml(name)}</span>`;
    }).join('');
  }

  function renderRoutes() {
    if (!state.routes.length) {
      els.routeList.innerHTML = '<p class="empty">暂无路线</p>';
      return;
    }
    els.routeList.innerHTML = state.routes.map((route) => `
      <div class="route-item">
        <strong>${escapeHtml(route.nameZh || route.nameEn || route.code || '未命名路线')}</strong>
        <span>${escapeHtml(route.descZh || route.descEn || '暂无路线说明')}</span>
      </div>
    `).join('');
  }

  function renderActivities() {
    if (!state.activities.length) {
      els.activityList.innerHTML = '<p class="empty">暂无活动</p>';
      return;
    }
    els.activityList.innerHTML = state.activities.map((activity) => `
      <div class="activity-item">
        <strong>${escapeHtml(activity.titleZh || activity.titleEn || '未命名活动')}</strong>
        <span>${escapeHtml(activity.status || '')}</span>
      </div>
    `).join('');
  }

  function renderError(error) {
    const message = error && error.message ? error.message : '接口访问失败';
    showToast(message);
    els.homeTitle.textContent = '街道内容未加载';
    els.homeIntro.textContent = `当前街道编码为 ${state.streetCode}，请确认后台已创建并启用该街道。`;
    els.poiList.innerHTML = '<p class="empty">暂无点位</p>';
    els.tagList.innerHTML = '<p class="empty">暂无标签</p>';
    els.routeList.innerHTML = '<p class="empty">暂无路线</p>';
    els.activityList.innerHTML = '<p class="empty">暂无活动</p>';
  }

  function setBusy(isBusy) {
    els.reloadBtn.disabled = isBusy;
    els.reloadBtn.textContent = isBusy ? '加载中' : '刷新';
  }

  function showToast(message) {
    els.toast.textContent = message;
    els.toast.hidden = false;
    window.clearTimeout(showToast.timer);
    showToast.timer = window.setTimeout(() => {
      els.toast.hidden = true;
    }, 3600);
  }

  function pickI18n(i18n) {
    if (!i18n || typeof i18n !== 'object') {
      return {};
    }
    return i18n[state.locale] || i18n['zh-CN'] || i18n[Object.keys(i18n)[0]] || {};
  }

  function trimSlash(value) {
    return String(value || '').replace(/\/+$/, '');
  }

  function normalizeStreetCode(value) {
    return String(value || '').trim().replace(/^\/+|\/+$/g, '');
  }

  function escapeHtml(value) {
    return String(value || '').replace(/[&<>"']/g, (char) => ({
      '&': '&amp;',
      '<': '&lt;',
      '>': '&gt;',
      '"': '&quot;',
      "'": '&#39;'
    })[char]);
  }

  function hexToSoft(hex) {
    const clean = hex.replace('#', '');
    const r = parseInt(clean.slice(0, 2), 16);
    const g = parseInt(clean.slice(2, 4), 16);
    const b = parseInt(clean.slice(4, 6), 16);
    return `rgba(${r}, ${g}, ${b}, 0.14)`;
  }
})();
