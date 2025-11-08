package com.equipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.common.core.domain.dto.RoleDTO;
import com.equipment.common.core.utils.DateUtils;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.satoken.utils.LoginHelper;
import com.equipment.domain.JkAgentInfo;
import com.equipment.domain.JkProductWarehouse;
import com.equipment.domain.bo.JkAgentInfoBo;
import com.equipment.domain.bo.JkMaterialDataBo;
import com.equipment.domain.bo.JkOrderBo;
import com.equipment.domain.vo.*;
import com.equipment.mapper.JkAgentInfoMapper;
import com.equipment.mapper.JkProductWarehouseMapper;
import com.equipment.qywx.service.QywxInnerMiniService;
import com.equipment.service.IJkAgentInfoService;
import com.equipment.service.IJkHistoryOrderInfoService;
import com.equipment.service.IJkMaterialDataService;
import com.equipment.service.IJkOrderService;
import com.equipment.system.domain.vo.SysUserVo;
import com.equipment.system.service.ISysOssService;
import com.equipment.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 生产审核数据Service业务层处理
 *
 * @author xzl
 * @date 2025-05-20
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class JkAgentInfoServiceImpl implements IJkAgentInfoService {

    private final JkAgentInfoMapper baseMapper;
    private final IJkHistoryOrderInfoService jkHistoryOrderInfoService;
    private final IJkOrderService jkOrderService;
    private final ISysOssService ossService;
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
     * 分页查询生产审核数据列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 生产审核数据分页列表
     */
    @Override
    public TableDataInfo<JkAgentInfoVo> queryPageAuditList(JkAgentInfoBo bo, PageQuery pageQuery) {
        Long userId = LoginHelper.getUserId();
        LambdaQueryWrapper<JkAgentInfo> lqw = buildQueryWrapper(bo);
        lqw.eq(JkAgentInfo::getAuditUserId, userId);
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
    public Boolean insertByBo(JkAgentInfoBo bo) {
        //设置申请时间
        bo.setApplicantTime(DateUtils.getNowDate());
        //根据历史方案id查询历史订单信息
        JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoService.queryById(bo.getHistorySchemeId());
        //设置订单id
        bo.setOrderId(jkHistoryOrderInfoVo.getOrderId());
        bo.setAuditUserId(jkHistoryOrderInfoVo.getSchemeAuditor());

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
            bo.setPrices(bo.getPrice().multiply(BigDecimal.valueOf(bo.getApplicantNum())).setScale(2, RoundingMode.HALF_UP));
        }

        //默认审核状态为已完成
        bo.setAuditStatus("finish");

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
                jkOrderBo.setLine(jkOrderVo.getLine());
                jkOrderBo.setOrderId(add.getOrderId());
                jkOrderBo.setProductionStatus(jkHistoryOrderInfoVo1.getSchemeName());
                if (flag) {
                    //审核通过后
                    //根据jkAgentInfo中的historySchemeId更新当前流程num和下一流程num
                    //查询当前流程
                    JkHistoryOrderInfoVo jkHistoryOrderInfoVoCurrent = jkHistoryOrderInfoService.queryById(add.getHistorySchemeId());
                    int endNum = jkHistoryOrderInfoVoCurrent.getProductNum().intValue() - add.getApplicantNum();
                    jkHistoryOrderInfoService.updateNum(jkHistoryOrderInfoVoCurrent.getHistoryId(), endNum);
                    //下一流程增加数据
                    JkHistoryOrderInfoVo jkHistoryOrderInfoVoNext = jkHistoryOrderInfoService.queryNextHistory(jkHistoryOrderInfoVoCurrent.getOrderId(),jkHistoryOrderInfoVoCurrent.getHistoryId());
                    if(jkHistoryOrderInfoVoNext != null) {
                        int nextNum = jkHistoryOrderInfoVoNext.getProductNum().intValue() + add.getApplicantNum();
                        jkHistoryOrderInfoService.updateNum(jkHistoryOrderInfoVoNext.getHistoryId(), nextNum);
                    }
                    /*
                    判断是否属于检验环节
                     */
                    /*if (jkHistoryOrderInfoVo.getSchemeName().matches("检验")) {
                        if (jkOrderVo != null) {
                            jkOrderBo.setFinishedProductFile(bo.getPdfOssId().toString());
                            jkOrderBo.setFinishedProductUrl(ossService.getById(bo.getPdfOssId()).getUrl());
                        }
                    }*/
                    //根据jkAgentInfo中的historySchemeId查询当前流程是否属于打包流程
                    //判断是否为最后一流程即打包审核是则还需执行入库操作
                    if (jkHistoryOrderInfoVo.getSchemeName().matches("打包")) {
                        //打包后修改状态为待检验
                        jkOrderBo.setOrderStatus(15L);
                        //当前为打包操作且审核通过则查询订单信息
                        //以下代码放到检验合格证上传之后，执行入库
//                        if (jkOrderVo != null) {
//                            //执行入库操作 先查询是否已有库存信息
//                            JkProductWarehouse jkProductWarehouse = jkProductWarehouseMapper.selectOne(new LambdaQueryWrapper<JkProductWarehouse>()
//                                .eq(JkProductWarehouse::getOrderId, jkHistoryOrderInfoVo.getOrderId()));
//                            if (jkProductWarehouse == null) {
//                                //无库存则新增库存
//                                jkProductWarehouse = new JkProductWarehouse();
//                                jkProductWarehouse.setOrderId(jkHistoryOrderInfoVo.getOrderId());
//                                jkProductWarehouse.setInventoryQuantity(Long.valueOf(bo.getApplicantNum()));
//                                jkProductWarehouse.setContractNumber(jkOrderVo.getContractNumber());
//                                jkProductWarehouse.setProductName(jkOrderVo.getProductName());
//                                jkProductWarehouseMapper.insert(jkProductWarehouse);
//                            } else {
//                                BigDecimal inventoryQuantity = new BigDecimal(jkProductWarehouse.getInventoryQuantity()).add(new BigDecimal(bo.getApplicantNum()));
//                                //有库存则修改库存数量
//                                jkProductWarehouseMapper.update(new LambdaUpdateWrapper<JkProductWarehouse>()
//                                    .eq(JkProductWarehouse::getOrderId, jkHistoryOrderInfoVo.getOrderId())
//                                    .set(JkProductWarehouse::getInventoryQuantity, inventoryQuantity));
//                            }
//                            //修改订单状态为已入库
//                            jkOrderBo.setOrderStatus(5L);
//                        }
                    }
                    //更新案件状态
                    jkOrderService.updateByBo(jkOrderBo);
                }

                /**
                 * 发送消息
                 */
                String content = "";
                SysUserVo applicationUser = sysUserService.selectUserById(bo.getCreateBy());
                if (applicationUser != null) {
                    content += "您提交的";
                    content += jkHistoryOrderInfoVo.getSchemeName();
                    content += "申请默认已通过审核，请登录系统查看";
                    QywxInnerMiniService qywxInnerMiniService = new QywxInnerMiniService();
                    String accessToken = qywxInnerMiniService.getAccessToken();
                    qywxInnerMiniService.sendMsg(accessToken, applicationUser.getUserName(), content);
                }
            }
        }
        return flag;
    }

    /**
     * 修改生产审核数据
     *
     * @param bo 生产审核数据
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public JkAgentInfoVo updateByBo(JkAgentInfoBo bo) {
        JkAgentInfo update = MapstructUtils.convert(bo, JkAgentInfo.class);
        validEntityBeforeSave(update);
        boolean b = baseMapper.updateById(update) > 0;
        if (b) {
            if (bo.getAuditStatus().equals("back")) {
                JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoService.queryById(bo.getHistorySchemeId());
                JkAgentInfoVo jkAgentInfoVo = baseMapper.selectVoById(bo.getApplicantId());
                int endNum = jkHistoryOrderInfoVo.getProductNum().intValue() + jkAgentInfoVo.getApplicantNum();
                jkHistoryOrderInfoService.updateNum(bo.getHistorySchemeId(), endNum);
            }
        }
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
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public TableDataInfo<JkMyAgentInfoVo> selectMyDocument(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkAgentInfo> queryWrapper = buildQueryWrapper(jkAgentInfoBo);
        queryWrapper.eq(JkAgentInfo::getCreateBy, LoginHelper.getUserId());
        queryWrapper.eq(JkAgentInfo::getDelFlag, '0');
        queryWrapper.eq(StringUtils.isNotEmpty(jkAgentInfoBo.getAuditStatus()), JkAgentInfo::getAuditStatus, jkAgentInfoBo.getAuditStatus());
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getContractNumber()), "contract_number like '%" + jkAgentInfoBo.getContractNumber() + "%'");
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getProductName()), "product_name like '%" + jkAgentInfoBo.getProductName() + "%'");
        queryWrapper.orderByDesc(JkAgentInfo::getApplicantTime);
        Page<JkMyAgentInfoVo> jkMyAgentInfoVoPage = baseMapper.selectMyDocument(pageQuery.build(), queryWrapper);
        return TableDataInfo.build(jkMyAgentInfoVoPage);
    }
    @Override
    public TableDataInfo<JkMyAgentInfoVo> selectMyAudit(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkAgentInfo> queryWrapper = buildQueryWrapper(jkAgentInfoBo);
        queryWrapper.eq(JkAgentInfo::getAuditUserId, LoginHelper.getUserId());
        queryWrapper.eq(StringUtils.isNotEmpty(jkAgentInfoBo.getAuditStatus()), JkAgentInfo::getAuditStatus, jkAgentInfoBo.getAuditStatus());
        queryWrapper.in(StringUtils.isNotNull(jkAgentInfoBo.getCreateByIds()), JkAgentInfo::getApplicantId, jkAgentInfoBo.getCreateByIds());
        queryWrapper.eq(JkAgentInfo::getDelFlag, '0');
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getContractNumber()), "contract_number like '%" + jkAgentInfoBo.getContractNumber() + "%'");
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getProductName()), "product_name like '%" + jkAgentInfoBo.getProductName() + "%'");
        queryWrapper.orderByDesc(JkAgentInfo::getApplicantTime);
        Page<JkMyAgentInfoVo> jkMyAgentInfoVoPage = baseMapper.selectMyDocument(pageQuery.build(), queryWrapper);
        return TableDataInfo.build(jkMyAgentInfoVoPage);
    }

    @Override
    public TableDataInfo<JkMyAgentInfoVo> selectAllAudit(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkAgentInfo> queryWrapper = buildQueryWrapper(jkAgentInfoBo);
        List<RoleDTO> roles = LoginHelper.getLoginUser().getRoles();
        String[] roleKeys = roles.stream()
            .map(RoleDTO::getRoleKey)
            .toArray(String[]::new);
        log.error(Arrays.toString(roleKeys));
        if (!Arrays.asList(roleKeys).contains("admin1")) {
            queryWrapper.eq(JkAgentInfo::getCreateBy, LoginHelper.getUserId());
        }
        queryWrapper.eq(StringUtils.isNotEmpty(jkAgentInfoBo.getAuditStatus()), JkAgentInfo::getAuditStatus, jkAgentInfoBo.getAuditStatus());
        queryWrapper.in(StringUtils.isNotNull(jkAgentInfoBo.getCreateByIds()), JkAgentInfo::getApplicantId, jkAgentInfoBo.getCreateByIds());
        queryWrapper.eq(JkAgentInfo::getDelFlag, '0');
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getContractNumber()), "contract_number like '%" + jkAgentInfoBo.getContractNumber() + "%'");
        queryWrapper.apply(StringUtils.isNotEmpty(jkAgentInfoBo.getProductName()), "product_name like '%" + jkAgentInfoBo.getProductName() + "%'");
        queryWrapper.orderByDesc(JkAgentInfo::getApplicantTime);
        Page<JkMyAgentInfoVo> jkMyAgentInfoVoPage = baseMapper.selectAllDocument(pageQuery.build(), queryWrapper);
        return TableDataInfo.build(jkMyAgentInfoVoPage);
    }
}
