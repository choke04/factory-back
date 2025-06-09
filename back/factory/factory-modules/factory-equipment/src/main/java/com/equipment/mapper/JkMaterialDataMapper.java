package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import com.equipment.domain.JkMaterialData;
import com.equipment.domain.vo.JkMaterialDataVo;


import java.util.List;

/**
 * 物料表 数据层
 *
 * @author xzl
 */
public interface JkMaterialDataMapper extends BaseMapperPlus<JkMaterialData, JkMaterialDataVo> {

    /**
     * 根据物料类型查询物料数据列表
     *
     * @param materialType 物料类型
     * @return 符合条件的物料数据列表
     */
    default List<JkMaterialDataVo> selectMaterialDataByType(String materialType) {
        return selectVoList(
            new LambdaQueryWrapper<JkMaterialData>()
                .eq(JkMaterialData::getMaterialType, materialType)
                .orderByAsc(JkMaterialData::getMaterialSort));
    }
}
