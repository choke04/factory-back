package com.equipment.domain.vo;

import com.equipment.domain.JkCompany;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 成品采购公司视图对象 jk_company
 *
 * @author xzl
 * @date 2025-09-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkCompany.class)
public class JkCompanyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 公司id
     */
    private Long companyId;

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
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String productName;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String encode;

    /**
     * 报价时间
     */
    @ExcelProperty(value = "报价时间")
    private Date dateTime;

    /**
     * 附件id
     */
    private String attachment;

    /**
     * 报价清单
     */
    @ExcelProperty(value = "报价清单")
    private String attachmentUrl;

}
