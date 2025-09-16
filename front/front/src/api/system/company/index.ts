import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { CompanyVO, CompanyForm, CompanyQuery } from '@/api/system/company/types';

/**
 * 查询成品采购公司列表
 * @param query
 * @returns {*}
 */

export const listCompany = (query?: CompanyQuery): AxiosPromise<CompanyVO[]> => {
  return request({
    url: '/system/company/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询成品采购公司详细
 * @param companyId
 */
export const getCompany = (companyId: string | number): AxiosPromise<CompanyVO> => {
  return request({
    url: '/system/company/' + companyId,
    method: 'get'
  });
};

/**
 * 新增成品采购公司
 * @param data
 */
export const addCompany = (data: CompanyForm) => {
  return request({
    url: '/system/company',
    method: 'post',
    data: data
  });
};

/**
 * 修改成品采购公司
 * @param data
 */
export const updateCompany = (data: CompanyForm) => {
  return request({
    url: '/system/company',
    method: 'put',
    data: data
  });
};

/**
 * 删除成品采购公司
 * @param companyId
 */
export const delCompany = (companyId: string | number | Array<string | number>) => {
  return request({
    url: '/system/company/' + companyId,
    method: 'delete'
  });
};
