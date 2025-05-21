package com.equipment.service;

import com.equipment.domain.vo.JkProductWarehouseVo;
import com.equipment.domain.bo.JkProductWarehouseBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 产品仓库Service接口
 *
 * @author xzl
 * @date 2025-05-21
 */
public interface IJkProductWarehouseService {

    /**
     * 查询产品仓库
     *
     * @param productId 主键
     * @return 产品仓库
     */
    JkProductWarehouseVo queryById(Long productId);

    /**
     * 分页查询产品仓库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 产品仓库分页列表
     */
    TableDataInfo<JkProductWarehouseVo> queryPageList(JkProductWarehouseBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的产品仓库列表
     *
     * @param bo 查询条件
     * @return 产品仓库列表
     */
    List<JkProductWarehouseVo> queryList(JkProductWarehouseBo bo);

    /**
     * 新增产品仓库
     *
     * @param bo 产品仓库
     * @return 是否新增成功
     */
    Boolean insertByBo(JkProductWarehouseBo bo);

    /**
     * 修改产品仓库
     *
     * @param bo 产品仓库
     * @return 是否修改成功
     */
    Boolean updateByBo(JkProductWarehouseBo bo);

    /**
     * 校验并批量删除产品仓库信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
