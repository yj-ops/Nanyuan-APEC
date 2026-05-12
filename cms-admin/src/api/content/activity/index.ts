import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ActivityForm, ActivityQuery, ActivityVO } from './types';

export function listActivity(query: ActivityQuery): AxiosPromise<ActivityVO[]> {
  return request({
    url: '/content/activity/list',
    method: 'get',
    params: query
  });
}

export function getActivity(id: string | number): AxiosPromise<ActivityVO> {
  return request({
    url: '/content/activity/' + id,
    method: 'get'
  });
}

export function addActivity(data: ActivityForm) {
  return request({
    url: '/content/activity',
    method: 'post',
    data
  });
}

export function updateActivity(data: ActivityForm) {
  return request({
    url: '/content/activity',
    method: 'put',
    data
  });
}

export function updateActivityStatus(id: string | number, status: string) {
  return request({
    url: '/content/activity/' + id + '/status',
    method: 'patch',
    data: { status }
  });
}

export function delActivity(id: string | number | Array<string | number>) {
  return request({
    url: '/content/activity/' + id,
    method: 'delete'
  });
}
