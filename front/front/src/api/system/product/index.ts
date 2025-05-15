import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ProductVO, ProductForm, ProductQuery } from '@/api/system/product/types';

/**
 * 查询产品标识列表
 * @param query
 * @returns {*}
 */

export const listProduct = (query?: ProductQuery): AxiosPromise<ProductVO[]> => {
  return request({
    url: '/system/product/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询产品标识详细
 * @param productId
 */
export const getProduct = (productId: string | number): AxiosPromise<ProductVO> => {
  return request({
    url: '/system/product/' + productId,
    method: 'get'
  });
};

/**
 * 新增产品标识
 * @param data
 */
export const addProduct = (data: ProductForm) => {
  return request({
    url: '/system/product',
    method: 'post',
    data: data
  });
};

/**
 * 修改产品标识
 * @param data
 */
export const updateProduct = (data: ProductForm) => {
  return request({
    url: '/system/product',
    method: 'put',
    data: data
  });
};

/**
 * 删除产品标识
 * @param productId
 */
export const delProduct = (productId: string | number | Array<string | number>) => {
  return request({
    url: '/system/product/' + productId,
    method: 'delete'
  });
};
