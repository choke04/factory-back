package com.equipment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.equipment.common.core.domain.R;
import com.equipment.common.excel.utils.ExcelUtil;
import com.equipment.common.log.annotation.Log;
import com.equipment.common.log.enums.BusinessType;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.web.core.BaseController;
import com.equipment.domain.bo.JkMaterialTypeBo;
import com.equipment.domain.vo.JkMaterialTypeVo;
import com.equipment.service.IJkMaterialTypeService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据物料信息
 *
 * @author xzl
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/material/type")
public class JkMaterialTypeController extends BaseController {

    private final IJkMaterialTypeService materialTypeService;

    /**
     * 查询物料类型列表
     */
//    @SaCheckPermission("system:material:list")
    @GetMapping("/list")
    public TableDataInfo<JkMaterialTypeVo> list(JkMaterialTypeBo materialType, PageQuery pageQuery) {
        return materialTypeService.selectPageMaterialTypeList(materialType, pageQuery);
    }

    /**
     * 导出物料类型列表
     */
    @Log(title = "物料类型", businessType = BusinessType.EXPORT)
//    @SaCheckPermission("system:material:export")
    @PostMapping("/export")
    public void export(JkMaterialTypeBo materialType, HttpServletResponse response) {
        List<JkMaterialTypeVo> list = materialTypeService.selectMaterialTypeList(materialType);
        ExcelUtil.exportExcel(list, "物料类型", JkMaterialTypeVo.class, response);
    }

    /**
     * 查询物料类型详细
     *
     * @param materialId 物料ID
     */
//    @SaCheckPermission("system:material:query")
    @GetMapping(value = "/{materialId}")
    public R<JkMaterialTypeVo> getInfo(@PathVariable Long materialId) {
        return R.ok(materialTypeService.selectMaterialTypeById(materialId));
    }

    /**
     * 新增物料类型
     */
//    @SaCheckPermission("system:material:add")
    @Log(title = "物料类型", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody JkMaterialTypeBo material) {
        if (!materialTypeService.checkMaterialTypeUnique(material)) {
            return R.fail("新增物料'" + material.getMaterialName() + "'失败，物料类型已存在");
        }
        materialTypeService.insertMaterialType(material);
        return R.ok();
    }

    /**
     * 修改物料类型
     */
//    @SaCheckPermission("system:material:edit")
    @Log(title = "物料类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody JkMaterialTypeBo material) {
        if (!materialTypeService.checkMaterialTypeUnique(material)) {
            return R.fail("修改物料'" + material.getMaterialName() + "'失败，物料类型已存在");
        }
        materialTypeService.updateMaterialType(material);
        return R.ok();
    }

    /**
     * 删除物料类型
     *
     * @param materialIds 物料ID串
     */
//    @SaCheckPermission("system:material:remove")
    @Log(title = "物料类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{materialIds}")
    public R<Void> remove(@PathVariable Long[] materialIds) {
        materialTypeService.deleteMaterialTypeByIds(materialIds);
        return R.ok();
    }

    /**
     * 刷新物料缓存
     */
//    @SaCheckPermission("system:material:remove")
    @Log(title = "物料类型", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public R<Void> refreshCache() {
        materialTypeService.resetMaterialCache();
        return R.ok();
    }

    /**
     * 获取物料选择框列表
     */
    @GetMapping("/optionselect")
    public R<List<JkMaterialTypeVo>> optionselect() {
        List<JkMaterialTypeVo> materialTypes = materialTypeService.selectMaterialTypeAll();
        return R.ok(materialTypes);
    }
}
