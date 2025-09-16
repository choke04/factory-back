package com.equipment.service;

import com.equipment.domain.vo.JkCompanyVo;
import com.equipment.domain.bo.JkCompanyBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 成品采购公司Service接口
 *
 * @author xzl
 * @date 2025-09-16
 */
public interface IJkCompanyService {

    /**
     * 查询成品采购公司
     *
     * @param companyId 主键
     * @return 成品采购公司
     */
    JkCompanyVo queryById(Long companyId);

    /**
     * 分页查询成品采购公司列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 成品采购公司分页列表
     */
    TableDataInfo<JkCompanyVo> queryPageList(JkCompanyBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的成品采购公司列表
     *
     * @param bo 查询条件
     * @return 成品采购公司列表
     */
    List<JkCompanyVo> queryList(JkCompanyBo bo);

    /**
     * 新增成品采购公司
     *
     * @param bo 成品采购公司
     * @return 是否新增成功
     */
    Boolean insertByBo(JkCompanyBo bo);

    /**
     * 修改成品采购公司
     *
     * @param bo 成品采购公司
     * @return 是否修改成功
     */
    Boolean updateByBo(JkCompanyBo bo);

    /**
     * 校验并批量删除成品采购公司信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
