export interface PoiI18nItem {
  locale: string;
  langCode?: string;
  name: string;
  subtitle?: string;
  keyword?: string;
  descPlain?: string;
  descRich?: string;
}

export interface PoiVO extends BaseEntity {
  id: number | string;
  code: string;
  category: string;
  countryCode?: string;
  lat: number;
  lng: number;
  altitude?: number;
  rotationY?: number;
  scale?: number;
  glbMediaId?: number | string;
  coverMediaId?: number | string;
  coverVideoId?: number | string;
  panoramaId?: number | string;
  iconEmoji?: string;
  themeColor?: string;
  recommendTime?: string;
  sortOrder?: number;
  enabled?: number;
  i18nList: PoiI18nItem[];
}

export interface PoiForm {
  id?: number | string;
  code: string;
  category: string;
  countryCode?: string;
  lat: number | undefined;
  lng: number | undefined;
  altitude?: number;
  rotationY?: number;
  scale?: number;
  glbMediaId?: number | string;
  coverMediaId?: number | string;
  coverVideoId?: number | string;
  panoramaId?: number | string;
  iconEmoji?: string;
  themeColor?: string;
  recommendTime?: string;
  sortOrder?: number;
  enabled?: number;
  i18nList: PoiI18nItem[];
}

export interface PoiQuery extends PageQuery {
  category?: string;
  enabled?: number;
  keyword?: string;
}
