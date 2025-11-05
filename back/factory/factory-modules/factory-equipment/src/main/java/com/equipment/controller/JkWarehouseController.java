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
import com.equipment.domain.vo.JkWarehouseVo;
import com.equipment.domain.bo.JkWarehouseBo;
import com.equipment.service.IJkWarehouseService;
import com.equipment.common.mybatis.core.page.TableDataInfo;

/**
 * 材料仓库
 *
 * @author xzl
 * @date 2025-05-18
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/warehouse")
public class JkWarehouseController extends BaseController {

    private final IJkWarehouseService jkWarehouseService;

    /**
     * 查询材料仓库列表
     */
//    @SaCheckPermission("system:warehouse:list")
    @GetMapping("/list")
    public TableDataInfo<JkWarehouseVo> list(JkWarehouseBo bo, PageQuery pageQuery) {
        return jkWarehouseService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出材料仓库列表
     */
//    @SaCheckPermission("system:warehouse:export")
    @Log(title = "材料仓库", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkWarehouseBo bo, HttpServletResponse response) {
        List<JkWarehouseVo> list = jkWarehouseService.queryList(bo);
        ExcelUtil.exportExcel(list, "材料仓库", JkWarehouseVo.class, response);
    }

    /**
     * 获取材料仓库详细信息
     *
     * @param materialId 主键
     */
//    @SaCheckPermission("system:warehouse:query")
    @GetMapping("/{materialId}")
    public R<JkWarehouseVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long materialId) {
        return R.ok(jkWarehouseService.queryById(materialId));
    }

    /**
     * 新增材料仓库
     */
//    @SaCheckPermission("system:warehouse:add")
    @Log(title = "材料仓库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkWarehouseBo bo) {
        return toAjax(jkWarehouseService.insertByBo(bo));
    }

    /**
     * 修改材料仓库
     */
//    @SaCheckPermission("system:warehouse:edit")
    @Log(title = "材料仓库", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkWarehouseBo bo) {
        return toAjax(jkWarehouseService.updateByBo(bo));
    }

    /**
     * 删除材料仓库
     *
     * @param materialIds 主键串
     */
//    @SaCheckPermission("system:warehouse:remove")
    @Log(title = "材料仓库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{materialIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] materialIds) {
        return toAjax(jkWarehouseService.deleteWithValidByIds(List.of(materialIds), true));
    }
}
