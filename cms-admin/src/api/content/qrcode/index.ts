import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { QrcodeQuery, QrcodeVO } from './types';

export function listQrcode(query: QrcodeQuery): AxiosPromise<QrcodeVO[]> {
  return request({
    url: '/content/qrcode/list',
    method: 'get',
    params: query
  });
}

export function generateQrcode(streetId: string | number | undefined, bizType: string, bizId: string | number): AxiosPromise<QrcodeVO> {
  return request({
    url: '/content/qrcode/gen',
    method: 'post',
    params: { streetId, bizType, bizId }
  });
}

export function generateQrcodeBatch(data: { streetId?: string | number; bizType: string; bizIds: Array<string | number> }): AxiosPromise<QrcodeVO[]> {
  return request({
    url: '/content/qrcode/batch',
    method: 'post',
    data
  });
}

export function qrcodeDownloadUrl(id: string | number) {
  return `${import.meta.env.VITE_APP_BASE_API}/content/qrcode/download/${id}`;
}

export function downloadQrcodeBlob(id: string | number): AxiosPromise<Blob> {
  return request({
    url: `/content/qrcode/download/${id}`,
    method: 'get',
    responseType: 'blob'
  });
}
