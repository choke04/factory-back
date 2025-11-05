package com.equipment.controller;

import java.util.ArrayList;
import java.util.List;

import com.equipment.domain.bo.JkOrderBo;
import com.equipment.domain.bo.JkProductBo;
import com.equipment.domain.vo.*;
import com.equipment.service.IJkProductService;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.http.MediaType;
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
import com.equipment.domain.bo.JkProductSchemeBo;
import com.equipment.service.IJkProductSchemeService;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 产品生产流程
 *
 * @author xzl
 * @date 2025-05-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/productScheme")
public class JkProductSchemeController extends BaseController {

    private final IJkProductSchemeService jkProductSchemeService;
    private final IJkProductService jkProductService;

    /**
     * 查询产品生产流程列表
     */
//    @SaCheckPermission("system:productScheme:list")
    @GetMapping("/list")
    public TableDataInfo<JkProductSchemeVo> list(JkProductSchemeBo bo, PageQuery pageQuery) {
        return jkProductSchemeService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出产品生产流程列表
     */
//    @SaCheckPermission("system:productScheme:export")
    @Log(title = "产品生产流程", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkProductSchemeBo bo, HttpServletResponse response) {
        List<JkProductSchemeVo> list = jkProductSchemeService.queryList(bo);
        ExcelUtil.exportExcel(list, "产品生产流程", JkProductSchemeVo.class, response);
    }

    /**
     * 获取导入模板
     */
//    @SaCheckPermission("system:productScheme:export")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "生产流程", JkProductSchemeVo.class, response);
    }

    /**
     * 导入数据
     *
     * @param file 导入文件
     */
//    @SaCheckPermission("system:productScheme:export")
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file) throws Exception {
        List<JkProductSchemeImportVo> result = ExcelUtil.importExcel(file.getInputStream(), JkProductSchemeImportVo.class);
        int count = 0;
        for (JkProductSchemeImportVo vo : result) {
            JkProductSchemeBo bo = new JkProductSchemeBo();
            //根据产品名称查询产品id
            JkProductBo productBo = new JkProductBo();
            productBo.setProductName(vo.getProductName());
            List<JkProductVo> jkProductVos = jkProductService.queryList(productBo);
            JkProductVo jkProductVo = jkProductVos.get(0);
            bo.setProductId(jkProductVo.getProductId());
            bo.setSchemeName(vo.getSchemeName());
            bo.setSort(vo.getSort());
            if (jkProductSchemeService.insertByBo(bo)) {
                count++;
            }
        }
        return R.ok("成功导入【" + count + "】条生产流程！！");
    }

    /**
     * 获取产品生产流程详细信息
     *
     * @param schemeId 主键
     */
//    @SaCheckPermission("system:productScheme:query")
    @GetMapping("/{schemeId}")
    public R<JkProductSchemeVo> getInfo(@NotNull(message = "主键不能为空")
                                        @PathVariable Long schemeId) {
        return R.ok(jkProductSchemeService.queryById(schemeId));
    }

    /**
     * 新增产品生产流程
     */
//    @SaCheckPermission("system:productScheme:add")
    @Log(title = "产品生产流程", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkProductSchemeBo bo) {
        return toAjax(jkProductSchemeService.insertByBo(bo));
    }

    /**
     * 修改产品生产流程
     */
//    @SaCheckPermission("system:productScheme:edit")
    @Log(title = "产品生产流程", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkProductSchemeBo bo) {
        return toAjax(jkProductSchemeService.updateByBo(bo));
    }

    /**
     * 删除产品生产流程
     *
     * @param schemeIds 主键串
     */
//    @SaCheckPermission("system:productScheme:remove")
    @Log(title = "产品生产流程", businessType = BusinessType.DELETE)
    @DeleteMapping("/{schemeIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] schemeIds) {
        return toAjax(jkProductSchemeService.deleteWithValidByIds(List.of(schemeIds), true));
    }
}
