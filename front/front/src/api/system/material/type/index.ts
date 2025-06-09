import request from '@/utils/request';
import { MaterialTypeForm, MaterialTypeVO, MaterialTypeQuery } from './types';
import { AxiosPromise } from 'axios';

// 查询物料类型列表
export function listType(query: MaterialTypeQuery): AxiosPromise<MaterialTypeVO[]> {
  return request({
    url: '/system/material/type/list',
    method: 'get',
    params: query
  });
}

// 查询物料类型详细
export function getType(materialId: number | string): AxiosPromise<MaterialTypeVO> {
  return request({
    url: '/system/material/type/' + materialId,
    method: 'get'
  });
}

// 新增物料类型
export function addType(data: MaterialTypeForm) {
  return request({
    url: '/system/material/type',
    method: 'post',
    data: data
  });
}

// 修改物料类型
export function updateType(data: MaterialTypeForm) {
  return request({
    url: '/system/material/type',
    method: 'put',
    data: data
  });
}

// 删除物料类型
export function delType(materialId: string | number | Array<string | number>) {
  return request({
    url: '/system/material/type/' + materialId,
    method: 'delete'
  });
}

// 刷新物料缓存
export function refreshCache() {
  return request({
    url: '/system/material/type/refreshCache',
    method: 'delete'
  });
}

// 获取物料选择框列表
export function optionselect(): AxiosPromise<MaterialTypeVO[]> {
  return request({
    url: '/system/material/type/optionselect',
    method: 'get'
  });
}
