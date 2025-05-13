package com.equipment.demo.mapper;

import com.equipment.common.mybatis.annotation.DataColumn;
import com.equipment.common.mybatis.annotation.DataPermission;
import com.equipment.common.mybatis.core.mapper.BaseMapperPlus;
import com.equipment.demo.domain.TestTree;
import com.equipment.demo.domain.vo.TestTreeVo;

/**
 * 测试树表Mapper接口
 *
 * @author xzl
 * @date 2021-07-26
 */
@DataPermission({
    @DataColumn(key = "deptName", value = "dept_id"),
    @DataColumn(key = "userName", value = "user_id")
})
public interface TestTreeMapper extends BaseMapperPlus<TestTree, TestTreeVo> {

}
