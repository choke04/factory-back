package com.equipment.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 生产审核数据对象 jk_agent_info
 *
 * @author xzl
 * @date 2025-05-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_agent_info")
public class JkAgentInfo extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 申请id
     */
    @TableId(value = "applicant_id")
    private Long applicantId;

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
     * 申请时间
     */
    private Date applicantTime;

    /**
     * 审核状态
     */
    private String auditStatus;

    /**
     * 审核凭证
     */
    private Long auditOssId;

    /**
     * 审核凭证url
     */
    private String auditOssUrl;

    /**
     * 审核人id
     */
    private Long auditUserId;

    /**
     * 审核时间
     */
    private Date auditTime;

    /**
     * 审核原因
     */
    private String auditReason;

    /**
     * 删除标记
     */
    @TableLogic
    private String delFlag;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单id
     */
    private Long orderId;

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
    private String encode;

    /**
     * 单价
     * */
    private BigDecimal price;

    /**
     * 总价
     * */
    private BigDecimal prices;
}
