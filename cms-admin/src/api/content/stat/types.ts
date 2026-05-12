export interface StatOverview {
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
