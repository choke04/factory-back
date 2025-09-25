package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.domain.JkOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 俊凯-订单视图对象 jk_order
 *
 * @author xzl
 * @date 2025-05-14
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkOrder.class)
public class JkOrderImportVo implements Serializable {

    /**
     * 合同编号
     */
    @ExcelProperty(value = "合同编号")
    private String contractNumber;

    /**
     * 行号
     */
    @ExcelProperty(value = "行号")
    private long line;

    /**
     * 物料号
     */
    @ExcelProperty(value = "物料号")
    private String encode;

    /**
     * 产品名称
     */
    @ExcelProperty(value = "产品名称")
    private String productName;

    /**
     * 图纸名称
     */
    @ExcelProperty(value = "图纸名称")
    private String drawingName;

    /**
     * 图纸版本
     */
    @ExcelProperty(value = "图纸版本")
    private String drawingVersion;

    /**
     * 材质
     */
    @ExcelProperty(value = "材质")
    private String rawMaterials;

    /**
     * 单个重量
     */
    @ExcelProperty(value = "单个重量")
    private BigDecimal weight;


    /**
     * 数量
     */
    @ExcelProperty(value = "订单数量")
    private Long quantity;


    /**
     * 单价
     */
    @ExcelProperty(value = "单价")
    private BigDecimal contractAmount;


    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;



    /**
     * 交货时间
     */
    @DateTimeFormat("yyyy-MM-dd")
    @ExcelProperty(value = "交货时间")
    private Date deliveryTime;


    /**
     * 订单类型：1自制；2外协
     */
    @ExcelProperty(value = "订单类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "order_type")
    private Long orderType;

    /**
     * 经办人
     */
    @ExcelProperty(value = "经办人")
    private String handlerName;

    /**
     * 审核人
     */
    @ExcelProperty(value = "审核人")
    private String reviewer;


}
