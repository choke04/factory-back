package com.equipment.domain.bo;

import com.equipment.domain.JkWarehouse;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 材料仓库业务对象 jk_warehouse
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkWarehouse.class, reverseConvertGenerate = false)
public class JkWarehouseBo extends BaseEntity {

    /**
     * 材料id
     */
    @NotNull(message = "材料id不能为空", groups = { EditGroup.class })
    private Long materialId;

    /**
     * 材料编码
     */
    private String materialCode;

    /**
     * 材料名称
     */
    private String materialName;

    /**
     * 材料分类
     */
    private String materialType;

    /**
     * 库存数量
     */
    private String inventoryQuantity;

    /**
     * 备注
     */
    private String remark;


}
