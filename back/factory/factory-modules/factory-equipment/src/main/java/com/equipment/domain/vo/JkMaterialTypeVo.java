package com.equipment.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.equipment.domain.JkMaterialType;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;


/**
 * 物料类型视图对象 sys_material_type
 *
 * @author xzl
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = JkMaterialType.class)
public class JkMaterialTypeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 物料主键
     */
    @ExcelProperty(value = "物料主键")
    private Long materialId;

    /**
     * 物料名称
     */
    @ExcelProperty(value = "物料名称")
    private String materialName;

    /**
     * 物料类型
     */
    @ExcelProperty(value = "物料类型")
    private String materialType;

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
