package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 产品仓库对象 jk_product_warehouse
 *
 * @author xzl
 * @date 2025-05-21
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_product_warehouse")
public class JkProductWarehouse extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 产品id
     */
    @TableId(value = "product_id")
    private Long productId;

    /**
     * 产品编码
     */
    private String productCode;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 产品分类
     */
    private String productType;

    /**
     * 库存数量
     */
    private Long inventoryQuantity;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 合同编号
     */
    private String contractNumber;

    private String encode;


}
