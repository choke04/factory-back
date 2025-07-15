package com.equipment.qywx.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.core.utils.http.HttpUtils;
import com.equipment.common.redis.utils.RedisUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.*;

import static cn.hutool.crypto.SecureUtil.sha1;


/**
 * 企业微信api
 *
 * @author xxx
 * @version 1.0
 * @date 2024/08/27 09:47
 */
public class QyWeixinUtil {
    private static final Logger logger = LoggerFactory.getLogger(QyWeixinUtil.class);

//    private static final String CORP_ID = "ww3ca0024763cfb3ca";
//    private static final String AGENT_SECRET = "O-6ngqsqXAAC_rzkZTp1wPhu4KMrMzDH_w4fhoSPhbg";

    public static final String AGENT_SECRET  = "h9snPbZR7LewWEJECaCjSZJCkBOtryqMPhemr_74dRg";
    public static final String CORP_ID  = "ww0842dadc70b3b29b";
    public static final String AGENT_ID  = "1000015";

    /**
     * 获取微信access_token
     *
     * @return
     */
    public static String getWxAccessToken() {
        String accessToken;
        accessToken = RedisUtils.getCacheObject("access_token");
        if (StringUtils.isNotEmpty(accessToken)) {
            return accessToken;
        }
        String result = HttpUtils.sendGet("https://qyapi.weixin.qq.com/cgi-bin/gettoken",
            "CORP_ID=" + CORP_ID + "&AGENT_SECRET=" + AGENT_SECRET);
        JSONObject resJson = JSONUtil.parseObj(result);
        logger.info("获取到access_token信息：" + resJson);
        accessToken = resJson.getStr("access_token");
        //过期时间2小时，缓存1.9小时
        RedisUtils.setCacheObject("access_token", accessToken, Duration.ofSeconds(6840));
        return accessToken;
    }

    /**
     * 根据code获取用户id
     *
     * @param code
     * @return
     */
    public static JSONObject getuserinfo(String code) {
        String accessToken;
        accessToken = RedisUtils.getCacheObject("access_token");
        if (StringUtils.isEmpty(accessToken)) {
            accessToken = getWxAccessToken();
        }
        String result = HttpUtils.sendGet("https://qyapi.weixin.qq.com/cgi-bin/auth/getuserinfo?access_token=" + accessToken + "&code=" + code, null);
        JSONObject resJson = JSONUtil.parseObj(result);
        return resJson;
    }

    /*
     * 获取应用的jsapi_ticket
     * */
    public static String get() {
        String jsapi_ticket = RedisUtils.getCacheObject("jsapi_ticket");
        if (StringUtils.isEmpty(jsapi_ticket)) {
            jsapi_ticket = create_get();
        }
        return jsapi_ticket;
    }

    /*
     * 获取企业的jsapi_ticket
     * */
    public static String get_jsapi_ticket() {
        String jsapi_ticket = RedisUtils.getCacheObject("jsapi_ticket2");
        if (StringUtils.isEmpty(jsapi_ticket)) {
            jsapi_ticket = create_get_jsapi_ticket();
        }
        return jsapi_ticket;
    }

    /**
     * 获取应用的jsapi_ticket
     *
     * @return
     */
    public static String create_get() {
        String accessToken = RedisUtils.getCacheObject("access_token");
        if (StringUtils.isEmpty(accessToken)) {
            accessToken = getWxAccessToken();
        }
        String result = HttpUtils.sendGet("https://qyapi.weixin.qq.com/cgi-bin/ticket/get?access_token=" + accessToken + "&type=agent_config", null);
        JSONObject resJson = JSONUtil.parseObj(result);
        if (resJson.getInt("errcode") == 0) {
            //过期时间2小时，缓存1.9小时
            String jsapi_ticket = resJson.getStr("ticket");
            RedisUtils.setCacheObject("jsapi_ticket", jsapi_ticket, Duration.ofSeconds(6840));
            return jsapi_ticket;
        } else {
            return resJson.getStr("errmsg");
        }
    }

    /**
     * 获取企业的jsapi_ticket
     *
     * @return
     */
    public static String create_get_jsapi_ticket() {
        String accessToken = RedisUtils.getCacheObject("access_token");
        if (StringUtils.isEmpty(accessToken)) {
            accessToken = getWxAccessToken();
        }
        String result = HttpUtils.sendGet("https://qyapi.weixin.qq.com/cgi-bin/get_jsapi_ticket?access_token=" + accessToken, null);
        JSONObject resJson = JSONUtil.parseObj(result);
        if (resJson.getInt("errcode") == 0) {
            //过期时间2小时，缓存1.9小时
            String jsapi_ticket = resJson.getStr("ticket");
            RedisUtils.setCacheObject("jsapi_ticket2", jsapi_ticket, Duration.ofSeconds(6840));
            return jsapi_ticket;
        } else {
            return resJson.getStr("errmsg");
        }
    }


    /*
     * JS-SDK权限签名算法
     * */
    public static Map signature(String url) {
        Map map = new HashMap();
        String jsapi_ticket = get();
        String nonceStr = usingMath(10);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String string1 = "jsapi_ticket=" + jsapi_ticket + "&noncestr=" + nonceStr + "&timestamp=" + timestamp + "&url=" + url;
        String signature = sha1(string1);
        map.put("noncestr", nonceStr);
        map.put("timestamp", timestamp);
        map.put("signature", signature);
        map.put("jsapi_ticket", jsapi_ticket);
        map.put("url", url);
        System.out.println(map.toString());
        return map;
    }

    public static Map getJsapiSignature(String url) {
        Map map = new HashMap();
        String jsapi_ticket = get_jsapi_ticket();
        String nonceStr = usingMath(10);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String string1 = "jsapi_ticket=" + jsapi_ticket + "&noncestr=" + nonceStr + "&timestamp=" + timestamp + "&url=" + url;
        String signature = sha1(string1);
        map.put("noncestr", nonceStr);
        map.put("timestamp", timestamp);
        map.put("signature", signature);
        map.put("jsapi_ticket", jsapi_ticket);
        map.put("url", url);
        System.out.println(map.toString());
        return map;
    }

    /**
     * 生成指定长度的随机字符串
     */
    public static String usingMath(int length) {
        String alphabetsInUpperCase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String alphabetsInLowerCase = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        // create a super set of all characters
        String allCharacters = alphabetsInLowerCase + alphabetsInUpperCase + numbers;
        // initialize a string to hold result
        StringBuffer randomString = new StringBuffer();
        // loop for 10 times
        for (int i = 0; i < length; i++) {
            // generate a random number between 0 and length of all characters
            int randomIndex = (int) (Math.random() * allCharacters.length());
            // retrieve character at index and add it to result
            randomString.append(allCharacters.charAt(randomIndex));
        }
        return randomString.toString();
    }
}
