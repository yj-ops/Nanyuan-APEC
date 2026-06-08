import client from './client';
import { getCurrentStreetCode } from './client';
import type { ApiResp } from './poi';

export type PublicConfigValue = string | number | boolean | Record<string, unknown> | unknown[] | null;
export type PublicConfig = Record<string, PublicConfigValue>;

export function getPublicConfig(scope = 'frontend', streetCode = getCurrentStreetCode()): Promise<ApiResp<PublicConfig>> {
  return client.get('/public/config', { params: { scope }, headers: { 'X-Street-Code': streetCode } }) as unknown as Promise<ApiResp<PublicConfig>>;
}

export interface PublicSiteConfig {
  streetId: number;
  streetCode: string;
  streetName: string;
  shortName?: string;
  siteNameZh: string;
  siteNameEn?: string;
  siteSlogan?: string;
  homeTitle?: string;
  homeSubtitle?: string;
  homeIntro?: string;
  logoUrl?: string;
  faviconUrl?: string;
  shareTitle?: string;
  shareDesc?: string;
  shareImage?: string;
  defaultTheme?: string;
  themeConfig?: Record<string, unknown>;
  defaultLng?: number;
  defaultLat?: number;
  defaultZoom?: number;
  enableThemeSwitch?: boolean;
  enableLanguageSwitch?: boolean;
  footerText?: string;
  icpText?: string;
}

export function getPublicSiteConfig(streetCode = getCurrentStreetCode()): Promise<ApiResp<PublicSiteConfig>> {
  return client.get('/public/site/config', { headers: { 'X-Street-Code': streetCode } }) as unknown as Promise<ApiResp<PublicSiteConfig>>;
}
