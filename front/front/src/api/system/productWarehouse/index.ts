import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { ProductWarehouseVO, ProductWarehouseForm, ProductWarehouseQuery } from '@/api/system/productWarehouse/types';

/**
 * 查询产品仓库列表
 * @param query
 * @returns {*}
 */

export const listProductWarehouse = (query?: ProductWarehouseQuery): AxiosPromise<ProductWarehouseVO[]> => {
  return request({
    url: '/system/productWarehouse/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询产品仓库详细
 * @param productId
 */
export const getProductWarehouse = (productId: string | number): AxiosPromise<ProductWarehouseVO> => {
  return request({
    url: '/system/productWarehouse/' + productId,
    method: 'get'
  });
};

/**
 * 新增产品仓库
 * @param data
 */
export const addProductWarehouse = (data: ProductWarehouseForm) => {
  return request({
    url: '/system/productWarehouse',
    method: 'post',
    data: data
  });
};

/**
 * 修改产品仓库
 * @param data
 */
export const updateProductWarehouse = (data: ProductWarehouseForm) => {
  return request({
    url: '/system/productWarehouse',
    method: 'put',
    data: data
  });
};

/**
 * 删除产品仓库
 * @param productId
 */
export const delProductWarehouse = (productId: string | number | Array<string | number>) => {
  return request({
    url: '/system/productWarehouse/' + productId,
    method: 'delete'
  });
};
