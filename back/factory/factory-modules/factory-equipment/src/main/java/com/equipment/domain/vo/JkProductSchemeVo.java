package com.equipment.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkProductScheme;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;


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
public class JkProductSchemeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long schemeId;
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
    private Long productId;

    /**
     * 默认申请人
     */
    private String defaultApplicantList;
    @TableField(value = "default_applicant",typeHandler = ArrayTypeHandler.class,jdbcType = JdbcType.ARRAY)
    private Long[] defaultApplicant;

    /**
     * 默认申请人姓名
     */
    private String defaultApplicantNameList;

    /**
     * 默认审核人
     */
    private Long defaultAuditor;

    /**
     * 默认审核人姓名
     */
    private String defaultAuditorName;
}
