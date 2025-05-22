import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { PurchaseRecordsVO, PurchaseRecordsForm, PurchaseRecordsQuery } from '@/api/system/purchaseRecords/types';

/**
 * 查询采购记录列表
 * @param query
 * @returns {*}
 */

export const listPurchaseRecords = (query?: PurchaseRecordsQuery): AxiosPromise<PurchaseRecordsVO[]> => {
  return request({
    url: '/system/purchaseRecords/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询采购记录详细
 * @param purchaseRecordsId
 */
export const getPurchaseRecords = (purchaseRecordsId: string | number): AxiosPromise<PurchaseRecordsVO> => {
  return request({
    url: '/system/purchaseRecords/' + purchaseRecordsId,
    method: 'get'
  });
};

/**
 * 新增采购记录
 * @param data
 */
export const addPurchaseRecords = (data: PurchaseRecordsForm) => {
  return request({
    url: '/system/purchaseRecords',
    method: 'post',
    data: data
  });
};

/**
 * 修改采购记录
 * @param data
 */
export const updatePurchaseRecords = (data: PurchaseRecordsForm) => {
  return request({
    url: '/system/purchaseRecords',
    method: 'put',
    data: data
  });
};

/**
 * 删除采购记录
 * @param purchaseRecordsId
 */
export const delPurchaseRecords = (purchaseRecordsId: string | number | Array<string | number>) => {
  return request({
    url: '/system/purchaseRecords/' + purchaseRecordsId,
    method: 'delete'
  });
};
