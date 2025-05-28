package com.equipment.service.impl;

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
import com.equipment.domain.bo.JkProductWareBo;
import com.equipment.domain.vo.JkProductWareVo;
import com.equipment.domain.JkProductWare;
import com.equipment.mapper.JkProductWareMapper;
import com.equipment.service.IJkProductWareService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 生产待入库Service业务层处理
 *
 * @author xzl
 * @date 2025-05-28
 */
@RequiredArgsConstructor
@Service
public class JkProductWareServiceImpl implements IJkProductWareService {

    private final JkProductWareMapper baseMapper;
    private final JkProductWarehouseServiceImpl jkProductWarehouseService;
    private final JkOrderServiceImpl jkOrderService;

    /**
     * 查询生产待入库
     *
     * @param productSchemeId 主键
     * @return 生产待入库
     */
    @Override
    public JkProductWareVo queryById(Long productSchemeId){
        return baseMapper.selectVoById(productSchemeId);
    }

    /**
     * 分页查询生产待入库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 生产待入库分页列表
     */
    @Override
    public TableDataInfo<JkProductWareVo> queryPageList(JkProductWareBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkProductWare> lqw = buildQueryWrapper(bo);
        Page<JkProductWareVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的生产待入库列表
     *
     * @param bo 查询条件
     * @return 生产待入库列表
     */
    @Override
    public List<JkProductWareVo> queryList(JkProductWareBo bo) {
        LambdaQueryWrapper<JkProductWare> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkProductWare> buildQueryWrapper(JkProductWareBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkProductWare> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(JkProductWare::getProductSchemeId);
        lqw.like(StringUtils.isNotBlank(bo.getContractNumber()), JkProductWare::getContractNumber, bo.getContractNumber());
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), JkProductWare::getProductName, bo.getProductName());
        lqw.eq(StringUtils.isNotBlank(bo.getFlag()), JkProductWare::getFlag, bo.getFlag());
        return lqw;
    }

    /**
     * 新增生产待入库
     *
     * @param bo 生产待入库
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkProductWareBo bo) {
        JkProductWare add = MapstructUtils.convert(bo, JkProductWare.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setProductSchemeId(add.getProductSchemeId());
            //如果订单在生产中则设置订单状态为待入库
            JkOrderVo vo  = jkOrderService.queryById(add.getOrderId());
            if(vo.getOrderStatus()==4){
                JkOrderBo jkOrderBo = new JkOrderBo();
                jkOrderBo.setOrderId(bo.getOrderId());
                jkOrderBo.setOrderStatus(5L);
                jkOrderService.updateByBo(jkOrderBo);
            }

        }
        return flag;
    }

    /**
     * 修改生产待入库
     *
     * @param bo 生产待入库
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkProductWareBo bo) {
        JkProductWare update = MapstructUtils.convert(bo, JkProductWare.class);
        validEntityBeforeSave(update);
        if(baseMapper.updateById(update) > 0){
            if(update.getFlag().equals("已入库")){
                //入库成功则增加库存
                JkProductWarehouseBo bo2 = new JkProductWarehouseBo();
                bo2.setContractNumber(update.getContractNumber());
                bo2.setOrderId(bo.getOrderId());
                bo2.setProductName(bo.getProductName());
                //先查询是否已经有库存
                List<JkProductWarehouseVo> jkProductWarehouseVoList = jkProductWarehouseService.queryList(bo2);
                if(jkProductWarehouseVoList.size() > 0){
                    //更新库存
                    bo2.setInventoryQuantity(jkProductWarehouseVoList.get(1).getInventoryQuantity() + bo.getQuantity());
                    return jkProductWarehouseService.updateByBo(bo2);
                }else {
                    bo2.setInventoryQuantity(bo.getQuantity());
                    if(jkProductWarehouseService.insertByBo(bo2)){
                        //库存增加成功，修改订单为已入库
                        JkOrderBo jkOrderBo = new JkOrderBo();
                        jkOrderBo.setOrderId(bo.getOrderId());
                        jkOrderBo.setOrderStatus(5L);
                        return jkOrderService.updateByBo(jkOrderBo);
                    }
                }
                return false;
            }
            return true;
        }else {
            return false;
        }
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkProductWare entity){
        //TODO 做一些数据校验,如唯一约束
        //根据合同号和商品名称查询订单号
        if(StringUtils.isBlank(entity.getOrderId().toString())){
            JkOrderBo bo = new JkOrderBo();
            bo.setProductName(entity.getProductName());
            bo.setContractNumber(entity.getContractNumber());
            entity.setOrderId(jkOrderService.queryList(bo).get(0).getOrderId());
        }


    }

    /**
     * 校验并批量删除生产待入库信息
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
