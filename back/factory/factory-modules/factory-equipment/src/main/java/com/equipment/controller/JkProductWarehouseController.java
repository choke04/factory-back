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
import com.equipment.domain.vo.JkProductWarehouseVo;
import com.equipment.domain.bo.JkProductWarehouseBo;
import com.equipment.service.IJkProductWarehouseService;
import com.equipment.common.mybatis.core.page.TableDataInfo;

/**
 * 产品仓库
 *
 * @author xzl
 * @date 2025-05-21
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/productWarehouse")
public class JkProductWarehouseController extends BaseController {

    private final IJkProductWarehouseService jkProductWarehouseService;

    /**
     * 查询产品仓库列表
     */
//    @SaCheckPermission("system:productWarehouse:list")
    @GetMapping("/list")
    public TableDataInfo<JkProductWarehouseVo> list(JkProductWarehouseBo bo, PageQuery pageQuery) {
        return jkProductWarehouseService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出产品仓库列表
     */
//    @SaCheckPermission("system:productWarehouse:export")
    @Log(title = "产品仓库", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkProductWarehouseBo bo, HttpServletResponse response) {
        List<JkProductWarehouseVo> list = jkProductWarehouseService.queryList(bo);
        ExcelUtil.exportExcel(list, "产品仓库", JkProductWarehouseVo.class, response);
    }

    /**
     * 获取产品仓库详细信息
     *
     * @param productId 主键
     */
//    @SaCheckPermission("system:productWarehouse:query")
    @GetMapping("/{productId}")
    public R<JkProductWarehouseVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long productId) {
        return R.ok(jkProductWarehouseService.queryById(productId));
    }

    /**
     * 新增产品仓库
     */
//    @SaCheckPermission("system:productWarehouse:add")
    @Log(title = "产品仓库", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkProductWarehouseBo bo) {
        return toAjax(jkProductWarehouseService.insertByBo(bo));
    }

    /**
     * 修改产品仓库
     */
//    @SaCheckPermission("system:productWarehouse:edit")
    @Log(title = "产品仓库", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkProductWarehouseBo bo) {
        return toAjax(jkProductWarehouseService.updateByBo(bo));
    }

    /**
     * 删除产品仓库
     *
     * @param productIds 主键串
     */
//    @SaCheckPermission("system:productWarehouse:remove")
    @Log(title = "产品仓库", businessType = BusinessType.DELETE)
    @DeleteMapping("/{productIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] productIds) {
        return toAjax(jkProductWarehouseService.deleteWithValidByIds(List.of(productIds), true));
    }
}
