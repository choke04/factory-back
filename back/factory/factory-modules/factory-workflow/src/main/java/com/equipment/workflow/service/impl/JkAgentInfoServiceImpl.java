package com.equipment.workflow.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.equipment.common.core.domain.event.ProcessCreateTaskEvent;
import com.equipment.common.core.domain.event.ProcessDeleteEvent;
import com.equipment.common.core.domain.event.ProcessEvent;
import com.equipment.common.core.enums.BusinessStatusEnum;
import com.equipment.common.core.service.WorkflowService;
import com.equipment.common.core.utils.DateUtils;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.equipment.common.satoken.utils.LoginHelper;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.config.Params;
import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.domain.JkOrder;
import com.equipment.domain.JkProductWarehouse;
import com.equipment.domain.bo.JkHistoryOrderInfoBo;
import com.equipment.domain.bo.JkMaterialDataBo;
import com.equipment.domain.bo.JkOrderBo;
import com.equipment.domain.bo.JkProductWarehouseBo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.domain.vo.JkMaterialDataVo;
import com.equipment.domain.vo.JkOrderVo;
import com.equipment.mapper.JkOrderMapper;
import com.equipment.mapper.JkProductWarehouseMapper;
import com.equipment.qywx.service.QywxInnerMiniService;
import com.equipment.service.IJkHistoryOrderInfoService;
import com.equipment.service.IJkMaterialDataService;
import com.equipment.service.IJkOrderService;
import com.equipment.system.domain.bo.SysUserBo;
import com.equipment.system.domain.vo.SysUserVo;
import com.equipment.system.service.ISysUserService;
import com.equipment.workflow.common.ConditionalOnEnable;
import com.equipment.workflow.common.enums.TaskStatusEnum;
import com.equipment.workflow.domain.bo.JkAgentBo;
import com.equipment.workflow.domain.bo.JkAgentInfoBo;
import com.equipment.workflow.domain.vo.*;
import com.equipment.workflow.mapper.FlwCategoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import com.equipment.workflow.domain.JkAgentInfo;
import com.equipment.workflow.mapper.JkAgentInfoMapper;
import com.equipment.workflow.service.IJkAgentInfoService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.Objects;

/**
 * 生产审核数据Service业务层处理
 *
 * @author xzl
 * @date 2025-05-20
 */
@ConditionalOnEnable
@RequiredArgsConstructor
@Service
@Slf4j
public class JkAgentInfoServiceImpl implements IJkAgentInfoService {

    private final JkAgentInfoMapper baseMapper;
    private final WorkflowService workflowService;
    private final IJkHistoryOrderInfoService jkHistoryOrderInfoService;
    private final IJkOrderService jkOrderService;
    private final JkProductWarehouseMapper jkProductWarehouseMapper;
    private final ISysUserService sysUserService;
    private final IJkMaterialDataService materialDataService;

    /**
     * 查询生产审核数据
     *
     * @param applicantId 主键
     * @return 生产审核数据
     */
    @Override
    public JkAgentInfoVo queryById(Long applicantId) {
        return baseMapper.selectVoWithSchemeById(applicantId);
    }

