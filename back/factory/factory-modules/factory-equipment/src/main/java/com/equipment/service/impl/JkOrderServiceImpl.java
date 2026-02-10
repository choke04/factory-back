package com.equipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.service.OssService;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.json.utils.JsonUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.equipment.common.satoken.utils.LoginHelper;
import com.equipment.config.Params;
import com.equipment.domain.JkHistoryOrderInfo;
import com.equipment.domain.JkProductWarehouse;
import com.equipment.domain.bo.JkHistoryOrderInfoBo;
import com.equipment.domain.bo.JkProductSchemeBo;
import com.equipment.domain.bo.JkProductWarehouseBo;
import com.equipment.domain.vo.JkHistoryOrderInfoVo;
import com.equipment.domain.vo.JkProductSchemeVo;
import com.equipment.domain.vo.JkProductWarehouseVo;
import com.equipment.mapper.JkProductWarehouseMapper;
import com.equipment.service.IJkHistoryOrderInfoService;
import com.equipment.service.IJkProductSchemeService;
import com.equipment.system.service.ISysConfigService;
import com.equipment.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.equipment.domain.bo.JkOrderBo;
import com.equipment.domain.vo.JkOrderVo;
import com.equipment.domain.JkOrder;
import com.equipment.mapper.JkOrderMapper;
import com.equipment.service.IJkOrderService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

import static net.sf.jsqlparser.parser.feature.Feature.update;

