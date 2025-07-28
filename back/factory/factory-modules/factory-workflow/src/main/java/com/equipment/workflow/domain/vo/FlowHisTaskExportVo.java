package com.equipment.workflow.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 历史任务视图
 *
 * @author xzl
 */
@Data
public class FlowHisTaskExportVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 订单合同编号
     */
    @ExcelProperty(value = "合同编号", index = 0)
    private String contractNumber;
    /**
     * 订单名称
     */
    @ExcelProperty(value = "产品名称", index = 1)
    private String productName;
    /**
     * 申请数量
     */
    @ExcelProperty(value = "申请数量", index = 3)
    private Integer applicantNum;
    /**
     * 任务名称
     */
    @ExcelProperty(value = "任务名称", index = 2)
    private String schemeName;
    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间" , index = 8)
    private Date createTime;
    /**
     * 审批者
     */
    @ExcelProperty(value = "审批人" , index = 5)
    @Translation(type = TransConstant.USER_ID_TO_NICKNAME, mapper = "approver")
    private String approveName;

    /**
     * 流程状态
     */
    @ExcelProperty(value = "流程状态" , index = 6,converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "wf_business_status")
    private String flowStatus;

    /**
     * 审批意见
     */
    @ExcelProperty(value = "审批意见" , index = 7)
    private String message;

    /**
     * 申请人
     */
    @ExcelProperty(value = "申请人" , index = 4)
    @Translation(type = TransConstant.USER_ID_TO_NICKNAME, mapper = "createBy")
    private String createByName;
}
