package com.equipment.controller;

import java.util.ArrayList;
import java.util.List;

import com.equipment.common.core.utils.StringUtils;
import com.equipment.domain.bo.JkOrderBo;
import com.equipment.domain.vo.JkOrderImportVo;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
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
import com.equipment.domain.vo.JkCompanyVo;
import com.equipment.domain.bo.JkCompanyBo;
import com.equipment.service.IJkCompanyService;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 成品采购公司
 *
 * @author xzl
 * @date 2025-09-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/company")
public class JkCompanyController extends BaseController {

    private final IJkCompanyService jkCompanyService;

    /**
     * 查询成品采购公司列表
     */
//    @SaCheckPermission("system:company:list")
    @GetMapping("/list")
    public TableDataInfo<JkCompanyVo> list(JkCompanyBo bo, PageQuery pageQuery) {
        return jkCompanyService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出成品采购公司列表
     */
//    @SaCheckPermission("system:company:export")
    @Log(title = "成品采购公司", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkCompanyBo bo, HttpServletResponse response) {
        List<JkCompanyVo> list = jkCompanyService.queryList(bo);
        ExcelUtil.exportExcel(list, "报价数据", JkCompanyVo.class, response);
    }

    /**
     * 获取导入模板
     */
//    @SaCheckPermission("system:company:export2")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "报价数据", JkCompanyVo.class, response);
    }

    /**
     * 导入数据
     *
     * @param file          导入文件
     */
//    @SaCheckPermission("system:company:export2")
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional(rollbackFor = Exception.class)
    public R<Void> importData(@RequestPart("file") MultipartFile file ) throws Exception {
        List<JkCompanyVo> result = ExcelUtil.importExcel(file.getInputStream(), JkCompanyVo.class);
        int count = 0;
        for (JkCompanyVo vo : result) {
            JkCompanyBo bo = new JkCompanyBo();
            bo.setCompanyName(vo.getCompanyName());
            bo.setUnitPrice(vo.getUnitPrice());
            bo.setEncode(vo.getEncode());
            bo.setProductName(vo.getProductName());
            bo.setDateTime(vo.getDateTime());
            if(jkCompanyService.insertByBo(bo)){
                count++;
            }
        }
        return R.ok("成功导入【"+count+"】条报价！！");
    }

    /**
     * 获取成品采购公司详细信息
     *
     * @param companyId 主键
     */
//    @SaCheckPermission("system:company:query")
    @GetMapping("/{companyId}")
    public R<JkCompanyVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long companyId) {
        return R.ok(jkCompanyService.queryById(companyId));
    }

    /**
     * 新增成品采购公司
     */
//    @SaCheckPermission("system:company:add")
    @Log(title = "成品采购公司", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkCompanyBo bo) {
        return toAjax(jkCompanyService.insertByBo(bo));
    }

    /**
     * 修改成品采购公司
     */
//    @SaCheckPermission("system:company:edit")
    @Log(title = "成品采购公司", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkCompanyBo bo) {
        return toAjax(jkCompanyService.updateByBo(bo));
    }

    /**
     * 删除成品采购公司
     *
     * @param companyIds 主键串
     */
//    @SaCheckPermission("system:company:remove")
    @Log(title = "成品采购公司", businessType = BusinessType.DELETE)
    @DeleteMapping("/{companyIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] companyIds) {
        return toAjax(jkCompanyService.deleteWithValidByIds(List.of(companyIds), true));
    }
}
