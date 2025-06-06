package com.equipment.workflow.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import com.equipment.common.excel.utils.ExcelUtil;
import com.equipment.common.idempotent.annotation.RepeatSubmit;
import com.equipment.common.log.annotation.Log;
import com.equipment.common.log.enums.BusinessType;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.web.core.BaseController;
import com.equipment.workflow.domain.bo.JkAgentBo;
import com.equipment.workflow.domain.bo.JkAgentInfoBo;
import com.equipment.workflow.domain.vo.JkAgentInfoVo;
import com.equipment.workflow.domain.vo.JkMyAgentInfoVo;
import com.equipment.workflow.service.IJkAgentInfoService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 生产审核数据
 *
 * @author xzl
 * @date 2025-05-20
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/agentInfo")
public class JkAgentInfoController extends BaseController {

    private final IJkAgentInfoService jkAgentInfoService;

    /**
     * 查询生产审核数据列表
     */
    @SaCheckPermission("system:agentInfo:list")
    @GetMapping("/list")
    public TableDataInfo<JkAgentInfoVo> list(JkAgentInfoBo bo, PageQuery pageQuery) {
        return jkAgentInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出生产审核数据列表
     */
    @SaCheckPermission("system:agentInfo:export")
    @Log(title = "生产审核数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkAgentInfoBo bo, HttpServletResponse response) {
        List<JkAgentInfoVo> list = jkAgentInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "生产审核数据", JkAgentInfoVo.class, response);
    }

    /**
     * 获取生产审核数据详细信息
     *
     * @param applicantId 主键
     */
    @SaCheckPermission("system:agentInfo:query")
    @GetMapping("/{applicantId}")
    public R<JkAgentInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long applicantId) {
        return R.ok(jkAgentInfoService.queryById(applicantId));
    }

    /**
     * 新增生产审核数据
     */
    @SaCheckPermission("system:agentInfo:add")
    @Log(title = "生产审核数据", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<JkAgentInfoVo> add(@Validated(AddGroup.class) @RequestBody JkAgentInfoBo bo) {
        //审核数量必须大于0
        if (bo.getApplicantNum() <= 0)
            throw new RuntimeException("审核数量必须大于0");
        return R.ok(jkAgentInfoService.insertByBo(bo));
    }

    /**
     * 修改生产审核数据
     */
    @SaCheckPermission("system:agentInfo:edit")
    @Log(title = "生产审核数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<JkAgentInfoVo> edit(@Validated(EditGroup.class) @RequestBody JkAgentInfoBo bo) {
        return R.ok(jkAgentInfoService.updateByBo(bo));
    }

    /**
     * 删除生产审核数据
     *
     * @param applicantIds 主键串
     */
    @SaCheckPermission("system:agentInfo:remove")
    @Log(title = "生产审核数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{applicantIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] applicantIds) {
        return toAjax(jkAgentInfoService.deleteWithValidByIds(List.of(applicantIds), true));
    }

    /**
     * 审核
     */
    @SaCheckPermission("system:agentInfo:audit")
    @Log(title = "生产审核数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/audit")
    public R<JkAgentInfoVo> audit(@Validated(EditGroup.class) @RequestBody JkAgentBo bo) {
        return jkAgentInfoService.audit(bo) ? R.ok() : R.fail();
    }
    /**
     * myDocument
     */
    @SaCheckPermission("system:agentInfo:myDocument")
    @GetMapping("/myDocument")
    public TableDataInfo<JkMyAgentInfoVo> myDocument(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery) {
        return jkAgentInfoService.selectMyDocument(jkAgentInfoBo, pageQuery);
    }
}
