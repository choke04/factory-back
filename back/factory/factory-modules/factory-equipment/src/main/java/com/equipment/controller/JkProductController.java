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
import com.equipment.domain.vo.JkProductVo;
import com.equipment.domain.bo.JkProductBo;
import com.equipment.service.IJkProductService;
import com.equipment.common.mybatis.core.page.TableDataInfo;

/**
 * 产品标识
 *
 * @author xzl
 * @date 2025-05-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/product")
public class JkProductController extends BaseController {

    private final IJkProductService jkProductService;

    /**
     * 查询产品标识列表
     */
//    @SaCheckPermission("system:product:list")
    @GetMapping("/list")
    public TableDataInfo<JkProductVo> list(JkProductBo bo, PageQuery pageQuery) {
        return jkProductService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出产品标识列表
     */
//    @SaCheckPermission("system:product:export")
    @Log(title = "产品标识", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkProductBo bo, HttpServletResponse response) {
        List<JkProductVo> list = jkProductService.queryList(bo);
        ExcelUtil.exportExcel(list, "产品标识", JkProductVo.class, response);
    }

    /**
     * 获取产品标识详细信息
     *
     * @param productId 主键
     */
//    @SaCheckPermission("system:product:query")
    @GetMapping("/{productId}")
    public R<JkProductVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long productId) {
        return R.ok(jkProductService.queryById(productId));
    }

    /**
     * 新增产品标识
     */
//    @SaCheckPermission("system:product:add")
    @Log(title = "产品标识", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkProductBo bo) {
        return toAjax(jkProductService.insertByBo(bo));
    }

    /**
     * 修改产品标识
     */
//    @SaCheckPermission("system:product:edit")
    @Log(title = "产品标识", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkProductBo bo) {
        return toAjax(jkProductService.updateByBo(bo));
    }

    /**
     * 删除产品标识
     *
     * @param productIds 主键串
     */
//    @SaCheckPermission("system:product:remove")
    @Log(title = "产品标识", businessType = BusinessType.DELETE)
    @DeleteMapping("/{productIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] productIds) {
        return toAjax(jkProductService.deleteWithValidByIds(List.of(productIds), true));
    }
}
