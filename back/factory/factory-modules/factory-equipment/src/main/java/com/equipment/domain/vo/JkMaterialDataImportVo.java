package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.domain.JkOrder;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class JkMaterialDataImportVo implements Serializable {

    /**
     * 物料号
     */
    @ExcelProperty(value = "物料号")
    private String materialType;

    /**
     * 流程名称
     */
    @ExcelProperty(value = "流程名称")
    private String materialLabel;

    /**
     * 物料键值
     */
    @ExcelProperty(value = "工价")
    private BigDecimal materialValue;

    /**
     * 物料排序
     */
    @ExcelProperty(value = "排序")
    private Integer materialSort;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
