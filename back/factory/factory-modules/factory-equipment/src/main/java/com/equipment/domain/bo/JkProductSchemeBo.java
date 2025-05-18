package com.equipment.domain.bo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkProductScheme;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import org.apache.ibatis.type.JdbcType;

import java.util.List;

/**
 * 产品生产流程业务对象 jk_product_scheme
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkProductScheme.class, reverseConvertGenerate = false)
@TableName(autoResultMap = true)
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
    private Integer sort;

    /**
     * 流程所属产品
     */
    @NotNull(message = "流程所属产品不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long productId;

    /**
     * 默认申请人
     */
    @NotNull(message = "默认申请人不能为空", groups = { AddGroup.class, EditGroup.class })
    @TableField(value = "default_applicant",typeHandler = ArrayTypeHandler.class,jdbcType = JdbcType.ARRAY)
    private Long[] defaultApplicant;

    /**
     * 默认审核人
     */
    @NotNull(message = "默认审核人不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long defaultAuditor;

}
