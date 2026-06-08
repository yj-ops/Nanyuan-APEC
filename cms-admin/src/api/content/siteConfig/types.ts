export interface CmsSiteConfigVO extends BaseEntity {
  id?: number | string;
  streetId: number | string;
  streetCode?: string;
  streetName?: string;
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
  themeConfig?: string;
  defaultLng?: number;
  defaultLat?: number;
  defaultZoom?: number;
  enableThemeSwitch?: number;
  enableLanguageSwitch?: number;
  footerText?: string;
  icpText?: string;
  status?: number;
  publishStatus?: string;
  publishedTime?: string;
  remark?: string;
}

export interface CmsSiteConfigForm {
  id?: number | string;
  streetId: number | string;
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
  themeConfig?: string;
  defaultLng?: number;
  defaultLat?: number;
  defaultZoom?: number;
  enableThemeSwitch?: number;
  enableLanguageSwitch?: number;
  footerText?: string;
  icpText?: string;
  status?: number;
  remark?: string;
}
