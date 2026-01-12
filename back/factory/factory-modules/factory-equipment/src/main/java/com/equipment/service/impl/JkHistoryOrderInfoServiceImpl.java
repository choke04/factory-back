package com.equipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.equipment.common.core.exception.ServiceException;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.equipment.config.Params;
import com.equipment.domain.JkAgentInfo;
import com.equipment.domain.JkOrder;
import com.equipment.domain.vo.JkMyHistorySchemeInfoVo;
import com.equipment.mapper.JkAgentInfoMapper;
import com.equipment.mapper.JkOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.equipment.domain.bo.JkHistoryOrderInfoBo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.mapper.JkHistoryOrderInfoMapper;
import com.equipment.service.IJkHistoryOrderInfoService;

import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 订单历史记录Service业务层处理
 *
 * @author xzl
 * @date 2025-05-18
 */
@RequiredArgsConstructor
@Service
public class JkHistoryOrderInfoServiceImpl implements IJkHistoryOrderInfoService {

    private final JkHistoryOrderInfoMapper baseMapper;
    private final JkAgentInfoMapper agentInfoMapper;
    private final JkOrderMapper orderMapper;

    /**
     * 查询订单历史记录
     *
     * @param historyId 主键
     * @return 订单历史记录
     */
    @Override
    public JkHistoryOrderInfoVo queryById(Long historyId) {
        return baseMapper.selectVoById(historyId);
    }

