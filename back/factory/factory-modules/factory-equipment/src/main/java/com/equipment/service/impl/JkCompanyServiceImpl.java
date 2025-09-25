package com.equipment.service.impl;

import com.equipment.common.core.service.OssService;
import com.equipment.common.core.utils.MapstructUtils;
import com.equipment.common.core.utils.StringUtils;
import com.equipment.common.mybatis.core.page.TableDataInfo;
import com.equipment.common.mybatis.core.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.equipment.domain.bo.JkCompanyBo;
import com.equipment.domain.vo.JkCompanyVo;
import com.equipment.domain.JkCompany;
import com.equipment.mapper.JkCompanyMapper;
import com.equipment.service.IJkCompanyService;

import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 成品采购公司Service业务层处理
 *
 * @author xzl
 * @date 2025-09-16
 */
@RequiredArgsConstructor
@Service
public class JkCompanyServiceImpl implements IJkCompanyService {

    private final JkCompanyMapper baseMapper;
    private final OssService ossService;

    /**
     * 查询成品采购公司
     *
     * @param companyId 主键
     * @return 成品采购公司
     */
    @Override
    public JkCompanyVo queryById(Long companyId){
        return baseMapper.selectVoById(companyId);
    }

    /**
     * 分页查询成品采购公司列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 成品采购公司分页列表
     */
    @Override
    public TableDataInfo<JkCompanyVo> queryPageList(JkCompanyBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<JkCompany> lqw = buildQueryWrapper(bo);
        Page<JkCompanyVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的成品采购公司列表
     *
     * @param bo 查询条件
     * @return 成品采购公司列表
     */
    @Override
    public List<JkCompanyVo> queryList(JkCompanyBo bo) {
        LambdaQueryWrapper<JkCompany> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<JkCompany> buildQueryWrapper(JkCompanyBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<JkCompany> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(JkCompany::getCompanyId);
        lqw.like(StringUtils.isNotBlank(bo.getCompanyName()), JkCompany::getCompanyName, bo.getCompanyName());
        lqw.eq(bo.getUnitPrice() != null, JkCompany::getUnitPrice, bo.getUnitPrice());
        lqw.like(StringUtils.isNotBlank(bo.getProductName()), JkCompany::getProductName, bo.getProductName());
        lqw.eq(StringUtils.isNotBlank(bo.getEncode()), JkCompany::getEncode, bo.getEncode());
        return lqw;
    }

    /**
     * 新增成品采购公司
     *
     * @param bo 成品采购公司
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(JkCompanyBo bo) {
        JkCompany add = MapstructUtils.convert(bo, JkCompany.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setCompanyId(add.getCompanyId());
        }
        return flag;
    }

    /**
     * 修改成品采购公司
     *
     * @param bo 成品采购公司
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(JkCompanyBo bo) {
        JkCompany update = MapstructUtils.convert(bo, JkCompany.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(JkCompany entity){
        //TODO 做一些数据校验,如唯一约束
        //根据附件ID设置附件地址
        if (StringUtils.isNotEmpty(entity.getAttachment())) {
            entity.setAttachmentUrl(ossService.selectUrlByIds(entity.getAttachment()));
        }
    }

    /**
     * 校验并批量删除成品采购公司信息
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
