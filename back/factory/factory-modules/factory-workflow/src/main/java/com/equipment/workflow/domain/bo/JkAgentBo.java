package com.equipment.workflow.domain.bo;

import com.equipment.common.core.validate.EditGroup;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.workflow.domain.JkAgentInfo;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 生产审核数据业务对象 jk_agent_info
 *
 * @author xzl
 * @date 2025-05-20
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkAgentInfo.class, reverseConvertGenerate = false)
public class JkAgentBo extends BaseEntity {

    /**
     * 申请id
     */
    @NotNull(message = "申请id不能为空", groups = { EditGroup.class })
    private Long applicantId;

    /**
     * 流程id
     */
    private Long historySchemeId;

    /**
     * 审核状态
     */
    private String auditStatus;

    /**
     * 审核凭证
     */
    private Long auditOssId;
    /**
     * 审核时间
     */
    private Date auditTime;
    /**
     * 审核人
     */
    private Long auditUserId;

    /**
     * 审核原因
     */
    private String auditReason;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 签名
     */
    private String auditSignature;
}
