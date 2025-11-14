package com.equipment.domain.bo;

import com.equipment.domain.JkPurchaseRecords;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * 采购记录业务对象 jk_purchase_records
 *
 * @author xzl
 * @date 2025-05-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkPurchaseRecords.class, reverseConvertGenerate = false)
public class JkPurchaseRecordsBo extends BaseEntity {

    /**
     * 采购记录id
     */
    @NotNull(message = "采购记录id不能为空", groups = { EditGroup.class })
    private Long purchaseRecordsId;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long orderId;

    /**
     * 合同编号
     */
    @NotBlank(message = "合同编号不能为空", groups = { AddGroup.class, EditGroup.class })
    private String contractNumber;

    /**
     * 物料号
     */
    private String encode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 数量
     */
    private Long quantity;

    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String companyName;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 总价
     */
    private BigDecimal price;

    /**
     * 是否入库
     */
    private String flag;

    /*
     * 成品附件
     * */
    private String finishedProductFile;

    /*
     * 成品附件url
     * */
    private String finishedProductUrl;

    /**
     * 订单状态
     */
    private Long orderStatus;
}
