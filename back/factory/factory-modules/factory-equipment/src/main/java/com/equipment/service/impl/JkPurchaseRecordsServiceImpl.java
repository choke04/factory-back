package com.equipment.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.equipment.common.core.domain.R;
import com.equipment.common.core.service.OssService;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.equipment.domain.bo.JkOrderBo;
import com.equipment.domain.bo.JkProductWarehouseBo;
import com.equipment.domain.vo.JkOrderVo;
import com.equipment.domain.vo.JkProductWarehouseVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.equipment.domain.bo.JkPurchaseRecordsBo;
import com.equipment.domain.vo.JkPurchaseRecordsVo;
import com.equipment.domain.JkPurchaseRecords;
import com.equipment.mapper.JkPurchaseRecordsMapper;
import com.equipment.service.IJkPurchaseRecordsService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 采购记录Service业务层处理
 *
 * @author xzl
 * @date 2025-05-22
 */
@RequiredArgsConstructor
@Service
public class JkPurchaseRecordsServiceImpl implements IJkPurchaseRecordsService {

    private final JkPurchaseRecordsMapper baseMapper;
    private final JkProductWarehouseServiceImpl jkProductWarehouseService;
    private final JkOrderServiceImpl jkOrderService;
    private final OssService ossService;

    /**
     * 查询采购记录
     *
     * @param purchaseRecordsId 主键
     * @return 采购记录
     */
    @Override
    public JkPurchaseRecordsVo queryById(Long purchaseRecordsId){
        return baseMapper.selectVoById(purchaseRecordsId);
    }

    /**
     * 分页查询采购记录列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 采购记录分页列表
     */
    @Override
    public TableDataInfo<JkPurchaseRecordsVo> queryPageList(JkPurchaseRecordsBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkPurchaseRecords> lqw = buildQueryWrapper(bo);
        Page<JkPurchaseRecordsVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的采购记录列表
     *
     * @param bo 查询条件
     * @return 采购记录列表
     */
    @Override
    public List<JkPurchaseRecordsVo> queryList(JkPurchaseRecordsBo bo) {
        LambdaQueryWrapper<JkPurchaseRecords> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkPurchaseRecords> buildQueryWrapper(JkPurchaseRecordsBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkPurchaseRecords> lqw = Wrappers.lambdaQuery();
        lqw.orderByDesc(JkPurchaseRecords::getCreateTime);
        lqw.orderByAsc(JkPurchaseRecords::getUpdateTime);
        lqw.eq(StringUtils.isNotBlank(bo.getContractNumber()), JkPurchaseRecords::getContractNumber, bo.getContractNumber());
        lqw.eq(StringUtils.isNotBlank(bo.getEncode()), JkPurchaseRecords::getEncode, bo.getEncode());
        lqw.eq(StringUtils.isNotBlank(bo.getFlag()), JkPurchaseRecords::getFlag, bo.getFlag());
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), JkPurchaseRecords::getProductName, bo.getProductName());
        lqw.like(StringUtils.isNotBlank(bo.getCompanyName()), JkPurchaseRecords::getCompanyName, bo.getCompanyName());
        return lqw;
    }

    /**
     * 新增采购记录
     *
     * @param bo 采购记录
     * @return 是否新增成功
     */
    @Override
    public R insertByBo(JkPurchaseRecordsBo bo) {
        JkPurchaseRecords add = MapstructUtils.convert(bo, JkPurchaseRecords.class);
        validEntityBeforeSave(add);
        //新增数量不能超过订单数量
        JkOrderBo jkOrderBo = new JkOrderBo();
        jkOrderBo.setContractNumber(add.getContractNumber());
        jkOrderBo.setProductName(add.getProductName());
        jkOrderBo.setEncode(add.getEncode());
        List<JkOrderVo>  jkOrderVoList = jkOrderService.queryList(jkOrderBo);
        if(jkOrderVoList.isEmpty()){
            return R.fail("采购失败~！未查询到相关订单数据，请核实【合同号、商品名称、物料号】是否一致！");
        }
        if(jkOrderVoList.get(0).getCheckByNum()<add.getQuantity()){
            return R.fail("采购失败~！采购数量超过订单可采购数量，请核实！");
        }
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setPurchaseRecordsId(add.getPurchaseRecordsId());
        }
        //更新订单状态
        jkOrderBo.setOrderId(jkOrderVoList.get(0).getOrderId());
        jkOrderBo.setByNumber(jkOrderVoList.get(0).getByNumber()+add.getQuantity());
        jkOrderBo.setCheckByNum(jkOrderVoList.get(0).getCheckByNum()-add.getQuantity());
        jkOrderBo.setOrderStatus(bo.getOrderStatus());
        jkOrderService.updateByBo(jkOrderBo);
        return R.ok();
    }

    /**
     * 修改采购记录
     *
     * @param bo 采购记录
     * @return 是否修改成功
     */
    @Override
    @Transactional(rollbackFor = {RuntimeException.class, Exception.class})
    public Boolean updateByBo(JkPurchaseRecordsBo bo) {
        JkPurchaseRecords update = MapstructUtils.convert(bo, JkPurchaseRecords.class);
        validEntityBeforeSave(update);
        if(baseMapper.updateById(update) > 0){
            if(update.getFlag()!=null&&update.getFlag().equals("已入库")){
                //入库成功则增加库存
                JkProductWarehouseBo bo2 = new JkProductWarehouseBo();
                bo2.setContractNumber(update.getContractNumber());
                bo2.setOrderId(update.getOrderId());
                bo2.setProductName(update.getProductName());
                //先查询是否已经有库存
                List<JkProductWarehouseVo> jkProductWarehouseVoList = jkProductWarehouseService.queryList(bo2);
                if(jkProductWarehouseVoList.size() > 0){
                    //更新库存
                    bo2.setInventoryQuantity(jkProductWarehouseVoList.get(0).getInventoryQuantity() + update.getQuantity());
                    return jkProductWarehouseService.updateByBo(bo2);
                }else {
                    bo2.setInventoryQuantity(update.getQuantity());
                    if(jkProductWarehouseService.insertByBo(bo2)){
                        //库存增加成功，修改订单为已入库,并更新产品合格证
                        JkOrderVo jkOrderBo = jkOrderService.queryById(update.getOrderId());
                        jkOrderBo.setOrderStatus(5L);
                        jkOrderBo.setFinishedProductFile(update.getFinishedProductFile());
                        jkOrderBo.setFinishedProductUrl(update.getFinishedProductUrl());
                        //更新可采购数量，审核通过数量
                        jkOrderBo.setCheckByNum(jkOrderBo.getCheckByNum()-update.getQuantity());
                        jkOrderBo.setCheckNumber(jkOrderBo.getCheckNumber() + update.getQuantity());
                        return jkOrderService.updateByBo(BeanUtil.toBean(jkOrderBo, JkOrderBo.class));
                    }
                }
                return false;
            }
            return true;
        }else {
            return false;
        }
    }


    //仓库件数不能超过待发货数量,待完善





    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkPurchaseRecords entity){
        //TODO 做一些数据校验,如唯一约束
        //根据附件ID设置附件地址
        if (StringUtils.isNotEmpty(entity.getFinishedProductFile())) {
            entity.setFinishedProductUrl(ossService.selectUrlByIds(entity.getFinishedProductFile()));
        }

    }

    /**
     * 校验并批量删除采购记录信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteByIds(ids) > 0;
    }
}
