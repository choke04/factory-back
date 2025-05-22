import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { OrderVO, OrderQuery } from './types';

/**
 * 查询俊凯-订单列表
 * @param query
 * @returns {*}
 */

export const myOrderList = (query?: OrderQuery): AxiosPromise<OrderVO[]> => {
  return request({
    url: '/system/order/myOrder',
    method: 'get',
    params: query
  });
};
//
// /**
//  * 查询俊凯-订单详细
//  * @param orderId
//  */
// export const getmyOrder = (orderId: string | number): AxiosPromise<OrderVO> => {
//   return request({
//     url: '/system/order/' + orderId,
//     method: 'get'
//   });
// };
