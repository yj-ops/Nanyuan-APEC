package org.dromara.apec.service.impl;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.CmsUserStreetRel;
import org.dromara.apec.domain.bo.CmsStreetAuthSaveBo;
import org.dromara.apec.domain.bo.CmsStreetUserBindBo;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;
import org.dromara.apec.domain.vo.CmsStreetUserStreetVo;
import org.dromara.apec.domain.vo.CmsStreetUserVo;
import org.dromara.apec.mapper.CmsStreetAuthUserMapper;
import org.dromara.apec.mapper.CmsStreetMapper;
import org.dromara.apec.mapper.CmsStreetUserMapper;
import org.dromara.apec.mapper.CmsUserStreetRelMapper;
import org.dromara.apec.service.ICmsStreetUserService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CmsStreetUserServiceImpl implements ICmsStreetUserService {

    private static final String DEFAULT_ROLE_TYPE = "viewer";

    private final CmsStreetUserMapper streetUserMapper;
    private final CmsStreetAuthUserMapper authUserMapper;
    private final CmsStreetMapper streetMapper;
    private final CmsUserStreetRelMapper userStreetRelMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<CmsStreetUserVo> listUsers(String userName, String phonenumber, String status, Long streetId, String roleType) {
        List<Long> manageableStreetIds = resolveManageableStreetIds();
        if (!streetScopeService.isPlatformAdmin() && CollUtil.isEmpty(manageableStreetIds)) {
            return List.of();
        }
        if (streetId != null) {
            streetScopeService.checkStreetScope(streetId);
        }
        List<CmsStreetUserVo> users = streetUserMapper.selectStreetUsers(
            userName, phonenumber, status, streetId, roleType, manageableStreetIds);
        fillUserAuthorizations(users, manageableStreetIds);
        return users;
    }

    @Override
    public CmsStreetUserVo getUserDetail(Long userId) {
        CmsStreetUserVo user = streetUserMapper.selectUserById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        List<Long> manageableStreetIds = resolveManageableStreetIds();
        if (!streetScopeService.isPlatformAdmin() && CollUtil.isEmpty(manageableStreetIds)) {
            throw new ServiceException("无权访问该用户的街道授权");
        }
        fillUserAuthorizations(List.of(user), manageableStreetIds);
        if (!streetScopeService.isPlatformAdmin() && CollUtil.isEmpty(user.getStreets())) {
            throw new ServiceException("无权访问该用户的街道授权");
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindUserStreets(CmsStreetUserBindBo bo) {
        if (bo.getUserId() == null) {
            throw new ServiceException("用户ID不能为空");
        }
        if (CollUtil.isEmpty(bo.getStreetIds())) {
            throw new ServiceException("街道ID不能为空");
        }
        List<Long> streetIds = distinctIds(bo.getStreetIds());
        if (CollUtil.isEmpty(streetIds)) {
            throw new ServiceException("街道ID不能为空");
        }
        checkStreetIds(streetIds);
        userStreetRelMapper.delete(Wrappers.<CmsUserStreetRel>lambdaQuery()
            .eq(CmsUserStreetRel::getUserId, bo.getUserId())
            .in(CmsUserStreetRel::getStreetId, streetIds));
        for (Long streetId : streetIds) {
            CmsUserStreetRel rel = new CmsUserStreetRel();
            rel.setUserId(bo.getUserId());
            rel.setStreetId(streetId);
            rel.setRoleType(normalizeRoleType(bo.getRoleType()));
            userStreetRelMapper.insert(rel);
        }
        cleanOnlineUser(bo.getUserId());
    }

    @Override
    public void removeUserStreet(Long userId, Long streetId) {
        streetScopeService.checkStreetScope(streetId);
        userStreetRelMapper.delete(Wrappers.<CmsUserStreetRel>lambdaQuery()
            .eq(CmsUserStreetRel::getUserId, userId)
            .eq(CmsUserStreetRel::getStreetId, streetId));
        cleanOnlineUser(userId);
    }

    @Override
    public List<CmsStreetUserVo> listStreetAuthUsers(Long streetId, String userName, String phonenumber, String roleType, String status) {
        if (streetId == null) {
            throw new ServiceException("街道ID不能为空");
        }
        streetScopeService.checkStreetScope(streetId);
        return listUsers(userName, phonenumber, status, streetId, roleType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addStreetUser(CmsStreetAuthSaveBo bo) {
        saveStreetUser(bo, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStreetUserRoleType(CmsStreetAuthSaveBo bo) {
        saveStreetUser(bo, false);
    }

    @Override
    public void removeStreetUser(CmsStreetAuthSaveBo bo) {
        if (bo.getStreetId() == null || bo.getUserId() == null) {
            throw new ServiceException("街道ID和用户ID不能为空");
        }
        removeUserStreet(bo.getUserId(), bo.getStreetId());
    }

    @Override
    public List<CmsStreetAuthUserOptionVo> listUserOptions(String keyword) {
        List<CmsStreetAuthUserOptionVo> users = authUserMapper.selectAuthUserOptions();
        if (StringUtils.isBlank(keyword)) {
            return users;
        }
        String lowerKeyword = keyword.trim().toLowerCase();
        return users.stream()
            .filter(user -> containsIgnoreCase(user.getUserName(), lowerKeyword)
                || containsIgnoreCase(user.getNickName(), lowerKeyword))
            .toList();
    }

    private void saveStreetUser(CmsStreetAuthSaveBo bo, boolean insertWhenMissing) {
        if (bo.getStreetId() == null || bo.getUserId() == null) {
            throw new ServiceException("街道ID和用户ID不能为空");
        }
        checkStreetIds(List.of(bo.getStreetId()));
        CmsUserStreetRel current = userStreetRelMapper.selectOne(Wrappers.<CmsUserStreetRel>lambdaQuery()
            .eq(CmsUserStreetRel::getStreetId, bo.getStreetId())
            .eq(CmsUserStreetRel::getUserId, bo.getUserId())
            .last("limit 1"));
        if (current == null) {
            if (!insertWhenMissing) {
                throw new ServiceException("街道授权不存在");
            }
            current = new CmsUserStreetRel();
            current.setStreetId(bo.getStreetId());
            current.setUserId(bo.getUserId());
        }
        current.setRoleType(normalizeRoleType(bo.getRoleType()));
        if (current.getId() == null) {
            userStreetRelMapper.insert(current);
        } else {
            userStreetRelMapper.updateById(current);
        }
        cleanOnlineUser(bo.getUserId());
    }

    private void cleanOnlineUser(Long userId) {
        if (userId == null) {
            return;
        }
        List<String> keys = StpUtil.searchTokenValue("", 0, -1, false);
        if (CollUtil.isEmpty(keys)) {
            return;
        }
        keys.parallelStream().forEach(key -> {
            String token = StringUtils.substringAfterLast(key, ":");
            if (StpUtil.stpLogic.getTokenActiveTimeoutByToken(token) < -1) {
                return;
            }
            LoginUser loginUser = LoginHelper.getLoginUser(token);
            if (loginUser == null || !userId.equals(loginUser.getUserId())) {
                return;
            }
            try {
                StpUtil.logoutByTokenValue(token);
            } catch (NotLoginException ignored) {
            }
        });
    }

    private void fillUserAuthorizations(List<CmsStreetUserVo> users, List<Long> manageableStreetIds) {
        if (CollUtil.isEmpty(users)) {
            return;
        }
        List<Long> userIds = users.stream().map(CmsStreetUserVo::getUserId).toList();
        Map<Long, List<CmsStreetUserStreetVo>> streetMap = streetUserMapper.selectStreetsByUserIds(userIds, manageableStreetIds)
            .stream()
            .collect(Collectors.groupingBy(CmsStreetUserStreetVo::getUserId));
        for (CmsStreetUserVo user : users) {
            List<CmsStreetUserStreetVo> streets = streetMap.getOrDefault(user.getUserId(), List.of());
            user.setStreets(streets);
            user.setStreetNames(joinDistinct(streets, CmsStreetUserStreetVo::getStreetName));
            user.setRoleTypes(joinDistinct(streets, CmsStreetUserStreetVo::getRoleType));
        }
    }

    private List<Long> resolveManageableStreetIds() {
        return streetScopeService.isPlatformAdmin() ? null : streetScopeService.getManageableStreetIds();
    }

    private void checkStreetIds(List<Long> streetIds) {
        for (Long streetId : streetIds) {
            streetScopeService.checkStreetScope(streetId);
        }
        long count = streetMapper.selectCount(Wrappers.<CmsStreet>lambdaQuery()
            .in(CmsStreet::getId, streetIds));
        if (count != streetIds.size()) {
            throw new ServiceException("街道不存在");
        }
    }

    private List<Long> distinctIds(List<Long> ids) {
        return ids.stream().filter(id -> id != null).distinct().toList();
    }

    private String normalizeRoleType(String roleType) {
        return StringUtils.blankToDefault(roleType, DEFAULT_ROLE_TYPE);
    }

    private <T> String joinDistinct(List<T> list, Function<T, String> mapper) {
        if (CollUtil.isEmpty(list)) {
            return "";
        }
        return list.stream()
            .map(mapper)
            .filter(StringUtils::isNotBlank)
            .distinct()
            .collect(Collectors.joining("、"));
    }

    private boolean containsIgnoreCase(String value, String lowerKeyword) {
        return StringUtils.isNotBlank(value) && value.toLowerCase().contains(lowerKeyword);
    }
}
