package com.equipment.web.controller;

import cn.hutool.json.JSONObject;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.core.utils.qyapi.QyWeixinUtil;
import com.equipment.common.web.core.BaseController;
import com.equipment.web.service.SysLoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 学校信息
 *
 * @author xxx
 * @date 2024-08-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/backstage/api")
public class ApiController extends BaseController {

    private final SysLoginService loginService;

    /**
     * 获取应用签名
     */
    @GetMapping("/getSignature")
    public R getSignature(@RequestParam(value = "url", required = false) String url) {
        return R.ok(QyWeixinUtil.signature(url));
    }
    /**
     * 获取企业签名
     */
    @GetMapping("/getJsapiSignature")
    public R getJsapiSignature(@RequestParam(value = "url", required = false) String url) {
        return R.ok(QyWeixinUtil.getJsapiSignature(url));
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/getuserinfo")
    public R getuserinfo(@RequestParam(value = "code", required = false) String code) {
        if(StringUtils.isEmpty(code)){
            return R.ok();
        }
        JSONObject resJson = QyWeixinUtil.getuserinfo(code);
        if(resJson.getInt("errcode") == 0){
            Map<String,String> map = new HashMap<>();
            map.put("userid",resJson.getStr("userid"));
            // 生成令牌
            String token = loginService.xcxLogin(resJson.getStr("userid"));
            map.put("token", token);
            return R.ok(map);
        }else {
            return  R.fail(resJson.getStr("errmsg"));
        }
    }
}
