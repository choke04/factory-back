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
import com.equipment.domain.vo.JkPurchaseRecordsVo;
import com.equipment.domain.bo.JkPurchaseRecordsBo;
import com.equipment.service.IJkPurchaseRecordsService;
import com.equipment.common.mybatis.core.page.TableDataInfo;

/**
 * 采购记录
 *
 * @author xzl
 * @date 2025-05-22
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/purchaseRecords")
public class JkPurchaseRecordsController extends BaseController {

    private final IJkPurchaseRecordsService jkPurchaseRecordsService;

    /**
     * 查询采购记录列表
     */
    @SaCheckPermission("system:purchaseRecords:list")
    @GetMapping("/list")
    public TableDataInfo<JkPurchaseRecordsVo> list(JkPurchaseRecordsBo bo, PageQuery pageQuery) {
        return jkPurchaseRecordsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出采购记录列表
     */
    @SaCheckPermission("system:purchaseRecords:export")
    @Log(title = "采购记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkPurchaseRecordsBo bo, HttpServletResponse response) {
        List<JkPurchaseRecordsVo> list = jkPurchaseRecordsService.queryList(bo);
        ExcelUtil.exportExcel(list, "采购记录", JkPurchaseRecordsVo.class, response);
    }

    /**
     * 获取采购记录详细信息
     *
     * @param purchaseRecordsId 主键
     */
    @SaCheckPermission("system:purchaseRecords:query")
    @GetMapping("/{purchaseRecordsId}")
    public R<JkPurchaseRecordsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long purchaseRecordsId) {
        return R.ok(jkPurchaseRecordsService.queryById(purchaseRecordsId));
    }

    /**
     * 新增采购记录
     */
    @SaCheckPermission("system:purchaseRecords:add")
    @Log(title = "采购记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkPurchaseRecordsBo bo) {
        return toAjax(jkPurchaseRecordsService.insertByBo(bo));
    }

    /**
     * 修改采购记录
     */
    @SaCheckPermission("system:purchaseRecords:edit")
    @Log(title = "采购记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkPurchaseRecordsBo bo) {
        return toAjax(jkPurchaseRecordsService.updateByBo(bo));
    }

    /**
     * 删除采购记录
     *
     * @param purchaseRecordsIds 主键串
     */
    @SaCheckPermission("system:purchaseRecords:remove")
    @Log(title = "采购记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{purchaseRecordsIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] purchaseRecordsIds) {
        return toAjax(jkPurchaseRecordsService.deleteWithValidByIds(List.of(purchaseRecordsIds), true));
    }
}
