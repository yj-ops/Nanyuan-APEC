import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { PoiTopItem, StatOverview } from './types';

export function getStatOverview(params?: { streetId?: string | number; from?: string; to?: string }): AxiosPromise<StatOverview> {
  return request({
    url: '/stat/overview',
    method: 'get',
    params
  });
}

export function getPoiTop(n = 10, params?: { streetId?: string | number; from?: string; to?: string }): AxiosPromise<PoiTopItem[]> {
  return request({
    url: '/stat/poi/top',
    method: 'get',
    params: { n, ...params }
  });
}
