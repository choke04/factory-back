package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.config.ArrayTypeHandler;
import com.equipment.domain.JkHistoryOrderInfo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;
import java.io.Serializable;


/**
 * 订单历史记录视图对象 jk_history_order_info
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkHistoryOrderInfo.class)
@TableName(autoResultMap = true)
public class JkMyHistorySchemeInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 历史id
     */
    @ExcelProperty(value = "历史id")
    private Long historyId;

    /**
     * 订单id
     */
    @ExcelProperty(value = "订单id")
    private Long orderId;

    /**
     * 流程审核人
     */
    @ExcelProperty(value = "流程审核人")
    private String auditorName;
    private Long schemeAuditor;

    /**
     * 流程顺序
     */
    @ExcelProperty(value = "流程顺序")
    private Integer sort;

    /**
     * 流程名称
     */
    @ExcelProperty(value = "流程名称")
    private String schemeName;

    /**
     * 申请人数
     */
    @ExcelProperty(value = "申请数量")
    private Integer applicantAllNum;

    /**
     * 数量
     */
    @ExcelProperty(value = "数量")
    private Integer quantity;
    /**
     * 编码
     */
    @ExcelProperty(value = "物料编码")
    private String encode;
    /**
     * 物料价格
     */
    @ExcelProperty(value = "物料价格")
    private String materialPrice;

    private Long productNum;
}
