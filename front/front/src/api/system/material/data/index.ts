import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { MaterialDataForm, MaterialDataQuery, MaterialDataVO } from './types';
// 根据物料类型查询物料数据信息
export function getMaterials(materialType: string): AxiosPromise<MaterialDataVO[]> {
  return request({
    url: '/system/material/data/type/' + materialType,
    method: 'get'
  });
}

// 查询物料数据列表
export function listData(query: MaterialDataQuery): AxiosPromise<MaterialDataVO[]> {
  return request({
    url: '/system/material/data/list',
    method: 'get',
    params: query
  });
}

// 查询物料数据详细
export function getData(materialCode: string | number): AxiosPromise<MaterialDataVO> {
  return request({
    url: '/system/material/data/' + materialCode,
    method: 'get'
  });
}

// 新增物料数据
export function addData(data: MaterialDataForm) {
  return request({
    url: '/system/material/data',
    method: 'post',
    data: data
  });
}

// 修改物料数据
export function updateData(data: MaterialDataForm) {
  return request({
    url: '/system/material/data',
    method: 'put',
    data: data
  });
}

// 删除物料数据
export function delData(materialCode: string | number | Array<string | number>) {
  return request({
    url: '/system/material/data/' + materialCode,
    method: 'delete'
  });
}
