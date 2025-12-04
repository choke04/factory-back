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
import com.equipment.domain.bo.JkProductBo;
import com.equipment.domain.vo.JkProductVo;
import com.equipment.domain.JkProduct;
import com.equipment.mapper.JkProductMapper;
import com.equipment.service.IJkProductService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 产品标识Service业务层处理
 *
 * @author xzl
 * @date 2025-05-15
 */
@RequiredArgsConstructor
@Service
public class JkProductServiceImpl implements IJkProductService {

    private final JkProductMapper baseMapper;

    /**
     * 查询产品标识
     *
     * @param productId 主键
     * @return 产品标识
     */
    @Override
    public JkProductVo queryById(Long productId){
        return baseMapper.selectVoById(productId);
    }

    /**
     * 分页查询产品标识列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 产品标识分页列表
     */
    @Override
    public TableDataInfo<JkProductVo> queryPageList(JkProductBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkProduct> lqw = buildQueryWrapper(bo);
        Page<JkProductVo> result = baseMapper.selectVoWithSchemePage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的产品标识列表
     *
     * @param bo 查询条件
     * @return 产品标识列表
     */
    @Override
    public List<JkProductVo> queryList(JkProductBo bo) {
        LambdaQueryWrapper<JkProduct> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getProductName()), JkProduct::getProductName, bo.getProductName());
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkProduct> buildQueryWrapper(JkProductBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkProduct> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(JkProduct::getProductId);
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), JkProduct::getProductName, bo.getProductName());
        return lqw;
    }

    /**
     * 新增产品标识
     *
     * @param bo 产品标识
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkProductBo bo) {
        JkProduct add = MapstructUtils.convert(bo, JkProduct.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setProductId(add.getProductId());
        }
        return flag;
    }

    /**
     * 修改产品标识
     *
     * @param bo 产品标识
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkProductBo bo) {
        JkProduct update = MapstructUtils.convert(bo, JkProduct.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkProduct entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除产品标识信息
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
