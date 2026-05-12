import request from '@/utils/request';
import { ContentConfigForm, ContentConfigQuery, ContentConfigVO } from './types';
import { AxiosPromise } from 'axios';

export function listContentConfig(query: ContentConfigQuery): AxiosPromise<ContentConfigVO[]> {
  return request({
    url: '/content/config/list',
    method: 'get',
    params: query
  });
}

export function getContentConfig(id: string | number): AxiosPromise<ContentConfigVO> {
  return request({
    url: '/content/config/' + id,
    method: 'get'
  });
}

export function addContentConfig(data: ContentConfigForm) {
  return request({
    url: '/content/config',
    method: 'post',
    data
  });
}

export function updateContentConfig(data: ContentConfigForm) {
  return request({
    url: '/content/config',
    method: 'put',
    data
  });
}

export function delContentConfig(id: string | number | Array<string | number>) {
  return request({
    url: '/content/config/' + id,
    method: 'delete'
  });
}
