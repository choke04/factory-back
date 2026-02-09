import request from "@/utils/request";

/**
 * 查询俊凯-订单列表
 * @param query
 * @returns {*}
 */
export function getMyOrderList(current,encode) {
    return request({
        url: '/system/order/myOrder',
        method: 'get',
        params: {
            pageSize: 10,
            pageNum: current,
            encode: encode || undefined // 如果为空则不传，后端不会接收到该字段
        }
    });
};

/**
 * 查询俊凯-订单列表
 * @param query
 * @returns {*}
 */
export function getMySchemeList(current, orderId) {
    return request({
        url: '/system/historyOrderInfo/myScheme',
        method: 'get',
        params: {
            orderId: orderId,
            pageSize: 10,
            pageNum: current
        }
    });
};
