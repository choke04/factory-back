import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ProductSchemeVO, ProductSchemeForm, ProductSchemeQuery } from '@/api/system/productScheme/types';

/**
 * 查询产品生产流程列表
 * @param query
 * @returns {*}
 */

export const listProductScheme = (query?: ProductSchemeQuery): AxiosPromise<ProductSchemeVO[]> => {
  return request({
    url: '/system/productScheme/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询产品生产流程详细
 * @param schemeId
 */
export const getProductScheme = (schemeId: string | number): AxiosPromise<ProductSchemeVO> => {
  return request({
    url: '/system/productScheme/' + schemeId,
    method: 'get'
  });
};

/**
 * 新增产品生产流程
 * @param data
 */
export const addProductScheme = (data: ProductSchemeForm) => {
  return request({
    url: '/system/productScheme',
    method: 'post',
    data: data
  });
};

/**
 * 修改产品生产流程
 * @param data
 */
export const updateProductScheme = (data: ProductSchemeForm) => {
  return request({
    url: '/system/productScheme',
    method: 'put',
    data: data
  });
};

/**
 * 删除产品生产流程
 * @param schemeId
 */
export const delProductScheme = (schemeId: string | number | Array<string | number>) => {
  return request({
    url: '/system/productScheme/' + schemeId,
    method: 'delete'
  });
};
