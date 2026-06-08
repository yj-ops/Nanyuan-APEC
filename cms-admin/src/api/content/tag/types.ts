export interface TagVO {
  id: number | string;
  streetId?: number | string;
  code: string;
  nameZh: string;
  nameEn?: string;
  color?: string;
  sortOrder?: number;
}

export interface TagForm {
  id?: number | string;
  streetId?: number | string;
  code: string;
  nameZh: string;
  nameEn?: string;
  color?: string;
  sortOrder?: number;
}

export interface TagQuery extends PageQuery {
  streetId?: number | string;
  keyword?: string;
}
