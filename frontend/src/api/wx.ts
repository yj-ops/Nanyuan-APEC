import client from './client';
import { getCurrentStreetCode } from './client';
import type { ApiResp } from './poi';

export interface WxJssdkConfig {
  enabled: boolean;
  appId: string;
  timestamp: number;
  nonceStr: string;
  signature: string;
  url: string;
}

export function getWxJssdkConfig(url = window.location.href, streetCode = getCurrentStreetCode()): Promise<ApiResp<WxJssdkConfig>> {
  return client.get('/public/wx/jssdk-config', { params: { url }, headers: { 'X-Street-Code': streetCode } }) as unknown as Promise<ApiResp<WxJssdkConfig>>;
}
