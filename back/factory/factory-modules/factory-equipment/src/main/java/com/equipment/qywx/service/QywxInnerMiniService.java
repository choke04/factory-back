package com.equipment.qywx.service;

import cn.dev33.satoken.stp.StpUtil;
import com.equipment.common.core.constant.CacheNames;
import com.equipment.common.core.constant.GlobalConstants;
import com.equipment.common.json.utils.JsonUtils;
import com.equipment.common.redis.utils.CacheUtils;
import com.equipment.common.redis.utils.RedisUtils;
import com.equipment.qywx.config.QywxInnerConfig;
import com.equipment.qywx.domain.QywxInnerDepartment;
import com.equipment.qywx.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class QywxInnerMiniService {

    private static final Logger logger = LoggerFactory.getLogger(QywxInnerMiniService.class);

    private static String AGENT_SECRET  = "NqgSZXI33Kspvk42LUlOnTOj8Lykl_qka_BhHz8JnpY";
    private static String CORP_ID  = "ww0fff57725799f64a";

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
        String accessTokenUrl = String.format(QywxInnerConfig.MINI_ACCESS_TOKEN_URL, corpId, AGENT_SECRET);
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
//        String accessTokenUrl = String.format(QywxInnerConfig.MINI_ACCESS_TOKEN_URL, "ww0fff57725799f64a", "NqgSZXI33Kspvk42LUlOnTOj8Lykl_qka_BhHz8JnpY");
//        System.out.println(accessTokenUrl);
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

    //获取部门列表
    public List<QywxInnerDepartment> getDepartmentList(String accessToken, String deptId) {
        String url = String.format(QywxInnerConfig.DEPARTMENT_LIST_URL, accessToken, deptId);
        Map response = RestUtils.get(url);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            List<QywxInnerDepartment> departmentIdList = JsonUtils.parseArray(response.get("department_id").toString(), QywxInnerDepartment.class);
            return departmentIdList;
        }
    }

    //获取部门列表
    public List<QywxInnerDepartment> getDepartmentWithNameList(String accessToken, String deptId) {
        String url = String.format(QywxInnerConfig.DEPARTMENT_LIST_NAME_URL, accessToken, deptId);
        Map response = RestUtils.get(url);
        if (response.containsKey("errcode") && (Integer) response.get("errcode") != 0) {
            logger.error(response.toString());
            return null;
        }else {
            List<QywxInnerDepartment> departmentIdList = JsonUtils.parseArray(response.get("department_id").toString(), QywxInnerDepartment.class);
            return departmentIdList;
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
}

