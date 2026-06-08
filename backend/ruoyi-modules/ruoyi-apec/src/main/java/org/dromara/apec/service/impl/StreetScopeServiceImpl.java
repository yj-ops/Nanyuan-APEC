package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.CmsUserStreetRel;
import org.dromara.apec.mapper.CmsStreetMapper;
import org.dromara.apec.mapper.CmsUserStreetRelMapper;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.constant.TenantConstants;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StreetScopeServiceImpl implements IStreetScopeService {

    private static final Set<String> PLATFORM_ROLE_KEYS = Set.of(
        TenantConstants.SUPER_ADMIN_ROLE_KEY,
        TenantConstants.TENANT_ADMIN_ROLE_KEY,
        "platform-admin"
    );

    private final CmsStreetMapper streetMapper;
    private final CmsUserStreetRelMapper userStreetRelMapper;

    @Override
    public boolean isPlatformAdmin() {
        if (LoginHelper.isSuperAdmin()) {
            return true;
        }
        LoginUser loginUser = LoginHelper.getLoginUser();
        if (loginUser == null || CollUtil.isEmpty(loginUser.getRolePermission())) {
            return false;
        }
        return loginUser.getRolePermission().stream().anyMatch(PLATFORM_ROLE_KEYS::contains);
    }

    @Override
    public List<Long> getManageableStreetIds() {
        if (isPlatformAdmin()) {
            return streetMapper.selectList(Wrappers.<CmsStreet>lambdaQuery()
                    .select(CmsStreet::getId))
                .stream()
                .map(CmsStreet::getId)
                .toList();
        }
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return Collections.emptyList();
        }
        return userStreetRelMapper.selectList(Wrappers.<CmsUserStreetRel>lambdaQuery()
                .select(CmsUserStreetRel::getStreetId)
                .eq(CmsUserStreetRel::getUserId, userId))
            .stream()
            .map(CmsUserStreetRel::getStreetId)
            .distinct()
            .toList();
    }

    @Override
    public void checkStreetScope(Long streetId) {
        if (streetId == null) {
            throw new ServiceException("街道ID不能为空");
        }
        if (isPlatformAdmin()) {
            return;
        }
        if (!getManageableStreetIds().contains(streetId)) {
            throw new ServiceException("无权操作其他街道数据");
        }
    }

    @Override
    public CmsStreet resolvePublicStreet(String streetCode, String host, String path) {
        CmsStreet street = null;
        boolean hasExplicitStreetCode = StringUtils.isNotBlank(streetCode);
        if (hasExplicitStreetCode) {
            street = streetMapper.selectOne(Wrappers.<CmsStreet>lambdaQuery()
                .eq(CmsStreet::getStreetCode, streetCode.trim())
                .eq(CmsStreet::getStatus, 1)
                .last("limit 1"));
            if (street == null) {
                throw new ServiceException("街道不存在或已停用");
            }
        }
        if (street == null && StringUtils.isNotBlank(host)) {
            String cleanHost = host.split(":")[0];
            street = streetMapper.selectOne(Wrappers.<CmsStreet>lambdaQuery()
                .eq(CmsStreet::getDomain, cleanHost)
                .eq(CmsStreet::getStatus, 1)
                .last("limit 1"));
        }
        if (street == null && StringUtils.isNotBlank(path)) {
            String normalizedPath = path.startsWith("/") ? path : "/" + path;
            street = streetMapper.selectList(Wrappers.<CmsStreet>lambdaQuery()
                    .isNotNull(CmsStreet::getPathPrefix)
                    .ne(CmsStreet::getPathPrefix, "")
                    .eq(CmsStreet::getStatus, 1))
                .stream()
                .filter(item -> matchesPathPrefix(normalizedPath, item.getPathPrefix()))
                .findFirst()
                .orElse(null);
        }
        if (street == null) {
            street = streetMapper.selectOne(Wrappers.<CmsStreet>lambdaQuery()
                .eq(CmsStreet::getStreetCode, "nanyuan")
                .eq(CmsStreet::getStatus, 1)
                .last("limit 1"));
        }
        if (street == null) {
            throw new ServiceException("街道不存在或已停用");
        }
        return street;
    }

    private boolean matchesPathPrefix(String path, String pathPrefix) {
        if (StringUtils.isBlank(pathPrefix)) {
            return false;
        }
        String normalizedPrefix = pathPrefix.startsWith("/") ? pathPrefix : "/" + pathPrefix;
        return path.equals(normalizedPrefix) || path.startsWith(normalizedPrefix + "/");
    }
}
