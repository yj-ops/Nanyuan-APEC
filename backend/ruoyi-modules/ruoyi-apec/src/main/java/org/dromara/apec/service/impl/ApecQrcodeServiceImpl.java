package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecActivity;
import org.dromara.apec.domain.ApecQrcode;
import org.dromara.apec.domain.ApecRoute;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.PoiI18n;
import org.dromara.apec.mapper.ApecActivityMapper;
import org.dromara.apec.domain.vo.ApecQrcodeVo;
import org.dromara.apec.mapper.ApecRouteMapper;
import org.dromara.apec.mapper.ApecQrcodeMapper;
import org.dromara.apec.mapper.CmsStreetMapper;
import org.dromara.apec.mapper.PoiI18nMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.IApecQrcodeService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ApecQrcodeServiceImpl implements IApecQrcodeService {

    private final ApecQrcodeMapper qrcodeMapper;
    private final PoiMapper poiMapper;
    private final PoiI18nMapper poiI18nMapper;
    private final ApecRouteMapper routeMapper;
    private final ApecActivityMapper activityMapper;
    private final CmsStreetMapper streetMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<ApecQrcodeVo> list(Long streetId, String bizType, Long bizId) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        String normalizedBizType = StringUtils.isBlank(bizType) ? null : bizType.trim().toLowerCase();
        return qrcodeMapper.selectList(Wrappers.<ApecQrcode>lambdaQuery()
                .eq(ApecQrcode::getStreetId, resolvedStreetId)
                .eq(StringUtils.isNotBlank(normalizedBizType), ApecQrcode::getBizType, normalizedBizType)
                .eq(bizId != null, ApecQrcode::getBizId, bizId)
                .orderByDesc(ApecQrcode::getCreateTime, ApecQrcode::getId))
            .stream()
            .map(this::toVo)
            .toList();
    }

    @Override
    public ApecQrcodeVo generate(Long streetId, String bizType, Long bizId, String baseUrl) {
        if (StringUtils.isBlank(bizType) || bizId == null) {
            throw new ServiceException("bizType and bizId are required");
        }
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        String normalizedBizType = bizType.trim().toLowerCase();
        String url = buildUrl(resolvedStreetId, normalizedBizType, bizId, baseUrl);
        ApecQrcode exist = qrcodeMapper.selectOne(Wrappers.<ApecQrcode>lambdaQuery()
            .eq(ApecQrcode::getStreetId, resolvedStreetId)
            .eq(ApecQrcode::getBizType, normalizedBizType)
            .eq(ApecQrcode::getBizId, bizId)
            .eq(ApecQrcode::getVersion, 1));
        if (exist != null) {
            exist.setUrl(url);
            qrcodeMapper.updateById(exist);
            return toVo(exist);
        }
        ApecQrcode qrcode = new ApecQrcode();
        qrcode.setStreetId(resolvedStreetId);
        qrcode.setBizType(normalizedBizType);
        qrcode.setBizId(bizId);
        qrcode.setUrl(url);
        qrcode.setHasLogo(0);
        qrcode.setVersion(1);
        qrcodeMapper.insert(qrcode);
        return toVo(qrcode);
    }

    @Override
    public List<ApecQrcodeVo> generateBatch(Long streetId, String bizType, List<Long> bizIds, String baseUrl) {
        if (CollUtil.isEmpty(bizIds)) {
            return Collections.emptyList();
        }
        return bizIds.stream()
            .distinct()
            .map(id -> generate(streetId, bizType, id, baseUrl))
            .toList();
    }

    @Override
    public ApecQrcodeVo getById(Long id) {
        ApecQrcode qrcode = qrcodeMapper.selectById(id);
        if (qrcode != null) {
            streetScopeService.checkStreetScope(qrcode.getStreetId());
        }
        return toVo(qrcode);
    }

    private String buildUrl(Long streetId, String bizType, Long bizId, String baseUrl) {
        String prefix = (StringUtils.isBlank(baseUrl) ? "" : baseUrl).replaceAll("/+$", "");
        return switch (bizType) {
            case "poi" -> {
                Poi poi = poiMapper.selectById(bizId);
                if (poi == null) {
                    throw new ServiceException("poi not found: " + bizId);
                }
                ensureSameStreet(streetId, poi.getStreetId(), "poi", bizId);
                yield prefix + "/poi/" + bizId + "?street=" + resolveStreetCode(streetId);
            }
            case "route" -> {
                ApecRoute route = routeMapper.selectById(bizId);
                if (route == null) {
                    throw new ServiceException("route not found: " + bizId);
                }
                ensureSameStreet(streetId, route.getStreetId(), "route", bizId);
                if (StringUtils.isBlank(route.getCode())) {
                    throw new ServiceException("route code is empty: " + bizId);
                }
                yield prefix + "/route/" + route.getCode() + "?street=" + resolveStreetCode(streetId);
            }
            case "activity" -> {
                ApecActivity activity = activityMapper.selectById(bizId);
                if (activity == null) {
                    throw new ServiceException("activity not found: " + bizId);
                }
                ensureSameStreet(streetId, activity.getStreetId(), "activity", bizId);
                if (StringUtils.isNotBlank(activity.getLinkUrl())) {
                    String linkUrl = activity.getLinkUrl().trim();
                    String url = linkUrl.startsWith("http://") || linkUrl.startsWith("https://")
                        ? linkUrl
                        : prefix + (linkUrl.startsWith("/") ? linkUrl : "/" + linkUrl);
                    yield appendStreetQuery(url, streetId);
                }
                yield prefix + "/activity?street=" + resolveStreetCode(streetId);
            }
            default -> throw new ServiceException("unsupported bizType: " + bizType);
        };
    }

    private void ensureSameStreet(Long expectedStreetId, Long actualStreetId, String bizType, Long bizId) {
        if (!Objects.equals(expectedStreetId, actualStreetId)) {
            throw new ServiceException(bizType + " must belong to the selected street: " + bizId);
        }
    }

    private String appendStreetQuery(String url, Long streetId) {
        if (StringUtils.isBlank(url) || url.contains("street=")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + "street=" + resolveStreetCode(streetId);
    }

    private ApecQrcodeVo toVo(ApecQrcode qrcode) {
        if (qrcode == null) {
            return null;
        }
        ApecQrcodeVo vo = new ApecQrcodeVo();
        vo.setId(qrcode.getId());
        vo.setStreetId(qrcode.getStreetId());
        vo.setBizType(qrcode.getBizType());
        vo.setBizId(qrcode.getBizId());
        fillBizMeta(vo);
        vo.setUrl(qrcode.getUrl());
        vo.setVersion(qrcode.getVersion());
        vo.setCreateTime(qrcode.getCreateTime());
        return vo;
    }

    private void fillBizMeta(ApecQrcodeVo vo) {
        if (vo.getBizId() == null || StringUtils.isBlank(vo.getBizType())) {
            return;
        }
        switch (vo.getBizType()) {
            case "poi" -> {
                Poi poi = poiMapper.selectById(vo.getBizId());
                if (poi == null) {
                    return;
                }
                vo.setBizCode(poi.getCode());
                PoiI18n poiI18n = poiI18nMapper.selectOne(Wrappers.<PoiI18n>lambdaQuery()
                    .eq(PoiI18n::getPoiId, poi.getId())
                    .eq(PoiI18n::getLocale, "zh-CN")
                    .last("LIMIT 1"));
                vo.setBizName(poiI18n != null && StringUtils.isNotBlank(poiI18n.getName()) ? poiI18n.getName() : poi.getCode());
            }
            case "route" -> {
                ApecRoute route = routeMapper.selectById(vo.getBizId());
                if (route == null) {
                    return;
                }
                vo.setBizCode(route.getCode());
                vo.setBizName(StringUtils.isNotBlank(route.getNameZh()) ? route.getNameZh() : route.getCode());
            }
            case "activity" -> {
                ApecActivity activity = activityMapper.selectById(vo.getBizId());
                if (activity == null) {
                    return;
                }
                vo.setBizCode(activity.getType());
                vo.setBizName(StringUtils.isNotBlank(activity.getTitleZh()) ? activity.getTitleZh() : activity.getType());
            }
            default -> {
            }
        }
    }

    private Long resolveAdminStreetId(Long streetId) {
        if (streetId != null) {
            return streetId;
        }
        return streetScopeService.getManageableStreetIds().stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("当前用户未绑定可管理街道"));
    }

    private String resolveStreetCode(Long streetId) {
        org.dromara.apec.domain.CmsStreet street = streetMapper.selectById(streetId);
        return street == null || StringUtils.isBlank(street.getStreetCode()) ? "nanyuan" : street.getStreetCode();
    }
}
