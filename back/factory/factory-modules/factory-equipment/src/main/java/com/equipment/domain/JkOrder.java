package com.equipment.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.util.Date;

import java.io.Serial;

/**
 * 俊凯-订单对象 jk_order
 *
 * @author xzl
 * @date 2025-05-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_order")
public class JkOrder extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(value = "order_id")
    private Long orderId;

    /**
     * 合同编号
     */
    private String contractNumber;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 数量
     */
    private Long quantity;

    /**
     * 数量
     */
    private Long shipmentsNumber;

    /**
     * 经办人
     */
    private String handlerId;
    private String handlerName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 材质
     */
    private String rawMaterials;

    /**
     * 物料号
     */
    private String encode;

    /**
     * 交货时间
     */
    private Date deliveryTime;

    /**
     * 单价
     */
    private BigDecimal contractAmount;

    /**
     * 附件id
     */
    private String attachment;

    /**
     * 图纸名称
     */
    private String drawingName;

    /**
     * 图纸版本
     */
    private String drawingVersion;

    /**
     * 审核人
     */
    private String reviewer;
    private String reviewerId;

    /**
     * 审核状态
     */
    private String reviewStatus;

    /**
     * 订单状态
     */
    private Long orderStatus;

    /**
     * 订单类型：1自制；2外协
     */
    private Long orderType;

    /**
     * 生产线
     */
    private Long productionType;

    /**
     * 生产状态
     */
    private String productionStatus;
    /**
     * 生产状态历史ID
     */
    private Long productionStatusHistoryId;

    /**
     * 附件_url
     */
    private String attachmentUrl;

    /**
     * 开票数量
     */
    private Long payNumber;
    /**
     * 开票金额
     */
    private BigDecimal payMoney;
    /**
     * 付款截止时间
     */
    private Date payMoneyTime;

    /**
     * 单个重量
     */
    private BigDecimal weight;
    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 发货单价
     */
    private BigDecimal shipmentsPrice;
    /**
     * 发货时间
     */
    private Date shipmentsTime;
    /**
     * 行号
     */
    private Long line;

    /**
     * 加急
     */
    private String flag;
    /**
     * 加急时间
     */
    private Date flagTime;

    /*
     * 原材料附件
     * */
    private String rawMaterialsFile;

    /*
     * 原材料附件url
     * */
    private String rawMaterialsUrl;
    /*
     * 成品附件
     * */
    private String finishedProductFile;

    /*
     * 成品附件url
     * */
    private String finishedProductUrl;

    /**
     * 检验数量
     * */
    private Long checkNumber;
    /**
     * 检验未通过数量
     */
    private Long checkNoNumber;

    /**
     * 采购数量
     * */
    private Long byNumber;

    /**
     * 可采购数量
     * */
    private Long checkByNum;

}
