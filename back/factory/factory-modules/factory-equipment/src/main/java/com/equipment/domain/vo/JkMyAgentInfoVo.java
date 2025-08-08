package com.equipment.domain.vo;

import com.equipment.common.translation.annotation.Translation;
import com.equipment.common.translation.constant.TransConstant;
import lombok.Data;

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
    private String contractNumber;
    /**
     * 订单名称
     */
    private String productName;
    /**
     * 申请数量
     */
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
    private String schemeName;
    /**
     * 任务id
     */
    private Long historySchemeId;

    /**
     * 创建时间
     */
    private Date createTime;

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
}
