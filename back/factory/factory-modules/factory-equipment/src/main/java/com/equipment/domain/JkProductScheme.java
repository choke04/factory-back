package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 产品生产流程对象 jk_product_scheme
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_product_scheme")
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
    private Long sort;

    /**
     * 流程所属产品
     */
    private Long productId;


}
