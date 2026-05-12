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

export function delPoi(id: string | number | Array<string | number>) {
  return request({
    url: '/content/poi/' + id,
    method: 'delete'
  });
}
