import request from "@/utils/request";

/**
 * 查询俊凯-订单列表
 * @param query
 * @returns {*}
 */
export function getMyOrderList(current) {
    return request({
        url: '/system/order/myOrder',
        method: 'get',
        params: {
            pageSize: 10,
            pageNum: current + 1
        }
    });
};

/**
 * 查询俊凯-订单列表
 * @param query
 * @returns {*}
 */
export function getMySchemeList(current,orderId) {
    return request({
        url: '/system/historyOrderInfo/myScheme',
        method: 'get',
        params: {
            orderId: orderId,
            pageSize: 10,
            pageNum: current + 1
        }
    });
};
//
// /**
//  * 查询俊凯-订单详细
//  * @param orderId
//  */
// export const getmyOrder = (orderId: string | number): AxiosPromise<OrderVO> => {
//   return request({
//     url: '/system/order/' + orderId,
//     method: 'get'
//   });
// };
