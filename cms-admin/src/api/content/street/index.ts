import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { CmsStreetAuthForm, CmsStreetAuthUserOptionVO, CmsStreetForm, CmsStreetQuery, CmsStreetVO } from './types';

export function listStreet(query: CmsStreetQuery): AxiosPromise<CmsStreetVO[]> {
  return request({
    url: '/admin/cms/street/list',
    method: 'get',
    params: query
  });
}

export function listManageableStreet(): AxiosPromise<CmsStreetVO[]> {
  return request({
    url: '/admin/cms/street/manageable',
    method: 'get'
  });
}

export function getStreet(id: string | number): AxiosPromise<CmsStreetVO> {
  return request({
    url: `/admin/cms/street/${id}`,
    method: 'get'
  });
}

export function addStreet(data: CmsStreetForm) {
  return request({
    url: '/admin/cms/street',
    method: 'post',
    data
  });
}

export function updateStreet(data: CmsStreetForm) {
  return request({
    url: '/admin/cms/street',
    method: 'put',
    data
  });
}

export function delStreet(id: string | number | Array<string | number>) {
  return request({
    url: `/admin/cms/street/${id}`,
    method: 'delete'
  });
}

export function enableStreet(id: string | number) {
  return request({
    url: `/admin/cms/street/${id}/enable`,
    method: 'post'
  });
}

export function disableStreet(id: string | number) {
  return request({
    url: `/admin/cms/street/${id}/disable`,
    method: 'post'
  });
}

export function authStreetUser(id: string | number, data: CmsStreetAuthForm) {
  return request({
    url: `/admin/cms/street/${id}/auth-user`,
    method: 'post',
    data
  });
}

export function listStreetAuthUserOptions(id: string | number): AxiosPromise<CmsStreetAuthUserOptionVO[]> {
  return request({
    url: `/admin/cms/street/${id}/auth-user/options`,
    method: 'get',
    headers: {
      hideErrorMessage: true
    }
  });
}
