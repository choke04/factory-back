package com.equipment.qywx.config;

import com.equipment.qywx.domain.QywxInnerDepartment;
import com.equipment.qywx.service.QywxInnerMiniService;
import com.equipment.system.domain.bo.SysDeptBo;
import com.equipment.system.service.ISysDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class WxJobSchedule {

    @Autowired
    private ISysDeptService sysDeptService;

//    @Scheduled(cron = "0 0 * * * ?")
    public void job() {
        System.out.println("定时任务执行");
        /*
        1.根据corId获取accessToken
         */
        QywxInnerMiniService qywxInnerMiniService = new QywxInnerMiniService();
        String accessToken = qywxInnerMiniService.getAccessToken();
        /*
        2.根据accessToken获取部门列表
         */
        List<QywxInnerDepartment> departmentList = qywxInnerMiniService.getDepartmentWithNameList(accessToken, null);
        if (departmentList == null) {
            throw new RuntimeException("获取部门列表失败");
        }
        /*
        3.循环部门列表根据部门列表获取用户列表
         */
        for (QywxInnerDepartment department : departmentList) {
            /*
            3.1新增部门
            */
            SysDeptBo sysDeptBo = new SysDeptBo();
            sysDeptBo.setDeptName(department.getName());
            sysDeptBo.setParentId(100L);
            sysDeptBo.setOrder(department.getOrder());
            sysDeptBo.setQwDeptId(department.getId());
            sysDeptBo.setDeptCategory(department.getNameEn());
            sysDeptBo.setStatus("0");
            sysDeptService.insertDept(sysDeptBo);
            /*
            3.2获取用户列表
             */
            /*
            3.3循环用户列表根据用户列表获取用户详情
            */

            /*
            3.3.1根据用户详情获取用户手机号
            */

            /*
            3.3.2根据用户信息插入用户信息
            */
        }


    }
}
