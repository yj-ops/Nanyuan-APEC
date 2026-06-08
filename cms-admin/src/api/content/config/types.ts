export interface ContentConfigVO extends BaseEntity {
  id: number | string;
  streetId?: number | string;
  cfgKey: string;
  cfgValue?: string;
  cfgType?: string;
  scope?: string;
  remark?: string;
}

export interface ContentConfigForm {
  id?: number | string;
  streetId?: number | string;
  cfgKey: string;
  cfgValue?: string;
  cfgType?: string;
  scope?: string;
  remark?: string;
}

export interface ContentConfigQuery extends PageQuery {
  streetId?: number | string;
  scope?: string;
  keyword?: string;
}
