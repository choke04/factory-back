package com.equipment.service.impl;

import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.json.utils.JsonUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.equipment.service.IJkProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.equipment.domain.bo.JkProductSchemeBo;
import com.equipment.domain.vo.JkProductSchemeVo;
import com.equipment.domain.JkProductScheme;
import com.equipment.mapper.JkProductSchemeMapper;
import com.equipment.service.IJkProductSchemeService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 产品生产流程Service业务层处理
 *
 * @author xzl
 * @date 2025-05-15
 */
@RequiredArgsConstructor
@Service
public class JkProductSchemeServiceImpl implements IJkProductSchemeService {

    private final JkProductSchemeMapper baseMapper;
    private final IJkProductService jkProductService;

    /**
     * 查询产品生产流程
     *
     * @param schemeId 主键
     * @return 产品生产流程
     */
    @Override
    public JkProductSchemeVo queryById(Long schemeId) {
        JkProductSchemeVo jkProductSchemeVo = baseMapper.selectVoById(schemeId);
        jkProductSchemeVo.setProductName(jkProductService.queryById(jkProductSchemeVo.getProductId()).getProductName());
        return jkProductSchemeVo;
    }

    /**
     * 分页查询产品生产流程列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 产品生产流程分页列表
     */
    @Override
    public TableDataInfo<JkProductSchemeVo> queryPageList(JkProductSchemeBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkProductScheme> lqw = buildQueryWrapper(bo);
        Page<JkProductSchemeVo> result = baseMapper.selectVoWithProductPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的产品生产流程列表
     *
     * @param bo 查询条件
     * @return 产品生产流程列表
     */
    @Override
    public List<JkProductSchemeVo> queryList(JkProductSchemeBo bo) {
        LambdaQueryWrapper<JkProductScheme> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoWithProductList(lqw);
    }

    private LambdaQueryWrapper<JkProductScheme> buildQueryWrapper(JkProductSchemeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkProductScheme> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getSchemeName()), JkProductScheme::getSchemeName, bo.getSchemeName());
        lqw.eq(StringUtils.isNotNull(bo.getProductId()), JkProductScheme::getProductId, bo.getProductId());
        lqw.orderByAsc(JkProductScheme::getProductId);
        lqw.orderByAsc(JkProductScheme::getSort);
        return lqw;
    }

    /**
     * 新增产品生产流程
     *
     * @param bo 产品生产流程
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkProductSchemeBo bo) {
        JkProductScheme add = MapstructUtils.convert(bo, JkProductScheme.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setSchemeId(add.getSchemeId());
        }
        return flag;
    }

    /**
     * 修改产品生产流程
     *
     * @param bo 产品生产流程
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkProductSchemeBo bo) {
        JkProductScheme update = MapstructUtils.convert(bo, JkProductScheme.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkProductScheme entity) {

    }

    /**
     * 校验并批量删除产品生产流程信息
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
}
