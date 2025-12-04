package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.domain.JkOrder;
import com.equipment.domain.JkProductScheme;
import com.equipment.domain.vo.JkProductSchemeVo;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品生产流程Mapper接口
 *
 * @author xzl
 * @date 2025-05-15
 */
public interface JkProductSchemeMapper extends BaseMapperPlus<JkProductScheme, JkProductSchemeVo> {

    Page<JkProductSchemeVo> selectVoWithProductPage(@Param("page") Page<JkProductScheme> page, @Param(Constants.WRAPPER) Wrapper<JkProductScheme> queryWrapper);
    List<JkProductSchemeVo> selectVoWithProductList(@Param(Constants.WRAPPER) Wrapper<JkProductScheme> queryWrapper);
}
