package com.equipment.service;

import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.domain.bo.JkMaterialDataBo;
import com.equipment.domain.vo.JkMaterialDataVo;

import java.util.List;

/**
 * 物料 业务层
 *
 * @author xzl
 */
public interface IJkMaterialDataService {


    TableDataInfo<JkMaterialDataVo> selectPageMaterialDataList(JkMaterialDataBo materialData, PageQuery pageQuery);

    /**
     * 根据条件分页查询物料数据
     *
     * @param materialData 物料数据信息
     * @param eq 是否精准查询
     * @return 物料数据集合信息
     */
    List<JkMaterialDataVo> selectMaterialDataList(JkMaterialDataBo materialData,boolean eq);

    /**
     * 根据物料类型和物料键值查询物料数据信息
     *
     * @param materialType  物料类型
     * @param materialValue 物料键值
     * @return 物料标签
     */
    String selectMaterialLabel(String materialType, String materialValue);

    /**
     * 根据物料数据ID查询信息
     *
     * @param materialCode 物料数据ID
     * @return 物料数据
     */
    JkMaterialDataVo selectMaterialDataById(Long materialCode);

    /**
     * 批量删除物料数据信息
     *
     * @param materialCodes 需要删除的物料数据ID
     */
    void deleteMaterialDataByIds(Long[] materialCodes);

    /**
     * 新增保存物料数据信息
     *
     * @param bo 物料数据信息
     * @return 结果
     */
    List<JkMaterialDataVo> insertMaterialData(JkMaterialDataBo bo);

    /**
     * 修改保存物料数据信息
     *
     * @param bo 物料数据信息
     * @return 结果
     */
    List<JkMaterialDataVo> updateMaterialData(JkMaterialDataBo bo);

    /**
     * 校验物料键值是否唯一
     *
     * @param material 物料数据
     * @return 结果
     */
    boolean checkMaterialDataUnique(JkMaterialDataBo material);

}
