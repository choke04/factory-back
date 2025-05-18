package com.equipment.service;

import com.equipment.domain.vo.JkWarehouseVo;
import com.equipment.domain.bo.JkWarehouseBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 材料仓库Service接口
 *
 * @author xzl
 * @date 2025-05-18
 */
public interface IJkWarehouseService {

    /**
     * 查询材料仓库
     *
     * @param materialId 主键
     * @return 材料仓库
     */
    JkWarehouseVo queryById(Long materialId);

    /**
     * 分页查询材料仓库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 材料仓库分页列表
     */
    TableDataInfo<JkWarehouseVo> queryPageList(JkWarehouseBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的材料仓库列表
     *
     * @param bo 查询条件
     * @return 材料仓库列表
     */
    List<JkWarehouseVo> queryList(JkWarehouseBo bo);

    /**
     * 新增材料仓库
     *
     * @param bo 材料仓库
     * @return 是否新增成功
     */
    Boolean insertByBo(JkWarehouseBo bo);

    /**
     * 修改材料仓库
     *
     * @param bo 材料仓库
     * @return 是否修改成功
     */
    Boolean updateByBo(JkWarehouseBo bo);

    /**
     * 校验并批量删除材料仓库信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
