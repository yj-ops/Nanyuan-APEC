import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { MediaForm, MediaQuery, MediaVO } from './types';

export function listMedia(query: MediaQuery): AxiosPromise<MediaVO[]> {
  return request({
    url: '/content/media/list',
    method: 'get',
    params: query
  });
}

export function getMedia(id: string | number): AxiosPromise<MediaVO> {
  return request({
    url: '/content/media/' + id,
    method: 'get'
  });
}

export function addMedia(data: MediaForm) {
  return request({
    url: '/content/media',
    method: 'post',
    data
  });
}

export function updateMedia(data: MediaForm) {
  return request({
    url: '/content/media',
    method: 'put',
    data
  });
}

export function delMedia(id: string | number | Array<string | number>) {
  return request({
    url: '/content/media/' + id,
    method: 'delete'
  });
}

export function getMediaPlayUrl(id: string | number): AxiosPromise<{ url: string }> {
  return request({
    url: '/content/media/' + id + '/play-url',
    method: 'get'
  });
}

export function bindMediaPois(id: string | number, data: { usageType: string; poiIds: Array<string | number> }) {
  return request({
    url: '/content/media/' + id + '/pois',
    method: 'put',
    data
  });
}

export function getMediaPoiIds(id: string | number, usageType?: string): AxiosPromise<{ poiIds: Array<string | number> }> {
  return request({
    url: '/content/media/' + id + '/pois',
    method: 'get',
    params: { usageType }
  });
}
