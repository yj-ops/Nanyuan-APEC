package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecActivity;
import org.dromara.apec.domain.ApecMedia;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.PoiI18n;
import org.dromara.apec.domain.bo.ApecActivitySaveBo;
import org.dromara.apec.domain.vo.ApecActivityVo;
import org.dromara.apec.mapper.ApecActivityMapper;
import org.dromara.apec.mapper.ApecMediaMapper;
import org.dromara.apec.mapper.PoiI18nMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.IApecActivityService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApecActivityServiceImpl implements IApecActivityService {

    private final ApecActivityMapper activityMapper;
    private final ApecMediaMapper mediaMapper;
    private final PoiMapper poiMapper;
    private final PoiI18nMapper poiI18nMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<ApecActivityVo> listPublic(Long streetId, String status) {
        LambdaQueryWrapper<ApecActivity> lqw = publicQuery(streetId, status);
        return toVoList(activityMapper.selectList(lqw));
    }

    @Override
    public List<ApecActivityVo> listBanner(Long streetId) {
        LambdaQueryWrapper<ApecActivity> lqw = publicQuery(streetId, "online").eq(ApecActivity::getType, "banner");
        return toVoList(activityMapper.selectList(lqw));
    }

    @Override
    public List<ApecActivityVo> listAdmin(Long streetId, String type, String status, String keyword) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        LambdaQueryWrapper<ApecActivity> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecActivity::getStreetId, resolvedStreetId);
        lqw.eq(StringUtils.isNotBlank(type), ApecActivity::getType, type);
        lqw.eq(StringUtils.isNotBlank(status), ApecActivity::getStatus, status);
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(ApecActivity::getTitleZh, keyword)
                .or().like(ApecActivity::getTitleEn, keyword)
                .or().like(ApecActivity::getLinkUrl, keyword));
        }
        lqw.orderByAsc(ApecActivity::getSortOrder, ApecActivity::getId);
        return toVoList(activityMapper.selectList(lqw));
    }

    @Override
    public ApecActivityVo getById(Long id) {
        ApecActivity activity = activityMapper.selectById(id);
        if (activity != null) {
            streetScopeService.checkStreetScope(activity.getStreetId());
        }
        return toVo(activity, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
    }

    @Override
    public Long create(ApecActivitySaveBo bo) {
        Long streetId = resolveAdminStreetId(bo.getStreetId());
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        validateSaveBo(bo, streetId);
        ApecActivity activity = toEntity(bo);
        applyDefaults(activity);
        activityMapper.insert(activity);
        return activity.getId();
    }

    @Override
    public void update(ApecActivitySaveBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("activity id is required");
        }
        ApecActivity current = activityMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("activity not found");
        }
        streetScopeService.checkStreetScope(current.getStreetId());
        Long streetId = bo.getStreetId() == null ? current.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        validateSaveBo(bo, streetId);
        ApecActivity activity = toEntity(bo);
        applyDefaults(activity);
        if (activityMapper.updateById(activity) == 0) {
            throw new ServiceException("failed to update activity");
        }
    }

    @Override
    public void updateStatus(Long id, String status) {
        ApecActivity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new ServiceException("activity not found");
        }
        streetScopeService.checkStreetScope(activity.getStreetId());
        activity.setStatus(StringUtils.isBlank(status) ? "draft" : status);
        activityMapper.updateById(activity);
    }

    @Override
    public void removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        activityMapper.selectBatchIds(ids).forEach(activity -> streetScopeService.checkStreetScope(activity.getStreetId()));
        activityMapper.deleteByIds(ids);
    }

    private LambdaQueryWrapper<ApecActivity> publicQuery(Long streetId, String status) {
        Date now = new Date();
        LambdaQueryWrapper<ApecActivity> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecActivity::getStreetId, streetId);
        lqw.eq(ApecActivity::getStatus, StringUtils.isNotBlank(status) ? status : "online");
        lqw.le(ApecActivity::getStartTime, now);
        lqw.ge(ApecActivity::getEndTime, now);
        lqw.orderByAsc(ApecActivity::getSortOrder, ApecActivity::getId);
        return lqw;
    }

    private void validateSaveBo(ApecActivitySaveBo bo, Long streetId) {
        if (bo.getStartTime() != null && bo.getEndTime() != null && bo.getStartTime().after(bo.getEndTime())) {
            throw new ServiceException("startTime must be earlier than endTime");
        }
        if (bo.getCoverMediaId() != null) {
            ApecMedia media = mediaMapper.selectById(bo.getCoverMediaId());
            if (media == null) {
                throw new ServiceException("cover media not found: " + bo.getCoverMediaId());
            }
            if (!Objects.equals(media.getStreetId(), streetId)) {
                throw new ServiceException("cover media must belong to the same street: " + bo.getCoverMediaId());
            }
        }
        if (bo.getPoiId() != null) {
            Poi poi = poiMapper.selectById(bo.getPoiId());
            if (poi == null) {
                throw new ServiceException("poi not found: " + bo.getPoiId());
            }
            if (!Objects.equals(poi.getStreetId(), streetId)) {
                throw new ServiceException("poi must belong to the same street: " + bo.getPoiId());
            }
        }
    }

    private List<ApecActivityVo> toVoList(List<ApecActivity> activities) {
        if (CollUtil.isEmpty(activities)) {
            return Collections.emptyList();
        }
        List<Long> mediaIds = activities.stream().map(ApecActivity::getCoverMediaId).filter(Objects::nonNull).distinct().toList();
        List<Long> poiIds = activities.stream().map(ApecActivity::getPoiId).filter(Objects::nonNull).distinct().toList();
        Map<Long, ApecMedia> mediaMap = mediaIds.isEmpty()
            ? Collections.emptyMap()
            : mediaMapper.selectBatchIds(mediaIds).stream().collect(Collectors.toMap(ApecMedia::getId, Function.identity()));
        Map<Long, Poi> poiMap = poiIds.isEmpty()
            ? Collections.emptyMap()
            : poiMapper.selectBatchIds(poiIds).stream().collect(Collectors.toMap(Poi::getId, Function.identity()));
        Map<Long, String> poiNameMap = getPoiNameMap(poiIds);
        return activities.stream()
            .map(activity -> toVo(activity, mediaMap, poiMap, poiNameMap))
            .collect(Collectors.toList());
    }

    private Map<Long, String> getPoiNameMap(List<Long> poiIds) {
        if (CollUtil.isEmpty(poiIds)) {
            return Collections.emptyMap();
        }
        return poiI18nMapper.selectList(Wrappers.<PoiI18n>lambdaQuery()
                .in(PoiI18n::getPoiId, poiIds)
                .eq(PoiI18n::getLocale, "zh-CN"))
            .stream()
            .collect(Collectors.toMap(PoiI18n::getPoiId, PoiI18n::getName, (first, second) -> first));
    }

    private ApecActivityVo toVo(ApecActivity activity,
                                Map<Long, ApecMedia> mediaMap,
                                Map<Long, Poi> poiMap,
                                Map<Long, String> poiNameMap) {
        if (activity == null) {
            return null;
        }
        ApecActivityVo vo = new ApecActivityVo();
        vo.setId(activity.getId());
        vo.setStreetId(activity.getStreetId());
        vo.setTitleZh(activity.getTitleZh());
        vo.setTitleEn(activity.getTitleEn());
        vo.setType(activity.getType());
        vo.setCoverMediaId(activity.getCoverMediaId());
        vo.setLinkUrl(activity.getLinkUrl());
        vo.setPoiId(activity.getPoiId());
        vo.setStartTime(activity.getStartTime());
        vo.setEndTime(activity.getEndTime());
        vo.setStatus(activity.getStatus());
        vo.setSortOrder(activity.getSortOrder());
        vo.setCreateTime(activity.getCreateTime());
        vo.setUpdateTime(activity.getUpdateTime());
        ApecMedia media = mediaMap.get(activity.getCoverMediaId());
        if (media != null) {
            vo.setCoverUrl(StringUtils.isNotBlank(media.getCoverUrl()) ? media.getCoverUrl() : media.getOssKey());
        }
        Poi poi = poiMap.get(activity.getPoiId());
        if (poi != null) {
            vo.setPoiCode(poi.getCode());
            vo.setPoiName(StringUtils.isNotBlank(poiNameMap.get(poi.getId())) ? poiNameMap.get(poi.getId()) : poi.getCode());
        }
        return vo;
    }

    private ApecActivity toEntity(ApecActivitySaveBo bo) {
        ApecActivity activity = new ApecActivity();
        activity.setId(bo.getId());
        activity.setStreetId(bo.getStreetId());
        activity.setTitleZh(bo.getTitleZh());
        activity.setTitleEn(bo.getTitleEn());
        activity.setType(bo.getType());
        activity.setCoverMediaId(bo.getCoverMediaId());
        activity.setLinkUrl(bo.getLinkUrl());
        activity.setPoiId(bo.getPoiId());
        activity.setStartTime(bo.getStartTime());
        activity.setEndTime(bo.getEndTime());
        activity.setStatus(bo.getStatus());
        activity.setSortOrder(bo.getSortOrder());
        return activity;
    }

    private void applyDefaults(ApecActivity activity) {
        if (StringUtils.isBlank(activity.getStatus())) {
            activity.setStatus("draft");
        }
        if (activity.getSortOrder() == null) {
            activity.setSortOrder(0);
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
}
