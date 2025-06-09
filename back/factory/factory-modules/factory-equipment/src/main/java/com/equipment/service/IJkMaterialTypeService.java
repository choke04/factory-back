package com.equipment.service;

import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.domain.bo.JkMaterialTypeBo;
import com.equipment.domain.vo.JkMaterialDataVo;
import com.equipment.domain.vo.JkMaterialTypeVo;

import java.util.List;

/**
 * 物料 业务层
 *
 * @author xzl
 */
public interface IJkMaterialTypeService {


    TableDataInfo<JkMaterialTypeVo> selectPageMaterialTypeList(JkMaterialTypeBo materialType, PageQuery pageQuery);

    /**
     * 根据条件分页查询物料类型
     *
     * @param materialType 物料类型信息
     * @return 物料类型集合信息
     */
    List<JkMaterialTypeVo> selectMaterialTypeList(JkMaterialTypeBo materialType);

    /**
     * 根据所有物料类型
     *
     * @return 物料类型集合信息
     */
    List<JkMaterialTypeVo> selectMaterialTypeAll();

    /**
     * 根据物料类型查询物料数据
     *
     * @param materialType 物料类型
     * @return 物料数据集合信息
     */
    List<JkMaterialDataVo> selectMaterialDataByType(String materialType);

    /**
     * 根据物料类型ID查询信息
     *
     * @param materialId 物料类型ID
     * @return 物料类型
     */
    JkMaterialTypeVo selectMaterialTypeById(Long materialId);

    /**
     * 根据物料类型查询信息
     *
     * @param materialType 物料类型
     * @return 物料类型
     */
    JkMaterialTypeVo selectMaterialTypeByType(String materialType);

    /**
     * 批量删除物料信息
     *
     * @param materialIds 需要删除的物料ID
     */
    void deleteMaterialTypeByIds(Long[] materialIds);

    /**
     * 重置物料缓存数据
     */
    void resetMaterialCache();

    /**
     * 新增保存物料类型信息
     *
     * @param bo 物料类型信息
     * @return 结果
     */
    List<JkMaterialDataVo> insertMaterialType(JkMaterialTypeBo bo);

    /**
     * 修改保存物料类型信息
     *
     * @param bo 物料类型信息
     * @return 结果
     */
    List<JkMaterialDataVo> updateMaterialType(JkMaterialTypeBo bo);

    /**
     * 校验物料类型称是否唯一
     *
     * @param materialType 物料类型
     * @return 结果
     */
    boolean checkMaterialTypeUnique(JkMaterialTypeBo materialType);
}
