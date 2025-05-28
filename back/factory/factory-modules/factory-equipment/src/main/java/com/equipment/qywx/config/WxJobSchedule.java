package com.equipment.qywx.config;

import com.equipment.qywx.service.QywxInnerMiniService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WxJobSchedule {
    @Scheduled(cron = "0 0 0 * * ?")
    public void job() {
        System.out.println("定时任务执行");
        /*
        1.根据corId获取accessToken
         */
        QywxInnerMiniService qywxInnerMiniService = new QywxInnerMiniService();
        String accessToken = qywxInnerMiniService.getAccessToken("ww0fff57725799f64a");
        System.out.println(accessToken);
        /*
        2.根据accessToken获取部门列表
         */

        /*
        3.循环部门列表根据部门列表获取用户列表
         */
        /*
        3.1新增部门
         */

        /*
        3.2循环用户列表根据用户列表获取用户详情
         */

        /*
        3.2.1根据用户详情获取用户手机号
         */

        /*
        3.2.2根据用户信息插入用户信息
         */

    }
}
