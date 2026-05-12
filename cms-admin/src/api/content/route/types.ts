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
  code: string;
  nameZh: string;
  nameEn?: string;
  durationMin?: number;
  descZh?: string;
  descEn?: string;
  enabled?: number;
  sortOrder?: number;
  stops?: RouteStopItem[];
}

export interface RouteForm {
  id?: number | string;
  code: string;
  nameZh: string;
  nameEn?: string;
  durationMin?: number;
  descZh?: string;
  descEn?: string;
  enabled?: number;
  sortOrder?: number;
  stops?: RouteStopItem[];
}

export interface RouteQuery extends PageQuery {
  enabled?: number;
  keyword?: string;
}
