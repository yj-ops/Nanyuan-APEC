import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { StreetUserBindForm, StreetUserOptionVO, StreetUserQuery, StreetUserVO } from './types';

export function listStreetUser(query: StreetUserQuery): AxiosPromise<StreetUserVO[]> {
  return request({
    url: '/admin/cms/street-user/list',
    method: 'get',
    params: query
  });
}

export function getStreetUser(userId: string | number): AxiosPromise<StreetUserVO> {
  return request({
    url: `/admin/cms/street-user/${userId}`,
    method: 'get'
  });
}

export function bindStreetUser(data: StreetUserBindForm) {
  return request({
    url: '/admin/cms/street-user/bind',
    method: 'post',
    data
  });
}

export function updateStreetUserBind(data: StreetUserBindForm) {
  return request({
    url: '/admin/cms/street-user/bind',
    method: 'put',
    data
  });
}

export function removeStreetUserStreet(userId: string | number, streetId: string | number) {
  return request({
    url: `/admin/cms/street-user/${userId}/street/${streetId}`,
    method: 'delete'
  });
}

export function listStreetUserOptions(keyword?: string): AxiosPromise<StreetUserOptionVO[]> {
  return request({
    url: '/admin/cms/street-user/user-options',
    method: 'get',
    params: { keyword }
  });
}
