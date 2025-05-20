package com.equipment.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkHistoryOrderInfo;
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



/**
 * 订单历史记录视图对象 jk_history_order_info
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkHistoryOrderInfo.class)
@TableName(autoResultMap = true)
public class JkHistoryOrderInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 历史id
     */
    @ExcelProperty(value = "历史id")
    private Long historyId;

    /**
     * 订单id
     */
    @ExcelProperty(value = "订单id")
    private Long orderId;

    /**
     * 流程id
     */
    @ExcelProperty(value = "流程id")
    private Long schemeId;

    /**
     * 流程审核人
     */
    @ExcelProperty(value = "流程审核人")
    private String auditorName;
    private Long schemeAuditor;

    /**
     * 默认申请人
     */
    @ExcelProperty(value = "默认申请人")
    private String applicantNameList;
    @TableField(value = "scheme_applicant",typeHandler = ArrayTypeHandler.class,jdbcType = JdbcType.ARRAY)
    private Long[] schemeApplicant;
    private String schemeApplicantList;
    /**
     * 流程顺序
     */
    @ExcelProperty(value = "流程顺序")
    private Integer sort;

    /**
     * 流程名称
     */
    @ExcelProperty(value = "流程名称")
    private String schemeName;

    /**
     * 是否启用（0-不启用，1-启用）
     */
    @ExcelProperty(value = "是否启用")
    private String isEnable;
}
