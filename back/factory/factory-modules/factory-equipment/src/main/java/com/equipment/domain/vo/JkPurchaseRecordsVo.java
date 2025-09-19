package com.equipment.domain.vo;

import com.equipment.domain.JkPurchaseRecords;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;



/**
 * 采购记录视图对象 jk_purchase_records
 *
 * @author xzl
 * @date 2025-05-22
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkPurchaseRecords.class)
public class JkPurchaseRecordsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 采购记录id
     */
    private Long purchaseRecordsId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 合同编号
     */
    @ExcelProperty(value = "合同编号")
    private String contractNumber;

    /**
     * 物料号
     */
    @ExcelProperty(value = "物料号")
    private String encode;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String productName;

    /**
     * 数量
     */
    @ExcelProperty(value = "数量")
    private Long quantity;

    /**
     * 公司名称
     */
    @ExcelProperty(value = "公司名称")
    private String companyName;

    /**
     * 单价
     */
    @ExcelProperty(value = "单价")
    private BigDecimal unitPrice;

    /**
     * 总价
     */
    @ExcelProperty(value = "总价")
    private BigDecimal price;

    /**
     * 是否入库
     */
    @ExcelProperty(value = "是否入库")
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
