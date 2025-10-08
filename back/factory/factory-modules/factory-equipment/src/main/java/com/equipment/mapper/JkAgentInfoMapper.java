package com.equipment.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import com.equipment.domain.JkAgentInfo;
import com.equipment.domain.vo.JkAgentInfoVo;
import com.equipment.domain.vo.JkMyAgentInfoExportVo;
import com.equipment.domain.vo.JkMyAgentInfoVo;
import org.apache.ibatis.annotations.Param;

/**
 * 生产审核数据Mapper接口
 *
 * @author xzl
 * @date 2025-05-20
 */
public interface JkAgentInfoMapper extends BaseMapperPlus<JkAgentInfo, JkAgentInfoVo> {

    JkAgentInfoVo selectVoWithSchemeById(@Param("applicantId") Long applicantId);

    Page<JkMyAgentInfoVo> selectMyDocument(@Param("page") Page<JkAgentInfo> page, @Param(Constants.WRAPPER) Wrapper<JkAgentInfo> queryWrapper);

    Page<JkMyAgentInfoVo> selectAllDocument(@Param("page") Page<JkAgentInfo> page, @Param(Constants.WRAPPER) Wrapper<JkAgentInfo> queryWrapper);
}
