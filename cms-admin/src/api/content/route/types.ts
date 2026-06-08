export interface RouteStopItem {
  id?: number | string;
  routeId?: number | string;
  poiId: number | string;
  poiCode?: string;
  poiName?: string;
  category?: string;
  lat?: number;
  lng?: number;
  stopOrder: number;
  staySeconds?: number;
  flightDurationMs?: number;
  flightMaxLift?: number;
  flightSkipable?: number;
}

export interface RouteVO extends BaseEntity {
  id: number | string;
  streetId?: number | string;
  code: string;
  nameZh: string;
  nameEn?: string;
  durationMin?: number;
  descZh?: string;
  descEn?: string;
  enabled?: number;
  publishStatus?: 'draft' | 'published' | 'offline' | string;
  sortOrder?: number;
  stops?: RouteStopItem[];
}

export interface RouteForm {
  id?: number | string;
  streetId?: number | string;
  code: string;
  nameZh: string;
  nameEn?: string;
  durationMin?: number;
  descZh?: string;
  descEn?: string;
  enabled?: number;
  publishStatus?: 'draft' | 'published' | 'offline' | string;
  sortOrder?: number;
  stops?: RouteStopItem[];
}

export interface RouteQuery extends PageQuery {
  streetId?: number | string;
  enabled?: number;
  publishStatus?: string;
  keyword?: string;
}
