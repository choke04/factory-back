package com.equipment.domain.vo;

import com.equipment.domain.JkWarehouse;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;


/**
 * 材料仓库视图对象 jk_warehouse
 *
 * @author xzl
 * @date 2025-05-18
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkWarehouse.class)
public class JkWarehouseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 材料id
     */
    @ExcelProperty(value = "材料id")
    private Long materialId;

    /**
     * 材料编码
     */
    @ExcelProperty(value = "材料编码")
    private String materialCode;

    /**
     * 材料名称
     */
    @ExcelProperty(value = "材料名称")
    private String materialName;

    /**
     * 材料分类
     */
    @ExcelProperty(value = "材料分类")
    private String materialType;

    /**
     * 库存数量
     */
    @ExcelProperty(value = "库存数量")
    private String inventoryQuantity;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;


}