    /**
     * 分页查询生产审核数据列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 生产审核数据分页列表
     */
    @Override
    public TableDataInfo<JkAgentInfoVo> queryPageList(JkAgentInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkAgentInfo> lqw = buildQueryWrapper(bo);
        Page<JkAgentInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的生产审核数据列表
     *
     * @param bo 查询条件
     * @return 生产审核数据列表
     */
    @Override
    public List<JkAgentInfoVo> queryList(JkAgentInfoBo bo) {
        LambdaQueryWrapper<JkAgentInfo> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkAgentInfo> buildQueryWrapper(JkAgentInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkAgentInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getHistorySchemeId() != null, JkAgentInfo::getHistorySchemeId, bo.getHistorySchemeId());
        lqw.eq(bo.getApplicantNum() != null, JkAgentInfo::getApplicantNum, bo.getApplicantNum());
        lqw.eq(bo.getApplicantOssId() != null, JkAgentInfo::getApplicantOssId, bo.getApplicantOssId());
        lqw.eq(StringUtils.isNotBlank(bo.getApplicantOssUrl()), JkAgentInfo::getApplicantOssUrl, bo.getApplicantOssUrl());
        lqw.eq(bo.getApplicantUserId() != null, JkAgentInfo::getApplicantUserId, bo.getApplicantUserId());
        lqw.eq(bo.getApplicantTime() != null, JkAgentInfo::getApplicantTime, bo.getApplicantTime());
        return lqw;
    }

    /**
     * 新增生产审核数据
     *
     * @param bo 生产审核数据
     * @return 是否新增成功
     */
    @Override
    //开启事务
    @Transactional(rollbackFor = Exception.class)
    public JkAgentInfoVo insertByBo(JkAgentInfoBo bo) {
        //设置申请时间
        bo.setApplicantTime(DateUtils.getNowDate());
        //根据历史方案id查询历史订单信息
        JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoService.queryById(bo.getHistorySchemeId());
        //设置订单id
        bo.setOrderId(jkHistoryOrderInfoVo.getOrderId());

        //设置物料编码
        JkOrderVo jkOrderVo = jkOrderService.queryById(jkHistoryOrderInfoVo.getOrderId());
        bo.setEncode(jkOrderVo.getEncode());
        //设置单价
        JkMaterialDataBo jkMaterialDataBo = new JkMaterialDataBo();
        jkMaterialDataBo.setMaterialType(jkOrderVo.getEncode());
        jkMaterialDataBo.setMaterialLabel(jkHistoryOrderInfoVo.getSchemeName());
        List<JkMaterialDataVo> jkMaterialDataVoList = materialDataService.selectMaterialDataList(jkMaterialDataBo);
        if (!jkMaterialDataVoList.isEmpty()) {
            bo.setPrice(jkMaterialDataVoList.get(0).getMaterialValue());
            bo.setPrices(bo.getPrice().multiply(BigDecimal.valueOf(bo.getApplicantNum())).setScale(2, BigDecimal.ROUND_HALF_UP));
        }

        //将bo转换为实体类
        JkAgentInfo add = MapstructUtils.convert(bo, JkAgentInfo.class);
        //保存前校验实体类
        validEntityBeforeSave(add);
        //插入实体类
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            //设置申请人id
            bo.setApplicantId(add.getApplicantId());
            //每次提交更改产品生产状态至最新
            JkHistoryOrderInfoVo jkHistoryOrderInfoVo1 = jkHistoryOrderInfoService.queryOrderOne(add.getOrderId());
            if (StringUtils.isNotEmpty(jkHistoryOrderInfoVo1.getSchemeName())) {
                JkOrderBo jkOrderBo = new JkOrderBo();
                jkOrderBo.setOrderId(add.getOrderId());
                jkOrderBo.setProductionStatus(jkHistoryOrderInfoVo1.getSchemeName());
                jkOrderService.updateByBo(jkOrderBo);
            }
        }
        //将实体类转换为vo
        return MapstructUtils.convert(add, JkAgentInfoVo.class);
    }

