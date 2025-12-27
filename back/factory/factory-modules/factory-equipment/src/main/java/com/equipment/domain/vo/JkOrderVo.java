package com.equipment.domain.vo;

import java.math.BigDecimal;
import java.util.Date;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.baomidou.mybatisplus.annotation.TableField;
import com.equipment.common.excel.annotation.ExcelDictFormat;
import com.equipment.common.excel.convert.ExcelDictConvert;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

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
     * 行号
     */
    @ExcelProperty(value = "行号")
    private Long line;

    /**
     * 物料号
     */
    @ExcelProperty(value = "物料号")
    private String encode;

    /**
     * 产品名称
     */
    @ExcelProperty(value = "产品名称")
    private String productName;

    /**
     * 图纸名称
     */
    @ExcelProperty(value = "图纸名称")
    private String drawingName;

    /**
     * 图纸版本
     */
    @ExcelProperty(value = "图纸版本")
    private String drawingVersion;

    /**
     * 材质
     */
    @ExcelProperty(value = "材质")
    private String rawMaterials;

    /**
     * 单个重量
     */
    @ExcelProperty(value = "单个重量")
    private BigDecimal weight;


    /**
     * 数量
     */
    @ExcelProperty(value = "订单数量")
    private Long quantity;


    /**
     * 单价
     */
    @ExcelProperty(value = "单价")
    private BigDecimal contractAmount;


    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;



    /**
     * 交货时间
     */
    @DateTimeFormat("yyyy-MM-dd")
    @ExcelProperty(value = "交货时间")
    private Date deliveryTime;

    /**
     * 经办人
     */

    private String handlerName;


    /**
     * 订单类型：1自制；2外协
     */
    @ExcelProperty(value = "订单类型", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "order_type")
    private Long orderType;


    /**
     * 发货数量
     */
    @ExcelProperty(value = "发货数量")
    private Long shipmentsNumber;
    @ExcelProperty(value = "发货时间")
    private Date shipmentsTime;


    private String handlerId;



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
     * 生产线
     */
    @ExcelProperty(value = "生产线")
    private String productionTypeName;
    private Long productionType;

    /**
     * 生产状态
     */
    @ExcelProperty(value = "生产状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "production_status")
    private String productionStatus;
    /**
     * 生产状态历史ID
     */
    private Long productionStatusHistoryId;

    /**
     * 附件_url
     */
    @ExcelProperty(value = "附件")
    private String attachmentUrl;

    /**
     * 开票数量
     */
    @ExcelProperty(value = "开票数量")
    private Long payNumber;

    /**
     * 开票金额
     */
    @ExcelProperty(value = "开票金额")
    private BigDecimal payMoney;
    /**
     * 付款截止时间
     */
    private Date payMoneyTime;

    private Date createTime;
    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 发货单价
     */
    private BigDecimal shipmentsPrice;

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
    @ExcelProperty(value = "原材料附件")
    private String rawMaterialsUrl;
    /*
     * 成品附件
     * */
    private String finishedProductFile;

    /*
     * 成品附件url
     * */
    @ExcelProperty(value = "成品附件")
    private String finishedProductUrl;


    /**
     * 检验数量
     * */
    @ExcelProperty(value = "检验数量")
    private Long checkNumber;
    /**
     * 检验未通过数量
     */
    private Long checkNoNumber;

    /**
     * 库存
     */
    private Long inventoryQuantity;

    /**
     * 采购数量
     * */
    private Long byNumber;

    private String schemeApplicantList;
    private String applicantNameList;


}
