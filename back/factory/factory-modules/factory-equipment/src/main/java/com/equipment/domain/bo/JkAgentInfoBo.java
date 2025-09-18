package com.equipment.domain.bo;

import com.equipment.common.core.validate.EditGroup;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.domain.JkAgentInfo;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 生产审核数据业务对象 jk_agent_info
 *
 * @author xzl
 * @date 2025-05-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkAgentInfo.class, reverseConvertGenerate = false)
public class JkAgentInfoBo extends BaseEntity {

    /**
     * 申请id
     */
    @NotNull(message = "申请id不能为空", groups = { EditGroup.class })
    private Long applicantId;

    /**
     * 合同编号
     */
    private String contractNumber;
    /**
     * 产品名称
     */
    private String productName;
    /**
     * 流程id
     */
    private Long historySchemeId;

    /**
     * 申请数量
     */
    private Integer applicantNum;

    /**
     * 单件重量
     */
    private BigDecimal applicantWeight;

    /**
     * 申请凭证
     */
    private Long applicantOssId;

    /**
     * 申请凭证url
     */
    private String applicantOssUrl;

    /**
     * 申请人id
     */
    private Long applicantUserId;
    /**
     * 审核凭证
     */
    private Long auditOssId;
    /**
     * 审核凭证
     */
    private String auditOssUrl;
    /**
     * 审核人id
     */
    private Long auditUserId;
    /**
     * 审核原因
     */
    private String auditReason;
    /**
     * 审核时间
     */
    private Date auditTime;

    /**
     * 申请时间
     */
    private Date applicantTime;

    /**
     * 流程分类id
     */
    private String category;
    /**
     * 审核状态
     */
    private String auditStatus;

    /**
     * 订单id
     */
    private Long orderId;
    /**
     * 审核人签名
     */
    private String auditSignature;
    /**
     * 申请人签名
     */
    private String applicantSignature;

    /**
     * 物料编码
     * */
    private String encode;

    /**
     * 单价
     * */
    private BigDecimal price;
    /**
     * 总价
     * */
    private BigDecimal prices;
    private List<Long> createByIds;
    /**
     * PDF
     */
    private Long pdfOssId;
}
