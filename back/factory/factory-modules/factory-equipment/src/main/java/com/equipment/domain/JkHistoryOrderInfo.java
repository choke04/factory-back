package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import com.equipment.config.ArrayTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;

/**
 * 订单历史记录对象 jk_history_order_info
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value ="jk_history_order_info",autoResultMap = true)
public class JkHistoryOrderInfo extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 历史id
     */
    @TableId(value = "history_id")
    private Long historyId;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 流程id
     */
    private Long schemeId;

    /**
     * 流程审核人
     */
    private Long schemeAuditor;


    /**
     * 默认申请人
     */
    @TableField(value = "scheme_applicant",typeHandler = ArrayTypeHandler.class,jdbcType = JdbcType.ARRAY)
    private Long[] schemeApplicant;

    /**
     * 流程顺序
     */
    private Integer sort;
    /**
     * 流程名称
     */
    private String schemeName;

    /**
     * 是否启用（0-不启用，1-启用）
     */
    private String isEnable;
    /**
     * 产品需求数量
     */
    private Long productNum;

    /**
     * 删除标记（0-未删除，1-已删除）
     */
    @TableLogic
    private String delFlag;
}
