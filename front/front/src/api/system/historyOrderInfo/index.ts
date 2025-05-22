import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { HistoryOrderInfoVO, HistoryOrderInfoForm, HistoryOrderInfoQuery } from '@/api/system/historyOrderInfo/types';

/**
 * 查询订单历史记录列表
 * @param query
 * @returns {*}
 */

export const listHistoryOrderInfo = (query?: HistoryOrderInfoQuery): AxiosPromise<HistoryOrderInfoVO[]> => {
  return request({
    url: '/system/historyOrderInfo/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询我的生产流程历史记录列表
 * @param query
 * @returns {*}
 */

export const listHistoryMyOrderInfo = (query?: HistoryOrderInfoQuery): AxiosPromise<HistoryOrderInfoVO[]> => {
  return request({
    url: '/system/historyOrderInfo/myScheme',
    method: 'get',
    params: query
  });
};

/**
 * 查询订单历史记录详细
 * @param historyId
 */
export const getHistoryOrderInfo = (historyId: string | number): AxiosPromise<HistoryOrderInfoVO> => {
  return request({
    url: '/system/historyOrderInfo/' + historyId,
    method: 'get'
  });
};

/**
 * 新增订单历史记录
 * @param data
 */
export const addHistoryOrderInfo = (data: HistoryOrderInfoForm) => {
  return request({
    url: '/system/historyOrderInfo',
    method: 'post',
    data: data
  });
};

/**
 * 修改订单历史记录
 * @param data
 */
export const updateHistoryOrderInfo = (data: HistoryOrderInfoForm) => {
  return request({
    url: '/system/historyOrderInfo',
    method: 'put',
    data: data
  });
};

/**
 * 删除订单历史记录
 * @param historyId
 */
export const delHistoryOrderInfo = (historyId: string | number | Array<string | number>) => {
  return request({
    url: '/system/historyOrderInfo/' + historyId,
    method: 'delete'
  });
};
