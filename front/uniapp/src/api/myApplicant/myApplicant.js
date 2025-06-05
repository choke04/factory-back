import request from "@/utils/request";
/**
 * 查询我发起的所有任务
 */
export function listMyAgentInfo(query) {
	return request({
		url: '/system/agentInfo/myDocument',
		method: 'get',
		params: query
	});
}