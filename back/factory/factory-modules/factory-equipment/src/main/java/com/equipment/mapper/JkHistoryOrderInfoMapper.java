package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import com.equipment.domain.vo.JkMyHistorySchemeInfoVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单历史记录Mapper接口
 *
 * @author xzl
 * @date 2025-05-18
 */
public interface JkHistoryOrderInfoMapper extends BaseMapperPlus<JkHistoryOrderInfo, JkHistoryOrderInfoVo> {

    Page<JkHistoryOrderInfoVo> selectVoWithAllPage(@Param("page") Page<JkHistoryOrderInfo> page, @Param(Constants.WRAPPER) Wrapper<JkHistoryOrderInfo> queryWrapper);

    Page<JkMyHistorySchemeInfoVo> selectMyScheme(@Param("page") Page<JkHistoryOrderInfo> page, @Param("userId")Long userId, @Param("orderId")Long orderId);

    JkHistoryOrderInfoVo selectOrderOne(@Param("orderId")Long orderId);

    JkHistoryOrderInfoVo selectNextHistory(@Param("orderId")Long orderId,@Param("historyId")Long historyId);
}
