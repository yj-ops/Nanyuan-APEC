package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecMedia;
import org.dromara.apec.domain.ApecPanorama;
import org.dromara.apec.domain.bo.ApecPanoramaSaveBo;
import org.dromara.apec.domain.vo.ApecPanoramaVo;
import org.dromara.apec.mapper.ApecMediaMapper;
import org.dromara.apec.mapper.ApecPanoramaMapper;
import org.dromara.apec.service.IApecPanoramaService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ApecPanoramaServiceImpl implements IApecPanoramaService {

    private final ApecPanoramaMapper panoramaMapper;
    private final ApecMediaMapper mediaMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public List<ApecPanoramaVo> list(Long streetId, Long mediaId) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        List<ApecPanorama> list = panoramaMapper.selectList(Wrappers.<ApecPanorama>lambdaQuery()
            .eq(ApecPanorama::getStreetId, resolvedStreetId)
            .eq(mediaId != null, ApecPanorama::getMediaId, mediaId)
            .orderByDesc(ApecPanorama::getCreateTime, ApecPanorama::getId));
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toVo).toList();
    }

    @Override
    public ApecPanoramaVo getById(Long id) {
        ApecPanorama panorama = panoramaMapper.selectById(id);
        if (panorama != null) {
            streetScopeService.checkStreetScope(panorama.getStreetId());
        }
        return toVo(panorama);
    }

    @Override
    public Long create(ApecPanoramaSaveBo bo) {
        ApecMedia media = ensureMediaExists(bo.getMediaId());
        Long streetId = bo.getStreetId() == null ? media.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        ensureSameStreet(streetId, media.getStreetId(), "media", bo.getMediaId());
        bo.setStreetId(streetId);
        ApecPanorama panorama = toEntity(bo);
        applyDefaults(panorama);
        panoramaMapper.insert(panorama);
        return panorama.getId();
    }

    @Override
    public void update(ApecPanoramaSaveBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("panorama id is required");
        }
        ApecPanorama current = panoramaMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("panorama not found");
        }
        streetScopeService.checkStreetScope(current.getStreetId());
        ApecMedia media = ensureMediaExists(bo.getMediaId());
        Long streetId = bo.getStreetId() == null ? current.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        ensureSameStreet(streetId, media.getStreetId(), "media", bo.getMediaId());
        bo.setStreetId(streetId);
        ApecPanorama panorama = toEntity(bo);
        applyDefaults(panorama);
        panoramaMapper.updateById(panorama);
    }

    @Override
    public void updateHotspots(Long id, String hotspotsJson) {
        ApecPanorama current = panoramaMapper.selectById(id);
        if (current == null) {
            throw new ServiceException("panorama not found");
        }
        streetScopeService.checkStreetScope(current.getStreetId());
        if (StringUtils.isNotBlank(hotspotsJson) && !JsonUtils.isJson(hotspotsJson)) {
            throw new ServiceException("hotspotsJson must be valid JSON");
        }
        ApecPanorama panorama = new ApecPanorama();
        panorama.setId(id);
        panorama.setHotspotsJson(hotspotsJson);
        panoramaMapper.updateById(panorama);
    }

    @Override
    public void removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        panoramaMapper.selectBatchIds(ids).forEach(panorama -> streetScopeService.checkStreetScope(panorama.getStreetId()));
        panoramaMapper.deleteByIds(ids);
    }

    private ApecMedia ensureMediaExists(Long mediaId) {
        ApecMedia media = mediaMapper.selectById(mediaId);
        if (media == null) {
            throw new ServiceException("media not found: " + mediaId);
        }
        return media;
    }

    private void ensureSameStreet(Long expectedStreetId, Long actualStreetId, String bizType, Long bizId) {
        if (!Objects.equals(expectedStreetId, actualStreetId)) {
            throw new ServiceException(bizType + " must belong to the same street: " + bizId);
        }
    }

    private void applyDefaults(ApecPanorama panorama) {
        if (StringUtils.isBlank(panorama.getType())) {
            panorama.setType("equirect");
        }
        if (panorama.getInitialYaw() == null) {
            panorama.setInitialYaw(BigDecimal.ZERO);
        }
        if (panorama.getInitialPitch() == null) {
            panorama.setInitialPitch(BigDecimal.ZERO);
        }
    }

    private ApecPanorama toEntity(ApecPanoramaSaveBo bo) {
        ApecPanorama panorama = new ApecPanorama();
        panorama.setId(bo.getId());
        panorama.setStreetId(bo.getStreetId());
        panorama.setMediaId(bo.getMediaId());
        panorama.setType(bo.getType());
        panorama.setInitialYaw(bo.getInitialYaw());
        panorama.setInitialPitch(bo.getInitialPitch());
        panorama.setHotspotsJson(bo.getHotspotsJson());
        return panorama;
    }

    private ApecPanoramaVo toVo(ApecPanorama panorama) {
        if (panorama == null) {
            return null;
        }
        ApecPanoramaVo vo = new ApecPanoramaVo();
        vo.setId(panorama.getId());
        vo.setStreetId(panorama.getStreetId());
        vo.setMediaId(panorama.getMediaId());
        vo.setType(panorama.getType());
        vo.setInitialYaw(panorama.getInitialYaw());
        vo.setInitialPitch(panorama.getInitialPitch());
        vo.setHotspotsJson(panorama.getHotspotsJson());
        vo.setCreateTime(panorama.getCreateTime());
        vo.setUpdateTime(panorama.getUpdateTime());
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
}
