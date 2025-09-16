package com.equipment.domain.bo;

import com.equipment.domain.JkProductWarehouse;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 产品仓库业务对象 jk_product_warehouse
 *
 * @author xzl
 * @date 2025-05-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkProductWarehouse.class, reverseConvertGenerate = false)
public class JkProductWarehouseBo extends BaseEntity {

    /**
     * 产品id
     */
    @NotNull(message = "产品id不能为空", groups = { EditGroup.class })
    private Long productId;

    /**
     * 产品编码
     */
    private String productCode;

    /**
     * 产品名称
     */
    @NotBlank(message = "产品名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String productName;

    /**
     * 产品分类
     */
    private String productType;

    /**
     * 库存数量
     */
    @NotBlank(message = "库存数量不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long inventoryQuantity;

    /**
     * 备注
     */
    private String remark;

    /**
     * 合同编号
     */
    @NotBlank(message = "合同编号不能为空", groups = { EditGroup.class })
    private String contractNumber;
    private String encode;
    private Long orderId;


}
