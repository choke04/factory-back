package com.equipment.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 采购记录对象 jk_purchase_records
 *
 * @author xzl
 * @date 2025-05-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_purchase_records")
public class JkPurchaseRecords extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 采购记录id
     */
    @TableId(value = "purchase_records_id")
    private Long purchaseRecordsId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 合同编号
     */
    private String contractNumber;

    /**
     * 物料号
     */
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
     * 公司名称
     */
    private String companyName;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 总价
     */
    private BigDecimal price;

    /**
     * 是否入库
     */
    private String flag;


    /*
     * 成品附件
     * */
    private String finishedProductFile;

    /*
     * 成品附件url
     * */
    private String finishedProductUrl;

}
