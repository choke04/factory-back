package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import com.equipment.domain.JkAgentInfo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 生产审核数据视图对象 jk_agent_info
 *
 * @author xzl
 * @date 2025-05-20
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkAgentInfo.class)
public class JkAgentInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 申请id
     */
    @ExcelProperty(value = "申请id")
    private Long applicantId;

    /**
     * 流程id
     */
    @ExcelProperty(value = "流程id")
    private Long historySchemeId;
    /**
     * 流程状态
     */
    @ExcelProperty(value = "流程状态" , index = 6,converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "wf_business_status")
    private String flowStatus;
    /**
     * 申请数量
     */
    @ExcelProperty(value = "申请数量")
    private Integer applicantNum;

    /**
     * 单件重量
     */
    @ExcelProperty(value = "单件重量")
    private BigDecimal applicantWeight;

    /**
     * 总重量
     */
    @ExcelProperty(value = "总重量")
    private BigDecimal applicantTotalWeight;

    /**
     * 申请凭证
     */
    @ExcelProperty(value = "申请凭证")
    private Long applicantOssId;

    /**
     * 申请凭证Url
     */
    @Translation(type = TransConstant.OSS_ID_TO_URL, mapper = "applicantOssId")
    private String applicantOssUrl;

    /**
     * 申请人id
     */
    @ExcelProperty(value = "申请人id")
    private Long applicantUserId;

    /**
     * 申请时间
     */
    @ExcelProperty(value = "申请时间")
    private Date applicantTime;

    /**
     * 计划名称
     */
    @ExcelProperty(value = "计划名称")
    private String schemeName;

    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    private String auditStatus;

    /**
     * 审核凭证
     */
    private Long auditOssId;

    /**
     * 申请凭证Url
     */
    private String auditOssUrl;

    /**
     * audit_user_id
     */
    @ExcelProperty(value = "审核人id")
    private Long auditUserId;
    /**
     * 审核原因
     */
    private String auditReason;
    /**
     * audit_time
     */
    @ExcelProperty(value = "审核时间")
    private Date auditTime;

    /**
     * 订单id
     */
    @ExcelProperty(value = "订单id")
    private Long orderId;

    /**
     * 订单编号
     */
    @ExcelProperty(value = "订单编号")
    private String contractNumber;
    /**
     * 产品名称
     */
    @ExcelProperty(value = "产品名称")
    private String productName;
    /**
     * 签名
     */
    private String auditSignature;
    /**
     * 申请人签名
     */
    private String applicantSignature;

    /**
     * 物料编码
     * */
    @ExcelProperty(value = "物料编码")
    private String encode;

    /**
     * 单价
     * */
    @ExcelProperty(value = "单价")
    private BigDecimal price;

    /**
     * 总价
     * */
    @ExcelProperty(value = "总价")
    private BigDecimal prices;


}
