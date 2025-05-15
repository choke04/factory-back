package com.equipment.domain.bo;

import com.equipment.domain.JkProduct;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 产品标识业务对象 jk_product
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkProduct.class, reverseConvertGenerate = false)
public class JkProductBo extends BaseEntity {

    /**
     * 产品id
     */
    @NotNull(message = "产品id不能为空", groups = { EditGroup.class })
    private Long productId;

    /**
     * 产品名称
     */
    private String productName;


}
