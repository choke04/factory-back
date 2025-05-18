import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { WarehouseVO, WarehouseForm, WarehouseQuery } from '@/api/system/warehouse/types';

/**
 * 查询材料仓库列表
 * @param query
 * @returns {*}
 */

export const listWarehouse = (query?: WarehouseQuery): AxiosPromise<WarehouseVO[]> => {
  return request({
    url: '/system/warehouse/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询材料仓库详细
 * @param materialId
 */
export const getWarehouse = (materialId: string | number): AxiosPromise<WarehouseVO> => {
  return request({
    url: '/system/warehouse/' + materialId,
    method: 'get'
  });
};

/**
 * 新增材料仓库
 * @param data
 */
export const addWarehouse = (data: WarehouseForm) => {
  return request({
    url: '/system/warehouse',
    method: 'post',
    data: data
  });
};

/**
 * 修改材料仓库
 * @param data
 */
export const updateWarehouse = (data: WarehouseForm) => {
  return request({
    url: '/system/warehouse',
    method: 'put',
    data: data
  });
};

/**
 * 删除材料仓库
 * @param materialId
 */
export const delWarehouse = (materialId: string | number | Array<string | number>) => {
  return request({
    url: '/system/warehouse/' + materialId,
    method: 'delete'
  });
};
