package com.equipment.domain.bo;


import com.equipment.domain.JkCompany;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 成品采购公司业务对象 jk_company
 *
 * @author xzl
 * @date 2025-09-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkCompany.class, reverseConvertGenerate = false)
public class JkCompanyBo extends BaseEntity {

    /**
     * 公司id
     */
    @NotNull(message = "公司id不能为空", groups = { EditGroup.class })
    private Long companyId;

    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String companyName;

    /**
     * 单价
     */
    @NotNull(message = "单价不能为空", groups = { AddGroup.class, EditGroup.class })
    private BigDecimal unitPrice;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 物料编码
     */
    private String encode;

    /**
     * 报价时间
     */
    private Date dateTime;

    /**
     * 附件id
     */
    private String attachment;

    /**
     * 报价清单
     */
    private String attachmentUrl;


}
