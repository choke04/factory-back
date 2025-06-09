package com.equipment.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.equipment.common.core.constant.CacheNames;
import com.equipment.common.core.domain.dto.MaterialDataDTO;
import com.equipment.common.core.domain.dto.MaterialTypeDTO;
import com.equipment.common.core.exception.ServiceException;
import com.equipment.common.core.service.DictService;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.SpringUtils;
import com.equipment.common.core.utils.StreamUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.redis.utils.CacheUtils;
import com.equipment.domain.JkMaterialData;
import com.equipment.domain.JkMaterialType;
import com.equipment.domain.bo.JkMaterialTypeBo;
import com.equipment.domain.vo.JkMaterialDataVo;
import com.equipment.domain.vo.JkMaterialTypeVo;
import com.equipment.mapper.JkMaterialDataMapper;
import com.equipment.mapper.JkMaterialTypeMapper;
import com.equipment.service.IJkMaterialTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 物料 业务层处理
 *
 * @author xzl
 */
@RequiredArgsConstructor
@Service
public class JkMaterialTypeServiceImpl implements IJkMaterialTypeService {

    private final JkMaterialTypeMapper baseMapper;
    private final JkMaterialDataMapper materialDataMapper;

    @Override
    public TableDataInfo<JkMaterialTypeVo> selectPageMaterialTypeList(JkMaterialTypeBo materialType, PageQuery pageQuery) {
        LambdaQueryWrapper<JkMaterialType> lqw = buildQueryWrapper(materialType);
        Page<JkMaterialTypeVo> page = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(page);
    }

