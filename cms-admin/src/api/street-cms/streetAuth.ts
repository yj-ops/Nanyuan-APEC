import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { StreetAuthForm, StreetAuthQuery, StreetUserVO } from './types';

export function listStreetAuth(query: StreetAuthQuery): AxiosPromise<StreetUserVO[]> {
  return request({
    url: '/admin/cms/street-auth/list',
    method: 'get',
    params: query
  });
}

export function addStreetAuthUser(data: StreetAuthForm) {
  return request({
    url: '/admin/cms/street-auth/add-user',
    method: 'post',
    data
  });
}

export function updateStreetAuthRoleType(data: StreetAuthForm) {
  return request({
    url: '/admin/cms/street-auth/update-role-type',
    method: 'put',
    data
  });
}

export function removeStreetAuthUser(data: StreetAuthForm) {
  return request({
    url: '/admin/cms/street-auth/remove-user',
    method: 'delete',
    data
  });
}
