package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 材料仓库对象 jk_warehouse
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_warehouse")
public class JkWarehouse extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 材料id
     */
    @TableId(value = "material_id")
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
