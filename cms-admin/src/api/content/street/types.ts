export interface CmsStreetVO extends BaseEntity {
  id: number | string;
  streetCode: string;
  streetName: string;
  shortName?: string;
  domain?: string;
  pathPrefix?: string;
  logoUrl?: string;
  contactName?: string;
  contactPhone?: string;
  status?: number;
  sortOrder?: number;
  remark?: string;
}

export interface CmsStreetForm {
  id?: number | string;
  streetCode: string;
  streetName: string;
  shortName?: string;
  domain?: string;
  pathPrefix?: string;
  logoUrl?: string;
  contactName?: string;
  contactPhone?: string;
  status?: number;
  sortOrder?: number;
  remark?: string;
}

export interface CmsStreetQuery extends PageQuery {
  keyword?: string;
  status?: number;
}

export interface CmsStreetAuthForm {
  streetId?: number | string;
  userIds: Array<number | string>;
  roleType?: string;
}

export interface CmsStreetAuthUserOptionVO {
  userId: number | string;
  userName: string;
  nickName?: string;
  status?: string;
}
