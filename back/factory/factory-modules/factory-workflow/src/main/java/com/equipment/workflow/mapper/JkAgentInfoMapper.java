package com.equipment.workflow.mapper;

import com.equipment.workflow.domain.JkAgentInfo;
import com.equipment.workflow.domain.vo.JkAgentInfoVo;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import org.apache.ibatis.annotations.Param;

/**
 * 生产审核数据Mapper接口
 *
 * @author xzl
 * @date 2025-05-20
 */
public interface JkAgentInfoMapper extends BaseMapperPlus<JkAgentInfo, JkAgentInfoVo> {

    JkAgentInfoVo selectVoWithSchemeById(@Param("applicantId") Long applicantId);
}
