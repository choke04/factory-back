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
import com.equipment.domain.bo.JkWarehouseBo;
import com.equipment.domain.vo.JkWarehouseVo;
import com.equipment.domain.JkWarehouse;
import com.equipment.mapper.JkWarehouseMapper;
import com.equipment.service.IJkWarehouseService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 材料仓库Service业务层处理
 *
 * @author xzl
 * @date 2025-05-18
 */
@RequiredArgsConstructor
@Service
public class JkWarehouseServiceImpl implements IJkWarehouseService {

    private final JkWarehouseMapper baseMapper;

    /**
     * 查询材料仓库
     *
     * @param materialId 主键
     * @return 材料仓库
     */
    @Override
    public JkWarehouseVo queryById(Long materialId){
        return baseMapper.selectVoById(materialId);
    }

    /**
     * 分页查询材料仓库列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 材料仓库分页列表
     */
    @Override
    public TableDataInfo<JkWarehouseVo> queryPageList(JkWarehouseBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkWarehouse> lqw = buildQueryWrapper(bo);
        Page<JkWarehouseVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的材料仓库列表
     *
     * @param bo 查询条件
     * @return 材料仓库列表
     */
    @Override
    public List<JkWarehouseVo> queryList(JkWarehouseBo bo) {
        LambdaQueryWrapper<JkWarehouse> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkWarehouse> buildQueryWrapper(JkWarehouseBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkWarehouse> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(JkWarehouse::getMaterialId);
        lqw.like(StringUtils.isNotBlank(bo.getMaterialCode()), JkWarehouse::getMaterialCode, bo.getMaterialCode());
        lqw.like(StringUtils.isNotBlank(bo.getMaterialName()), JkWarehouse::getMaterialName, bo.getMaterialName());
        lqw.eq(StringUtils.isNotBlank(bo.getMaterialType()), JkWarehouse::getMaterialType, bo.getMaterialType());
        return lqw;
    }

    /**
     * 新增材料仓库
     *
     * @param bo 材料仓库
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkWarehouseBo bo) {
        JkWarehouse add = MapstructUtils.convert(bo, JkWarehouse.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setMaterialId(add.getMaterialId());
        }
        return flag;
    }

    /**
     * 修改材料仓库
     *
     * @param bo 材料仓库
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkWarehouseBo bo) {
        JkWarehouse update = MapstructUtils.convert(bo, JkWarehouse.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkWarehouse entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除材料仓库信息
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
