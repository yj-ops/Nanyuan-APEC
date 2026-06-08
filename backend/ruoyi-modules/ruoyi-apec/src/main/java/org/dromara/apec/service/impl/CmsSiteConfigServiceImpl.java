package org.dromara.apec.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsSiteConfig;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.bo.CmsSiteConfigSaveBo;
import org.dromara.apec.domain.vo.CmsSiteConfigVo;
import org.dromara.apec.domain.vo.PublicSiteConfigVo;
import org.dromara.apec.mapper.CmsSiteConfigMapper;
import org.dromara.apec.mapper.CmsStreetMapper;
import org.dromara.apec.service.ICmsSiteConfigCacheService;
import org.dromara.apec.service.ICmsPublishRecordService;
import org.dromara.apec.service.ICmsSiteConfigService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CmsSiteConfigServiceImpl implements ICmsSiteConfigService {

    private final CmsSiteConfigMapper siteConfigMapper;
    private final CmsStreetMapper streetMapper;
    private final IStreetScopeService streetScopeService;
    private final ICmsSiteConfigCacheService cacheService;
    private final ICmsPublishRecordService publishRecordService;

    @Override
    public CmsSiteConfigVo getAdminConfig(Long streetId) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        CmsStreet street = getStreet(resolvedStreetId);
        CmsSiteConfig config = siteConfigMapper.selectOne(Wrappers.<CmsSiteConfig>lambdaQuery()
            .eq(CmsSiteConfig::getStreetId, resolvedStreetId)
            .last("limit 1"));
        if (config == null) {
            config = buildDefaultConfig(street);
        }
        return toAdminVo(config, street);
    }

    @Override
    public void saveDraft(CmsSiteConfigSaveBo bo) {
        streetScopeService.checkStreetScope(bo.getStreetId());
        getStreet(bo.getStreetId());
        CmsSiteConfig config = siteConfigMapper.selectOne(Wrappers.<CmsSiteConfig>lambdaQuery()
            .eq(CmsSiteConfig::getStreetId, bo.getStreetId())
            .last("limit 1"));
        if (config == null) {
            config = toEntity(bo);
            applyDefaults(config);
            config.setPublishStatus("draft");
            config.setCreateBy(LoginHelper.getUserId());
            siteConfigMapper.insert(config);
            return;
        }
        Integer publishedStatus = config.getStatus();
        boolean published = "published".equals(config.getPublishStatus());
        copyToEntity(bo, config);
        applyDefaults(config);
        if (published) {
            config.setStatus(publishedStatus);
            config.setPublishStatus("published");
        } else {
            config.setPublishStatus("draft");
        }
        config.setUpdateBy(LoginHelper.getUserId());
        siteConfigMapper.updateById(config);
    }

    @Override
    public void publish(Long streetId) {
        streetScopeService.checkStreetScope(streetId);
        CmsStreet street = getStreet(streetId);
        CmsSiteConfig config = requireConfig(streetId);
        PublicSiteConfigVo snapshot = toPublicVo(config, street);
        config.setPublishStatus("published");
        config.setPublishedSnapshot(JsonUtils.toJsonString(snapshot));
        config.setPublishedTime(new Date());
        config.setUpdateBy(LoginHelper.getUserId());
        siteConfigMapper.updateById(config);
        publishRecordService.record(streetId, "site", config.getId(), "publish", snapshot, "站点配置发布");
        cacheService.evict(street.getStreetCode());
    }

    @Override
    public void offline(Long streetId) {
        streetScopeService.checkStreetScope(streetId);
        CmsStreet street = getStreet(streetId);
        CmsSiteConfig config = requireConfig(streetId);
        config.setPublishStatus("offline");
        config.setPublishedSnapshot(null);
        config.setPublishedTime(null);
        config.setUpdateBy(LoginHelper.getUserId());
        siteConfigMapper.updateById(config);
        publishRecordService.record(streetId, "site", config.getId(), "offline", toAdminVo(config, street), "站点配置下架");
        cacheService.evict(street.getStreetCode());
    }

    @Override
    public PublicSiteConfigVo getPublicConfig(String streetCode, String host, String path) {
        CmsStreet street = streetScopeService.resolvePublicStreet(streetCode, host, path);
        PublicSiteConfigVo cached = cacheService.get(street.getStreetCode());
        if (cached != null) {
            return cached;
        }
        CmsSiteConfig config = siteConfigMapper.selectOne(Wrappers.<CmsSiteConfig>lambdaQuery()
            .eq(CmsSiteConfig::getStreetId, street.getId())
            .eq(CmsSiteConfig::getStatus, 1)
            .eq(CmsSiteConfig::getPublishStatus, "published")
            .last("limit 1"));
        if (config == null) {
            throw new ServiceException("站点配置未发布");
        }
        PublicSiteConfigVo vo = parseSnapshot(config);
        if (vo == null) {
            vo = toPublicVo(config, street);
        }
        cacheService.put(street.getStreetCode(), vo);
        return vo;
    }

    private Long resolveAdminStreetId(Long streetId) {
        if (streetId != null) {
            return streetId;
        }
        return streetScopeService.getManageableStreetIds().stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("当前用户未绑定可管理街道"));
    }

    private CmsStreet getStreet(Long streetId) {
        CmsStreet street = streetMapper.selectById(streetId);
        if (street == null || Integer.valueOf(0).equals(street.getStatus())) {
            throw new ServiceException("街道不存在或已停用");
        }
        return street;
    }

    private CmsSiteConfig requireConfig(Long streetId) {
        CmsSiteConfig config = siteConfigMapper.selectOne(Wrappers.<CmsSiteConfig>lambdaQuery()
            .eq(CmsSiteConfig::getStreetId, streetId)
            .last("limit 1"));
        if (config == null) {
            throw new ServiceException("请先保存站点配置草稿");
        }
        return config;
    }

    private CmsSiteConfig buildDefaultConfig(CmsStreet street) {
        CmsSiteConfig config = new CmsSiteConfig();
        config.setStreetId(street.getId());
        config.setSiteNameZh(StringUtils.blankToDefault(street.getStreetName(), "智慧街区数字导览平台"));
        config.setSiteNameEn("Smart Block Digital Guide Platform");
        config.setSiteSlogan("一街一站点，一屏一导览");
        config.setHomeTitle(street.getStreetName());
        config.setHomeSubtitle("智慧街区数字导览");
        config.setDefaultTheme("liquid-light");
        config.setDefaultZoom(BigDecimal.valueOf(14));
        config.setEnableThemeSwitch(1);
        config.setEnableLanguageSwitch(0);
        config.setStatus(1);
        config.setPublishStatus("draft");
        config.setDelFlag(0);
        return config;
    }

    private CmsSiteConfig toEntity(CmsSiteConfigSaveBo bo) {
        CmsSiteConfig config = new CmsSiteConfig();
        copyToEntity(bo, config);
        return config;
    }

    private void copyToEntity(CmsSiteConfigSaveBo bo, CmsSiteConfig config) {
        if (bo.getId() != null) {
            config.setId(bo.getId());
        }
        config.setStreetId(bo.getStreetId());
        config.setSiteNameZh(bo.getSiteNameZh());
        config.setSiteNameEn(bo.getSiteNameEn());
        config.setSiteSlogan(bo.getSiteSlogan());
        config.setHomeTitle(bo.getHomeTitle());
        config.setHomeSubtitle(bo.getHomeSubtitle());
        config.setHomeIntro(bo.getHomeIntro());
        config.setLogoUrl(bo.getLogoUrl());
        config.setFaviconUrl(bo.getFaviconUrl());
        config.setShareTitle(bo.getShareTitle());
        config.setShareDesc(bo.getShareDesc());
        config.setShareImage(bo.getShareImage());
        config.setDefaultTheme(bo.getDefaultTheme());
        config.setThemeConfig(bo.getThemeConfig());
        config.setDefaultLng(bo.getDefaultLng());
        config.setDefaultLat(bo.getDefaultLat());
        config.setDefaultZoom(bo.getDefaultZoom());
        config.setEnableThemeSwitch(bo.getEnableThemeSwitch());
        config.setEnableLanguageSwitch(bo.getEnableLanguageSwitch());
        config.setFooterText(bo.getFooterText());
        config.setIcpText(bo.getIcpText());
        config.setStatus(bo.getStatus());
        config.setRemark(bo.getRemark());
    }

    private void applyDefaults(CmsSiteConfig config) {
        if (StringUtils.isBlank(config.getDefaultTheme())) {
            config.setDefaultTheme("liquid-light");
        }
        if (config.getDefaultZoom() == null) {
            config.setDefaultZoom(BigDecimal.valueOf(14));
        }
        if (config.getEnableThemeSwitch() == null) {
            config.setEnableThemeSwitch(1);
        }
        if (config.getEnableLanguageSwitch() == null) {
            config.setEnableLanguageSwitch(0);
        }
        if (config.getStatus() == null) {
            config.setStatus(1);
        }
        if (config.getDelFlag() == null) {
            config.setDelFlag(0);
        }
    }

    private CmsSiteConfigVo toAdminVo(CmsSiteConfig config, CmsStreet street) {
        CmsSiteConfigVo vo = new CmsSiteConfigVo();
        vo.setId(config.getId());
        vo.setStreetId(config.getStreetId());
        vo.setStreetCode(street.getStreetCode());
        vo.setStreetName(street.getStreetName());
        vo.setSiteNameZh(config.getSiteNameZh());
        vo.setSiteNameEn(config.getSiteNameEn());
        vo.setSiteSlogan(config.getSiteSlogan());
        vo.setHomeTitle(config.getHomeTitle());
        vo.setHomeSubtitle(config.getHomeSubtitle());
        vo.setHomeIntro(config.getHomeIntro());
        vo.setLogoUrl(config.getLogoUrl());
        vo.setFaviconUrl(config.getFaviconUrl());
        vo.setShareTitle(config.getShareTitle());
        vo.setShareDesc(config.getShareDesc());
        vo.setShareImage(config.getShareImage());
        vo.setDefaultTheme(config.getDefaultTheme());
        vo.setThemeConfig(config.getThemeConfig());
        vo.setDefaultLng(config.getDefaultLng());
        vo.setDefaultLat(config.getDefaultLat());
        vo.setDefaultZoom(config.getDefaultZoom());
        vo.setEnableThemeSwitch(config.getEnableThemeSwitch());
        vo.setEnableLanguageSwitch(config.getEnableLanguageSwitch());
        vo.setFooterText(config.getFooterText());
        vo.setIcpText(config.getIcpText());
        vo.setStatus(config.getStatus());
        vo.setPublishStatus(config.getPublishStatus());
        vo.setPublishedTime(config.getPublishedTime());
        vo.setCreateTime(config.getCreateTime());
        vo.setUpdateTime(config.getUpdateTime());
        vo.setRemark(config.getRemark());
        return vo;
    }

    private PublicSiteConfigVo toPublicVo(CmsSiteConfig config, CmsStreet street) {
        PublicSiteConfigVo vo = new PublicSiteConfigVo();
        vo.setStreetId(street.getId());
        vo.setStreetCode(street.getStreetCode());
        vo.setStreetName(street.getStreetName());
        vo.setShortName(street.getShortName());
        vo.setSiteNameZh(config.getSiteNameZh());
        vo.setSiteNameEn(config.getSiteNameEn());
        vo.setSiteSlogan(config.getSiteSlogan());
        vo.setHomeTitle(config.getHomeTitle());
        vo.setHomeSubtitle(config.getHomeSubtitle());
        vo.setHomeIntro(config.getHomeIntro());
        vo.setLogoUrl(config.getLogoUrl());
        vo.setFaviconUrl(config.getFaviconUrl());
        vo.setShareTitle(config.getShareTitle());
        vo.setShareDesc(config.getShareDesc());
        vo.setShareImage(config.getShareImage());
        vo.setDefaultTheme(config.getDefaultTheme());
        vo.setThemeConfig(parseThemeConfig(config.getThemeConfig()));
        vo.setDefaultLng(config.getDefaultLng());
        vo.setDefaultLat(config.getDefaultLat());
        vo.setDefaultZoom(config.getDefaultZoom());
        vo.setEnableThemeSwitch(config.getEnableThemeSwitch() == null || config.getEnableThemeSwitch() == 1);
        vo.setEnableLanguageSwitch(config.getEnableLanguageSwitch() != null && config.getEnableLanguageSwitch() == 1);
        vo.setFooterText(config.getFooterText());
        vo.setIcpText(config.getIcpText());
        return vo;
    }

    private Map<String, Object> parseThemeConfig(String themeConfig) {
        if (StringUtils.isBlank(themeConfig) || !JsonUtils.isJsonObject(themeConfig)) {
            return Collections.emptyMap();
        }
        return JsonUtils.parseObject(themeConfig, new TypeReference<Map<String, Object>>() {
        });
    }

    private PublicSiteConfigVo parseSnapshot(CmsSiteConfig config) {
        if (StringUtils.isBlank(config.getPublishedSnapshot())) {
            return null;
        }
        return JsonUtils.parseObject(config.getPublishedSnapshot(), PublicSiteConfigVo.class);
    }
}
