package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 流程实例视图
 *
 * @author xzl
 */
@Data
public class JkMyAgentInfoVo {

    /**
     * applicant_id
     */
    private Long applicantId;
    /**
     * 订单id
     */
    private Long orderId;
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
     * 申请附件
     */
    private String applicantOssId;
    /**
     * 申请凭证Url
     */
    @Translation(type = TransConstant.OSS_ID_TO_URL, mapper = "applicantOssId")
    private String applicantOssUrl;

    /**
     * 审核附件
     */
    private String auditOssId;
    /**
     * 审核凭证Url
     */
    @Translation(type = TransConstant.OSS_ID_TO_URL, mapper = "auditOssId")
    private String auditOssUrl;
    /**
     * 审核原因
     */
    private String auditReason;
    /**
     *  流程状态
     */
    @ExcelProperty(value = "流程状态",order = 6, converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "wf_business_status")

    private String flowStatus;
    /**
     * 签名
     */
    private String auditSignature;
    /**
     * 申请人签名
     */
    private String applicantSignature;

    /**
     * 申请时间
     */
    private Date applicantTime;
    /**
     * 任务名称
     */
    @ExcelProperty(value = "当前流程",order = 3)
    private String schemeName;
    /**
     * 任务id
     */
    private Long historySchemeId;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "申请时间",order = 6)
    private Date createTime;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 删除标记
     */
    private String delFlag;

    /**
     * 申请人
     */
    private String applicantName;

    /**
     * 物料编码
     */
    private String encode;
    /**
     * 审核人
     */
    private String auditName;
}
