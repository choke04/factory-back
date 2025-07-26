package com.equipment.web.service.impl;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Opt;
import cn.hutool.core.util.ObjectUtil;
import com.equipment.common.core.constant.SystemConstants;
import com.equipment.common.core.domain.dto.PostDTO;
import com.equipment.common.core.domain.dto.RoleDTO;
import com.equipment.common.core.domain.model.WorkLoginBody;
import com.equipment.common.core.domain.model.WorkLoginUser;
import com.equipment.common.core.exception.ServiceException;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.core.utils.ValidatorUtils;
import com.equipment.common.satoken.utils.LoginHelper;
import com.equipment.qywx.config.QYWXParams;
import com.equipment.qywx.service.QywxInnerH5Service;
import com.equipment.system.domain.vo.*;
import com.equipment.system.service.*;
import com.equipment.web.domain.vo.LoginVo;
import com.equipment.web.service.IAuthStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 小程序认证策略
 *
 * @author xzl
 */
@Slf4j
@Service("work" + IAuthStrategy.BASE_NAME)
@RequiredArgsConstructor
public class WorkAuthStrategy implements IAuthStrategy {

    @Autowired
    private QywxInnerH5Service qywxInnerH5Service;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private final ISysPermissionService permissionService;
    @Autowired
    private final ISysRoleService roleService;
    @Autowired
    private final ISysDeptService deptService;
    @Autowired
    private final ISysPostService postService;
    @Override
    public LoginVo login(String code, SysClientVo client) {
        log.error("企业微信登录进入");
        WorkLoginBody loginBody = new WorkLoginBody();
        loginBody.setCode(code);
        loginBody.setCorpId(QYWXParams.CORP_ID.getKey());
        ValidatorUtils.validate(loginBody);

        String corpId = QYWXParams.CORP_ID.getKey();

        /* ---------- 1. 用 code 换 userid ---------- */
        // ① 根据 corpId 查出你的企业微信配置（secret、agentId）
        //通过corpId（企业ID）、企微回传code获取用户详情信息
        Map result = qywxInnerH5Service.getOauthUser(corpId, code);

        String userName = (String) result.get("userid");
        log.error("企业微信登录userName:{}",userName);
        if (StringUtils.isBlank(userName)) {
            // 如果返回 OpenId 说明是非企业成员，可按业务需求拒绝或走游客逻辑
            throw new ServiceException("非企业成员，无法登录");
        }

        /* ---------- 2. 加载本地用户 ---------- */
        SysUserVo user = loadUserByWorkUserId(userName);
        if (user == null) {
            // 第一次登录可自动建档
            throw new ServiceException("用户不存在,请等待管理员建档");
        }

        /* ---------- 3. 组装 loginUser 并登录 Sa-Token ---------- */
        WorkLoginUser loginUser = new WorkLoginUser();
        loginUser.setTenantId(user.getTenantId());
        loginUser.setUserId(user.getUserId());
        loginUser.setUsername(user.getUserName());
        loginUser.setNickname(user.getNickName());
        loginUser.setUserType(user.getUserType());
        loginUser.setClientKey(client.getClientKey());
        loginUser.setDeviceType(client.getDeviceType());
        loginUser.setMenuPermission(permissionService.getMenuPermission(user.getUserId()));
        loginUser.setRolePermission(permissionService.getRolePermission(user.getUserId()));
        if (ObjectUtil.isNotNull(user.getDeptId())) {
            Opt<SysDeptVo> deptOpt = Opt.of(user.getDeptId()).map(deptService::selectDeptById);
            loginUser.setDeptName(deptOpt.map(SysDeptVo::getDeptName).orElse(StringUtils.EMPTY));
            loginUser.setDeptCategory(deptOpt.map(SysDeptVo::getDeptCategory).orElse(StringUtils.EMPTY));
        }
        List<SysRoleVo> roles = roleService.selectRolesByUserId(user.getUserId());
        List<SysPostVo> posts = postService.selectPostsByUserId(user.getUserId());
        loginUser.setRoles(BeanUtil.copyToList(roles, RoleDTO.class));
        loginUser.setPosts(BeanUtil.copyToList(posts, PostDTO.class));
        SaLoginModel model = new SaLoginModel();
        model.setDevice(client.getDeviceType());
        model.setTimeout(client.getTimeout());
        model.setActiveTimeout(client.getActiveTimeout());
        model.setExtra(LoginHelper.CLIENT_KEY, client.getClientId());
        LoginHelper.login(loginUser, model);

        /* ---------- 4. 返回结果 ---------- */
        LoginVo loginVo = new LoginVo();
        loginVo.setAccessToken(StpUtil.getTokenValue());
        loginVo.setExpireIn(StpUtil.getTokenTimeout());
        loginVo.setClientId(client.getClientId());
        return loginVo;
    }

    private SysUserVo loadUserByWorkUserId(String userName) {
        // 使用 openid 查询绑定用户 如未绑定用户 则根据业务自行处理 例如 创建默认用户
        SysUserVo user = sysUserService.selectUserByUserName(userName);
        if (ObjectUtil.isNull(user)) {
            log.info("登录用户：{} 不存在.", userName);
            // todo 用户不存在 业务逻辑自行实现
        } else if (SystemConstants.DISABLE.equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用.", userName);
            // todo 用户已被停用 业务逻辑自行实现
        }
        return user;
    }

}
