package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import com.equipment.system.domain.SysDictData;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 流程实例视图
 *
 * @author xzl
 */
@Data
@AutoMapper(target = JkMyAgentInfoVo.class, reverseConvertGenerate = false)
public class JkMyAgentInfoExportVo {
    /**
     * 订单合同编号
     */
    @ExcelProperty(value = "合同编号" , order = 1)
    private String contractNumber;
    /**
     * 订单名称
     */
    @ExcelProperty(value = "产品名称",order = 2)
    private String productName;
    /**
     * 申请数量
     */
    @ExcelProperty(value = "申请数量",order = 4)
    private Integer applicantNum;
    /**
     * 审核原因
     */
    @ExcelProperty(value = "复核原因",order = 10)
    private String auditReason;
    /**
     *  流程状态
     */
    @ExcelProperty(value = "流程状态",order = 8, converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "wf_business_status")
    private String flowStatus;
    /**
     * 申请时间
     */
    @ExcelProperty(value = "申请时间",order = 7)
    private Date applicantTime;
    /**
     * 任务名称
     */
    @ExcelProperty(value = "当前流程",order = 3)
    private String schemeName;
    /**
     * 申请人
     */
    @ExcelProperty(value = "申请人",order = 6)
    private String applicantName;
    /**
     * 审核人
     */
    @ExcelProperty(value = "复核人",order = 9)
    private String auditName;
    /**
     * 价格
     */
    @ExcelProperty(value = "价格",order = 5)
    private BigDecimal price;
}
