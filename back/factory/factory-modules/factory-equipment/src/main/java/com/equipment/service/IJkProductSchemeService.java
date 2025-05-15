package com.equipment.service;

import com.equipment.domain.vo.JkProductSchemeVo;
import com.equipment.domain.bo.JkProductSchemeBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 产品生产流程Service接口
 *
 * @author xzl
 * @date 2025-05-15
 */
public interface IJkProductSchemeService {

    /**
     * 查询产品生产流程
     *
     * @param schemeId 主键
     * @return 产品生产流程
     */
    JkProductSchemeVo queryById(Long schemeId);

    /**
     * 分页查询产品生产流程列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 产品生产流程分页列表
     */
    TableDataInfo<JkProductSchemeVo> queryPageList(JkProductSchemeBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的产品生产流程列表
     *
     * @param bo 查询条件
     * @return 产品生产流程列表
     */
    List<JkProductSchemeVo> queryList(JkProductSchemeBo bo);

    /**
     * 新增产品生产流程
     *
     * @param bo 产品生产流程
     * @return 是否新增成功
     */
    Boolean insertByBo(JkProductSchemeBo bo);

    /**
     * 修改产品生产流程
     *
     * @param bo 产品生产流程
     * @return 是否修改成功
     */
    Boolean updateByBo(JkProductSchemeBo bo);

    /**
     * 校验并批量删除产品生产流程信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
