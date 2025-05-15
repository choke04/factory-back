package com.equipment.domain.bo;

import com.equipment.domain.JkProductScheme;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

/**
 * 产品生产流程业务对象 jk_product_scheme
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkProductScheme.class, reverseConvertGenerate = false)
public class JkProductSchemeBo extends BaseEntity {

    private Long schemeId;
    /**
     * 流程名称
     */
    @NotBlank(message = "流程名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String schemeName;

    /**
     * 流程工序
     */
    @NotNull(message = "流程工序不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long sort;

    /**
     * 流程所属产品
     */
    @NotNull(message = "流程所属产品不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long productId;


}
