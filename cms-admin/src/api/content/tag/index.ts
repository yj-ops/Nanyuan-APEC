import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { TagForm, TagQuery, TagVO } from './types';

export function listTags(streetCode = 'nanyuan'): AxiosPromise<TagVO[]> {
  return request({
    url: '/public/tag',
    method: 'get',
    headers: { 'X-Street-Code': streetCode }
  });
}

export function listContentTags(query?: TagQuery): AxiosPromise<TagVO[]> {
  return request({
    url: '/content/tag/list',
    method: 'get',
    params: query
  });
}

export function getContentTag(id: string | number): AxiosPromise<TagVO> {
  return request({
    url: `/content/tag/${id}`,
    method: 'get'
  });
}

export function addContentTag(data: TagForm): AxiosPromise<number | string> {
  return request({
    url: '/content/tag',
    method: 'post',
    data
  });
}

export function updateContentTag(data: TagForm): AxiosPromise<void> {
  return request({
    url: '/content/tag',
    method: 'put',
    data
  });
}

export function delContentTag(ids: string | number | Array<string | number>): AxiosPromise<void> {
  return request({
    url: `/content/tag/${ids}`,
    method: 'delete'
  });
}
