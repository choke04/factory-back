package com.equipment.domain.bo;

import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.domain.JkMaterialData;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 物料数据业务对象 sys_material_data
 *
 * @author xzl
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkMaterialData.class, reverseConvertGenerate = false)
public class JkMaterialDataBo extends BaseEntity {

    /**
     * 物料编码
     */
    private Long materialCode;

    /**
     * 物料排序
     */
    private Integer materialSort;

    /**
     * 物料标签
     */
    @NotBlank(message = "物料标签不能为空")
    @Size(min = 0, max = 100, message = "物料标签长度不能超过{max}个字符")
    private String materialLabel;

    /**
     * 物料键值
     */
    @NotBlank(message = "物料键值不能为空")
    @Size(min = 0, max = 100, message = "物料键值长度不能超过{max}个字符")
    private BigDecimal materialValue;

    /**
     * 物料类型
     */
    @NotBlank(message = "物料类型不能为空")
    @Size(min = 0, max = 100, message = "物料类型长度不能超过{max}个字符")
    private String materialType;

    /**
     * 样式属性（其他样式扩展）
     */
    @Size(min = 0, max = 100, message = "样式属性长度不能超过{max}个字符")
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
     * 创建部门
     */
    private Long createDept;

    /**
     * 备注
     */
    private String remark;

}
