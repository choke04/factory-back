import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import {AgentInfoVO, AgentInfoForm, AgentInfoQuery, AgentForm, AgentVO} from '@/api/system/agentInfo/types';
import {MyAgentInfoVO} from "@/api/system/agentInfo/myTypes";

/**
 * 查询生产审核数据列表
 * @param query
 * @returns {*}
 */

export const listAgentInfo = (query?: AgentInfoQuery): AxiosPromise<AgentInfoVO[]> => {
  return request({
    url: '/system/agentInfo/list',
    method: 'get',
    params: query
  });
};

/**
 * 查询我发起的所有任务
 */
export const listMyAgentInfo = (query?: AgentInfoQuery): AxiosPromise<MyAgentInfoVO[]> => {
  return request({
    url: '/system/agentInfo/myDocument',
    method: 'get',
    params: query
  });
}
/**
 * 查询我发起的所有任务
 */
export const listAllAgentInfo = (query?: AgentInfoQuery): AxiosPromise<MyAgentInfoVO[]> => {
  return request({
    url: '/system/agentInfo/allAudit',
    method: 'get',
    params: query
  });
}

/**
 * 查询我的待办所有任务
 */
export const listmyAuditInfo = (query?: AgentInfoQuery): AxiosPromise<MyAgentInfoVO[]> => {
  return request({
    url: '/system/agentInfo/myAudit',
    method: 'get',
    params: query
  });
}

/**
 * 查询生产审核数据详细
 * @param applicantId
 */
export const getAgentInfo = (applicantId: string | number): AxiosPromise<AgentInfoVO> => {
  return request({
    url: '/system/agentInfo/' + applicantId,
    method: 'get'
  });
};

/**
 * 新增生产审核数据
 * @param data
 */
export const addAgentInfo = (data: AgentInfoForm): AxiosPromise<AgentInfoVO> => {
  return request({
    url: '/system/agentInfo',
    method: 'post',
    data: data
  });
};

/**
 * 修改生产审核数据
 * @param data
 */
export const updateAgentInfo = (data: AgentInfoForm): AxiosPromise<AgentInfoVO>=> {
  return request({
    url: '/system/agentInfo',
    method: 'put',
    data: data
  });
};


/**
 * 审核
 * @param data
 */
export const updateAgent = (data: AgentForm): AxiosPromise<AgentVO>=> {
  return request({
    url: '/system/agentInfo',
    method: 'put',
    data: data
  });
};

/**
 * 删除生产审核数据
 * @param applicantId
 */
export const delAgentInfo = (applicantId: string | number | Array<string | number>) => {
  return request({
    url: '/system/agentInfo/' + applicantId,
    method: 'delete'
  });
};
