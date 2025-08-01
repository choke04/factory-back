package com.equipment.domain.bo;

import com.equipment.common.core.constant.RegexConstants;
import com.equipment.common.mybatis.core.domain.BaseEntity;
import com.equipment.domain.JkMaterialType;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物料类型业务对象 sys_material_type
 *
 * @author xzl
 */

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = JkMaterialType.class, reverseConvertGenerate = false)
public class JkMaterialTypeBo extends BaseEntity {

    /**
     * 物料主键
     */
    private Long materialId;

    /**
     * 物料名称
     */
    @NotBlank(message = "物料名称不能为空")
    @Size(min = 0, max = 100, message = "物料类型名称长度不能超过{max}个字符")
    private String materialName;

    /**
     * 物料类型
     */
    @NotBlank(message = "物料类型不能为空")
    @Size(min = 0, max = 100, message = "物料类型类型长度不能超过{max}个字符")
//    @Pattern(regexp = RegexConstants.DICTIONARY_TYPE2, message = "物料类型必须以字母开头，且只能为（小写字母，数字，下滑线）")
    private String materialType;

    /**
     * 备注
     */
    private String remark;


}
