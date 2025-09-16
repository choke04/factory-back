package com.equipment.domain.bo;

import com.equipment.domain.JkProductWare;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 生产待入库业务对象 jk_product_ware
 *
 * @author xzl
 * @date 2025-05-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkProductWare.class, reverseConvertGenerate = false)
public class JkProductWareBo extends BaseEntity {

    /**
     * 生产记录id
     */
    @NotNull(message = "生产记录id不能为空", groups = { EditGroup.class })
    private Long productSchemeId;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long orderId;

    /**
     * 合同编号
     */
    @NotBlank(message = "合同编号不能为空", groups = { AddGroup.class, EditGroup.class })
    private String contractNumber;

    private String encode;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String productName;

    /**
     * 数量
     */
    @NotNull(message = "数量不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long quantity;

    /**
     * 是否已入库
     */
    private String flag;


}
