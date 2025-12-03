package com.equipment.qywx.config;

import cn.dev33.satoken.secure.BCrypt;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.qywx.domain.QywxInnerDepartment;
import com.equipment.qywx.domain.QywxInnerUser;
import com.equipment.qywx.service.QywxInnerMiniService;
import com.equipment.system.domain.SysUser;
import com.equipment.system.domain.bo.SysDeptBo;
import com.equipment.system.domain.bo.SysUserBo;
import com.equipment.system.domain.vo.SysDeptVo;
import com.equipment.system.domain.vo.SysUserVo;
import com.equipment.system.service.ISysDeptService;
import com.equipment.system.service.ISysRoleService;
import com.equipment.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class WxJobSchedule {

    @Autowired
    private ISysDeptService sysDeptService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysRoleService sysRoleService;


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
            boolean isHighestDept = false;
            /*
            3.0根据parentid查询当前部门的父部门是否存在
             */
            SysDeptVo sysParentDeptVo = sysDeptService.selectByQwDeptId(Long.valueOf(department.getParentid()));
            /*
                3.1新增部门
                */
            SysDeptBo sysDeptBo = new SysDeptBo();
            sysDeptBo.setDeptName(department.getName());
            if (sysParentDeptVo == null || sysParentDeptVo.getParentId().equals(100L)) {
                sysDeptBo.setParentId(100L);
                isHighestDept = true;
            } else {
                sysDeptBo.setParentId(sysParentDeptVo.getDeptId());
            }
            sysDeptBo.setSort(department.getOrder());
            sysDeptBo.setOrderNum(department.getOrder());
            sysDeptBo.setQwDeptId(Long.valueOf(department.getId()));
            sysDeptBo.setDeptCategory(department.getNameEn());
            sysDeptBo.setPhone("15888888888");
            sysDeptBo.setEmail("xxx@qq.com");
            sysDeptBo.setCreateBy(1L);
            sysDeptBo.setUpdateBy(1L);
            sysDeptBo.setCreateDept(103L);
            sysDeptBo.setStatus("0");
            SysDeptVo sysDeptVo = sysDeptService.selectByQwDeptId(Long.valueOf(department.getId()));
            if (sysDeptVo == null) {
                flag = sysDeptService.insertDept(sysDeptBo) > 0;
            } else {
                flag = true;
                if (!sysDeptVo.getDeptName().equals(department.getName())) {
                    sysDeptBo.setDeptId(sysDeptVo.getDeptId());
                    flag = sysDeptService.updateDept(sysDeptBo) > 0;
                }
            }
            /*
            3.2获取用户列表
             */
            if (flag) {
                List<QywxInnerUser> userList = qywxInnerMiniService.getUserList(accessToken, String.valueOf(sysDeptBo.getQwDeptId()));
                if (userList == null)
                    throw new RuntimeException("获取用户列表失败");
                for (QywxInnerUser user : userList) {
                    extracted(user, sysDeptBo, qywxInnerMiniService, accessToken, isHighestDept);
                }
            }
        }
    }

    public void extracted(QywxInnerUser user, SysDeptBo sysDeptBo, QywxInnerMiniService qywxInnerMiniService, String accessToken, boolean isHighestDept) {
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
        /**
         * 判断当前员工在当前部门内是否为领导
         */
        sysUserBo.setRoleId(1L);
        if (Arrays.stream(userDetail.getIs_leader_in_dept()).toList().get(0).equals("1")) {
            if (isHighestDept) {
                //最高部门领导，设为系统管理员
                sysUserBo.setRoleIds(new Long[]{1926647971825917953L,4L});
            } else {
                //非最高部门领导，设为部门管理员
                sysUserBo.setRoleIds(new Long[]{3L,4L});
            }
        } else {
            //普通员工
            sysUserBo.setRoleIds(new Long[]{4L});
        }
        sysUserBo.setPhonenumber(StringUtils.isNotEmpty(userDetail.getMobile()) ? userDetail.getMobile() : null);
        sysUserBo.setEmail(StringUtils.isNotEmpty(userDetail.getEmail()) ? userDetail.getEmail() : null);
        String userOpenId = qywxInnerMiniService.getUserOpenId(accessToken, user.getUserId());
        sysUserBo.setOpenUserid(userOpenId);
        //默认密码为username@2025
        sysUserBo.setPassword(BCrypt.hashpw(user.getUserId() + "@2025"));
        SysUserVo sysUserVo = sysUserService.selectByOpenUserid(userOpenId);
        if (sysUserVo == null) {
            sysUserService.insertUserNoPermission(sysUserBo);
        }else if (StringUtils.isNull(sysUserVo.getUserName())) {
            sysUserService.insertUserNoPermission(sysUserBo);
        } else {
            //根据用户信息查询角色信息
            List<Long> roleIds = sysRoleService.selectRoleListByUserId(sysUserVo.getUserId());
            if (!sysUserVo.getUserName().equals(user.getUserId())||!roleIds.equals(Arrays.stream(sysUserBo.getRoleIds()).toList())) {
                sysUserBo.setUserId(sysUserVo.getUserId());
                boolean b = sysUserService.updateUserInfo(sysUserBo) > 0;
                if (b) {
                    // 新增用户岗位关联
                    sysUserService.insertUserPost(sysUserBo, true);
                    // 新增用户与角色管理
                    sysUserService.insertUserRoleNoPermission(sysUserBo, true);
                }

            }
        }
    }
}
