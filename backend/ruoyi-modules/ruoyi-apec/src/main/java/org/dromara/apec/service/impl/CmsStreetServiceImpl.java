package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.CmsUserStreetRel;
import org.dromara.apec.domain.bo.CmsStreetSaveBo;
import org.dromara.apec.domain.bo.CmsStreetUserAuthBo;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;
import org.dromara.apec.domain.vo.CmsStreetVo;
import org.dromara.apec.mapper.CmsStreetAuthUserMapper;
import org.dromara.apec.mapper.CmsStreetMapper;
import org.dromara.apec.mapper.CmsUserStreetRelMapper;
import org.dromara.apec.service.ICmsStreetService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CmsStreetServiceImpl implements ICmsStreetService {

    private final CmsStreetMapper streetMapper;
    private final CmsUserStreetRelMapper userStreetRelMapper;
    private final CmsStreetAuthUserMapper streetAuthUserMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<CmsStreetVo> list(String keyword, Integer status) {
        LambdaQueryWrapper<CmsStreet> lqw = baseQuery(keyword, status);
        if (!streetScopeService.isPlatformAdmin()) {
            List<Long> streetIds = streetScopeService.getManageableStreetIds();
            if (CollUtil.isEmpty(streetIds)) {
                return List.of();
            }
            lqw.in(CmsStreet::getId, streetIds);
        }
        return streetMapper.selectList(lqw).stream()
            .map(this::toVo)
            .collect(Collectors.toList());
    }

    @Override
    public List<CmsStreetVo> listManageable() {
        return list(null, 1);
    }

    @Override
    public CmsStreetVo getById(Long id) {
        streetScopeService.checkStreetScope(id);
        return toVo(streetMapper.selectById(id));
    }

    @Override
    public void create(CmsStreetSaveBo bo) {
        checkPlatformAdmin();
        ensureCodeUnique(null, bo.getStreetCode());
        CmsStreet street = toEntity(bo);
        applyDefaults(street);
        street.setCreateBy(LoginHelper.getUserId());
        streetMapper.insert(street);
    }

    @Override
    public void update(CmsStreetSaveBo bo) {
        checkPlatformAdmin();
        if (bo.getId() == null || streetMapper.selectById(bo.getId()) == null) {
            throw new ServiceException("街道不存在");
        }
        ensureCodeUnique(bo.getId(), bo.getStreetCode());
        CmsStreet street = toEntity(bo);
        applyDefaults(street);
        street.setUpdateBy(LoginHelper.getUserId());
        streetMapper.updateById(street);
    }

    @Override
    public void removeByIds(List<Long> ids) {
        checkPlatformAdmin();
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        streetMapper.deleteByIds(ids);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        checkPlatformAdmin();
        CmsStreet street = streetMapper.selectById(id);
        if (street == null) {
            throw new ServiceException("街道不存在");
        }
        street.setStatus(status);
        street.setUpdateBy(LoginHelper.getUserId());
        streetMapper.updateById(street);
    }

    @Override
    public List<CmsUserStreetRel> listAuthUsers(Long streetId) {
        streetScopeService.checkStreetScope(streetId);
        return userStreetRelMapper.selectList(Wrappers.<CmsUserStreetRel>lambdaQuery()
            .eq(CmsUserStreetRel::getStreetId, streetId)
            .orderByAsc(CmsUserStreetRel::getUserId));
    }

    @Override
    public List<CmsStreetAuthUserOptionVo> listAuthUserOptions(Long streetId) {
        if (streetId == null) {
            checkPlatformAdmin();
        } else {
            streetScopeService.checkStreetScope(streetId);
        }
        return streetAuthUserMapper.selectAuthUserOptions();
    }

    @Override
    public void authUsers(CmsStreetUserAuthBo bo) {
        streetScopeService.checkStreetScope(bo.getStreetId());
        if (streetMapper.selectById(bo.getStreetId()) == null) {
            throw new ServiceException("街道不存在");
        }
        userStreetRelMapper.delete(Wrappers.<CmsUserStreetRel>lambdaQuery()
            .eq(CmsUserStreetRel::getStreetId, bo.getStreetId())
            .in(CmsUserStreetRel::getUserId, bo.getUserIds()));
        for (Long userId : bo.getUserIds()) {
            CmsUserStreetRel rel = new CmsUserStreetRel();
            rel.setUserId(userId);
            rel.setStreetId(bo.getStreetId());
            rel.setRoleType(StringUtils.blankToDefault(bo.getRoleType(), "admin"));
            userStreetRelMapper.insert(rel);
        }
    }

    @Override
    public void revokeAuthUsers(Long streetId, List<Long> userIds) {
        streetScopeService.checkStreetScope(streetId);
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        userStreetRelMapper.delete(Wrappers.<CmsUserStreetRel>lambdaQuery()
            .eq(CmsUserStreetRel::getStreetId, streetId)
            .in(CmsUserStreetRel::getUserId, userIds));
    }

    private LambdaQueryWrapper<CmsStreet> baseQuery(String keyword, Integer status) {
        LambdaQueryWrapper<CmsStreet> lqw = Wrappers.lambdaQuery();
        lqw.eq(status != null, CmsStreet::getStatus, status);
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(CmsStreet::getStreetCode, keyword)
                .or().like(CmsStreet::getStreetName, keyword)
                .or().like(CmsStreet::getShortName, keyword));
        }
        lqw.orderByAsc(CmsStreet::getSortOrder, CmsStreet::getId);
        return lqw;
    }

    private void checkPlatformAdmin() {
        if (!streetScopeService.isPlatformAdmin()) {
            throw new ServiceException("只有平台管理员可以维护街道基础信息");
        }
    }

    private void ensureCodeUnique(Long id, String streetCode) {
        boolean exists = streetMapper.exists(Wrappers.<CmsStreet>lambdaQuery()
            .eq(CmsStreet::getStreetCode, streetCode)
            .ne(id != null, CmsStreet::getId, id));
        if (exists) {
            throw new ServiceException("街道编码已存在");
        }
    }

    private void applyDefaults(CmsStreet street) {
        if (street.getStatus() == null) {
            street.setStatus(1);
        }
        if (street.getSortOrder() == null) {
            street.setSortOrder(0);
        }
        if (street.getDelFlag() == null) {
            street.setDelFlag(0);
        }
    }

    private CmsStreet toEntity(CmsStreetSaveBo bo) {
        CmsStreet street = new CmsStreet();
        street.setId(bo.getId());
        street.setStreetCode(bo.getStreetCode());
        street.setStreetName(bo.getStreetName());
        street.setShortName(bo.getShortName());
        street.setDomain(bo.getDomain());
        street.setPathPrefix(bo.getPathPrefix());
        street.setLogoUrl(bo.getLogoUrl());
        street.setContactName(bo.getContactName());
        street.setContactPhone(bo.getContactPhone());
        street.setStatus(bo.getStatus());
        street.setSortOrder(bo.getSortOrder());
        street.setRemark(bo.getRemark());
        return street;
    }

    private CmsStreetVo toVo(CmsStreet street) {
        if (street == null) {
            return null;
        }
        CmsStreetVo vo = new CmsStreetVo();
        vo.setId(street.getId());
        vo.setStreetCode(street.getStreetCode());
        vo.setStreetName(street.getStreetName());
        vo.setShortName(street.getShortName());
        vo.setDomain(street.getDomain());
        vo.setPathPrefix(street.getPathPrefix());
        vo.setLogoUrl(street.getLogoUrl());
        vo.setContactName(street.getContactName());
        vo.setContactPhone(street.getContactPhone());
        vo.setStatus(street.getStatus());
        vo.setSortOrder(street.getSortOrder());
        vo.setCreateTime(street.getCreateTime());
        vo.setUpdateTime(street.getUpdateTime());
        vo.setRemark(street.getRemark());
        return vo;
    }
}
