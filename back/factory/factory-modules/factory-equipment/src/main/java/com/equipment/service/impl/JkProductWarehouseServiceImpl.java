package com.equipment.service.impl;

import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.equipment.domain.bo.JkProductWarehouseBo;
import com.equipment.domain.vo.JkProductWarehouseVo;
import com.equipment.domain.JkProductWarehouse;
import com.equipment.mapper.JkProductWarehouseMapper;
import com.equipment.service.IJkProductWarehouseService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 产品仓库Service业务层处理
 *
 * @author xzl
 * @date 2025-05-21
 */
@RequiredArgsConstructor
@Service
public class JkProductWarehouseServiceImpl implements IJkProductWarehouseService {

    private final JkProductWarehouseMapper baseMapper;

    /**
     * 查询产品仓库
     *
     * @param productId 主键
     * @return 产品仓库
     */
    @Override
    public JkProductWarehouseVo queryById(Long productId){
        return baseMapper.selectVoById(productId);
    }

    /**
     * 分页查询产品仓库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 产品仓库分页列表
     */
    @Override
    public TableDataInfo<JkProductWarehouseVo> queryPageList(JkProductWarehouseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkProductWarehouse> lqw = buildQueryWrapper(bo);
        Page<JkProductWarehouseVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的产品仓库列表
     *
     * @param bo 查询条件
     * @return 产品仓库列表
     */
    @Override
    public List<JkProductWarehouseVo> queryList(JkProductWarehouseBo bo) {
        LambdaQueryWrapper<JkProductWarehouse> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkProductWarehouse> buildQueryWrapper(JkProductWarehouseBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkProductWarehouse> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getProductCode()), JkProductWarehouse::getProductCode, bo.getProductCode());
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), JkProductWarehouse::getProductName, bo.getProductName());
        lqw.eq(StringUtils.isNotBlank(bo.getProductType()), JkProductWarehouse::getProductType, bo.getProductType());
        lqw.eq(StringUtils.isNotBlank(bo.getOrderId().toString()), JkProductWarehouse::getOrderId, bo.getOrderId());
        lqw.like(StringUtils.isNotBlank(bo.getContractNumber()), JkProductWarehouse::getContractNumber, bo.getContractNumber());
        lqw.orderByAsc(JkProductWarehouse::getContractNumber);
        lqw.orderByAsc(JkProductWarehouse::getOrderId);
        lqw.orderByAsc(JkProductWarehouse::getProductId);
        return lqw;
    }

    /**
     * 新增产品仓库
     *
     * @param bo 产品仓库
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkProductWarehouseBo bo) {
        JkProductWarehouse add = MapstructUtils.convert(bo, JkProductWarehouse.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setProductId(add.getProductId());
        }
        return flag;
    }

    /**
     * 修改产品仓库
     *
     * @param bo 产品仓库
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkProductWarehouseBo bo) {
        JkProductWarehouse update = MapstructUtils.convert(bo, JkProductWarehouse.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkProductWarehouse entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除产品仓库信息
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
