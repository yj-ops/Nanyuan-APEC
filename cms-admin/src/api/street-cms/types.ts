export type StreetRoleType = 'admin' | 'editor' | 'media' | 'viewer';

export interface StreetUserStreetVO {
  relId: string | number;
  userId: string | number;
  streetId: string | number;
  streetCode: string;
  streetName: string;
  shortName?: string;
  roleType: StreetRoleType;
  createTime?: string;
}

export interface StreetUserVO extends BaseEntity {
  userId: string | number;
  userName: string;
  nickName?: string;
  phonenumber?: string;
  status?: string;
  createTime?: string;
  streetNames?: string;
  roleTypes?: string;
  streets: StreetUserStreetVO[];
}

export interface StreetUserQuery extends PageQuery {
  userName?: string;
  phonenumber?: string;
  status?: string;
  streetId?: string | number;
  roleType?: string;
}

export interface StreetUserBindForm {
  userId: string | number;
  streetIds: Array<string | number>;
  roleType?: string;
}

export interface StreetAuthQuery extends PageQuery {
  streetId?: string | number;
  userName?: string;
  phonenumber?: string;
  status?: string;
  roleType?: string;
}

export interface StreetAuthForm {
  streetId: string | number;
  userId: string | number;
  roleType?: string;
}

export interface StreetUserOptionVO {
  userId: string | number;
  userName: string;
  nickName?: string;
  status?: string;
}
