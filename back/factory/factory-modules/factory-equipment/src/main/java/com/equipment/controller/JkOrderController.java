package com.equipment.controller;

import java.util.ArrayList;
import java.util.List;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.excel.utils.ExcelUtil;
import com.equipment.common.idempotent.annotation.RepeatSubmit;
import com.equipment.common.log.annotation.Log;
import com.equipment.common.log.enums.BusinessType;
import com.equipment.common.satoken.utils.LoginHelper;
import com.equipment.common.web.core.BaseController;
import com.equipment.domain.JkOrder;
import com.equipment.domain.vo.JkOrderImportVo;
import com.equipment.service.IJkOrderService;
import com.equipment.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.*;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.validate.AddGroup;
import com.equipment.common.core.validate.EditGroup;
import com.equipment.domain.vo.JkOrderVo;
import com.equipment.domain.bo.JkOrderBo;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 俊凯-订单
 *
 * @author xzl
 * @date 2025-05-14
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/order")
public class JkOrderController extends BaseController {

    private final IJkOrderService jkOrderService;
    private final ISysUserService userService;

    /**
     * 查询俊凯-订单列表
     */
//    @SaCheckPermission("system:order:list")
    @GetMapping("/list")
    public TableDataInfo<JkOrderVo> list(JkOrderBo bo, PageQuery pageQuery) {
        return jkOrderService.queryPageList(bo, pageQuery);
    }

    /**
     * 查询俊凯-订单列表
     */
//    @SaCheckPermission("system:order:list")
    @GetMapping("/list2")
    public R list2(JkOrderBo bo) {
        return R.ok(jkOrderService.queryPageList2(bo));
    }

    /**
     * 导出俊凯-订单列表
     */
//    @SaCheckPermission("system:order:export")
    @Log(title = "俊凯-订单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(JkOrderBo bo, HttpServletResponse response) {
        List<JkOrderVo> list = jkOrderService.queryPageList(bo, new PageQuery(99999, 1)).getRows();
        ExcelUtil.exportExcel(list, "俊凯-订单", JkOrderVo.class, response);
    }

    /**
     * 获取导入模板
     */
//    @SaCheckPermission("system:order:export2")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil.exportExcel(new ArrayList<>(), "订单数据", JkOrderImportVo.class, response);
    }


    /**
     * 导入数据
     *
     * @param file 导入文件
     */
//    @SaCheckPermission("system:order:export2")
    @PostMapping(value = "/importData", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<Void> importData(@RequestPart("file") MultipartFile file) throws Exception {
        List<JkOrderImportVo> result = ExcelUtil.importExcel(file.getInputStream(), JkOrderImportVo.class);
        int count = 0;
        int count2 = 0;
        for (JkOrderImportVo vo : result) {
            JkOrderBo bo = new JkOrderBo();
            bo.setContractNumber(vo.getContractNumber());
            bo.setProductName(vo.getProductName());
            bo.setEncode(vo.getEncode());
            //根据合同号物料号商品名称做校验
            List<JkOrderVo> jkOrderVos = jkOrderService.queryList(bo);
            if (!jkOrderVos.isEmpty()) {
                bo = BeanUtil.toBean(jkOrderVos.get(0), JkOrderBo.class);
            }
            if (vo.getOrderType() != null) {
                bo.setOrderType(vo.getOrderType());
            } else {
                bo.setOrderType(1L);
            }
            bo.setRemark(vo.getRemark());
            bo.setOrderStatus(null);
            bo.setContractAmount(vo.getContractAmount());
            bo.setDeliveryTime(vo.getDeliveryTime());
            bo.setRawMaterials(vo.getRawMaterials());
            bo.setWeight(vo.getWeight());
            bo.setQuantity(vo.getQuantity());
            bo.setLine(vo.getLine());
            bo.setDrawingName(vo.getDrawingName());
            bo.setDrawingVersion(vo.getDrawingVersion());
            //处理经办人和审核人
            if (StringUtils.isNotEmpty(vo.getHandlerName())) {
                bo.setHandlerName(vo.getHandlerName().replace("，", ",").replace(" ", ""));
            }
            if (StringUtils.isNotEmpty(vo.getReviewer())) {
                bo.setReviewer(vo.getReviewer().replace("，", ",").replace(" ", ""));
            }

            //默认设置可采购数量与订单数量一致
            bo.setCheckByNum(vo.getQuantity());
            //根据用户名查询用户
            //根据name将Id拼接在一起
            if (StringUtils.isNotEmpty(bo.getHandlerName())) {
                bo.setHandlerId(userService.appendUserId(bo.getHandlerName()));
                bo.setReviewerId(userService.appendUserId(bo.getReviewer()));
            }
            if (StringUtils.isNotNull(bo.getOrderId())) {
                jkOrderService.updateByBo(bo);
                count2++;
            } else {
                jkOrderService.insertByBo(bo);
                count++;
            }
        }
        return R.ok("成功导入【" + count + "】条订单！----更新【" + count2 + "】条订单！！");
    }

    /**
     * 获取俊凯-订单详细信息
     *
     * @param orderId 主键
     */
//    @SaCheckPermission("system:order:query")
    @GetMapping("/{orderId}")
    public R<JkOrderVo> getInfo(@NotNull(message = "主键不能为空")
                                @PathVariable Long orderId) {
        return R.ok(jkOrderService.queryById(orderId));
    }

    /**
     * 查询当前用户所参与的订单信息
     */
//    @SaCheckPermission("system:order:myOrder")
    @GetMapping("/myOrder")
    public TableDataInfo<JkOrderVo> myOrder(JkOrderBo bo,PageQuery pageQuery) {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        return jkOrderService.queryMyOrder(bo,userId, pageQuery);
    }

    /**
     * 新增俊凯-订单
     */
//    @SaCheckPermission("system:order:add")
    @Log(title = "俊凯-订单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody JkOrderBo bo) {
        return toAjax(jkOrderService.insertByBo(bo));
    }

    /**
     * 修改俊凯-订单
     */
//    @SaCheckPermission("system:order:edit")
    @Log(title = "俊凯-订单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody JkOrderBo bo) {
        bo.setLine(null);
        return toAjax(jkOrderService.updateByBo(bo));
    }

    /**
     * 订单发货
     */
//    @SaCheckPermission("system:order:edit")
    @Log(title = "订单发货", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/updateByShipments")
    public R updateByShipments(@Validated(EditGroup.class) @RequestBody JkOrderBo bo) {
        return jkOrderService.updateByShipments(bo);
    }

    @Log(title = "订单开票", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/updateByPay")
    public R updateByPay(@Validated(EditGroup.class) @RequestBody JkOrderBo bo) {
        return jkOrderService.updateByPay(bo);
    }

    /**
     * 删除俊凯-订单
     *
     * @param orderIds 主键串
     */
//    @SaCheckPermission("system:order:remove")
    @Log(title = "俊凯-订单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{orderIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] orderIds) {
        return toAjax(jkOrderService.deleteWithValidByIds(List.of(orderIds), true));
    }


    /**
     * 一键外协操作
     *
     * @param bo
     */
//    @SaCheckPermission("system:order:query")
    @SaCheckPermission("system:order:outsourceOrder")
    @PutMapping("outsourceOrder")
    public R<JkOrderVo> outsourceOrder(@RequestBody JkOrderBo bo) {
        if (bo.getOrderId() == null) {
            return R.fail("请选择订单！");
        }

        if (bo.getByNumber() == null || bo.getByNumber() <= 0) {
            return R.fail("请输入需外协数量！");
        }
        return jkOrderService.outsourceOrder(bo) ? R.ok() : R.fail();
    }
}
