import client from './client';

export interface I18nField {
  name: string;
  subtitle?: string;
  keyword?: string;
  descPlain?: string;
  descRich?: string;
}

export interface MediaRef {
  id: number;
  type?: string;
  title?: string;
  url?: string;
  coverUrl?: string;
  durationMs?: number;
  width?: number;
  height?: number;
}

export interface PoiVo {
  id: number;
  code: string;
  category: 'apec' | 'nanyuan';
  countryCode?: string;
  lat: number;
  lng: number;
  iconEmoji?: string;
  themeColor?: string;
  recommendTime?: string;
  sortOrder: number;
  enabled: number;
  i18n: Record<string, I18nField>;
  tags: Array<{ code: string; name: string; color?: string }>;
  cover?: MediaRef;
  video?: MediaRef;
  glb?: MediaRef;
  panorama?: MediaRef;
}

export interface ApiResp<T> {
  code: number;
  msg: string;
  data: T;
}

export function listPoi(category?: 'apec' | 'nanyuan', params?: { tag?: string; q?: string }): Promise<ApiResp<PoiVo[]>> {
  return client.get('/public/poi', { params: { category, ...params } }) as unknown as Promise<ApiResp<PoiVo[]>>;
}

export function searchPoi(q: string): Promise<ApiResp<PoiVo[]>> {
  return client.get('/public/poi/search', { params: { q } }) as unknown as Promise<ApiResp<PoiVo[]>>;
}

export function getPoi(id: number): Promise<ApiResp<PoiVo>> {
  return client.get(`/public/poi/${id}`) as unknown as Promise<ApiResp<PoiVo>>;
}

export function getPoiQrcodeUrl(id: number, size = 512): string {
  return `/api/public/poi/${id}/qrcode.png?size=${size}`;
}

export function ping(): Promise<ApiResp<string>> {
  return client.get('/public/ping') as unknown as Promise<ApiResp<string>>;
}
