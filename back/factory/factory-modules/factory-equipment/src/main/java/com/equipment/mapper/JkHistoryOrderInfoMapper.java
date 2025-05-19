package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

/**
 * 订单历史记录Mapper接口
 *
 * @author xzl
 * @date 2025-05-18
 */
public interface JkHistoryOrderInfoMapper extends BaseMapperPlus<JkHistoryOrderInfo, JkHistoryOrderInfoVo> {

    Page<JkHistoryOrderInfoVo> selectVoWithAllPage(@Param("page") Page<JkHistoryOrderInfo> page, @Param(Constants.WRAPPER) Wrapper<JkHistoryOrderInfo> queryWrapper);
}
