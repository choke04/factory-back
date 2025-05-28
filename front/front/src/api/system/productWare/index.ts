import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ProductWareVO, ProductWareForm, ProductWareQuery } from '@/api/system/productWare/types';

/**
 * 查询生产待入库列表
 * @param query
 * @returns {*}
 */

export const listProductWare = (query?: ProductWareQuery): AxiosPromise<ProductWareVO[]> => {
  return request({
    url: '/system/productWare/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询生产待入库详细
 * @param productSchemeId
 */
export const getProductWare = (productSchemeId: string | number): AxiosPromise<ProductWareVO> => {
  return request({
    url: '/system/productWare/' + productSchemeId,
    method: 'get'
  });
};

/**
 * 新增生产待入库
 * @param data
 */
export const addProductWare = (data: ProductWareForm) => {
  return request({
    url: '/system/productWare',
    method: 'post',
    data: data
  });
};

/**
 * 修改生产待入库
 * @param data
 */
export const updateProductWare = (data: ProductWareForm) => {
  return request({
    url: '/system/productWare',
    method: 'put',
    data: data
  });
};

/**
 * 删除生产待入库
 * @param productSchemeId
 */
export const delProductWare = (productSchemeId: string | number | Array<string | number>) => {
  return request({
    url: '/system/productWare/' + productSchemeId,
    method: 'delete'
  });
};
