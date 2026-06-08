import client from './client';
import { getCurrentStreetCode } from './client';
import type { ApiResp } from './poi';

export type I18nBundle = Record<string, string>;

export function getI18nBundle(locale = 'zh-CN', streetCode = getCurrentStreetCode()): Promise<ApiResp<I18nBundle>> {
  return client.get('/public/i18n/bundle', { params: { locale }, headers: { 'X-Street-Code': streetCode } }) as unknown as Promise<ApiResp<I18nBundle>>;
}
