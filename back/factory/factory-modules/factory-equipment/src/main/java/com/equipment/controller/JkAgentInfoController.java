package com.equipment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import com.equipment.common.excel.utils.ExcelUtil;
import com.equipment.common.idempotent.annotation.RepeatSubmit;
import com.equipment.common.log.annotation.Log;
import com.equipment.common.log.enums.BusinessType;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.web.core.BaseController;
import com.equipment.domain.bo.JkAgentInfoBo;
import com.equipment.domain.vo.JkAgentInfoVo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.domain.vo.JkMyAgentInfoExportVo;
import com.equipment.domain.vo.JkMyAgentInfoVo;
import com.equipment.service.IJkAgentInfoService;
import com.equipment.service.IJkHistoryOrderInfoService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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
@Slf4j
public class JkAgentInfoController extends BaseController {

    private final IJkAgentInfoService jkAgentInfoService;
    private final IJkHistoryOrderInfoService jkHistoryOrderInfoService;

    /**
     * 查询生产审核数据列表
     */
//    @SaCheckPermission("system:agentInfo:list")
    @GetMapping("/list")
    public TableDataInfo<JkAgentInfoVo> list(JkAgentInfoBo bo, PageQuery pageQuery) {
        return jkAgentInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出生产审核数据列表
     */
//    @SaCheckPermission("system:agentInfo:export")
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
//    @SaCheckPermission("system:agentInfo:query")
    @GetMapping("/{applicantId}")
    public R<JkAgentInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long applicantId) {
        return R.ok(jkAgentInfoService.queryById(applicantId));
    }

    /**
     * 新增生产审核数据
     */
//    @SaCheckPermission("system:agentInfo:add")
    @Log(title = "生产审核数据", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkAgentInfoBo bo) {
        //审核数量必须大于0
        if (bo.getApplicantNum() <= 0)
            throw new RuntimeException("审核数量必须大于0");
        //根据历史订单id查询历史订单的剩余可申请数量
        JkHistoryOrderInfoVo jkHistoryOrderInfoVoCurrent = jkHistoryOrderInfoService.queryById(bo.getHistorySchemeId());
        if (jkHistoryOrderInfoVoCurrent.getProductNum() > 0 && jkHistoryOrderInfoVoCurrent.getProductNum() >= bo.getApplicantNum()) {
            return toAjax(jkAgentInfoService.insertByBo(bo));
        }else {
            throw new RuntimeException("申请数量不能大于剩余可申请数量，请刷新后再试");
        }
    }

    /**
     * 修改生产审核数据
     */
//    @SaCheckPermission("system:agentInfo:edit")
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
//    @SaCheckPermission("system:agentInfo:remove")
    @Log(title = "生产审核数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{applicantIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] applicantIds) {
        return toAjax(jkAgentInfoService.deleteWithValidByIds(List.of(applicantIds), true));
    }

    /**
     * myDocument
     */
//    @SaCheckPermission("system:agentInfo:myDocument")
    @GetMapping("/myDocument")
    public TableDataInfo<JkMyAgentInfoVo> myDocument(JkAgentInfoBo jkAgentInfoBo, PageQuery pageQuery) {
        return jkAgentInfoService.selectMyDocument(jkAgentInfoBo, pageQuery);
    }

    /**
     * myDocument
     */
//    @SaCheckPermission("system:agentInfo:myDocument")
    @Log(title = "我发起的", businessType = BusinessType.EXPORT)
    @PostMapping("/document/export")
    public void myDocumentExport(JkAgentInfoBo jkAgentInfoBo, HttpServletResponse response) {
        PageQuery pageQuery = new PageQuery(null, null);
        TableDataInfo<JkMyAgentInfoVo> jkMyAgentInfoVoTableDataInfo = jkAgentInfoService.selectMyDocument(jkAgentInfoBo, pageQuery);
        List<JkMyAgentInfoExportVo> jkMyAgentInfoExportVoList = jkMyAgentInfoVoTableDataInfo.getRows().stream()
            .map(vo -> BeanUtil.toBean(vo, JkMyAgentInfoExportVo.class))
            .collect(Collectors.toList());
        ExcelUtil.exportExcel(jkMyAgentInfoExportVoList, "我发起的", JkMyAgentInfoExportVo.class, response);
    }

    /**
     * 查询生产审核数据列表
     */
//    @SaCheckPermission("system:agentInfo:myAudit")
    @GetMapping("/myAudit")
    public TableDataInfo<JkMyAgentInfoVo> auditList(JkAgentInfoBo bo, PageQuery pageQuery) {
        return jkAgentInfoService.selectMyAudit(bo, pageQuery);
    }
    /**
     * 查询生产审核数据列表
     */
//    @SaCheckPermission("system:agentInfo:allAudit")
    @GetMapping("/allAudit")
    public TableDataInfo<JkMyAgentInfoVo> allAuditList(JkAgentInfoBo bo, PageQuery pageQuery) {
        return jkAgentInfoService.selectAllAudit(bo, pageQuery);
    }
    /**
     * myDocument
     */
//    @SaCheckPermission("system:agentInfo:myDocument")
    @Log(title = "我的待办", businessType = BusinessType.EXPORT)
    @PostMapping("/allAudit/export")
    public void allAuditExport(JkAgentInfoBo jkAgentInfoBo, HttpServletResponse response) {
        PageQuery pageQuery = new PageQuery(null, null);
        TableDataInfo<JkMyAgentInfoVo> jkMyAgentInfoVoTableDataInfo = jkAgentInfoService.selectAllAudit(jkAgentInfoBo, pageQuery);
        // 批量转换整个列表
        List<JkMyAgentInfoExportVo> jkMyAgentInfoExportVoList = jkMyAgentInfoVoTableDataInfo.getRows().stream()
            .map(vo -> BeanUtil.toBean(vo, JkMyAgentInfoExportVo.class))
            .collect(Collectors.toList());
        ExcelUtil.exportExcel(jkMyAgentInfoExportVoList, "我的待办", JkMyAgentInfoExportVo.class, response);
    }

    /**
     * myDocument
     */
//    @SaCheckPermission("system:agentInfo:myDocument")
    @Log(title = "我的待办", businessType = BusinessType.EXPORT)
    @PostMapping("/audit/export")
    public void myAuditExport(JkAgentInfoBo jkAgentInfoBo, HttpServletResponse response) {
        PageQuery pageQuery = new PageQuery(null, null);
        TableDataInfo<JkMyAgentInfoVo> jkMyAgentInfoVoTableDataInfo = jkAgentInfoService.selectMyAudit(jkAgentInfoBo, pageQuery);
        // 批量转换整个列表
        List<JkMyAgentInfoExportVo> jkMyAgentInfoExportVoList = jkMyAgentInfoVoTableDataInfo.getRows().stream()
            .map(vo -> BeanUtil.toBean(vo, JkMyAgentInfoExportVo.class))
            .collect(Collectors.toList());
        ExcelUtil.exportExcel(jkMyAgentInfoExportVoList, "我的待办", JkMyAgentInfoExportVo.class, response);
    }
}
