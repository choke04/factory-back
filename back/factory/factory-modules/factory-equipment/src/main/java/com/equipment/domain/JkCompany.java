package com.equipment.domain;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 成品采购公司对象 jk_company
 *
 * @author xzl
 * @date 2025-09-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_company")
public class JkCompany extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 公司id
     */
    @TableId(value = "company_id")
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 单价
     */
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
