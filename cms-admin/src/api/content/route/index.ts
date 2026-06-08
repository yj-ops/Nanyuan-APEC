import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { RouteForm, RouteQuery, RouteStopItem, RouteVO } from './types';

export function listRoute(query: RouteQuery): AxiosPromise<RouteVO[]> {
  return request({
    url: '/content/route/list',
    method: 'get',
    params: query
  });
}

export function getRoute(id: string | number): AxiosPromise<RouteVO> {
  return request({
    url: '/content/route/' + id,
    method: 'get'
  });
}

export function addRoute(data: RouteForm) {
  return request({
    url: '/content/route',
    method: 'post',
    data
  });
}

export function updateRoute(id: string | number, data: RouteForm) {
  return request({
    url: '/content/route/' + id,
    method: 'put',
    data
  });
}

export function updateRouteEnabled(id: string | number, enabled: number) {
  return request({
    url: '/content/route/' + id + '/enabled',
    method: 'put',
    data: { enabled }
  });
}

export function updateRoutePublishStatus(id: string | number, publishStatus: string) {
  return request({
    url: '/content/route/' + id + '/publish-status',
    method: 'put',
    data: { publishStatus }
  });
}

export function replaceRouteStops(id: string | number, data: RouteStopItem[]) {
  return request({
    url: '/content/route/' + id + '/stops',
    method: 'put',
    data
  });
}

export function delRoute(id: string | number | Array<string | number>) {
  return request({
    url: '/content/route/' + id,
    method: 'delete'
  });
}
