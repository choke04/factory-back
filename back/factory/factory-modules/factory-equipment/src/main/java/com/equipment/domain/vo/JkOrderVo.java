package com.equipment.domain.vo;

import java.math.BigDecimal;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.domain.JkOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;


/**
 * 俊凯-订单视图对象 jk_order
 *
 * @author xzl
 * @date 2025-05-14
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkOrder.class)
public class JkOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 合同编号
     */
    @ExcelProperty(value = "合同编号")
    private String contractNumber;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String productName;

    /**
     * 数量
     */
    @ExcelProperty(value = "订单数量")
    private Long quantity;

    /**
     * 单个重量
     */
    @ExcelProperty(value = "单个重量")
    private Long weight;

    /**
     * 发货数量
     */
    @ExcelProperty(value = "发货数量")
    private Long shipmentsNumber;

    /**
     * 经办人
     */
    @ExcelProperty(value = "经办人")

    private String handlerName;

    private String handlerId;


    /**
     * 原材料
     */
    @ExcelProperty(value = "原材料")
    private String rawMaterials;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private String encode;

    /**
     * 交货时间
     */
    @ExcelProperty(value = "交货时间")
    private Date deliveryTime;

    /**
     * 合同金额
     */
    @ExcelProperty(value = "合同金额")
    private BigDecimal contractAmount;

    /**
     * 附件id
     */
    private String attachment;

    /**
     * 审核人
     */
    @ExcelProperty(value = "审核人")
    private String reviewer;
    private String reviewerId;

    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    private String reviewStatus;

    /**
     * 订单状态
     */
    @ExcelProperty(value = "订单状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "order_status")
    private Long orderStatus;

    /**
     * 订单类型：1自制；2外协
     */
    @ExcelProperty(value = "订单类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "order_type")
    private Long orderType;

    /**
     * 生产类型
     */
    @ExcelProperty(value = "生产类型")
    private String productionTypeName;
    private Long productionType;

    /**
     * 生产状态
     */
    private String productionStatus;

    /**
     * 附件_url
     */
    @ExcelProperty(value = "附件")
    private String attachmentUrl;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 开票金额
     */
    private Long payMoney;
    /**
     * 付款截止时间
     */
    private Date payMoneyTime;
    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 发货单价
     */
    private BigDecimal shipmentsPrice;


}
