package com.equipment.web.controller;


import com.equipment.common.core.domain.R;
import com.equipment.common.web.core.BaseController;
import com.equipment.qywx.config.QYWXParams;
import com.equipment.qywx.domain.vo.JsonData;
import com.equipment.qywx.service.QywxInnerH5Service;
import com.equipment.system.domain.vo.SysUserVo;
import com.equipment.system.service.ISysUserService;
import com.equipment.web.service.SysLoginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * H5统一管理入口
 *
 * @author gblfy
 * @date 2022-01-12
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/h5")
@Slf4j
public class H5Controller extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(H5Controller.class);

    @Autowired
    private QywxInnerH5Service qywxInnerH5Service;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private SysLoginService sysLoginService;

    /**
     * 组装企微回调前端url
     *
     * @param oauthCallback 回调url后缀
     * @return 企微回调前端url
     */
    @RequestMapping({"/oauthUrl"})
    public JsonData oauthUrl(@RequestParam("oauth_callback") String oauthCallback) {
        logger.info("accept oauthCallback->{}", oauthCallback);
        logger.info("accept oauthCallback->{}", QYWXParams.CORP_ID.getKey());

        Map resData = new HashMap();

        //url编码处理
        String oauthRedirectUrl = URLEncoder.encode(oauthCallback, StandardCharsets.UTF_8);

        //组装回调url
        String oauthUrl = qywxInnerH5Service.getOauthUrl(QYWXParams.CORP_ID.getKey(), oauthRedirectUrl);
        resData.put("oauth_url", oauthUrl);
        return JsonData.buildSuccess(resData);
    }

    /**
     * 通过corpId（企业ID）、企微回传code获取用户详情信息
     *
     * @param code   企微回传code
     * @return 用户详情信息
     */
    @RequestMapping("/oauthUser")
    public R oauthCallback(@RequestParam("code") String code) {
        String corpId = QYWXParams.CORP_ID.getKey();
        logger.info("accept corpId->{}", corpId);
        logger.info("accept code->{}", code);

        //通过corpId（企业ID）、企微回传code获取用户详情信息
        Map result = qywxInnerH5Service.getOauthUser(corpId, code);
        log.error("result:{}", result);
        // 3. 查询绑定用户
        String userName = (String) result.get("userid");
        log.error("userName:{}", userName);
        SysUserVo sysUserVo = sysUserService.selectUserByUserName(userName);
        if (sysUserVo == null) {
            return R.fail("用户未绑定企业微信账号");
        }else {
            sysLoginService.xcxLogin(String.valueOf(sysUserVo.getUserId()));
            return R.ok("登录成功");
        }
    }
}
