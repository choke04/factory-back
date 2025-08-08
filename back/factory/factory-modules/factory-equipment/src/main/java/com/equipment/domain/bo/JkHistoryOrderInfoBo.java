package com.equipment.domain.bo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;
import org.apache.ibatis.type.JdbcType;

/**
 * 订单历史记录业务对象 jk_history_order_info
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkHistoryOrderInfo.class, reverseConvertGenerate = false)
@TableName(autoResultMap = true)
public class JkHistoryOrderInfoBo extends BaseEntity {

    /**
     * 历史id
     */
    @NotNull(message = "历史id不能为空", groups = { EditGroup.class })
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
}
