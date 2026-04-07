package com.equipment.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.common.core.constant.CacheNames;
import com.equipment.common.core.exception.ServiceException;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.ObjectUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.redis.utils.CacheUtils;
import com.equipment.domain.JkMaterialData;
import com.equipment.domain.bo.JkMaterialDataBo;
import com.equipment.domain.vo.JkMaterialDataVo;
import com.equipment.mapper.JkMaterialDataMapper;
import com.equipment.service.IJkMaterialDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 物料 业务层处理
 *
 * @author xzl
 */
@RequiredArgsConstructor
@Service
public class JkMaterialDataServiceImpl implements IJkMaterialDataService {

    private final JkMaterialDataMapper baseMapper;

    @Override
    public TableDataInfo<JkMaterialDataVo> selectPageMaterialDataList(JkMaterialDataBo materialData, PageQuery pageQuery) {
        LambdaQueryWrapper<JkMaterialData> lqw = buildQueryWrapper(materialData,false);
        Page<JkMaterialDataVo> page = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(page);
    }

    /**
     * 根据条件分页查询物料数据
     *
     * @param materialData 物料数据信息
     * @return 物料数据集合信息
     */
    @Override
    public List<JkMaterialDataVo> selectMaterialDataList(JkMaterialDataBo materialData,boolean eq) {
        LambdaQueryWrapper<JkMaterialData> lqw = buildQueryWrapper(materialData,eq);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkMaterialData> buildQueryWrapper(JkMaterialDataBo bo,boolean eq) {
        LambdaQueryWrapper<JkMaterialData> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getMaterialSort() != null, JkMaterialData::getMaterialSort, bo.getMaterialSort());
        if(eq){
            lqw.eq(StringUtils.isNotBlank(bo.getMaterialLabel()), JkMaterialData::getMaterialLabel, bo.getMaterialLabel());
        }else {
            lqw.like(StringUtils.isNotBlank(bo.getMaterialLabel()), JkMaterialData::getMaterialLabel, bo.getMaterialLabel());
        }
        lqw.eq(StringUtils.isNotBlank(bo.getMaterialType()), JkMaterialData::getMaterialType, bo.getMaterialType());
        lqw.orderByAsc(JkMaterialData::getMaterialSort);
        return lqw;
    }

    /**
     * 根据物料类型和物料键值查询物料数据信息
     *
     * @param materialType  物料类型
     * @param materialValue 物料键值
     * @return 物料标签
     */
    @Override
    public String selectMaterialLabel(String materialType, String materialValue) {
        return baseMapper.selectOne(new LambdaQueryWrapper<JkMaterialData>()
                .select(JkMaterialData::getMaterialLabel)
                .eq(JkMaterialData::getMaterialType, materialType)
                .eq(JkMaterialData::getMaterialValue, materialValue))
            .getMaterialLabel();
    }

    /**
     * 根据物料数据ID查询信息
     *
     * @param materialCode 物料数据ID
     * @return 物料数据
     */
    @Override
    public JkMaterialDataVo selectMaterialDataById(Long materialCode) {
        return baseMapper.selectVoById(materialCode);
    }

    /**
     * 批量删除物料数据信息
     *
     * @param materialCodes 需要删除的物料数据ID
     */
    @Override
    public void deleteMaterialDataByIds(Long[] materialCodes) {
        for (Long materialCode : materialCodes) {
            JkMaterialData data = baseMapper.selectById(materialCode);
            baseMapper.deleteById(materialCode);
            CacheUtils.evict(CacheNames.SYS_DICT, data.getMaterialType());
        }
    }

    /**
     * 新增保存物料数据信息
     *
     * @param bo 物料数据信息
     * @return 结果
     */
    @CachePut(cacheNames = CacheNames.SYS_DICT, key = "#bo.materialType")
    @Override
    public List<JkMaterialDataVo> insertMaterialData(JkMaterialDataBo bo) {
        JkMaterialData data = MapstructUtils.convert(bo, JkMaterialData.class);
        int row = baseMapper.insert(data);
        if (row > 0) {
            return baseMapper.selectMaterialDataByType(data.getMaterialType());
        }
        throw new ServiceException("操作失败");
    }

    /**
     * 修改保存物料数据信息
     *
     * @param bo 物料数据信息
     * @return 结果
     */
    @CachePut(cacheNames = CacheNames.SYS_DICT, key = "#bo.materialType")
    @Override
    public List<JkMaterialDataVo> updateMaterialData(JkMaterialDataBo bo) {
        JkMaterialData data = MapstructUtils.convert(bo, JkMaterialData.class);
        int row = baseMapper.updateById(data);
        if (row > 0) {
            return baseMapper.selectMaterialDataByType(data.getMaterialType());
        }
        throw new ServiceException("操作失败");
    }

    /**
     * 校验物料键值是否唯一
     *
     * @param material 物料数据
     * @return 结果
     */
    @Override
    public boolean checkMaterialDataUnique(JkMaterialDataBo material) {
        Long materialCode = ObjectUtils.notNull(material.getMaterialCode(), -1L);
        JkMaterialData entity = baseMapper.selectOne(new LambdaQueryWrapper<JkMaterialData>()
            .eq(JkMaterialData::getMaterialType, material.getMaterialType()).eq(JkMaterialData::getMaterialValue, material.getMaterialValue()));
        if (ObjectUtil.isNotNull(entity) && !materialCode.equals(entity.getMaterialCode())) {
            return false;
        }
        return true;
    }

}
