package com.equipment.service;

import com.equipment.domain.vo.JkProductWareVo;
import com.equipment.domain.bo.JkProductWareBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 生产待入库Service接口
 *
 * @author xzl
 * @date 2025-05-28
 */
public interface IJkProductWareService {

    /**
     * 查询生产待入库
     *
     * @param productSchemeId 主键
     * @return 生产待入库
     */
    JkProductWareVo queryById(Long productSchemeId);

    /**
     * 分页查询生产待入库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 生产待入库分页列表
     */
    TableDataInfo<JkProductWareVo> queryPageList(JkProductWareBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的生产待入库列表
     *
     * @param bo 查询条件
     * @return 生产待入库列表
     */
    List<JkProductWareVo> queryList(JkProductWareBo bo);

    /**
     * 新增生产待入库
     *
     * @param bo 生产待入库
     * @return 是否新增成功
     */
    Boolean insertByBo(JkProductWareBo bo);

    /**
     * 修改生产待入库
     *
     * @param bo 生产待入库
     * @return 是否修改成功
     */
    Boolean updateByBo(JkProductWareBo bo);

    /**
     * 校验并批量删除生产待入库信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
