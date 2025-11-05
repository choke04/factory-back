package com.equipment.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.equipment.common.idempotent.annotation.RepeatSubmit;
import com.equipment.common.log.annotation.Log;
import com.equipment.common.web.core.BaseController;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import com.equipment.common.log.enums.BusinessType;
import com.equipment.common.excel.utils.ExcelUtil;
import com.equipment.domain.vo.JkProductWareVo;
import com.equipment.domain.bo.JkProductWareBo;
import com.equipment.service.IJkProductWareService;
import com.equipment.common.mybatis.core.page.TableDataInfo;

/**
 * 生产待入库
 *
 * @author xzl
 * @date 2025-05-28
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/productWare")
public class JkProductWareController extends BaseController {

    private final IJkProductWareService jkProductWareService;

    /**
     * 查询生产待入库列表
     */
//    @SaCheckPermission("system:productWare:list")
    @GetMapping("/list")
    public TableDataInfo<JkProductWareVo> list(JkProductWareBo bo, PageQuery pageQuery) {
        return jkProductWareService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出生产待入库列表
     */
//    @SaCheckPermission("system:productWare:export")
    @Log(title = "生产待入库", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkProductWareBo bo, HttpServletResponse response) {
        List<JkProductWareVo> list = jkProductWareService.queryList(bo);
        ExcelUtil.exportExcel(list, "生产待入库", JkProductWareVo.class, response);
    }

    /**
     * 获取生产待入库详细信息
     *
     * @param productSchemeId 主键
     */
//    @SaCheckPermission("system:productWare:query")
    @GetMapping("/{productSchemeId}")
    public R<JkProductWareVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long productSchemeId) {
        return R.ok(jkProductWareService.queryById(productSchemeId));
    }

    /**
     * 新增生产待入库
     */
//    @SaCheckPermission("system:productWare:add")
    @Log(title = "生产待入库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkProductWareBo bo) {
        return toAjax(jkProductWareService.insertByBo(bo));
    }

    /**
     * 修改生产待入库
     */
//    @SaCheckPermission("system:productWare:edit")
    @Log(title = "生产待入库", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkProductWareBo bo) {
        return toAjax(jkProductWareService.updateByBo(bo));
    }

    /**
     * 删除生产待入库
     *
     * @param productSchemeIds 主键串
     */
//    @SaCheckPermission("system:productWare:remove")
    @Log(title = "生产待入库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{productSchemeIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] productSchemeIds) {
        return toAjax(jkProductWareService.deleteWithValidByIds(List.of(productSchemeIds), true));
    }
}
