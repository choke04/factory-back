package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.domain.JkOrder;
import com.equipment.domain.vo.JkOrderVo;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 俊凯-订单Mapper接口
 *
 * @author xzl
 * @date 2025-05-14
 */
public interface JkOrderMapper extends BaseMapperPlus<JkOrder, JkOrderVo> {

    Page<JkOrderVo> selectVoWithProductPage(@Param("page") Page<JkOrder> page, @Param(Constants.WRAPPER) Wrapper<JkOrder> queryWrapper);
    List<Map>  selectChartList(@Param(Constants.WRAPPER) Wrapper<JkOrder> queryWrapper);

    Page<JkOrderVo> selectMyOrder(@Param("encode") String encode, @Param("userId") Long userId, @Param("page") Page<JkOrder> page);
}
