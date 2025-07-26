import request from "@/utils/request";


//
export function oauthUrl(query) {
    return request({
        url: '/h5/oauthUrl',
        method: 'get',
        params: query
    })
}

export function oauthUser(query) {
    return request({
        url: '/h5/oauthUser',
        method: 'get',
        headers: {
            isToken: false,
            isEncrypt: true
        },
        params: query
    })
}
