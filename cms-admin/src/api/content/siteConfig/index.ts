import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { CmsSiteConfigForm, CmsSiteConfigVO } from './types';

export function getSiteConfig(streetId?: string | number): AxiosPromise<CmsSiteConfigVO> {
  return request({
    url: '/admin/cms/site/config',
    method: 'get',
    params: { streetId }
  });
}

export function saveSiteConfigDraft(data: CmsSiteConfigForm) {
  return request({
    url: '/admin/cms/site/config',
    method: 'put',
    data
  });
}

export function publishSiteConfig(streetId: string | number) {
  return request({
    url: '/admin/cms/site/config/publish',
    method: 'post',
    params: { streetId }
  });
}

export function offlineSiteConfig(streetId: string | number) {
  return request({
    url: '/admin/cms/site/config/offline',
    method: 'post',
    params: { streetId }
  });
}