/**
 * 俊凯-订单Service业务层处理
 *
 * @author xzl
 * @date 2025-05-14
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class JkOrderServiceImpl implements IJkOrderService {

    private final JkOrderMapper baseMapper;
    private final IJkProductSchemeService jkProductSchemeService;
    private final OssService ossService;
    private final ISysUserService userService;
    private final ISysConfigService sysConfigService;
    private final IJkHistoryOrderInfoService jkHistoryOrderInfoService;
    private final JkProductWarehouseServiceImpl jkProductWarehouseService;
    private final JkProductWarehouseMapper jkProductWarehouseMapper;

    // 声明并初始化字段
    private List<String> status = new ArrayList<>(List.of("订单总量", "待审核", "审核通过", "审核不通过", "采购中", "来料待检验", "来料检验通过", "采购检验通过", "生产中", "已入库", "已发货", "已开票", "已结款"));

    /**
     * 查询俊凯-订单
     *
     * @param orderId 主键
     * @return 俊凯-订单
     */
    @Override
    public JkOrderVo queryById(Long orderId) {
        JkOrderVo jkOrderVo = baseMapper.selectVoById(orderId);
        //查库存
        JkProductWarehouseBo bo = new JkProductWarehouseBo();
        bo.setOrderId(jkOrderVo.getOrderId());
        List<JkProductWarehouseVo> warehouseVos = jkProductWarehouseService.queryList(bo);
        if (warehouseVos != null && warehouseVos.size() == 1){
            jkOrderVo.setInventoryQuantity(warehouseVos.get(0).getInventoryQuantity());
        }
        return jkOrderVo;
    }

    /**
     * 分页查询俊凯-订单列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 俊凯-订单分页列表
     */
    @Override
    public TableDataInfo<JkOrderVo> queryPageList(JkOrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkOrder> lqw = buildQueryWrapper(bo, true);
        Page<JkOrderVo> result = baseMapper.selectVoWithProductPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<Map> queryPageList2(JkOrderBo bo) {
        long[] all = {0};
        LambdaQueryWrapper<JkOrder> lqw = buildQueryWrapper(bo, false);
        List<Map> result = baseMapper.selectChartList(lqw);
        List<Map> res = new ArrayList<>();
        status.forEach(s -> {
            Map map = new HashMap();
            map.put("key", s);
            result.parallelStream().forEach(r -> {
                if (s.equals(r.get("key"))) {
                    map.put("value", r.get("value"));
                    all[0] += (Long) r.get("value");
                }
            });
            res.add(map);
        });
        Map all2 = res.get(0);
        all2.put("value", all[0]);
        res.set(0, all2);
        return res;
    }

    /**
     * 查询符合条件的俊凯-订单列表
     *
     * @param bo 查询条件
     * @return 俊凯-订单列表
     */
    @Override
    public List<JkOrderVo> queryList(JkOrderBo bo) {
        LambdaQueryWrapper<JkOrder> lqw = buildQueryWrapper(bo, true);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkOrder> buildQueryWrapper(JkOrderBo bo, boolean orderAsc) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkOrder> lqw = Wrappers.lambdaQuery();
        //是否排序
        if (orderAsc) {
            lqw.last("order by " +
                "case flag " +
                "  when '非常加急' then 1 " +
                "  when '加急'     then 2 " +
                "  else 3 " +
                "end asc, " +
                "contract_number desc, " +
                "line asc");
//            lqw.orderByAsc(JkOrder::getOrderId);
//            lqw.orderByDesc(JkOrder::getReviewStatus);
//            lqw.orderByAsc(JkOrder::getOrderStatus);
//            lqw.orderByDesc(JkOrder::getDeliveryTime);
//            lqw.orderByDesc(JkOrder::getFlagTime);
        }
        lqw.like(StringUtils.isNotBlank(bo.getContractNumber()), JkOrder::getContractNumber, bo.getContractNumber());
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), JkOrder::getProductName, bo.getProductName());
        lqw.like(StringUtils.isNotBlank(bo.getEncode()), JkOrder::getEncode, bo.getEncode());
        lqw.like(StringUtils.isNotBlank(bo.getRawMaterials()), JkOrder::getRawMaterials, bo.getRawMaterials());
        lqw.eq(bo.getQuantity() != null, JkOrder::getQuantity, bo.getQuantity());
        if (bo.getHandlerId() != null) {
            String[] handlerIds = bo.getHandlerId().split(",");
            String sql = "";
            for (int i = 0; i < handlerIds.length; i++) {
                if (i == 0) {
                    sql = "handler_id like '%" + handlerIds[i] + "%' ";
                }
                if (i > 0) {
                    sql = sql + " or handler_id like '%" + handlerIds[i] + "%' ";
                }
            }
            lqw.apply("(" + sql + ")");
        }
        if (params.get("beginDeliveryTime") != null && params.get("endDeliveryTime") != null) {
            lqw.apply("( delivery_time BETWEEN CAST('" + params.get("beginDeliveryTime") + "'AS DATE) AND CAST('" + params.get("endDeliveryTime") + "'AS DATE) )");
        }

        if (params.get("flag") != null) {
            switch (params.get("flag").toString()) {
                //查询未审核/审核不通过的订单
                case "0":
                    lqw.apply(" (order_status is null or order_status='9')");
                    break;
                //查询发货数量小于订单数量的订单
                case "1":
                    lqw.apply(" quantity > shipments_number and order_status in ('5','7','8','11') ");
                    break;
                //查询开票数量小于订单数量的订单
                case "2":
                    lqw.apply("( ( shipments_number > pay_number )or(quantity > pay_number and order_status in ('7','8','11')))");
                    break;
                case "3":
                    lqw.apply(" order_status in ('2','10','12')");
                    break;
                //查询待审核的订单
                case "4":
                    lqw.apply(" order_status='1'");
                    break;
                //查询待发起采购的订单
                case "5":
                    lqw.apply("order_status in ('3','12','16','2','10','13','14','17') and quantity > check_number and check_by_num >0 ");
                    break;
                //质量管理待检验或者检验数量小于订单数量
                case "6":
                    lqw.apply(" (order_status in ('5','12','13','14','15','16','17','18','19') and (quantity > check_number and by_number > 0) )");
                    break;
                //生产管理页面查询生产中，已入库，生产待检验订单
                case "7":
                    lqw.apply(" (order_status in ('5','4','7') and (quantity > check_number) )");
                    break;
            }
        }

        lqw.eq(StringUtils.isNotBlank(bo.getReviewer()), JkOrder::getReviewer, bo.getReviewer());
        lqw.eq(StringUtils.isNotBlank(bo.getReviewStatus()), JkOrder::getReviewStatus, bo.getReviewStatus());
        lqw.eq(bo.getOrderStatus() != null, JkOrder::getOrderStatus, bo.getOrderStatus());
        lqw.eq(bo.getOrderType() != null, JkOrder::getOrderType, bo.getOrderType());
        lqw.eq(bo.getProductionType() != null, JkOrder::getProductionType, bo.getProductionType());
        lqw.eq(bo.getProductionStatus() != null, JkOrder::getProductionStatus, bo.getProductionStatus());
        //不是系统管理员只能查看自己有关订单
        if (!LoginHelper.isSuperAdmin()) {
            lqw.like(StringUtils.isNotBlank(bo.getHandlerId()), JkOrder::getHandlerId, bo.getHandlerId());
            lqw.like(StringUtils.isNotBlank(bo.getReviewerId()), JkOrder::getReviewerId, bo.getReviewerId());
        }
        return lqw;
    }

    /**
     * 新增俊凯-订单
     *
     * @param bo 俊凯-订单
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkOrderBo bo) {
        JkOrder add = MapstructUtils.convert(bo, JkOrder.class);
        validEntityBeforeSave(add);
        add.setCheckByNum(add.getQuantity());
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setOrderId(add.getOrderId());
            //新增成功自动注入当前订单所属产品的所有流程数据，存为订单历史
            if (bo.getOrderType() == 1) {
                insertHistoryOrder(add);
            }

        }
        return flag;
    }

    /**
     * 修改俊凯-订单
     *
     * @param bo 俊凯-订单
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkOrderBo bo) {
        JkOrder update = MapstructUtils.convert(bo, JkOrder.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 订单发货
     *
     * @param bo
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public R updateByShipments(JkOrderBo bo) {
        JkOrder update = MapstructUtils.convert(bo, JkOrder.class);
        Long shipmentsNumber = update.getShipmentsNumber();
        //查询已经发货的数量
        JkOrderVo vo = baseMapper.selectVoById(update.getOrderId());
        if (vo.getQuantity().compareTo(vo.getShipmentsNumber() + update.getShipmentsNumber()) < 0) {
            return R.fail("发货失败~！发货数量超过订单数量，请核实！");
        }
        //核实仓库中是否存在相应数量的货
        JkProductWarehouseBo jkProductWarehouseBo = new JkProductWarehouseBo();
        jkProductWarehouseBo.setOrderId(bo.getOrderId());
        jkProductWarehouseBo.setContractNumber(bo.getContractNumber());
        List<JkProductWarehouseVo> jkProductWarehouseVoList = jkProductWarehouseService.queryList(jkProductWarehouseBo);
        if (jkProductWarehouseVoList.size() == 0 || jkProductWarehouseVoList == null) {
            return R.fail("发货失败~！仓库无该产品，请核实！");
        }
        Long inventoryQuantity = 0L;
        for (JkProductWarehouseVo jkProductWarehouseVo : jkProductWarehouseVoList) {
            inventoryQuantity = inventoryQuantity + jkProductWarehouseVo.getInventoryQuantity();
        }
        if (inventoryQuantity < update.getShipmentsNumber()) {
            return R.fail("发货失败~！发货数量超过库存数量，请核实！");
        }
        update.setShipmentsNumber(vo.getShipmentsNumber() + update.getShipmentsNumber());
        update.setProductionStatus("已发货");
        if (baseMapper.updateById(update) > 0) {
            //扣除仓库的库存
            for (JkProductWarehouseVo jkProductWarehouseVo : jkProductWarehouseVoList) {
                if (jkProductWarehouseVo.getInventoryQuantity().compareTo(shipmentsNumber) < 0) {
                    shipmentsNumber = shipmentsNumber - jkProductWarehouseVo.getInventoryQuantity();
                    jkProductWarehouseVo.setInventoryQuantity(0L);
                } else {
                    jkProductWarehouseVo.setInventoryQuantity(jkProductWarehouseVo.getInventoryQuantity() - shipmentsNumber);
                    shipmentsNumber = 0L;
                }
                jkProductWarehouseBo.setProductId(jkProductWarehouseVo.getProductId());
                jkProductWarehouseBo.setInventoryQuantity(jkProductWarehouseVo.getInventoryQuantity());
                jkProductWarehouseBo.setProductName(jkProductWarehouseVo.getProductName());
                jkProductWarehouseBo.setProductCode(jkProductWarehouseVo.getProductCode());
                jkProductWarehouseService.updateByBo(jkProductWarehouseBo);
                if (shipmentsNumber == 0L) {
                    break;
                }
            }
            return R.ok();
        } else {
            return R.fail();
        }
    }

    /**
     * 订单开票
     *
     * @param bo
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public R updateByPay(JkOrderBo bo) {
        JkOrder update = MapstructUtils.convert(bo, JkOrder.class);
        //查询已经开票的数量
        JkOrderVo vo = baseMapper.selectVoById(update.getOrderId());
        if (vo.getQuantity().compareTo(vo.getPayNumber() + update.getPayNumber()) < 0) {
            return R.fail("开票失败~！开票数量超过订单数量，请核实！");
        }
        //核实发货数量
        if (vo.getShipmentsNumber().compareTo(vo.getPayNumber() + update.getPayNumber()) < 0) {
            return R.fail("开票失败~！开票数量超过发货数量，请核实！");
        }
        if (vo.getPayNumber() != 0 && vo.getPayNumber() != null) {
            update.setPayNumber(vo.getPayNumber() + update.getPayNumber());
        }
        if (vo.getPayMoney() != null) {
            update.setPayMoney(vo.getPayMoney().add(update.getPayMoney()));
        }
        if (baseMapper.updateById(update) > 0) {
            return R.ok();
        } else {
            return R.fail();
        }
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkOrder entity) {
        //TODO 做一些数据校验,如唯一约束
        //根据附件ID设置附件地址
        if (StringUtils.isNotEmpty(entity.getAttachment())) {
            entity.setAttachmentUrl(ossService.selectUrlByIds(entity.getAttachment()));
        }
        //将handlerId拼接在一起
        if (StringUtils.isNotEmpty(entity.getHandlerId())) {
            entity.setHandlerName(userService.appendUserName(entity.getHandlerId()));
        }
        //设置默认审核人
//        if(StringUtils.isEmpty(entity.getReviewerId())){
//            entity.setReviewerId("1943688784415068161");
//        }
        //将reviewerId拼接
        if (StringUtils.isNotEmpty(entity.getReviewerId())) {
            entity.setReviewer(userService.appendUserName(entity.getReviewerId()));
        }
        //如果审核状态不为空
        if (StringUtils.isNotEmpty(entity.getReviewStatus())) {
            editReviewStatus(entity);
        }
    }

    /**
     *
     */
    public Boolean editHistory(JkOrder update) {
        Boolean flag = false;
        //更新成功则判断是否已经存在该订单的历史流程信息
        JkHistoryOrderInfoBo jkHistoryOrderInfoBo = new JkHistoryOrderInfoBo();
        jkHistoryOrderInfoBo.setOrderId(update.getOrderId());
        List<JkHistoryOrderInfoVo> jkHistoryOrderInfoVos = jkHistoryOrderInfoService.queryList(jkHistoryOrderInfoBo);
        if (jkHistoryOrderInfoVos != null && jkHistoryOrderInfoVos.size() > 0) {
            //如果已存在该订单的历史流程信息则删除
            boolean b = jkHistoryOrderInfoService.deleteByOrderId(update.getOrderId());
            if (b) {
                //删除成功后重新注入当前订单所属产品的所有流程数据，存为订单历史
                flag = insertHistoryOrder(update);
            }
        } else {
            //如果不存在该订单的历史流程信息则直接注入当前订单所属产品的所有流程数据，存为订单历史
            flag = insertHistoryOrder(update);
        }
        return flag;
    }

    /**
     * 关联插入当前订单的历史订单
     */
    private Boolean insertHistoryOrder(JkOrder bo) {
        Boolean b = false;
        if (bo.getProductionType() != null) {
            JkProductSchemeBo jkProductSchemeBo = new JkProductSchemeBo();
            jkProductSchemeBo.setProductId(bo.getProductionType());
            List<JkProductSchemeVo> schemeVos = jkProductSchemeService.queryList(jkProductSchemeBo);
            if (schemeVos != null && !schemeVos.isEmpty()) {
                List<JkHistoryOrderInfo> jkHistoryOrderInfoList = new ArrayList<>();
                int count = 1;
                for (JkProductSchemeVo schemeVo : schemeVos) {
                    JkHistoryOrderInfo jkHistoryOrderInfo = new JkHistoryOrderInfo();
                    jkHistoryOrderInfo.setOrderId(bo.getOrderId());
                    jkHistoryOrderInfo.setSchemeId(schemeVo.getSchemeId());
                    jkHistoryOrderInfo.setSchemeName(schemeVo.getSchemeName());
                    jkHistoryOrderInfo.setSchemeAuditor(schemeVo.getDefaultAuditor());
                    if (schemeVo.getDefaultApplicantList() != null) {
                        Long[] nums = StringUtils.parseLongArray(schemeVo.getDefaultApplicantList());
                        jkHistoryOrderInfo.setSchemeApplicant(nums);
                    }
                    jkHistoryOrderInfo.setSort(schemeVo.getSort());
                    if (count == 1) {
                        jkHistoryOrderInfo.setProductNum(bo.getQuantity());
                    } else {
                        jkHistoryOrderInfo.setProductNum(0L);
                    }
                    jkHistoryOrderInfoList.add(jkHistoryOrderInfo);
                    count++;
                }
                b = jkHistoryOrderInfoService.insertBatch(jkHistoryOrderInfoList);
            }
        }
        return b;
    }

    /**
     * 根据传过来的ReviewStatus判断该走什么流程
     */
    private void editReviewStatus(JkOrder entity) {
        //查询当前订单信息
        JkOrder jkOrder = baseMapper.selectOne(new LambdaQueryWrapper<JkOrder>().eq(JkOrder::getOrderId, entity.getOrderId()));
        String nickname = LoginHelper.getLoginUser().getNickname();
        switch (entity.getReviewStatus()) {
            case "待审核":
                entity.setReviewStatus("待审核");
                //订单默认未审核
                entity.setOrderStatus(1L);
                break;
            case "审核不通过":
                entity.setReviewStatus("【" + nickname + "】审核不通过");
                entity.setOrderStatus(9L);
                break;
            case "审核通过":
                if (StringUtils.isEmpty(entity.getReviewerId())) {
                    entity.setReviewerId(LoginHelper.getLoginUser().getUserId().toString());
                    entity.setReviewer(userService.appendUserName(entity.getReviewerId()));
                }
                entity.setReviewStatus("审核通过");
//                entity.setOrderStatus(2L);
                break;
            case "采购材料":
                entity.setReviewStatus("审核通过");
                entity.setOrderStatus(3L);
                break;
            case "检验通过":
                entity.setReviewStatus("审核通过");
                entity.setOrderStatus(10L);
                break;
            case "检验不通过":
                entity.setReviewStatus("审核通过");
                entity.setOrderStatus(12L);
                break;
            case "开始生产":
                //第一步：根据物料编号查询物料表是否存在物料编码
                entity.setReviewStatus("审核通过");
                entity.setOrderStatus(4L);
                //编辑历史
                Boolean b = editHistory(entity);
                if (b) {
                    //启用历史订单表中的流程
                    Boolean b1 = jkHistoryOrderInfoService.enableByOrderId(entity.getOrderId());
                    if (b1) {
                        //开启第一流程
                        JkHistoryOrderInfoBo jkHistoryOrderInfoBo = new JkHistoryOrderInfoBo();
                        jkHistoryOrderInfoBo.setOrderId(entity.getOrderId());
                        List<JkHistoryOrderInfoVo> jkHistoryOrderInfoVos = jkHistoryOrderInfoService.queryList(jkHistoryOrderInfoBo);
                        if (jkHistoryOrderInfoVos != null && !jkHistoryOrderInfoVos.isEmpty()) {
                            JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoVos.get(0);
                            entity.setProductionStatus(jkHistoryOrderInfoVo.getSchemeName());
                            entity.setProductionStatusHistoryId(jkHistoryOrderInfoVo.getHistoryId());
                        }
                    }
                }
                break;
            case "采购成品":
                if (entity.getOrderStatus() == 17) {
                    entity.setReviewStatus("审核通过");
                    //审核通过则新增内存
                    //执行入库操作 先查询是否已有库存信息
                    JkProductWarehouse jkProductWarehouse = jkProductWarehouseMapper.selectOne(new LambdaQueryWrapper<JkProductWarehouse>()
                        .eq(JkProductWarehouse::getOrderId, entity.getOrderId()));
                    if (jkProductWarehouse == null) {
                        //无库存则新增库存
                        jkProductWarehouse = new JkProductWarehouse();
                        jkProductWarehouse.setOrderId(entity.getOrderId());
                        jkProductWarehouse.setInventoryQuantity(entity.getCheckNumber());
                        jkProductWarehouse.setContractNumber(entity.getContractNumber());
                        jkProductWarehouse.setProductName(entity.getProductName());
                        jkProductWarehouseMapper.insert(jkProductWarehouse);
                    } else {
                        BigDecimal inventoryQuantity = new BigDecimal(jkProductWarehouse.getInventoryQuantity()).add(new BigDecimal(entity.getCheckNumber()));
                        //有库存则修改库存数量
                        jkProductWarehouseMapper.update(new LambdaUpdateWrapper<JkProductWarehouse>()
                            .eq(JkProductWarehouse::getOrderId, entity.getOrderId())
                            .set(JkProductWarehouse::getInventoryQuantity, inventoryQuantity));
                    }
                    //将订单状态更新为已入库
                    entity.setOrderStatus(5L);
                    entity.setCheckNumber(entity.getCheckNumber() + jkOrder.getCheckNumber());
                    //更新可采购数量
                    entity.setCheckByNum(jkOrder.getCheckByNum() - entity.getCheckByNum());

                    entity.setProductionStatus("已入库");
                } else if (entity.getOrderStatus() == 16) {
                    entity.setReviewStatus("审核不通过");
                    entity.setProductionStatus("成品检验未通过");
                    //未通过记录未通过数量
                    entity.setCheckNoNumber(entity.getCheckNumber() + jkOrder.getCheckNoNumber());

                    //更新可采购数量
                    entity.setCheckByNum(jkOrder.getCheckByNum() + entity.getCheckByNum());
                }
                break;
            case "生产检验":
                if (entity.getOrderStatus() == 18) {
                    entity.setReviewStatus("审核通过");
                    //审核通过则新增内存
                    //执行入库操作 先查询是否已有库存信息
                    JkProductWarehouse jkProductWarehouse = jkProductWarehouseMapper.selectOne(new LambdaQueryWrapper<JkProductWarehouse>()
                        .eq(JkProductWarehouse::getOrderId, entity.getOrderId()));
                    if (jkProductWarehouse == null) {
                        //无库存则新增库存
                        jkProductWarehouse = new JkProductWarehouse();
                        jkProductWarehouse.setOrderId(entity.getOrderId());
                        jkProductWarehouse.setInventoryQuantity(entity.getCheckNumber());
                        jkProductWarehouse.setContractNumber(entity.getContractNumber());
                        jkProductWarehouse.setProductName(entity.getProductName());
                        jkProductWarehouseMapper.insert(jkProductWarehouse);
                    } else {
                        BigDecimal inventoryQuantity = new BigDecimal(jkProductWarehouse.getInventoryQuantity()).add(new BigDecimal(entity.getCheckNumber()));
                        //有库存则修改库存数量
                        jkProductWarehouseMapper.update(new LambdaUpdateWrapper<JkProductWarehouse>()
                            .eq(JkProductWarehouse::getOrderId, entity.getOrderId())
                            .set(JkProductWarehouse::getInventoryQuantity, inventoryQuantity));
                    }
                    //将订单状态更新为已入库
                    entity.setOrderStatus(5L);
                    entity.setCheckNumber(entity.getCheckNumber() + jkOrder.getCheckNumber());
                    //更新可采购数量
                    entity.setCheckByNum(jkOrder.getCheckByNum() - entity.getCheckByNum());
                    entity.setProductionStatus("已入库");
                } else if (entity.getOrderStatus() == 19) {
                    entity.setReviewStatus("审核不通过");
                    entity.setProductionStatus("成品检验未通过");
                    //未通过记录未通过数量
                    entity.setCheckNoNumber(entity.getCheckNumber() + jkOrder.getCheckNoNumber());
                    //默认除未通过的都已通过检验
                    entity.setCheckNumber(jkOrder.getCheckNumber() + (entity.getByNumber() - entity.getCheckNoNumber()));
                    //更新可采购数量
                    entity.setCheckByNum(jkOrder.getCheckByNum() + entity.getCheckByNum());
                    //生产成品检验不通过应投入重新生产
                    String jkOrderReProduceFlag = sysConfigService.selectConfigByKey("jk_order_re_produce_flag");
                    if (jkOrderReProduceFlag.equals("1")) {
                        //重新生产
                        entity.setOrderStatus(4L);
                        entity.setProductionStatus("重新生产");
                        JkHistoryOrderInfoBo jkHistoryOrderInfoBo = new JkHistoryOrderInfoBo();
                        jkHistoryOrderInfoBo.setOrderId(entity.getOrderId());
                        List<JkHistoryOrderInfoVo> jkHistoryOrderInfoVos = jkHistoryOrderInfoService.queryList(jkHistoryOrderInfoBo);
                        if (jkHistoryOrderInfoVos != null && !jkHistoryOrderInfoVos.isEmpty()){
                            JkHistoryOrderInfoVo jkHistoryOrderInfoVo = jkHistoryOrderInfoVos.get(0);
                            JkHistoryOrderInfoBo reProduceJkHistoryOrderInfoBo = new JkHistoryOrderInfoBo();
                            reProduceJkHistoryOrderInfoBo.setHistoryId(jkHistoryOrderInfoVo.getHistoryId());
                            reProduceJkHistoryOrderInfoBo.setProductNum(entity.getCheckNumber());
                            jkHistoryOrderInfoService.updateByBo(reProduceJkHistoryOrderInfoBo);
                        }
                    }
                }
                break;
        }
    }

    /**
     * 校验并批量删除俊凯-订单信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public TableDataInfo<JkOrderVo> queryMyOrder(JkOrderBo bo ,Long userId, PageQuery pageQuery) {
        Page<JkOrderVo> jkOrderVoPage = baseMapper.selectMyOrder(bo.getEncode(), userId, pageQuery.build());
        return TableDataInfo.build(jkOrderVoPage);
    }

    @Override
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public boolean outsourceOrder(JkOrderBo bo) {
        Long orderId = bo.getOrderId();
        Long byNumber = bo.getByNumber();
        /**
         * 1.先查详情
         */
        JkOrderVo jkOrderVo = queryById(orderId);
        /**
         * 查询流程详情
         */
        JkHistoryOrderInfoBo jkHistoryOrderInfoBo = new JkHistoryOrderInfoBo();
        jkHistoryOrderInfoBo.setOrderId(orderId);
        List<JkHistoryOrderInfoVo> jkHistoryOrderInfoVos = jkHistoryOrderInfoService.queryList(jkHistoryOrderInfoBo);

        /**
         * 外协第一步，停止对应数量的生产（更改流程中的订单需求数量）
         */
        boolean b = false;
        int i = byNumber.intValue();
        for (JkHistoryOrderInfoVo jkHistoryOrderInfoVo : jkHistoryOrderInfoVos){
            if (i > 0) {
                if (jkHistoryOrderInfoVo.getProductNum() > 0) {
                    JkHistoryOrderInfoBo historyOrderInfoBo = new JkHistoryOrderInfoBo();
                    historyOrderInfoBo.setHistoryId(jkHistoryOrderInfoVo.getHistoryId());
                    if (jkHistoryOrderInfoVo.getProductNum() >= i) {
                        historyOrderInfoBo.setProductNum(jkHistoryOrderInfoVo.getProductNum() - i);
                        i = 0;
                    }else{
                        historyOrderInfoBo.setProductNum(0L);
                        i = i - jkHistoryOrderInfoVo.getProductNum().intValue();
                    }
                    b  = jkHistoryOrderInfoService.updateByBo(historyOrderInfoBo);
                }
            }

        }
        if (b) {
            /**
             * 外协第二步，修改订单中的待检验数量，并更新状态为生产待检验
             */

            bo.setOrderStatus(15L);
            bo.setProductionStatus("生产待检验");
            bo.setByNumber(jkOrderVo.getByNumber() + byNumber);
            JkOrder update = MapstructUtils.convert(bo, JkOrder.class);
            b = baseMapper.updateById(update) > 0;
        }
        return b;
    }
}
