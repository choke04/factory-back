package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.domain.JkMaterialData;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 物料数据视图对象 sys_material_data
 *
 * @author xzl
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkMaterialData.class)
public class JkMaterialDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 物料编码
     */
    @ExcelProperty(value = "物料编码")
    private Long materialCode;

    /**
     * 物料排序
     */
    @ExcelProperty(value = "物料排序")
    private Integer materialSort;

    /**
     * 物料标签
     */
    @ExcelProperty(value = "物料标签")
    private String materialLabel;

    /**
     * 物料键值
     */
    @ExcelProperty(value = "物料键值")
    private BigDecimal materialValue;

    /**
     * 物料类型
     */
    @ExcelProperty(value = "物料类型")
    private String materialType;

    /**
     * 样式属性（其他样式扩展）
     */
    private String cssClass;

    /**
     * 表格回显样式
     */
    private String listClass;

    /**
     * 是否默认（Y是 N否）
     */
    private String isDefault;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

}
