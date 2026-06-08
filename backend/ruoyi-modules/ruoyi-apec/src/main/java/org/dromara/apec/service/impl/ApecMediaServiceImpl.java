package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecMedia;
import org.dromara.apec.domain.ApecMediaPoi;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.bo.ApecMediaSaveBo;
import org.dromara.apec.domain.vo.ApecMediaVo;
import org.dromara.apec.mapper.ApecMediaMapper;
import org.dromara.apec.mapper.ApecMediaPoiMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.IApecMediaService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApecMediaServiceImpl implements IApecMediaService {

    private final ApecMediaMapper mediaMapper;
    private final ApecMediaPoiMapper mediaPoiMapper;
    private final PoiMapper poiMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<ApecMediaVo> list(Long streetId, String type, String status, String keyword) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        LambdaQueryWrapper<ApecMedia> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecMedia::getStreetId, resolvedStreetId);
        lqw.eq(StringUtils.isNotBlank(type), ApecMedia::getType, type);
        lqw.eq(StringUtils.isNotBlank(status), ApecMedia::getStatus, status);
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(ApecMedia::getTitle, keyword)
                .or().like(ApecMedia::getOssKey, keyword)
                .or().like(ApecMedia::getVodId, keyword));
        }
        lqw.orderByDesc(ApecMedia::getCreateTime, ApecMedia::getId);
        return mediaMapper.selectList(lqw).stream()
            .map(this::toVo)
            .collect(Collectors.toList());
    }

    @Override
    public ApecMediaVo getById(Long id) {
        ApecMedia media = mediaMapper.selectById(id);
        if (media != null) {
            streetScopeService.checkStreetScope(media.getStreetId());
        }
        return toVo(media);
    }

    @Override
    public Long create(ApecMediaSaveBo bo) {
        Long streetId = resolveAdminStreetId(bo.getStreetId());
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        ApecMedia media = toEntity(bo);
        applyDefaults(media);
        mediaMapper.insert(media);
        return media.getId();
    }

    @Override
    public void update(ApecMediaSaveBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("media id is required");
        }
        ApecMedia current = mediaMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("media not found");
        }
        streetScopeService.checkStreetScope(current.getStreetId());
        Long streetId = bo.getStreetId() == null ? current.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        ApecMedia media = toEntity(bo);
        applyDefaults(media);
        if (mediaMapper.updateById(media) == 0) {
            throw new ServiceException("failed to update media");
        }
    }

    @Override
    public void removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        mediaMapper.selectBatchIds(ids).forEach(media -> streetScopeService.checkStreetScope(media.getStreetId()));
        mediaPoiMapper.delete(Wrappers.<ApecMediaPoi>lambdaQuery().in(ApecMediaPoi::getMediaId, ids));
        mediaMapper.deleteByIds(ids);
    }

    @Override
    public String getPlayUrl(Long id) {
        ApecMedia media = mediaMapper.selectById(id);
        if (media == null) {
            throw new ServiceException("media not found");
        }
        streetScopeService.checkStreetScope(media.getStreetId());
        if (StringUtils.isNotBlank(media.getHlsUrl())) {
            return media.getHlsUrl();
        }
        if (StringUtils.isNotBlank(media.getSourceUrl())) {
            return media.getSourceUrl();
        }
        return media.getOssKey();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindPois(Long mediaId, String usageType, List<Long> poiIds) {
        ApecMedia media = mediaMapper.selectById(mediaId);
        if (media == null) {
            throw new ServiceException("media not found");
        }
        streetScopeService.checkStreetScope(media.getStreetId());
        if (StringUtils.isBlank(usageType)) {
            throw new ServiceException("usage type is required");
        }
        List<Long> distinctPoiIds = CollUtil.emptyIfNull(poiIds).stream()
            .filter(java.util.Objects::nonNull)
            .distinct()
            .toList();
        for (Long poiId : distinctPoiIds) {
            Poi poi = poiMapper.selectById(poiId);
            if (poi == null) {
                throw new ServiceException("poi not found: " + poiId);
            }
            if (!Objects.equals(poi.getStreetId(), media.getStreetId())) {
                throw new ServiceException("media can only bind pois in the same street: " + poiId);
            }
        }
        mediaPoiMapper.delete(Wrappers.<ApecMediaPoi>lambdaQuery()
            .eq(ApecMediaPoi::getMediaId, mediaId)
            .eq(ApecMediaPoi::getUsageType, usageType));
        if (CollUtil.isEmpty(distinctPoiIds)) {
            return;
        }
        int sort = 0;
        for (Long poiId : distinctPoiIds) {
            ApecMediaPoi relation = new ApecMediaPoi();
            relation.setMediaId(mediaId);
            relation.setPoiId(poiId);
            relation.setUsageType(usageType);
            relation.setSortOrder(sort++);
            mediaPoiMapper.insert(relation);
        }
    }

    @Override
    public List<Long> listBoundPoiIds(Long mediaId, String usageType) {
        ApecMedia media = mediaMapper.selectById(mediaId);
        if (media == null) {
            throw new ServiceException("media not found");
        }
        streetScopeService.checkStreetScope(media.getStreetId());
        LambdaQueryWrapper<ApecMediaPoi> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecMediaPoi::getMediaId, mediaId);
        lqw.eq(StringUtils.isNotBlank(usageType), ApecMediaPoi::getUsageType, usageType);
        lqw.orderByAsc(ApecMediaPoi::getSortOrder, ApecMediaPoi::getPoiId);
        return mediaPoiMapper.selectList(lqw).stream()
            .map(ApecMediaPoi::getPoiId)
            .collect(Collectors.toList());
    }

    private void applyDefaults(ApecMedia media) {
        if (StringUtils.isBlank(media.getStatus())) {
            media.setStatus("ready");
        }
        if (StringUtils.isBlank(media.getTitle())) {
            media.setTitle(media.getOssKey());
        }
    }

    private ApecMediaVo toVo(ApecMedia media) {
        if (media == null) {
            return null;
        }
        ApecMediaVo vo = new ApecMediaVo();
        vo.setId(media.getId());
        vo.setStreetId(media.getStreetId());
        vo.setType(media.getType());
        vo.setTitle(media.getTitle());
        vo.setOssKey(media.getOssKey());
        vo.setVodId(media.getVodId());
        vo.setHlsUrl(media.getHlsUrl());
        vo.setCoverUrl(media.getCoverUrl());
        vo.setWidth(media.getWidth());
        vo.setHeight(media.getHeight());
        vo.setDurationMs(media.getDurationMs());
        vo.setSizeBytes(media.getSizeBytes());
        vo.setMime(media.getMime());
        vo.setStatus(media.getStatus());
        vo.setCopyright(media.getCopyright());
        vo.setSourceUrl(media.getSourceUrl());
        vo.setCreateTime(media.getCreateTime());
        vo.setUpdateTime(media.getUpdateTime());
        return vo;
    }

    private ApecMedia toEntity(ApecMediaSaveBo bo) {
        ApecMedia media = new ApecMedia();
        media.setId(bo.getId());
        media.setStreetId(bo.getStreetId());
        media.setType(bo.getType());
        media.setTitle(bo.getTitle());
        media.setOssKey(bo.getOssKey());
        media.setVodId(bo.getVodId());
        media.setHlsUrl(bo.getHlsUrl());
        media.setCoverUrl(bo.getCoverUrl());
        media.setWidth(bo.getWidth());
        media.setHeight(bo.getHeight());
        media.setDurationMs(bo.getDurationMs());
        media.setSizeBytes(bo.getSizeBytes());
        media.setMime(bo.getMime());
        media.setStatus(bo.getStatus());
        media.setCopyright(bo.getCopyright());
        media.setSourceUrl(bo.getSourceUrl());
        return media;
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
