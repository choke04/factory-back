package com.equipment.domain.vo;

import com.equipment.domain.JkProductWare;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;



/**
 * 生产待入库视图对象 jk_product_ware
 *
 * @author xzl
 * @date 2025-05-28
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkProductWare.class)
public class JkProductWareVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 生产记录id
     */
    @ExcelProperty(value = "生产记录id")
    private Long productSchemeId;

    /**
     * 订单ID
     */
    @ExcelProperty(value = "订单ID")
    private Long orderId;

    /**
     * 合同编号
     */
    @ExcelProperty(value = "合同编号")
    private String contractNumber;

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
     * 是否已入库
     */
    @ExcelProperty(value = "是否已入库")
    private String flag;


}
