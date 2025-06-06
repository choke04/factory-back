import request from '@/utils/request';
/**
 * 新增生产审核数据
 * @param data
 */
export function addAgentInfo(data) {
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
export function updateAgentInfo(data) {
  return request({
    url: '/system/agentInfo',
    method: 'put',
    data: data
  });
};

/**
 * 查询生产审核数据详细
 * @param applicantId
 */
export function getAgentInfo(applicantId) {
  return request({
    url: '/system/agentInfo/' + applicantId,
    method: 'get'
  });
};