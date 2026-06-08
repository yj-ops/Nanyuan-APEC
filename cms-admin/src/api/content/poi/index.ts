import request from '@/utils/request';
import { PoiForm, PoiQuery, PoiVO } from './types';
import { AxiosPromise } from 'axios';

export function listPoi(query: PoiQuery): AxiosPromise<PoiVO[]> {
  return request({
    url: '/content/poi/list',
    method: 'get',
    params: query
  });
}

export function getPoi(id: string | number): AxiosPromise<PoiVO> {
  return request({
    url: '/content/poi/' + id,
    method: 'get'
  });
}

export function addPoi(data: PoiForm) {
  return request({
    url: '/content/poi',
    method: 'post',
    data
  });
}

export function updatePoi(data: PoiForm) {
  return request({
    url: '/content/poi',
    method: 'put',
    data
  });
}

export function updatePoiEnabled(id: string | number, enabled: number) {
  return request({
    url: '/content/poi/' + id + '/enabled',
    method: 'put',
    data: { enabled }
  });
}

export function updatePoiPublishStatus(id: string | number, publishStatus: string) {
  return request({
    url: '/content/poi/' + id + '/publish-status',
    method: 'put',
    data: { publishStatus }
  });
}

export function updatePoiSort(id: string | number, sortOrder: number) {
  return request({
    url: '/content/poi/' + id + '/sort',
    method: 'put',
    data: { sortOrder }
  });
}

export function updatePoiMedia(id: string | number, field: 'cover' | 'video' | 'glb' | 'panorama', refId?: string | number) {
  return request({
    url: `/content/poi/${id}/media/${field}`,
    method: 'put',
    data: { refId: refId ? Number(refId) : null }
  });
}

export function updatePoiTags(id: string | number, tagIds: Array<string | number>) {
  return request({
    url: '/content/poi/' + id + '/tags',
    method: 'put',
    data: { tagIds: tagIds.map((item) => Number(item)) }
  });
}

export function delPoi(id: string | number | Array<string | number>) {
  return request({
    url: '/content/poi/' + id,
    method: 'delete'
  });
}
