import axios from 'axios';

const client = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
});

const DEFAULT_STREET_CODE = 'nanyuan';
const ROOT_APP_ROUTES = new Set(['welcome', 'garden', 'nanyuan', 'poi']);

function normalizeStreetCode(value?: string | null) {
  return (value || '').trim().replace(/^\/+|\/+$/g, '');
}

export function getCurrentStreetCode() {
  if (typeof window === 'undefined') {
    return DEFAULT_STREET_CODE;
  }
  const params = new URLSearchParams(window.location.search);
  const queryStreet = normalizeStreetCode(params.get('street'));
  if (queryStreet) {
    return queryStreet;
  }
  const firstPath = normalizeStreetCode(window.location.pathname.split('/').filter(Boolean)[0]);
  return firstPath && !ROOT_APP_ROUTES.has(firstPath) ? firstPath : DEFAULT_STREET_CODE;
}

export function getStreetPrefix(streetCode = getCurrentStreetCode()) {
  const normalized = normalizeStreetCode(streetCode);
  return normalized && normalized !== DEFAULT_STREET_CODE ? `/${encodeURIComponent(normalized)}` : '';
}

export function withStreetPath(path: string, streetCode = getCurrentStreetCode()) {
  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  const prefix = getStreetPrefix(streetCode);
  return normalizedPath === '/' ? (prefix || '/') : `${prefix}${normalizedPath}`;
}

client.interceptors.request.use((config) => {
  config.headers = config.headers || {};
  if (!config.headers['X-Street-Code']) {
    config.headers['X-Street-Code'] = getCurrentStreetCode();
  }
  return config;
});

client.interceptors.response.use(
  (res) => {
    const data = res.data;
    if (data && typeof data === 'object' && 'code' in data) {
      if (data.code === 200) return data;
      return Promise.reject(new Error(data.msg || `Error ${data.code}`));
    }
    return res.data;
  },
  (err) => {
    console.error('[API ERROR]', err?.message || err);
    return Promise.reject(err);
  }
);

export default client;
