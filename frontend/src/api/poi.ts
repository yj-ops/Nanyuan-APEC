import client from './client';

export interface I18nField {
  name: string;
  subtitle?: string;
  keyword?: string;
  descPlain?: string;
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
}

export interface ApiResp<T> {
  code: number;
  msg: string;
  data: T;
}

export function listPoi(category?: 'apec' | 'nanyuan'): Promise<ApiResp<PoiVo[]>> {
  return client.get('/public/poi', { params: { category } }) as unknown as Promise<ApiResp<PoiVo[]>>;
}

export function getPoi(id: number): Promise<ApiResp<PoiVo>> {
  return client.get(`/public/poi/${id}`) as unknown as Promise<ApiResp<PoiVo>>;
}

export function ping(): Promise<ApiResp<string>> {
  return client.get('/public/ping') as unknown as Promise<ApiResp<string>>;
}
