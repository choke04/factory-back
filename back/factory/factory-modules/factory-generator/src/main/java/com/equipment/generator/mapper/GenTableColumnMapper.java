package com.equipment.generator.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import com.equipment.generator.domain.GenTableColumn;

/**
 * 业务字段 数据层
 *
 * @author xzl
 */
@InterceptorIgnore(dataPermission = "true", tenantLine = "true")
public interface GenTableColumnMapper extends BaseMapperPlus<GenTableColumn, GenTableColumn> {

}