    /**
     * 根据条件分页查询物料类型
     *
     * @param materialType 物料类型信息
     * @return 物料类型集合信息
     */
    @Override
    public List<JkMaterialTypeVo> selectMaterialTypeList(JkMaterialTypeBo materialType) {
        LambdaQueryWrapper<JkMaterialType> lqw = buildQueryWrapper(materialType);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkMaterialType> buildQueryWrapper(JkMaterialTypeBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkMaterialType> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getMaterialName()), JkMaterialType::getMaterialName, bo.getMaterialName());
        lqw.like(StringUtils.isNotBlank(bo.getMaterialType()), JkMaterialType::getMaterialType, bo.getMaterialType());
        lqw.between(params.get("beginTime") != null && params.get("endTime") != null,
            JkMaterialType::getCreateTime, params.get("beginTime"), params.get("endTime"));
        lqw.orderByAsc(JkMaterialType::getMaterialId);
        return lqw;
    }

    /**
     * 根据所有物料类型
     *
     * @return 物料类型集合信息
     */
    @Override
    public List<JkMaterialTypeVo> selectMaterialTypeAll() {
        return baseMapper.selectVoList();
    }

    /**
     * 根据物料类型查询物料数据
     *
     * @param materialType 物料类型
     * @return 物料数据集合信息
     */
    @Cacheable(cacheNames = CacheNames.SYS_DICT, key = "#materialType")
    @Override
    public List<JkMaterialDataVo> selectMaterialDataByType(String materialType) {
        List<JkMaterialDataVo> materialDatas = materialDataMapper.selectMaterialDataByType(materialType);
        if (CollUtil.isNotEmpty(materialDatas)) {
            return materialDatas;
        }
        return null;
    }

    /**
     * 根据物料类型ID查询信息
     *
     * @param materialId 物料类型ID
     * @return 物料类型
     */
    @Override
    public JkMaterialTypeVo selectMaterialTypeById(Long materialId) {
        return baseMapper.selectVoById(materialId);
    }

    /**
     * 根据物料类型查询信息
     *
     * @param materialType 物料类型
     * @return 物料类型
     */
    @Cacheable(cacheNames = CacheNames.SYS_DICT_TYPE, key = "#materialType")
    @Override
    public JkMaterialTypeVo selectMaterialTypeByType(String materialType) {
        return baseMapper.selectVoOne(new LambdaQueryWrapper<JkMaterialType>().eq(JkMaterialType::getMaterialType, materialType));
    }

    /**
     * 批量删除物料类型信息
     *
     * @param materialIds 需要删除的物料ID
     */
    @Override
    public void deleteMaterialTypeByIds(Long[] materialIds) {
        for (Long materialId : materialIds) {
            JkMaterialType materialType = baseMapper.selectById(materialId);
            if (materialDataMapper.exists(new LambdaQueryWrapper<JkMaterialData>()
                .eq(JkMaterialData::getMaterialType, materialType.getMaterialType()))) {
                throw new ServiceException(String.format("%1$s已分配,不能删除", materialType.getMaterialName()));
            }
            CacheUtils.evict(CacheNames.SYS_DICT, materialType.getMaterialType());
            CacheUtils.evict(CacheNames.SYS_DICT_TYPE, materialType.getMaterialType());
        }
        baseMapper.deleteByIds(Arrays.asList(materialIds));
    }

    /**
     * 重置物料缓存数据
     */
    @Override
    public void resetMaterialCache() {
        CacheUtils.clear(CacheNames.SYS_DICT);
        CacheUtils.clear(CacheNames.SYS_DICT_TYPE);
    }

    /**
     * 新增保存物料类型信息
     *
     * @param bo 物料类型信息
     * @return 结果
     */
    @CachePut(cacheNames = CacheNames.SYS_DICT, key = "#bo.materialType")
    @Override
    public List<JkMaterialDataVo> insertMaterialType(JkMaterialTypeBo bo) {
        JkMaterialType material = MapstructUtils.convert(bo, JkMaterialType.class);
        int row = baseMapper.insert(material);
        if (row > 0) {
            // 新增 type 下无 data 数据 返回空防止缓存穿透
            return new ArrayList<>();
        }
        throw new ServiceException("操作失败");
    }

    /**
     * 修改保存物料类型信息
     *
     * @param bo 物料类型信息
     * @return 结果
     */
    @CachePut(cacheNames = CacheNames.SYS_DICT, key = "#bo.materialType")
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<JkMaterialDataVo> updateMaterialType(JkMaterialTypeBo bo) {
        JkMaterialType material = MapstructUtils.convert(bo, JkMaterialType.class);
        JkMaterialType oldMaterial = baseMapper.selectById(material.getMaterialId());
        materialDataMapper.update(null, new LambdaUpdateWrapper<JkMaterialData>()
            .set(JkMaterialData::getMaterialType, material.getMaterialType())
            .eq(JkMaterialData::getMaterialType, oldMaterial.getMaterialType()));
        int row = baseMapper.updateById(material);
        if (row > 0) {
            CacheUtils.evict(CacheNames.SYS_DICT, oldMaterial.getMaterialType());
            CacheUtils.evict(CacheNames.SYS_DICT_TYPE, oldMaterial.getMaterialType());
            return materialDataMapper.selectMaterialDataByType(material.getMaterialType());
        }
        throw new ServiceException("操作失败");
    }

    /**
     * 校验物料类型称是否唯一
     *
     * @param materialType 物料类型
     * @return 结果
     */
    @Override
    public boolean checkMaterialTypeUnique(JkMaterialTypeBo materialType) {
        boolean exist = baseMapper.exists(new LambdaQueryWrapper<JkMaterialType>()
            .eq(JkMaterialType::getMaterialType, materialType.getMaterialType())
            .ne(ObjectUtil.isNotNull(materialType.getMaterialId()), JkMaterialType::getMaterialId, materialType.getMaterialId()));
        return !exist;
    }

    /**
     * 根据物料类型和物料值获取物料标签
     *
     * @param materialType  物料类型
     * @param materialValue 物料值
     * @param separator 分隔符
     * @return 物料标签
     */
    public String getMaterialLabel(String materialType, String materialValue, String separator) {
        List<JkMaterialDataVo> datas = SpringUtils.getAopProxy(this).selectMaterialDataByType(materialType);
        Map<String, String> map = StreamUtils.toMap(datas, JkMaterialDataVo::getMaterialValue, JkMaterialDataVo::getMaterialLabel);
        if (StringUtils.containsAny(materialValue, separator)) {
            return Arrays.stream(materialValue.split(separator))
                .map(v -> map.getOrDefault(v, StringUtils.EMPTY))
                .collect(Collectors.joining(separator));
        } else {
            return map.getOrDefault(materialValue, StringUtils.EMPTY);
        }
    }

    /**
     * 根据物料类型和物料标签获取物料值
     *
     * @param materialType  物料类型
     * @param materialLabel 物料标签
     * @param separator 分隔符
     * @return 物料值
     */

    public String getMaterialValue(String materialType, String materialLabel, String separator) {
        List<JkMaterialDataVo> datas = SpringUtils.getAopProxy(this).selectMaterialDataByType(materialType);
        Map<String, String> map = StreamUtils.toMap(datas, JkMaterialDataVo::getMaterialLabel, JkMaterialDataVo::getMaterialValue);
        if (StringUtils.containsAny(materialLabel, separator)) {
            return Arrays.stream(materialLabel.split(separator))
                .map(l -> map.getOrDefault(l, StringUtils.EMPTY))
                .collect(Collectors.joining(separator));
        } else {
            return map.getOrDefault(materialLabel, StringUtils.EMPTY);
        }
    }

    /**
     * 获取物料下所有的物料值与标签
     *
     * @param materialType 物料类型
     * @return materialValue为key，materialLabel为值组成的Map
     */

    public Map<String, String> getAllMaterialByMaterialType(String materialType) {
        List<JkMaterialDataVo> list = SpringUtils.getAopProxy(this).selectMaterialDataByType(materialType);
        // 保证顺序
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (JkMaterialDataVo vo : list) {
            map.put(vo.getMaterialValue(), vo.getMaterialLabel());
        }
        return map;
    }

    /**
     * 根据物料类型查询详细信息
     *
     * @param materialType 物料类型
     * @return 物料类型详细信息
     */

    public MaterialTypeDTO getMaterialType(String materialType) {
        JkMaterialTypeVo vo = SpringUtils.getAopProxy(this).selectMaterialTypeByType(materialType);
        return BeanUtil.toBean(vo, MaterialTypeDTO.class);
    }

    /**
     * 根据物料类型查询物料数据列表
     *
     * @param materialType 物料类型
     * @return 物料数据列表
     */

    public List<MaterialDataDTO> getMaterialData(String materialType) {
        List<JkMaterialDataVo> list = SpringUtils.getAopProxy(this).selectMaterialDataByType(materialType);
        return BeanUtil.copyToList(list, MaterialDataDTO.class);
    }

}
