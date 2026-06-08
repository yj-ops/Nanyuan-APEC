export interface StatOverview {
  streetId?: number | string;
  totalEvents: number;
  pageViews: number;
  shares: number;
  uniqueSessions: number;
  from?: string;
  to?: string;
}

export interface PoiTopItem {
  bizId: number | string;
  pv: number;
}
