package com.equipment.service;

import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.domain.bo.JkAgentInfoBo;
import com.equipment.domain.vo.JkAgentInfoVo;
import com.equipment.domain.vo.JkMyAgentInfoVo;

import java.util.Collection;
import java.util.List;

/**
 * 生产审核数据Service接口
 *
 * @author xzl
 * @date 2025-05-20
 */
public interface IJkAgentInfoService {

    /**
     * 查询生产审核数据
     *
     * @param applicantId 主键
     * @return 生产审核数据
     */
    JkAgentInfoVo queryById(Long applicantId);

    /**
     * 分页查询生产审核数据列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 生产审核数据分页列表
     */
    TableDataInfo<JkAgentInfoVo> queryPageList(JkAgentInfoBo bo, PageQuery pageQuery);
    TableDataInfo<JkAgentInfoVo> queryPageAuditList(JkAgentInfoBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的生产审核数据列表
     *
     * @param bo 查询条件
     * @return 生产审核数据列表
     */
    List<JkAgentInfoVo> queryList(JkAgentInfoBo bo);

    /**
     * 新增生产审核数据
     *
     * @param bo 生产审核数据
     * @return 是否新增成功
     */
    Boolean insertByBo(JkAgentInfoBo bo);

    /**
     * 修改生产审核数据
     *
     * @param bo 生产审核数据
     * @return 是否修改成功
     */
    JkAgentInfoVo updateByBo(JkAgentInfoBo bo);

    /**
     * 校验并批量删除生产审核数据信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    TableDataInfo<JkMyAgentInfoVo> selectMyDocument(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery);
    TableDataInfo<JkMyAgentInfoVo> selectMyAudit(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery);

    TableDataInfo<JkMyAgentInfoVo> selectAllAudit(JkAgentInfoBo bo, PageQuery pageQuery);
}
