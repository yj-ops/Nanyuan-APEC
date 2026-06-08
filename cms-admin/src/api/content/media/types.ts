export interface MediaVO extends BaseEntity {
  id: number | string;
  streetId?: number | string;
  type: string;
  title?: string;
  ossKey: string;
  vodId?: string;
  hlsUrl?: string;
  coverUrl?: string;
  width?: number;
  height?: number;
  durationMs?: number;
  sizeBytes?: number;
  mime?: string;
  status?: string;
  copyright?: string;
  sourceUrl?: string;
}

export interface MediaForm {
  id?: number | string;
  streetId?: number | string;
  type: string;
  title?: string;
  ossKey: string;
  vodId?: string;
  hlsUrl?: string;
  coverUrl?: string;
  width?: number;
  height?: number;
  durationMs?: number;
  sizeBytes?: number;
  mime?: string;
  status?: string;
  copyright?: string;
  sourceUrl?: string;
}

export interface MediaQuery extends PageQuery {
  streetId?: number | string;
  type?: string;
  status?: string;
  keyword?: string;
}
