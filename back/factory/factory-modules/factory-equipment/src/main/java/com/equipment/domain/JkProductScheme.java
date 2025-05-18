package com.equipment.domain;

import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import com.equipment.config.ArrayTypeHandler;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;
import java.util.List;

/**
 * 产品生产流程对象 jk_product_scheme
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value ="jk_product_scheme",autoResultMap = true)
public class JkProductScheme extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 流程id
     */
    @TableId(value = "scheme_id")
    private Long schemeId;

    /**
     * 流程名称
     */
    private String schemeName;

    /**
     * 删除标记（0-未删除，1-已删除）
     */
    @TableLogic
    private String delFlag;

    /**
     * 流程工序
     */
    private Integer sort;

    /**
     * 流程所属产品
     */
    private Long productId;

    /**
     * 默认申请人
     */
    @TableField(value = "default_applicant",typeHandler = ArrayTypeHandler.class,jdbcType = JdbcType.ARRAY)
    private Long[] defaultApplicant;

    /**
     * 默认审核人
     */
    private Long defaultAuditor;

}
