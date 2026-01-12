import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { OrderVO, OrderForm, OrderQuery } from './types';

/**
 * 查询俊凯-订单列表
 * @param query
 * @returns {*}
 */

export const listOrder = (query?: OrderQuery): AxiosPromise<OrderVO[]> => {
  return request({
    url: '/system/order/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询俊凯-订单报表
 * @param query
 * @returns {*}
 */

export const listOrder2 = (query?: OrderQuery): AxiosPromise<OrderVO[]> => {
  return request({
    url: '/system/order/list2',
    method: 'get',
    params: query
  });
};

/**
 * 查询俊凯-订单详细
 * @param orderId
 */
export const getOrder = (orderId: string | number): AxiosPromise<OrderVO> => {
  return request({
    url: '/system/order/' + orderId,
    method: 'get'
  });
};

/**
 * 新增俊凯-订单
 * @param data
 */
export const addOrder = (data: OrderForm) => {
  return request({
    url: '/system/order',
    method: 'post',
    data: data
  });
};

/**
 * 修改俊凯-订单
 * @param data
 */
export const updateOrder = (data: OrderForm) => {
  return request({
    url: '/system/order',
    method: 'put',
    data: data
  });
};
/**
 * 生产外协
 * @param data
 */
export const outsourceOrder = (orderId: string | number, byNumber: number) => {
  return request({
    url: '/system/order/outsourceOrder',
    method: 'put',
    data: {
      orderId,
      byNumber
    }
  });
};
/**
 * 订单发货
 * @param data
 */
export const updateByShipments = (data: OrderForm) => {
  return request({
    url: '/system/order/updateByShipments',
    method: 'put',
    data: data
  });
};
/**
 * 订单开票
 * @param data
 */
export const updateByPay = (data: OrderForm) => {
  return request({
    url: '/system/order/updateByPay',
    method: 'put',
    data: data
  });
};

/**
 * 删除俊凯-订单
 * @param orderId
 */
export const delOrder = (orderId: string | number | Array<string | number>) => {
  return request({
    url: '/system/order/' + orderId,
    method: 'delete'
  });
};