    /**
     * 分页查询订单历史记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 订单历史记录分页列表
     */
    @Override
    public TableDataInfo<JkHistoryOrderInfoVo> queryPageList(JkHistoryOrderInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkHistoryOrderInfo> lqw = buildQueryWrapper(bo);
        Page<JkHistoryOrderInfoVo> result = baseMapper.selectVoWithAllPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的订单历史记录列表
     *
     * @param bo 查询条件
     * @return 订单历史记录列表
     */
    @Override
    public List<JkHistoryOrderInfoVo> queryList(JkHistoryOrderInfoBo bo) {
        LambdaQueryWrapper<JkHistoryOrderInfo> lqw = buildQueryWrapper(bo);
        lqw.eq(JkHistoryOrderInfo::getDelFlag, "0");
        lqw.orderByAsc(JkHistoryOrderInfo::getSort);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkHistoryOrderInfo> buildQueryWrapper(JkHistoryOrderInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkHistoryOrderInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getOrderId() != null, JkHistoryOrderInfo::getOrderId, bo.getOrderId());
        lqw.eq(bo.getIsEnable() != null, JkHistoryOrderInfo::getIsEnable, bo.getIsEnable());
        lqw.eq(bo.getSchemeId() != null, JkHistoryOrderInfo::getSchemeId, bo.getSchemeId());
        lqw.eq(bo.getSchemeAuditor() != null, JkHistoryOrderInfo::getSchemeAuditor, bo.getSchemeAuditor());
        return lqw;
    }

    /**
     * 新增订单历史记录
     *
     * @param bo 订单历史记录
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkHistoryOrderInfoBo bo) {
        JkHistoryOrderInfo add = MapstructUtils.convert(bo, JkHistoryOrderInfo.class);
        validEntityBeforeSave(add);
        boolean flag = false;
        //查询如果后续流程已经有申请数据则不可再新增
        List<JkHistoryOrderInfo> jkHistoryOrderInfos = baseMapper.selectList(new LambdaQueryWrapper<JkHistoryOrderInfo>()
            .select(JkHistoryOrderInfo::getHistoryId)
            .eq(JkHistoryOrderInfo::getOrderId, bo.getOrderId())
            .ge(JkHistoryOrderInfo::getSort, bo.getSort())
            .eq(JkHistoryOrderInfo::getDelFlag, "0")
            .eq(JkHistoryOrderInfo::getIsEnable, Params.ENABLE.getKey()));
        //取出列表中的主键组成新 list
        List<Long> historyIds = jkHistoryOrderInfos.stream().map(JkHistoryOrderInfo::getHistoryId).toList();
        if (!historyIds.isEmpty()) {
            flag = agentInfoMapper.selectCount(new LambdaQueryWrapper<JkAgentInfo>()
                .select(JkAgentInfo::getApplicantId)
                .in(JkAgentInfo::getHistorySchemeId, historyIds)) > 0;
        }
        if (flag) {
            throw new ServiceException("后续已有流程进入生产，不可介入");
        } else {
            //查询如果后续流程已经有申请数据则不可再新增
            List<JkHistoryOrderInfo> jkHistoryOrderInfoList = baseMapper.selectList(new LambdaQueryWrapper<JkHistoryOrderInfo>()
                .select(JkHistoryOrderInfo::getHistoryId)
                .eq(JkHistoryOrderInfo::getOrderId, bo.getOrderId())
                .ne(JkHistoryOrderInfo::getProductNum, 0L)
                .eq(JkHistoryOrderInfo::getDelFlag, "0")
                .eq(JkHistoryOrderInfo::getIsEnable, Params.ENABLE.getKey()));
            if (jkHistoryOrderInfoList.isEmpty()) {
                JkOrder jkOrder = orderMapper.selectOne(new LambdaQueryWrapper<JkOrder>().eq(JkOrder::getOrderId, bo.getOrderId()));
                if (jkOrder != null) {
                    add.setProductNum(jkOrder.getQuantity());
                } else {
                    throw new ServiceException("订单不存在");
                }
            }else {
                //默认其 product_num 为 0且默认启用
                add.setProductNum(0L);
            }
            add.setIsEnable(Params.ENABLE.getKey());
        }
        flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setHistoryId(add.getHistoryId());
        }
        return flag;
    }

    /**
     * 批量新增订单历史记录
     *
     */
    @Override
    public Boolean insertBatch(Collection<JkHistoryOrderInfo> bos) {
        return baseMapper.insertBatch(bos);
    }

    /**
     * 修改订单历史记录
     *
     * @param bo 订单历史记录
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkHistoryOrderInfoBo bo) {
        JkHistoryOrderInfo update = MapstructUtils.convert(bo, JkHistoryOrderInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean updateNum(Long historyId, Integer num) {
        return baseMapper.update(new LambdaUpdateWrapper<JkHistoryOrderInfo>()
            .eq(JkHistoryOrderInfo::getHistoryId, historyId)
            .set(JkHistoryOrderInfo::getProductNum, num)) > 0;
    }

    /**
     * 根据订单ID启用订单历史记录
     *
     * @param orderId
     * @return
     */
    @Override
    public Boolean enableByOrderId(Long orderId) {
        // 使用LambdaUpdateWrapper更新JkHistoryOrderInfo表中的isEnable字段为Params.ENABLE.getKey()，并且orderId等于传入的orderId
        return baseMapper.update(new LambdaUpdateWrapper<JkHistoryOrderInfo>().set(JkHistoryOrderInfo::getIsEnable, Params.ENABLE.getKey()).eq(JkHistoryOrderInfo::getOrderId, orderId)) > 0;
    }

    /**
     * 根据订单ID删除订单历史记录
     *
     * @param orderId
     * @return
     */
    @Override
    public Boolean deleteByOrderId(Long orderId) {
        return baseMapper.delete(new LambdaUpdateWrapper<JkHistoryOrderInfo>()
            .eq(JkHistoryOrderInfo::getOrderId, orderId)) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkHistoryOrderInfo entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除订单历史记录信息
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
    public TableDataInfo<JkMyHistorySchemeInfoVo> queryMyScheme(Long userId, Long orderId, PageQuery pageQuery) {
        Page<JkMyHistorySchemeInfoVo> result = baseMapper.selectMyScheme(pageQuery.build(), userId, orderId);
        return TableDataInfo.build(result);
    }

    @Override
    public JkHistoryOrderInfoVo queryOrderOne(Long orderId) {
        return baseMapper.selectOrderOne(orderId);
    }

    @Override
    public JkHistoryOrderInfoVo queryNextHistory(Long orderId, Long historyId) {
        return baseMapper.selectNextHistory(orderId, historyId);
    }

    @Override
    public boolean editNum(Long orderId, int i) {
        return baseMapper.update(new LambdaUpdateWrapper<JkHistoryOrderInfo>()
            .set(JkHistoryOrderInfo::getProductNum, i)
            .eq(JkHistoryOrderInfo::getOrderId, orderId)) > 0;
    }
}
