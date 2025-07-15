package com.equipment.qywx.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.equipment.common.core.constant.CacheNames;
import com.equipment.common.json.utils.JsonUtils;
import com.equipment.common.redis.utils.RedisUtils;
import com.equipment.qywx.config.QywxInnerConfig;
import com.equipment.qywx.domain.QywxInnerDepartment;
import com.equipment.qywx.domain.QywxInnerUser;
import com.equipment.qywx.utils.RestUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static com.equipment.qywx.utils.QyWeixinUtil.*;

@Service
@Slf4j
public class QywxInnerMiniService {

    private static final Logger logger = LoggerFactory.getLogger(QywxInnerMiniService.class);



    public Map getOauthUser(String corpId, String code) {
        // 1.通过corpId获取AccessToken
        String accessToken = getAccessToken(corpId);

        String getOauthUrl = String.format(QywxInnerConfig.MINI_OAUTH_USER_URL, accessToken, code);
        Map response = RestUtils.get(getOauthUrl);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return response;
        }
        System.out.println("response->" + response);

        //  目前已经获取到userid了
        // return response;
        //根据用户UserId->获取通讯录用户详情get
        String userId = (String) response.get("userid");
        String url = String.format(QywxInnerConfig.USER_DETAIL_URL, accessToken, userId);
        Map detaiResponse = RestUtils.get(url);

        //获取错误日志
        if (detaiResponse.containsKey("errcode") && (Integer) detaiResponse.get("errcode") != 0) {
            logger.error(detaiResponse.toString());
        }
        return detaiResponse;
    }

    /**
     * 通过corpId获取AccessToken
     * 放入缓存
     * @param corpId 企业ID
     * @return
     */
    public String getAccessToken(String corpId) {
        String result = "";
        //先查询是否有token
        String json = RedisUtils.getCacheObject(CacheNames.QYWX_TOKEN);
        if(json!=null){
            result = json;
            return result;
        }
        String accessTokenUrl = String.format(QywxInnerConfig.MINI_ACCESS_TOKEN_URL, corpId, CORP_ID);
        Map response = RestUtils.get(accessTokenUrl);

        //获取错误日志
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
        } else {
            result = (String) response.get("access_token");
            Long expires_in  = (long) response.get("expires_in");
            //将token放入缓存
            RedisUtils.setCacheObject(CacheNames.QYWX_TOKEN, result,Duration.ofSeconds(expires_in));
        }
        return result;
    }

    public String getAccessToken() {
        String result = "";
        //先查询是否有token
        String json = RedisUtils.getCacheObject(CacheNames.QYWX_TOKEN);
        if(json!=null){
            result = json;
            return result;
        }
        String accessTokenUrl = String.format(QywxInnerConfig.MINI_ACCESS_TOKEN_URL, CORP_ID, AGENT_SECRET);
        Map response = RestUtils.get(accessTokenUrl);

        //获取错误日志
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
        } else {
//            System.out.println(response);
            result = (String) response.get("access_token");
            Integer expires_in  = (Integer) response.get("expires_in");
            //将token放入缓存
            RedisUtils.setCacheObject(CacheNames.QYWX_TOKEN, result,Duration.ofSeconds(expires_in.longValue()));
        }
        return result;
    }


    //获取用户列表
    public List<QywxInnerUser> getUserList(String accessToken, String deptId) {
        String url = String.format(QywxInnerConfig.USER_LIST_URL, accessToken, deptId);
        JSONObject response = RestUtils.get(url);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            JSONArray userArray = response.getJSONArray("userlist");
            return userArray.toJavaList(QywxInnerUser.class);
        }
    }
    //获取用户详情
    public QywxInnerUser getUserDetail(String accessToken, String userId) {
        String url = String.format(QywxInnerConfig.USER_DETAIL_URL, accessToken, userId);
        JSONObject response = RestUtils.get(url);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            return JsonUtils.parseObject(response.toString(), QywxInnerUser.class);
        }
    }
    //获取用户openid
    public String getUserOpenId(String accessToken, String userId) {
        String url = String.format(QywxInnerConfig.OPENID_DETAIL_URL, accessToken);
        JSONObject request = new JSONObject();
        request.put("userid", userId);
        JSONObject response = RestUtils.post(url, request);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            return (String) response.get("openid");
        }
    }

    //获取部门列表
    public List<QywxInnerDepartment> getDepartmentWithNameList(String accessToken, String deptId) {
        String url = String.format(QywxInnerConfig.DEPARTMENT_LIST_NAME_URL, accessToken, deptId);
        JSONObject response = RestUtils.get(url);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            // 2. 取出 department 数组
            JSONArray departmentArray = response.getJSONArray("department");
            return departmentArray.toJavaList(QywxInnerDepartment.class);
        }
    }

    //获取部门详情
    public QywxInnerDepartment getDepartmentDetail(String accessToken, String deptId) {
        String url = String.format(QywxInnerConfig.DEPARTMENT_DETAIL_URL, accessToken, deptId);
        Map response = RestUtils.get(url);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            QywxInnerDepartment department = JsonUtils.parseObject(response.get("department").toString(), QywxInnerDepartment.class);
            return department;
        }
    }

    /**
     * 发送消息
     */
    public void sendMsg(String accessToken, String userName, String content) {
        String url = String.format(QywxInnerConfig.SEND_MSG_URL, accessToken);
        JSONObject request = new JSONObject();
        request.put("touser", userName);
        request.put("msgtype", "text");
        request.put("agentid", AGENT_ID);
        JSONObject text = new JSONObject();
        text.put("content", content);
        request.put("text", text);
        request.put("safe", "1");
        request.put("enable_id_trans", "1");
        request.put("enable_duplicate_check", "1");
        RestUtils.post(url, request);
    }
}

