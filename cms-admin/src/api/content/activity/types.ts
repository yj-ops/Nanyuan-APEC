export interface ActivityVO extends BaseEntity {
  id: number | string;
  streetId?: number | string;
  titleZh: string;
  titleEn?: string;
  type: string;
  coverMediaId?: number | string;
  coverUrl?: string;
  linkUrl?: string;
  poiId?: number | string;
  poiCode?: string;
  poiName?: string;
  startTime: string;
  endTime: string;
  status: string;
  sortOrder?: number;
}

export interface ActivityForm {
  id?: number | string;
  streetId?: number | string;
  titleZh: string;
  titleEn?: string;
  type: string;
  coverMediaId?: number | string;
  linkUrl?: string;
  poiId?: number | string;
  startTime: string;
  endTime: string;
  status?: string;
  sortOrder?: number;
}

export interface ActivityQuery extends PageQuery {
  streetId?: number | string;
  type?: string;
  status?: string;
  keyword?: string;
}
