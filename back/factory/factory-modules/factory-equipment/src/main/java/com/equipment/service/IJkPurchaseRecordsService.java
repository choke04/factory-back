package com.equipment.service;

import com.equipment.common.core.domain.R;
import com.equipment.domain.vo.JkPurchaseRecordsVo;
import com.equipment.domain.bo.JkPurchaseRecordsBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 采购记录Service接口
 *
 * @author xzl
 * @date 2025-05-22
 */
public interface IJkPurchaseRecordsService {

    /**
     * 查询采购记录
     *
     * @param purchaseRecordsId 主键
     * @return 采购记录
     */
    JkPurchaseRecordsVo queryById(Long purchaseRecordsId);

    /**
     * 分页查询采购记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 采购记录分页列表
     */
    TableDataInfo<JkPurchaseRecordsVo> queryPageList(JkPurchaseRecordsBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的采购记录列表
     *
     * @param bo 查询条件
     * @return 采购记录列表
     */
    List<JkPurchaseRecordsVo> queryList(JkPurchaseRecordsBo bo);

    /**
     * 新增采购记录
     *
     * @param bo 采购记录
     * @return 是否新增成功
     */
    R insertByBo(JkPurchaseRecordsBo bo);

    /**
     * 修改采购记录
     *
     * @param bo 采购记录
     * @return 是否修改成功
     */
    Boolean updateByBo(JkPurchaseRecordsBo bo);

    /**
     * 校验并批量删除采购记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
