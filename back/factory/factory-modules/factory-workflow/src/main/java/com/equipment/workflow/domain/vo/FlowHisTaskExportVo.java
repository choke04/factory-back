package com.equipment.workflow.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.equipment.common.core.utils.DateUtils;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import com.equipment.workflow.common.constant.FlowConstant;
import lombok.Data;
import org.dromara.warm.flow.core.enums.CooperateType;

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
    @ExcelProperty(value = "创建时间" , index = 9)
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
    @ExcelProperty(value = "流程状态" , index = 6)
    @ExcelDictFormat(readConverterExp = "waiting=待审核,finish=已完成,termination=已终止")
    private String flowStatus;

    /**
     * 任务状态
     */
    @ExcelProperty(value = "任务状态" , index = 7)
    @ExcelDictFormat(readConverterExp = "pass=通过,cancel=撤销,termination=终止,back=退回")
    private String flowTaskStatus;

    /**
     * 审批意见
     */
    @ExcelProperty(value = "审批意见" , index = 8)
    private String message;

    /**
     * 申请人
     */
    @ExcelProperty(value = "申请人" , index = 4)
    @Translation(type = TransConstant.USER_ID_TO_NICKNAME, mapper = "createBy")
    private String createByName;
}
