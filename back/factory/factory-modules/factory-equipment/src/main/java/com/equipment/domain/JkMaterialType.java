package com.equipment.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.common.tenant.core.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物料类型表 sys_material_type
 *
 * @author xzl
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_material_type")
public class JkMaterialType extends TenantEntity {

    /**
     * 物料主键
     */
    @TableId(value = "material_id")
    private Long materialId;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 物料类型
     */
    private String materialType;

    /**
     * 备注
     */
    private String remark;

}
