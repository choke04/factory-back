package com.equipment.domain.vo;

import com.equipment.domain.JkProductScheme;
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
 * 产品生产流程视图对象 jk_product_scheme
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkProductScheme.class)
public class JkProductSchemeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long schemeId;
    /**
     * 流程名称
     */
    @ExcelProperty(value = "流程名称")
    private String schemeName;

    /**
     * 流程工序
     */
    @ExcelProperty(value = "流程工序")
    private Long sort;

    /**
     * 流程所属产品
     */
    @ExcelProperty(value = "流程所属产品")
    private String productName;
    private Long productId;


}
