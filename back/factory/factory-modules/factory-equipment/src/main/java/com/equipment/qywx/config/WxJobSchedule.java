package com.equipment.qywx.config;

import com.equipment.common.core.utils.StringUtils;
import com.equipment.qywx.domain.QywxInnerDepartment;
import com.equipment.qywx.domain.QywxInnerUser;
import com.equipment.qywx.service.QywxInnerMiniService;
import com.equipment.system.domain.bo.SysDeptBo;
import com.equipment.system.domain.bo.SysUserBo;
import com.equipment.system.domain.vo.SysDeptVo;
import com.equipment.system.domain.vo.SysUserVo;
import com.equipment.system.service.ISysDeptService;
import com.equipment.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class WxJobSchedule {

    @Autowired
    private ISysDeptService sysDeptService;
    @Autowired
    private ISysUserService sysUserService;


    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional(rollbackFor = Exception.class)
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
            boolean flag;
            /*
            3.1新增部门
            */
            SysDeptBo sysDeptBo = new SysDeptBo();
            sysDeptBo.setDeptName(department.getName());
            sysDeptBo.setParentId(100L);
            sysDeptBo.setSort(department.getOrder());
            sysDeptBo.setOrderNum(department.getOrder());
            sysDeptBo.setQwDeptId(Long.valueOf(department.getId()));
            sysDeptBo.setDeptCategory(department.getNameEn());
            sysDeptBo.setStatus("0");
            SysDeptVo sysDeptVo = sysDeptService.selectByQwDeptId(Long.valueOf(department.getId()));
            if (sysDeptVo == null) {
                flag = sysDeptService.insertDept(sysDeptBo) > 0;
            } else {
                sysDeptBo.setDeptId(sysDeptVo.getDeptId());
                flag = sysDeptService.updateDept(sysDeptBo) > 0;
            }
            /*
            3.2获取用户列表
             */
            if (flag) {
                List<QywxInnerUser> userList = qywxInnerMiniService.getUserList(accessToken, String.valueOf(sysDeptBo.getQwDeptId()));
                if (userList == null)
                    throw new RuntimeException("获取用户列表失败");
                for (QywxInnerUser user : userList) {
                    /*
                    3.3循环用户列表根据用户列表获取用户详情
                    */
                    SysUserBo sysUserBo = new SysUserBo();
                    sysUserBo.setDeptId(sysDeptBo.getDeptId());
                    sysUserBo.setNickName(user.getName());
                    sysUserBo.setUserName(user.getUserId());
                    /*
                    3.3.根据用户id换取openid
                     */
                    QywxInnerUser userDetail = qywxInnerMiniService.getUserDetail(accessToken, user.getUserId());
                    if (userDetail == null) {
                        throw new RuntimeException("获取用户详情失败");
                    }
                    sysUserBo.setPhonenumber(StringUtils.isNotEmpty(userDetail.getMobile()) ? userDetail.getMobile() : null);
                    sysUserBo.setEmail(StringUtils.isNotEmpty(userDetail.getEmail()) ? userDetail.getEmail() : null);
                    String userOpenId = qywxInnerMiniService.getUserOpenId(accessToken, user.getUserId());
                    sysUserBo.setOpenUserid(userOpenId);
                    //默认密码为123456
                    sysUserBo.setPassword("$2a$10$pxdXy2PwZ9qiYOuumghBJeHbE8qxoQFmJGO15Ygpdr38FwsL2Q/.a");
                    SysUserVo sysUserVo = sysUserService.selectByOpenUserid(userOpenId);
                    if (sysUserVo == null) {
                        sysUserService.insertUser(sysUserBo);
                    } else {
                        if (!sysUserVo.getUserName().equals(user.getUserId())) {
                            sysUserBo.setUserId(sysUserVo.getUserId());
                            sysUserService.updateUserInfo(sysUserBo);
                        }
                    }
                }
            }
        }
    }
}
