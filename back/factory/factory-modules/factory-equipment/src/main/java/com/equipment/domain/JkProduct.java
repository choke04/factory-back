package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 产品标识对象 jk_product
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_product")
public class JkProduct extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 产品id
     */
    @TableId(value = "product_id")
    private Long productId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 删除标记（0-未删除，1-已删除）
     */
    @TableLogic
    private String delFlag;


}
