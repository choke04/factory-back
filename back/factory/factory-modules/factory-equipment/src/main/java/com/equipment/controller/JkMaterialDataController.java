package com.equipment.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.util.ObjectUtil;
import com.equipment.common.core.domain.R;
import com.equipment.common.excel.utils.ExcelUtil;
import com.equipment.common.log.annotation.Log;
import com.equipment.common.log.enums.BusinessType;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.web.core.BaseController;
import com.equipment.domain.bo.JkMaterialDataBo;
import com.equipment.domain.vo.JkMaterialDataVo;
import com.equipment.service.IJkMaterialDataService;
import com.equipment.service.IJkMaterialTypeService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据物料信息
 *
 * @author xzl
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/material/data")
public class JkMaterialDataController extends BaseController {

    private final IJkMaterialDataService materialDataService;
    private final IJkMaterialTypeService materialTypeService;

    /**
     * 查询物料数据列表
     */
    @SaCheckPermission("system:material:list")
    @GetMapping("/list")
    public TableDataInfo<JkMaterialDataVo> list(JkMaterialDataBo materialData, PageQuery pageQuery) {
        return materialDataService.selectPageMaterialDataList(materialData, pageQuery);
    }

    /**
     * 导出物料数据列表
     */
    @Log(title = "物料数据", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:material:export")
    @PostMapping("/export")
    public void export(JkMaterialDataBo materialData, HttpServletResponse response) {
        List<JkMaterialDataVo> list = materialDataService.selectMaterialDataList(materialData);
        ExcelUtil.exportExcel(list, "物料数据", JkMaterialDataVo.class, response);
    }

    /**
     * 查询物料数据详细
     *
     * @param materialCode 物料code
     */
    @SaCheckPermission("system:material:query")
    @GetMapping(value = "/{materialCode}")
    public R<JkMaterialDataVo> getInfo(@PathVariable Long materialCode) {
        return R.ok(materialDataService.selectMaterialDataById(materialCode));
    }

    /**
     * 根据物料类型查询物料数据信息
     *
     * @param materialType 物料类型
     */
    @GetMapping(value = "/type/{materialType}")
    public R<List<JkMaterialDataVo>> materialType(@PathVariable String materialType) {
        List<JkMaterialDataVo> data = materialTypeService.selectMaterialDataByType(materialType);
        if (ObjectUtil.isNull(data)) {
            data = new ArrayList<>();
        }
        return R.ok(data);
    }

    /**
     * 新增物料类型
     */
    @SaCheckPermission("system:material:add")
    @Log(title = "物料数据", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody JkMaterialDataBo material) {
//        if (!materialDataService.checkMaterialDataUnique(material)) {
//            return R.fail("新增物料数据'" + material.getMaterialValue() + "'失败，物料键值已存在");
//        }
        materialDataService.insertMaterialData(material);
        return R.ok();
    }

    /**
     * 修改保存物料类型
     */
    @SaCheckPermission("system:material:edit")
    @Log(title = "物料数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody JkMaterialDataBo material) {
        if (!materialDataService.checkMaterialDataUnique(material)) {
            return R.fail("修改物料数据'" + material.getMaterialValue() + "'失败，物料键值已存在");
        }
        materialDataService.updateMaterialData(material);
        return R.ok();
    }

    /**
     * 删除物料类型
     *
     * @param materialCodes 物料code串
     */
    @SaCheckPermission("system:material:remove")
    @Log(title = "物料类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{materialCodes}")
    public R<Void> remove(@PathVariable Long[] materialCodes) {
        materialDataService.deleteMaterialDataByIds(materialCodes);
        return R.ok();
    }
}
