package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.domain.JkOrder;
import com.equipment.domain.JkProduct;
import com.equipment.domain.vo.JkProductVo;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

/**
 * 产品标识Mapper接口
 *
 * @author xzl
 * @date 2025-05-15
 */
public interface JkProductMapper extends BaseMapperPlus<JkProduct, JkProductVo> {

    Page<JkProductVo> selectVoWithSchemePage(@Param("page") Page<JkProduct> page, @Param(Constants.WRAPPER) Wrapper<JkProduct> queryWrapper);
}
