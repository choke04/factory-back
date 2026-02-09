package com.equipment.service;

import com.equipment.common.core.domain.R;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.domain.vo.JkOrderVo;
import com.equipment.domain.bo.JkOrderBo;
import jakarta.validation.constraints.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 俊凯-订单Service接口
 *
 * @author xzl
 * @date 2025-05-14
 */
public interface IJkOrderService {

    /**
     * 查询俊凯-订单
     *
     * @param orderId 主键
     * @return 俊凯-订单
     */
    JkOrderVo queryById(Long orderId);

    /**
     * 分页查询俊凯-订单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 俊凯-订单分页列表
     */
    TableDataInfo<JkOrderVo> queryPageList(JkOrderBo bo, PageQuery pageQuery);
    List<Map> queryPageList2(JkOrderBo bo );

    /**
     * 查询符合条件的俊凯-订单列表
     *
     * @param bo 查询条件
     * @return 俊凯-订单列表
     */
    List<JkOrderVo> queryList(JkOrderBo bo);

    /**
     * 新增俊凯-订单
     *
     * @param bo 俊凯-订单
     * @return 是否新增成功
     */
    Boolean insertByBo(JkOrderBo bo);

    /**
     * 修改俊凯-订单
     *
     * @param bo 俊凯-订单
     * @return 是否修改成功
     */
    Boolean updateByBo(JkOrderBo bo);
    /**
     * 订单发货
     */
    R updateByShipments(JkOrderBo bo);

    /**
     * 订单开票
     */
    R updateByPay(JkOrderBo bo);

    /**
     * 校验并批量删除俊凯-订单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    TableDataInfo<JkOrderVo> queryMyOrder(JkOrderBo bo ,Long userId, PageQuery pageQuery);

    boolean outsourceOrder(JkOrderBo bo);
}