    /**
     * 修改生产审核数据
     *
     * @param bo 生产审核数据
     * @return 是否修改成功
     */
    @Override
    public JkAgentInfoVo updateByBo(JkAgentInfoBo bo) {
        JkAgentInfo update = MapstructUtils.convert(bo, JkAgentInfo.class);
        validEntityBeforeSave(update);
        baseMapper.updateById(update);
        return MapstructUtils.convert(update, JkAgentInfoVo.class);
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkAgentInfo entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除生产审核数据信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        workflowService.deleteInstance((List<Long>) ids);
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean audit(JkAgentBo bo) {
        if (bo.getAuditStatus() == null) {
            throw new RuntimeException("审核状态不能为空");
        } else if (bo.getAuditStatus() == TaskStatusEnum.PASS.getStatus()) {
            //审核通过写数据
            System.out.println("审核通过写数据");
        } else if (bo.getAuditStatus() == TaskStatusEnum.BACK.getStatus()) {
            //审核退回咋办
            System.out.println("审核退回咋办");
        }
        return null;
    }

    @Override
    public TableDataInfo<JkMyAgentInfoVo> selectMyDocument(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkAgentInfo> queryWrapper = buildQueryWrapper(jkAgentInfoBo);
        queryWrapper.eq(JkAgentInfo::getCreateBy, LoginHelper.getUserIdStr());
        queryWrapper.eq(JkAgentInfo::getDelFlag, '0');
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getContractNumber()), "contract_number like '%" + jkAgentInfoBo.getContractNumber() + "%'");
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getProductName()), "product_name like '%" + jkAgentInfoBo.getProductName() + "%'");
        queryWrapper.apply("category IN ('1924820975069233154')");
        queryWrapper.orderByDesc(JkAgentInfo::getApplicantTime);
        Page<JkMyAgentInfoVo> jkMyAgentInfoVoPage = baseMapper.selectMyDocument(pageQuery.build(), queryWrapper);
        return TableDataInfo.build(jkMyAgentInfoVoPage);
    }

    /**
     * 总体流程监听(例如: 草稿，撤销，退回，作废，终止，已完成，单任务完成等)
     * 正常使用只需#processEvent.flowCode=='leave1'
     * 示例为了方便则使用startsWith匹配了全部示例key
     *
     * @param processEvent 参数
     */
    @EventListener(condition = "#processEvent.flowCode.startsWith('product')")
    public void processHandler(ProcessEvent processEvent) {
        log.info("当前任务执行了{}", processEvent.toString());
        JkAgentInfo jkAgentInfo = baseMapper.selectById(Long.valueOf(processEvent.getBusinessId()));
        jkAgentInfo.setAuditStatus(processEvent.getStatus());
        // 用于例如审批附件 审批意见等 存储到业务表内 自行根据业务实现存储流程
        Map<String, Object> params = processEvent.getParams();
        if (MapUtil.isNotEmpty(params)) {
            // 历史任务扩展(通常为附件)
            String hisTaskExt = Convert.toStr(params.get("hisTaskExt"));
            jkAgentInfo.setAuditOssId(Convert.toLong(hisTaskExt));
            // 办理人
            String handler = Convert.toStr(params.get("handler"));
            jkAgentInfo.setAuditUserId(Convert.toLong(handler));
            // 办理意见
            String message = Convert.toStr(params.get("message"));
            jkAgentInfo.setAuditReason(message);
            String signature = Convert.toStr(params.get("signature"));
            if (StringUtils.isNotEmpty(signature)) {
                jkAgentInfo.setAuditSignature(signature);
                ///根据办理人id更新用户签名
                SysUserBo user = new SysUserBo();
                user.setUserId(Convert.toLong(handler));
                user.setSignature(signature);
                sysUserService.updateSignature(user);
            }
        }
        //根据jkAgentInfo中的historySchemeId查询当前流程是否属于入库流程
        JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoService.queryById(jkAgentInfo.getHistorySchemeId());
        //判断是否为最后一流程即入库审核是则还需执行入库操作
        if (Objects.equals(processEvent.getStatus(), BusinessStatusEnum.FINISH.getStatus())) {
            if (jkHistoryOrderInfoVo.getSchemeName().matches("入库")) {
                //当前为入库操作且审核通过则查询订单信息
                JkOrderVo jkOrderVo = jkOrderService.queryById(jkHistoryOrderInfoVo.getOrderId());
                if (jkOrderVo != null) {
                    //执行入库操作 先查询是否已有库存信息
                    JkProductWarehouse jkProductWarehouse = jkProductWarehouseMapper.selectOne(new LambdaQueryWrapper<JkProductWarehouse>()
                        .eq(JkProductWarehouse::getOrderId, jkHistoryOrderInfoVo.getOrderId()));
                    if (jkProductWarehouse == null) {
                        //无库存则新增库存
                        jkProductWarehouse = new JkProductWarehouse();
                        jkProductWarehouse.setOrderId(jkHistoryOrderInfoVo.getOrderId());
                        jkProductWarehouse.setInventoryQuantity(Long.valueOf(jkAgentInfo.getApplicantNum()));
                        jkProductWarehouse.setContractNumber(jkOrderVo.getContractNumber());
                        jkProductWarehouse.setProductName(jkOrderVo.getProductName());
                        jkProductWarehouseMapper.insert(jkProductWarehouse);
                    } else {
                        BigDecimal add = new BigDecimal(jkProductWarehouse.getInventoryQuantity()).add(new BigDecimal(jkAgentInfo.getApplicantNum()));
                        //有库存则修改库存数量
                        jkProductWarehouseMapper.update(new LambdaUpdateWrapper<JkProductWarehouse>()
                            .eq(JkProductWarehouse::getOrderId, jkHistoryOrderInfoVo.getOrderId())
                            .set(JkProductWarehouse::getInventoryQuantity, add));
                    }
                    //修改订单状态为已入库
                    JkOrderBo jkOrderBo = new JkOrderBo();
                    jkOrderBo.setOrderId(jkHistoryOrderInfoVo.getOrderId());
                    jkOrderBo.setOrderStatus(5L);
                    jkOrderService.updateByBo(jkOrderBo);
                }
            }
        }

        /**
         * 发送消息
         */
        String content = "";
        SysUserVo applicationUser = sysUserService.selectUserById(jkAgentInfo.getCreateBy());
        if (applicationUser != null) {
            content += "您提交的";
            content += jkHistoryOrderInfoVo.getSchemeName();
            content += "申请";
            if (Objects.equals(processEvent.getStatus(), BusinessStatusEnum.FINISH.getStatus())) {
                content += "已通过";
            } else {
                content += "未通过";
            }
            content += "，请<a href=\\\"http://175.27.240.51:82/#/pages/login\\\">登录系统</a>查看";
            QywxInnerMiniService qywxInnerMiniService = new QywxInnerMiniService();
            String accessToken = qywxInnerMiniService.getAccessToken();
            qywxInnerMiniService.sendMsg(accessToken, applicationUser.getUserName(), content);
        }

        baseMapper.updateById(jkAgentInfo);
    }

    /**
     * 执行任务创建监听
     * 示例：也可通过  @EventListener(condition = "#processCreateTaskEvent.flowCode=='leave1'")进行判断
     * 在方法中判断流程节点key
     * if ("xxx".equals(processCreateTaskEvent.getNodeCode())) {
     * //执行业务逻辑
     * }
     *
     * @param processCreateTaskEvent 参数
     */
    @EventListener(condition = "#processCreateTaskEvent.flowCode.startsWith('product')")
    public void processCreateTaskHandler(ProcessCreateTaskEvent processCreateTaskEvent) {
        log.info("当前任务创建了{}", processCreateTaskEvent.toString());
        JkAgentInfo jkAgentInfo = baseMapper.selectById(Long.valueOf(processCreateTaskEvent.getBusinessId()));
        /*
        创建流程后发送应用消息
         */
        if (jkAgentInfo != null) {
            String content = "";
            SysUserVo applicationUser = sysUserService.selectUserById(jkAgentInfo.getCreateBy());
            if (applicationUser != null) {
                JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoService.queryById(jkAgentInfo.getHistorySchemeId());
                SysUserVo auditUser = sysUserService.selectUserById(jkHistoryOrderInfoVo.getSchemeAuditor());
                content += applicationUser.getNickName();
                content += "提交了";
                content += jkHistoryOrderInfoVo.getSchemeName();
                content += "审核申请，请<a href=\\\"http://175.27.240.51:82/#/pages/login\\\">登录系统</a>查看";
                QywxInnerMiniService qywxInnerMiniService = new QywxInnerMiniService();
                String accessToken = qywxInnerMiniService.getAccessToken();
                qywxInnerMiniService.sendMsg(accessToken, auditUser.getUserName(), content);
            }
        }
        jkAgentInfo.setAuditStatus(BusinessStatusEnum.WAITING.getStatus());
        baseMapper.updateById(jkAgentInfo);
    }

    /**
     * 监听删除流程事件
     * 正常使用只需#processDeleteEvent.flowCode=='leave1'
     * 示例为了方便则使用startsWith匹配了全部示例key
     *
     * @param processDeleteEvent 参数
     */
    @EventListener(condition = "#processDeleteEvent.flowCode.startsWith('product')")
    public void processDeleteHandler(ProcessDeleteEvent processDeleteEvent) {
        log.info("监听删除流程事件，当前任务执行了{}", processDeleteEvent.toString());
        JkAgentInfo jkAgentInfo = baseMapper.selectById(Long.valueOf(processDeleteEvent.getBusinessId()));
        if (ObjectUtil.isNull(jkAgentInfo)) {
            return;
        }
        baseMapper.deleteById(jkAgentInfo.getApplicantId());
    }

    public static void main(String[] args) {
        System.out.println("请<a href=\\\"http://work.weixin.qq.com\\\">邮件中心视频实况</a>查看");
    }
}
