package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecConfig;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.bo.ApecConfigSaveBo;
import org.dromara.apec.domain.vo.ApecConfigVo;
import org.dromara.apec.mapper.ApecConfigMapper;
import org.dromara.apec.service.IApecConfigService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApecConfigServiceImpl implements IApecConfigService {

    private static final long GLOBAL_STREET_ID = 0L;

    private final ApecConfigMapper configMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<ApecConfigVo> list(Long streetId, String scope, String keyword) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        LambdaQueryWrapper<ApecConfig> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecConfig::getStreetId, resolvedStreetId);
        lqw.eq(StringUtils.isNotBlank(scope), ApecConfig::getScope, scope);
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(ApecConfig::getCfgKey, keyword)
                .or().like(ApecConfig::getRemark, keyword));
        }
        lqw.orderByAsc(ApecConfig::getScope, ApecConfig::getCfgKey, ApecConfig::getId);
        return configMapper.selectList(lqw).stream()
            .map(this::toVo)
            .collect(Collectors.toList());
    }

    @Override
    public ApecConfigVo getById(Long id) {
        ApecConfig config = configMapper.selectById(id);
        if (config != null) {
            checkConfigScope(config.getStreetId());
        }
        return toVo(config);
    }

    @Override
    public void create(ApecConfigSaveBo bo) {
        ApecConfig config = toEntity(bo);
        applyDefaults(config);
        checkConfigScope(config.getStreetId());
        ensureKeyUnique(bo.getId(), config.getStreetId(), bo.getCfgKey());
        configMapper.insert(config);
    }

    @Override
    public void update(ApecConfigSaveBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("config id is required");
        }
        ApecConfig current = configMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("config not found");
        }
        checkConfigScope(current.getStreetId());
        ApecConfig config = toEntity(bo);
        if (config.getStreetId() == null) {
            config.setStreetId(current.getStreetId());
        }
        applyDefaults(config);
        checkConfigScope(config.getStreetId());
        ensureKeyUnique(bo.getId(), config.getStreetId(), bo.getCfgKey());
        if (configMapper.updateById(config) == 0) {
            throw new ServiceException("failed to update config");
        }
    }

    @Override
    public void updateByKey(Long streetId, String cfgKey, ApecConfigSaveBo bo) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        ApecConfig exist = configMapper.selectOne(Wrappers.<ApecConfig>lambdaQuery()
            .eq(ApecConfig::getStreetId, resolvedStreetId)
            .eq(ApecConfig::getCfgKey, cfgKey)
            .last("limit 1"));
        ApecConfig config = toEntity(bo);
        config.setStreetId(resolvedStreetId);
        config.setCfgKey(cfgKey);
        applyDefaults(config);
        if (exist == null) {
            configMapper.insert(config);
            return;
        }
        config.setId(exist.getId());
        if (configMapper.updateById(config) == 0) {
            throw new ServiceException("failed to update config");
        }
    }

    @Override
    public void removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        configMapper.selectBatchIds(ids).forEach(config -> checkConfigScope(config.getStreetId()));
        configMapper.deleteByIds(ids);
    }

    @Override
    public Map<String, Object> getAdminConfig(Long streetId, String scope) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        return getConfigWithFallback(resolvedStreetId, scope);
    }

    @Override
    public Map<String, Object> getPublicConfig(String scope, String streetCode, String host, String path) {
        CmsStreet street = streetScopeService.resolvePublicStreet(streetCode, host, path);
        return getConfigWithFallback(street.getId(), scope);
    }

    private Map<String, Object> getConfigWithFallback(Long streetId, String scope) {
        LambdaQueryWrapper<ApecConfig> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(scope), ApecConfig::getScope, scope);
        lqw.in(ApecConfig::getStreetId, GLOBAL_STREET_ID, streetId);
        lqw.orderByAsc(ApecConfig::getStreetId, ApecConfig::getCfgKey, ApecConfig::getId);
        List<ApecConfig> list = configMapper.selectList(lqw);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (ApecConfig item : list) {
            result.put(item.getCfgKey(), parseValue(item.getCfgType(), item.getCfgValue()));
        }
        return result;
    }

    private Long resolveAdminStreetId(Long streetId) {
        if (streetId != null && streetId == GLOBAL_STREET_ID) {
            if (!streetScopeService.isPlatformAdmin()) {
                throw new ServiceException("只有平台管理员可以访问全局配置");
            }
            return GLOBAL_STREET_ID;
        }
        if (streetId == null) {
            if (streetScopeService.isPlatformAdmin()) {
                return GLOBAL_STREET_ID;
            }
            List<Long> streetIds = streetScopeService.getManageableStreetIds();
            if (CollUtil.isEmpty(streetIds)) {
                throw new ServiceException("当前用户没有可管理街道");
            }
            return streetIds.get(0);
        }
        streetScopeService.checkStreetScope(streetId);
        return streetId;
    }

    private void checkConfigScope(Long streetId) {
        if (streetId == null || streetId == GLOBAL_STREET_ID) {
            if (!streetScopeService.isPlatformAdmin()) {
                throw new ServiceException("只有平台管理员可以维护全局配置");
            }
            return;
        }
        streetScopeService.checkStreetScope(streetId);
    }

    private void ensureKeyUnique(Long id, Long streetId, String cfgKey) {
        boolean exists = configMapper.exists(Wrappers.<ApecConfig>lambdaQuery()
            .eq(ApecConfig::getStreetId, streetId)
            .eq(ApecConfig::getCfgKey, cfgKey)
            .ne(id != null, ApecConfig::getId, id));
        if (exists) {
            throw new ServiceException("cfgKey already exists");
        }
    }

    private ApecConfigVo toVo(ApecConfig config) {
        if (config == null) {
            return null;
        }
        ApecConfigVo vo = new ApecConfigVo();
        vo.setId(config.getId());
        vo.setStreetId(config.getStreetId());
        vo.setCfgKey(config.getCfgKey());
        vo.setCfgValue(config.getCfgValue());
        vo.setCfgType(config.getCfgType());
        vo.setScope(config.getScope());
        vo.setRemark(config.getRemark());
        vo.setUpdateTime(config.getUpdateTime());
        return vo;
    }

    private ApecConfig toEntity(ApecConfigSaveBo bo) {
        if (bo == null) {
            return null;
        }
        ApecConfig config = new ApecConfig();
        config.setId(bo.getId());
        config.setStreetId(bo.getStreetId());
        config.setCfgKey(bo.getCfgKey());
        config.setCfgValue(bo.getCfgValue());
        config.setCfgType(bo.getCfgType());
        config.setScope(bo.getScope());
        config.setRemark(bo.getRemark());
        return config;
    }

    private void applyDefaults(ApecConfig config) {
        if (config.getStreetId() == null) {
            config.setStreetId(GLOBAL_STREET_ID);
        }
        if (StringUtils.isBlank(config.getCfgType())) {
            config.setCfgType("string");
        }
        if (StringUtils.isBlank(config.getScope())) {
            config.setScope("global");
        }
    }

    private Object parseValue(String cfgType, String cfgValue) {
        if (cfgValue == null) {
            return null;
        }
        String type = StringUtils.isBlank(cfgType) ? "string" : cfgType.trim().toLowerCase();
        return switch (type) {
            case "boolean", "bool" -> Boolean.parseBoolean(cfgValue);
            case "number" -> new BigDecimal(cfgValue);
            case "json", "object", "array" -> JsonUtils.isJson(cfgValue)
                ? JsonUtils.parseObject(cfgValue, Object.class)
                : cfgValue;
            default -> cfgValue;
        };
    }
}
