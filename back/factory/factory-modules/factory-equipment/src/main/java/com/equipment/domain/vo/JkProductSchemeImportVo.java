package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkProductScheme;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;
import java.io.Serializable;


/**
 * 产品生产流程视图对象 jk_product_scheme
 *
 * @author xzl
 * @date 2025-05-15
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkProductScheme.class)
@TableName(autoResultMap = true)
public class JkProductSchemeImportVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 流程名称
     */
    @ExcelProperty(value = "流程名称" , order = 2)
    private String schemeName;

    /**
     * 流程工序
     */
    @ExcelProperty(value = "流程工序" , order = 3)
    private Integer sort;

    /**
     * 流程所属产品
     */
    @ExcelProperty(value = "产品名称" , order = 1)
    private String productName;

    /**
     * 行号
     */
    @ExcelProperty(value = "行号")
    private long line;
}
