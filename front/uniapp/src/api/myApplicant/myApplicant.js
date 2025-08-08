import request from "@/utils/request";
/**
 * 查询我发起的所有任务
 */
export function listMyApplicantInfo(query) {
	return request({
		url: '/system/agentInfo/myDocument',
		method: 'get',
		params: {
			pageSize: 10,
			pageNum: query
		}
	});
}
/**
 * 查询我的代办所有任务
 */
export function listMyAuditInfo(query) {
	return request({
		url: '/system/agentInfo/myAudit',
		method: 'get',
		params: query
	});
}
/**
 * 查询我发起的任务详情
 */
export function getMyApplicantInfo(applicantId) {
	return request({
		url: '/system/agentInfo/'+applicantId,
		method: 'get',
	});
}
