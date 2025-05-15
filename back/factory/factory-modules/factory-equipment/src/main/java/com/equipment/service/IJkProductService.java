package com.equipment.service;

import com.equipment.domain.vo.JkProductVo;
import com.equipment.domain.bo.JkProductBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 产品标识Service接口
 *
 * @author xzl
 * @date 2025-05-15
 */
public interface IJkProductService {

    /**
     * 查询产品标识
     *
     * @param productId 主键
     * @return 产品标识
     */
    JkProductVo queryById(Long productId);

    /**
     * 分页查询产品标识列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 产品标识分页列表
     */
    TableDataInfo<JkProductVo> queryPageList(JkProductBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的产品标识列表
     *
     * @param bo 查询条件
     * @return 产品标识列表
     */
    List<JkProductVo> queryList(JkProductBo bo);

    /**
     * 新增产品标识
     *
     * @param bo 产品标识
     * @return 是否新增成功
     */
    Boolean insertByBo(JkProductBo bo);

    /**
     * 修改产品标识
     *
     * @param bo 产品标识
     * @return 是否修改成功
     */
    Boolean updateByBo(JkProductBo bo);

    /**
     * 校验并批量删除产品标识信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
