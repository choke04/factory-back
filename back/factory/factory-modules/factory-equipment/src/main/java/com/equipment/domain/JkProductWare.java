package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 生产待入库对象 jk_product_ware
 *
 * @author xzl
 * @date 2025-05-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_product_ware")
public class JkProductWare extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 生产记录id
     */
    @TableId(value = "product_scheme_id")
    private Long productSchemeId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 合同编号
     */
    private String contractNumber;

    private String encode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 数量
     */
    private Long quantity;

    /**
     * 是否已入库
     */
    private String flag;


}
