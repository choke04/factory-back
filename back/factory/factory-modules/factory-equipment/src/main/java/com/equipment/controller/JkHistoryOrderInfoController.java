package com.equipment.controller;

import java.util.List;

import com.equipment.common.satoken.utils.LoginHelper;
import com.equipment.domain.vo.JkMyHistorySchemeInfoVo;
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
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.domain.bo.JkHistoryOrderInfoBo;
import com.equipment.service.IJkHistoryOrderInfoService;
import com.equipment.common.mybatis.core.page.TableDataInfo;

/**
 * 订单历史记录
 *
 * @author xzl
 * @date 2025-05-18
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/historyOrderInfo")
public class JkHistoryOrderInfoController extends BaseController {

    private final IJkHistoryOrderInfoService jkHistoryOrderInfoService;

    /**
     * 查询订单历史记录列表
     */
//    @SaCheckPermission("system:historyOrderInfo:list")
    @GetMapping("/list")
    public TableDataInfo<JkHistoryOrderInfoVo> list(JkHistoryOrderInfoBo bo, PageQuery pageQuery) {
        return jkHistoryOrderInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 查询当前登录用户的生产流程
     */
//    @SaCheckPermission("system:historyOrderInfo:myScheme")
    @GetMapping("/myScheme")
    public TableDataInfo<JkMyHistorySchemeInfoVo> queryMyScheme(JkHistoryOrderInfoBo bo, PageQuery pageQuery) {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        if(bo.getOrderId() == null){
            throw new RuntimeException("订单id不能为空");
        }
        return jkHistoryOrderInfoService.queryMyScheme(userId,bo.getOrderId(), pageQuery);
    }

    /**
     * 导出订单历史记录列表
     */
//    @SaCheckPermission("system:historyOrderInfo:export")
    @Log(title = "订单历史记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkHistoryOrderInfoBo bo, HttpServletResponse response) {
        List<JkHistoryOrderInfoVo> list = jkHistoryOrderInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "订单历史记录", JkHistoryOrderInfoVo.class, response);
    }

    /**
     * 获取订单历史记录详细信息
     *
     * @param historyId 主键
     */
//    @SaCheckPermission("system:historyOrderInfo:query")
    @GetMapping("/{historyId}")
    public R<JkHistoryOrderInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long historyId) {
        return R.ok(jkHistoryOrderInfoService.queryById(historyId));
    }

    /**
     * 新增订单历史记录
     */
//    @SaCheckPermission("system:historyOrderInfo:add")
    @Log(title = "订单历史记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkHistoryOrderInfoBo bo) {
        return toAjax(jkHistoryOrderInfoService.insertByBo(bo));
    }

    /**
     * 修改订单历史记录
     */
//    @SaCheckPermission("system:historyOrderInfo:edit")
    @Log(title = "订单历史记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkHistoryOrderInfoBo bo) {
        return toAjax(jkHistoryOrderInfoService.updateByBo(bo));
    }

    /**
     * 删除订单历史记录
     *
     * @param historyIds 主键串
     */
//    @SaCheckPermission("system:historyOrderInfo:remove")
    @Log(title = "订单历史记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{historyIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] historyIds) {
        return toAjax(jkHistoryOrderInfoService.deleteWithValidByIds(List.of(historyIds), true));
    }
}
