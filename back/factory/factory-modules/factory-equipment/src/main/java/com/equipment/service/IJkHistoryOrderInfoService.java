package com.equipment.service;

import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.domain.bo.JkHistoryOrderInfoBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.domain.vo.JkMyHistorySchemeInfoVo;

import java.util.Collection;
import java.util.List;

/**
 * 订单历史记录Service接口
 *
 * @author xzl
 * @date 2025-05-18
 */
public interface IJkHistoryOrderInfoService {

    /**
     * 查询订单历史记录
     *
     * @param historyId 主键
     * @return 订单历史记录
     */
    JkHistoryOrderInfoVo queryById(Long historyId);

    /**
     * 分页查询订单历史记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 订单历史记录分页列表
     */
    TableDataInfo<JkHistoryOrderInfoVo> queryPageList(JkHistoryOrderInfoBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的订单历史记录列表
     *
     * @param bo 查询条件
     * @return 订单历史记录列表
     */
    List<JkHistoryOrderInfoVo> queryList(JkHistoryOrderInfoBo bo);

    /**
     * 新增订单历史记录
     *
     * @param bo 订单历史记录
     * @return 是否新增成功
     */
    Boolean insertByBo(JkHistoryOrderInfoBo bo);

    /**
     * 批量新增订单历史记录
     *
     */
    Boolean insertBatch(Collection<JkHistoryOrderInfo> bos);

    /**
     * 修改订单历史记录
     *
     * @param bo 订单历史记录
     * @return 是否修改成功
     */
    Boolean updateByBo(JkHistoryOrderInfoBo bo);
    Boolean updateNum(Long historyId , Integer num);


    /**
     * 根据orderId启用当前订单流程
     */
    Boolean enableByOrderId(Long orderId);
    /**
     * 根据prderId删除当前订单流程
     */
    Boolean deleteByOrderId(Long orderId);

    /**
     * 校验并批量删除订单历史记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    TableDataInfo<JkMyHistorySchemeInfoVo> queryMyScheme(Long userId , Long orderId, PageQuery pageQuery);

    JkHistoryOrderInfoVo queryOrderOne(Long orderId);

    JkHistoryOrderInfoVo queryNextHistory(Long orderId,Long historyId);

    boolean editNum(Long orderId, int i);
}
