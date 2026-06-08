export interface QrcodeVO extends BaseEntity {
  id: number | string;
  streetId?: number | string;
  bizType: string;
  bizId: number | string;
  url: string;
  version?: number;
  createTime?: string;
}

export interface QrcodeQuery extends PageQuery {
  streetId?: number | string;
  bizType?: string;
  bizId?: number | string;
}
