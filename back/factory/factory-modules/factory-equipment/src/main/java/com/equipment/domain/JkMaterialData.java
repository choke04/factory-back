package com.equipment.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.equipment.common.core.constant.SystemConstants;
import com.equipment.common.tenant.core.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 物料数据表 sys_material_data
 *
 * @author xzl
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jk_material_data")
public class JkMaterialData extends TenantEntity {

    /**
     * 物料编码
     */
    @TableId(value = "material_code")
    private Long materialCode;

    /**
     * 物料排序
     */
    private Integer materialSort;

    /**
     * 物料标签
     */
    private String materialLabel;

    /**
     * 物料键值
     */
    private BigDecimal materialValue;

    /**
     * 物料类型
     */
    private String materialType;

    /**
     * 样式属性（其他样式扩展）
     */
    private String cssClass;

    /**
     * 表格物料样式
     */
    private String listClass;

    /**
     * 是否默认（Y是 N否）
     */
    private String isDefault;

    /**
     * 备注
     */
    private String remark;

    public boolean getDefault() {
        return SystemConstants.YES.equals(this.isDefault);
    }

}
