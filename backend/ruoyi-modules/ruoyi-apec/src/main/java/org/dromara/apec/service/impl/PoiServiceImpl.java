package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecMedia;
import org.dromara.apec.domain.ApecPanorama;
import org.dromara.apec.domain.ApecPoiTag;
import org.dromara.apec.domain.ApecTag;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.PoiI18n;
import org.dromara.apec.domain.bo.PoiI18nSaveBo;
import org.dromara.apec.domain.bo.PoiSaveBo;
import org.dromara.apec.domain.vo.PoiAdminVo;
import org.dromara.apec.domain.vo.PoiI18nAdminVo;
import org.dromara.apec.domain.vo.PoiVo;
import org.dromara.apec.mapper.ApecMediaMapper;
import org.dromara.apec.mapper.ApecPanoramaMapper;
import org.dromara.apec.mapper.ApecPoiTagMapper;
import org.dromara.apec.mapper.ApecTagMapper;
import org.dromara.apec.mapper.PoiI18nMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.ICmsPublishRecordService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.apec.service.IPoiService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PoiServiceImpl implements IPoiService {

    private static final String PUBLISH_DRAFT = "draft";
    private static final String PUBLISH_PUBLISHED = "published";
    private static final String PUBLISH_OFFLINE = "offline";

    private final PoiMapper poiMapper;
    private final PoiI18nMapper poiI18nMapper;
    private final ApecTagMapper tagMapper;
    private final ApecPoiTagMapper poiTagMapper;
    private final ApecMediaMapper mediaMapper;
    private final ApecPanoramaMapper panoramaMapper;
    private final IStreetScopeService streetScopeService;
    private final ICmsPublishRecordService publishRecordService;

    @Override
    public List<PoiVo> listEnabled(Long streetId, String category, String tag, String q) {
        LambdaQueryWrapper<Poi> lqw = Wrappers.lambdaQuery();
        lqw.eq(streetId != null, Poi::getStreetId, streetId);
        lqw.eq(Poi::getEnabled, 1);
        lqw.eq(Poi::getPublishStatus, PUBLISH_PUBLISHED);
        lqw.eq(StringUtils.isNotBlank(category), Poi::getCategory, category);
        applyKeywordFilter(lqw, q);
        applyTagFilter(lqw, tag, streetId);
        lqw.orderByAsc(Poi::getSortOrder, Poi::getId);
        List<Poi> pois = poiMapper.selectList(lqw);
        if (CollUtil.isEmpty(pois)) {
            return Collections.emptyList();
        }

        return toPublicVoList(pois);
    }

    @Override
    public List<PoiVo> search(Long streetId, String q) {
        return listEnabled(streetId, null, null, q);
    }

    @Override
    public PoiVo getDetail(Long streetId, Long id) {
        Poi poi = poiMapper.selectById(id);
        if (poi == null || !Objects.equals(poi.getEnabled(), 1) || !PUBLISH_PUBLISHED.equals(poi.getPublishStatus())) {
            return null;
        }
        if (streetId != null && !Objects.equals(poi.getStreetId(), streetId)) {
            return null;
        }
        List<PoiVo> list = toPublicVoList(List.of(poi));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<PoiAdminVo> listAdmin(Long streetId, String category, Integer enabled, String publishStatus, String keyword) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        LambdaQueryWrapper<Poi> lqw = Wrappers.lambdaQuery();
        lqw.eq(Poi::getStreetId, resolvedStreetId);
        lqw.eq(StringUtils.isNotBlank(category), Poi::getCategory, category);
        lqw.eq(enabled != null, Poi::getEnabled, enabled);
        lqw.eq(StringUtils.isNotBlank(publishStatus), Poi::getPublishStatus, publishStatus);
        if (StringUtils.isNotBlank(keyword)) {
            List<Long> matchedPoiIds = poiI18nMapper.selectList(
                    Wrappers.<PoiI18n>lambdaQuery()
                        .select(PoiI18n::getPoiId)
                        .and(w -> w.like(PoiI18n::getName, keyword)
                            .or().like(PoiI18n::getSubtitle, keyword)
                            .or().like(PoiI18n::getKeyword, keyword)
                            .or().like(PoiI18n::getDescPlain, keyword)))
                .stream()
                .map(PoiI18n::getPoiId)
                .distinct()
                .toList();
            lqw.and(w -> w.like(Poi::getCode, keyword)
                .or().like(Poi::getCountryCode, keyword)
                .or(CollUtil.isNotEmpty(matchedPoiIds), x -> x.in(Poi::getId, matchedPoiIds)));
        }
        lqw.orderByAsc(Poi::getSortOrder, Poi::getId);

        List<Poi> pois = poiMapper.selectList(lqw);
        if (CollUtil.isEmpty(pois)) {
            return Collections.emptyList();
        }

        Map<Long, List<PoiI18n>> i18nMap = getI18nListMapByPoiIds(pois.stream().map(Poi::getId).toList());
        return pois.stream().map(poi -> toAdminVo(poi, i18nMap.get(poi.getId()))).toList();
    }

    @Override
    public PoiAdminVo getAdminDetail(Long id) {
        Poi poi = poiMapper.selectById(id);
        if (poi == null) {
            return null;
        }
        streetScopeService.checkStreetScope(poi.getStreetId());
        Map<Long, List<PoiI18n>> i18nMap = getI18nListMapByPoiIds(List.of(id));
        return toAdminVo(poi, i18nMap.get(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(PoiSaveBo bo) {
        Long streetId = resolveAdminStreetId(bo.getStreetId());
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        ensureCodeUnique(bo.getId(), streetId, bo.getCode());
        validateMediaRefs(bo, streetId);
        Poi poi = toEntity(bo);
        poiMapper.insert(poi);
        saveI18nList(poi.getId(), bo.getI18nList());
        updateTags(poi.getId(), bo.getTagIds());
        recordPublishStatusIfNeeded(poi.getStreetId(), poi.getId(), poi.getPublishStatus());
        return poi.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(PoiSaveBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("poi id is required");
        }
        Poi current = poiMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("poi not found");
        }
        Long streetId = bo.getStreetId() == null ? current.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        ensureCodeUnique(bo.getId(), streetId, bo.getCode());
        validateMediaRefs(bo, streetId);

        Poi poi = toEntity(bo);
        poiMapper.updateById(poi);
        poiI18nMapper.delete(Wrappers.<PoiI18n>lambdaQuery().eq(PoiI18n::getPoiId, bo.getId()));
        saveI18nList(bo.getId(), bo.getI18nList());
        updateTags(bo.getId(), bo.getTagIds());
        recordPublishStatusIfChanged(poi.getStreetId(), bo.getId(), current.getPublishStatus(), poi.getPublishStatus());
    }

    @Override
    public void updateEnabled(Long id, Integer enabled) {
        checkPoiScope(id);
        Poi poi = new Poi();
        poi.setId(id);
        poi.setEnabled(enabled);
        if (poiMapper.updateById(poi) == 0) {
            throw new ServiceException("poi not found");
        }
    }

    @Override
    public void updatePublishStatus(Long id, String publishStatus) {
        Poi current = checkPoiScope(id);
        if (current == null) {
            throw new ServiceException("poi not found");
        }
        String normalizedStatus = normalizePublishStatus(publishStatus);
        Poi poi = new Poi();
        poi.setId(id);
        poi.setPublishStatus(normalizedStatus);
        if (poiMapper.updateById(poi) == 0) {
            throw new ServiceException("poi not found");
        }
        recordPublishStatusIfChanged(current.getStreetId(), id, current.getPublishStatus(), normalizedStatus);
    }

    @Override
    public void updateSort(Long id, Integer sortOrder) {
        checkPoiScope(id);
        Poi poi = new Poi();
        poi.setId(id);
        poi.setSortOrder(sortOrder == null ? 0 : sortOrder);
        if (poiMapper.updateById(poi) == 0) {
            throw new ServiceException("poi not found");
        }
    }

    @Override
    public void updateMedia(Long id, String field, Long refId) {
        Poi current = checkPoiScope(id);
        if (current == null) {
            throw new ServiceException("poi not found");
        }
        Poi poi = new Poi();
        poi.setId(id);
        switch (field) {
            case "cover" -> {
                ensureMediaExists(refId, current.getStreetId());
                poi.setCoverMediaId(refId);
            }
            case "video" -> {
                ensureMediaExists(refId, current.getStreetId());
                poi.setCoverVideoId(refId);
            }
            case "glb" -> {
                ensureMediaExists(refId, current.getStreetId());
                poi.setGlbMediaId(refId);
            }
            case "panorama" -> {
                ensurePanoramaExists(refId, current.getStreetId());
                poi.setPanoramaId(refId);
            }
            default -> throw new ServiceException("unsupported media field: " + field);
        }
        poiMapper.updateById(poi);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTags(Long id, List<Long> tagIds) {
        Poi poi = checkPoiScope(id);
        if (poi == null) {
            throw new ServiceException("poi not found");
        }
        poiTagMapper.delete(Wrappers.<ApecPoiTag>lambdaQuery().eq(ApecPoiTag::getPoiId, id));
        if (CollUtil.isEmpty(tagIds)) {
            return;
        }
        for (Long tagId : tagIds.stream().filter(Objects::nonNull).distinct().toList()) {
            ApecTag tag = tagMapper.selectById(tagId);
            if (tag == null) {
                throw new ServiceException("tag not found: " + tagId);
            }
            if (!Objects.equals(tag.getStreetId(), poi.getStreetId())) {
                throw new ServiceException("tag must belong to the same street: " + tagId);
            }
            ApecPoiTag relation = new ApecPoiTag();
            relation.setPoiId(id);
            relation.setTagId(tagId);
            poiTagMapper.insert(relation);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        poiMapper.selectBatchIds(ids).forEach(poi -> streetScopeService.checkStreetScope(poi.getStreetId()));
        poiMapper.deleteByIds(ids);
        poiI18nMapper.delete(Wrappers.<PoiI18n>lambdaQuery().in(PoiI18n::getPoiId, ids));
        poiTagMapper.delete(Wrappers.<ApecPoiTag>lambdaQuery().in(ApecPoiTag::getPoiId, ids));
    }

    private Long resolveAdminStreetId(Long streetId) {
        if (streetId != null) {
            return streetId;
        }
        return streetScopeService.getManageableStreetIds().stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("当前用户未绑定可管理街道"));
    }

    private Poi checkPoiScope(Long id) {
        Poi poi = poiMapper.selectById(id);
        if (poi != null) {
            streetScopeService.checkStreetScope(poi.getStreetId());
        }
        return poi;
    }

    private void recordPublishStatusIfChanged(Long streetId, Long poiId, String oldStatus, String newStatus) {
        if (Objects.equals(oldStatus, newStatus)) {
            return;
        }
        recordPublishStatusIfNeeded(streetId, poiId, newStatus);
    }

    private void recordPublishStatusIfNeeded(Long streetId, Long poiId, String publishStatus) {
        String action = publishAction(publishStatus);
        if (action == null) {
            return;
        }
        PoiAdminVo snapshot = getAdminDetail(poiId);
        publishRecordService.record(streetId, "poi", poiId, action, snapshot, actionRemark("点位", action));
    }

    private String publishAction(String publishStatus) {
        if (PUBLISH_PUBLISHED.equals(publishStatus)) {
            return "publish";
        }
        if (PUBLISH_OFFLINE.equals(publishStatus)) {
            return "offline";
        }
        return null;
    }

    private String actionRemark(String bizName, String action) {
        return bizName + ("publish".equals(action) ? "发布" : "下架");
    }

    private void ensureCodeUnique(Long id, Long streetId, String code) {
        boolean exists = poiMapper.exists(Wrappers.<Poi>lambdaQuery()
            .eq(Poi::getStreetId, streetId)
            .eq(Poi::getCode, code)
            .ne(id != null, Poi::getId, id));
        if (exists) {
            throw new ServiceException("poi code already exists");
        }
    }

    private void applyKeywordFilter(LambdaQueryWrapper<Poi> lqw, String q) {
        if (StringUtils.isBlank(q)) {
            return;
        }
        List<Long> matchedPoiIds = poiI18nMapper.selectList(
                Wrappers.<PoiI18n>lambdaQuery()
                    .select(PoiI18n::getPoiId)
                    .and(w -> w.like(PoiI18n::getName, q)
                        .or().like(PoiI18n::getSubtitle, q)
                        .or().like(PoiI18n::getKeyword, q)
                        .or().like(PoiI18n::getDescPlain, q)))
            .stream()
            .map(PoiI18n::getPoiId)
            .distinct()
            .toList();
        lqw.and(w -> w.like(Poi::getCode, q)
            .or().like(Poi::getCountryCode, q)
            .or(CollUtil.isNotEmpty(matchedPoiIds), x -> x.in(Poi::getId, matchedPoiIds)));
    }

    private void applyTagFilter(LambdaQueryWrapper<Poi> lqw, String tag, Long streetId) {
        if (StringUtils.isBlank(tag)) {
            return;
        }
        List<String> tagCodes = List.of(tag.split(",")).stream()
            .map(String::trim)
            .filter(StringUtils::isNotBlank)
            .distinct()
            .toList();
        if (CollUtil.isEmpty(tagCodes)) {
            return;
        }
        List<Long> tagIds = tagMapper.selectList(Wrappers.<ApecTag>lambdaQuery()
                .in(ApecTag::getCode, tagCodes)
                .eq(streetId != null, ApecTag::getStreetId, streetId)
                .eq(ApecTag::getDelFlag, 0))
            .stream()
            .map(ApecTag::getId)
            .toList();
        if (CollUtil.isEmpty(tagIds)) {
            lqw.eq(Poi::getId, -1L);
            return;
        }
        List<Long> poiIds = poiTagMapper.selectList(Wrappers.<ApecPoiTag>lambdaQuery()
                .in(ApecPoiTag::getTagId, tagIds))
            .stream()
            .map(ApecPoiTag::getPoiId)
            .distinct()
            .toList();
        if (CollUtil.isEmpty(poiIds)) {
            lqw.eq(Poi::getId, -1L);
            return;
        }
        lqw.in(Poi::getId, poiIds);
    }

    private List<PoiVo> toPublicVoList(List<Poi> pois) {
        if (CollUtil.isEmpty(pois)) {
            return Collections.emptyList();
        }
        List<Long> poiIds = pois.stream().map(Poi::getId).toList();
        Map<Long, Map<String, PoiI18n>> i18nMap = getI18nMapByPoiIds(poiIds);
        Map<Long, List<PoiVo.TagVo>> tagMap = getPublicTagMap(poiIds);
        Map<Long, ApecMedia> mediaMap = getMediaMap(pois);
        Map<Long, ApecMedia> panoramaMediaMap = getPanoramaMediaMap(pois);
        return pois.stream()
            .map(poi -> toPublicVo(poi, i18nMap.get(poi.getId()), tagMap.get(poi.getId()), mediaMap, panoramaMediaMap))
            .toList();
    }

    private Map<Long, List<PoiVo.TagVo>> getPublicTagMap(List<Long> poiIds) {
        if (CollUtil.isEmpty(poiIds)) {
            return Collections.emptyMap();
        }
        List<ApecPoiTag> relations = poiTagMapper.selectList(Wrappers.<ApecPoiTag>lambdaQuery().in(ApecPoiTag::getPoiId, poiIds));
        if (CollUtil.isEmpty(relations)) {
            return Collections.emptyMap();
        }
        Set<Long> tagIds = relations.stream().map(ApecPoiTag::getTagId).collect(Collectors.toSet());
        Map<Long, ApecTag> tagById = tagMapper.selectBatchIds(tagIds).stream()
            .filter(item -> Objects.equals(item.getDelFlag(), 0))
            .collect(Collectors.toMap(ApecTag::getId, Function.identity()));
        return relations.stream()
            .filter(item -> tagById.containsKey(item.getTagId()))
            .collect(Collectors.groupingBy(ApecPoiTag::getPoiId, LinkedHashMap::new,
                Collectors.mapping(item -> toPublicTagVo(tagById.get(item.getTagId())), Collectors.toList())));
    }

    private Map<Long, ApecMedia> getMediaMap(List<Poi> pois) {
        Set<Long> ids = pois.stream()
            .flatMap(poi -> Stream.of(poi.getCoverMediaId(), poi.getCoverVideoId(), poi.getGlbMediaId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        return mediaMapper.selectBatchIds(ids).stream()
            .collect(Collectors.toMap(ApecMedia::getId, Function.identity()));
    }

    private Map<Long, ApecMedia> getPanoramaMediaMap(List<Poi> pois) {
        List<Long> panoramaIds = pois.stream().map(Poi::getPanoramaId).filter(Objects::nonNull).distinct().toList();
        if (CollUtil.isEmpty(panoramaIds)) {
            return Collections.emptyMap();
        }
        List<ApecPanorama> panoramas = panoramaMapper.selectBatchIds(panoramaIds);
        if (CollUtil.isEmpty(panoramas)) {
            return Collections.emptyMap();
        }
        Map<Long, Long> mediaIdByPanoramaId = panoramas.stream()
            .filter(item -> item.getMediaId() != null)
            .collect(Collectors.toMap(ApecPanorama::getId, ApecPanorama::getMediaId, (left, right) -> left));
        if (mediaIdByPanoramaId.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, ApecMedia> mediaById = mediaMapper.selectBatchIds(mediaIdByPanoramaId.values()).stream()
            .collect(Collectors.toMap(ApecMedia::getId, Function.identity()));
        Map<Long, ApecMedia> result = new LinkedHashMap<>();
        mediaIdByPanoramaId.forEach((panoramaId, mediaId) -> {
            ApecMedia media = mediaById.get(mediaId);
            if (media != null) {
                result.put(panoramaId, media);
            }
        });
        return result;
    }

    private void saveI18nList(Long poiId, List<PoiI18nSaveBo> i18nList) {
        for (PoiI18nSaveBo item : i18nList) {
            PoiI18n poiI18n = toI18nEntity(item);
            poiI18n.setPoiId(poiId);
            poiI18nMapper.insert(poiI18n);
        }
    }

    private Map<Long, Map<String, PoiI18n>> getI18nMapByPoiIds(List<Long> poiIds) {
        if (CollUtil.isEmpty(poiIds)) {
            return Collections.emptyMap();
        }
        return poiI18nMapper.selectList(Wrappers.<PoiI18n>lambdaQuery()
                .in(PoiI18n::getPoiId, poiIds)
                .orderByAsc(PoiI18n::getId))
            .stream()
            .collect(Collectors.groupingBy(PoiI18n::getPoiId,
                Collectors.toMap(PoiI18n::getLocale, item -> item, (left, right) -> left, LinkedHashMap::new)));
    }

    private Map<Long, List<PoiI18n>> getI18nListMapByPoiIds(List<Long> poiIds) {
        if (CollUtil.isEmpty(poiIds)) {
            return Collections.emptyMap();
        }
        return poiI18nMapper.selectList(Wrappers.<PoiI18n>lambdaQuery()
                .in(PoiI18n::getPoiId, poiIds)
                .orderByAsc(PoiI18n::getId))
            .stream()
            .collect(Collectors.groupingBy(PoiI18n::getPoiId, LinkedHashMap::new, Collectors.toList()));
    }

    private PoiVo toPublicVo(Poi poi,
                             Map<String, PoiI18n> i18nMap,
                             List<PoiVo.TagVo> tags,
                             Map<Long, ApecMedia> mediaMap,
                             Map<Long, ApecMedia> panoramaMediaMap) {
        PoiVo vo = new PoiVo();
        vo.setId(poi.getId());
        vo.setCode(poi.getCode());
        vo.setCategory(poi.getCategory());
        vo.setStreetId(poi.getStreetId());
        vo.setCountryCode(poi.getCountryCode());
        vo.setLat(poi.getLat());
        vo.setLng(poi.getLng());
        vo.setIconEmoji(poi.getIconEmoji());
        vo.setThemeColor(poi.getThemeColor());
        vo.setRecommendTime(poi.getRecommendTime());
        vo.setSortOrder(poi.getSortOrder());
        vo.setEnabled(poi.getEnabled());
        vo.setPublishStatus(poi.getPublishStatus());

        Map<String, PoiVo.I18nField> i18n = new LinkedHashMap<>();
        if (i18nMap != null) {
            i18nMap.forEach((locale, item) -> {
                PoiVo.I18nField field = new PoiVo.I18nField();
                field.setName(item.getName());
                field.setSubtitle(item.getSubtitle());
                field.setKeyword(item.getKeyword());
                field.setDescPlain(item.getDescPlain());
                field.setDescRich(item.getDescRich());
                i18n.put(locale, field);
            });
        }
        vo.setI18n(i18n);
        vo.setTags(tags == null ? Collections.emptyList() : tags);
        vo.setCover(toMediaRef(mediaMap.get(poi.getCoverMediaId())));
        vo.setVideo(toMediaRef(mediaMap.get(poi.getCoverVideoId())));
        vo.setGlb(toMediaRef(mediaMap.get(poi.getGlbMediaId())));
        vo.setPanorama(toMediaRef(panoramaMediaMap.get(poi.getPanoramaId())));
        return vo;
    }

    private PoiVo.TagVo toPublicTagVo(ApecTag tag) {
        PoiVo.TagVo vo = new PoiVo.TagVo();
        vo.setCode(tag.getCode());
        vo.setName(tag.getNameZh());
        vo.setColor(tag.getColor());
        return vo;
    }

    private PoiVo.MediaRef toMediaRef(ApecMedia media) {
        if (media == null) {
            return null;
        }
        PoiVo.MediaRef ref = new PoiVo.MediaRef();
        ref.setId(media.getId());
        ref.setType(media.getType());
        ref.setTitle(media.getTitle());
        ref.setUrl(StringUtils.isNotBlank(media.getHlsUrl()) ? media.getHlsUrl()
            : StringUtils.isNotBlank(media.getSourceUrl()) ? media.getSourceUrl()
            : media.getOssKey());
        ref.setCoverUrl(media.getCoverUrl());
        ref.setDurationMs(media.getDurationMs());
        ref.setWidth(media.getWidth());
        ref.setHeight(media.getHeight());
        return ref;
    }

    private PoiAdminVo toAdminVo(Poi poi, List<PoiI18n> i18nList) {
        PoiAdminVo vo = new PoiAdminVo();
        vo.setId(poi.getId());
        vo.setCode(poi.getCode());
        vo.setCategory(poi.getCategory());
        vo.setStreetId(poi.getStreetId());
        vo.setCountryCode(poi.getCountryCode());
        vo.setLat(poi.getLat());
        vo.setLng(poi.getLng());
        vo.setAltitude(poi.getAltitude());
        vo.setRotationY(poi.getRotationY());
        vo.setScale(poi.getScale());
        vo.setGlbMediaId(poi.getGlbMediaId());
        vo.setCoverMediaId(poi.getCoverMediaId());
        vo.setCoverVideoId(poi.getCoverVideoId());
        vo.setPanoramaId(poi.getPanoramaId());
        vo.setIconEmoji(poi.getIconEmoji());
        vo.setThemeColor(poi.getThemeColor());
        vo.setRecommendTime(poi.getRecommendTime());
        vo.setSortOrder(poi.getSortOrder());
        vo.setEnabled(poi.getEnabled());
        vo.setPublishStatus(poi.getPublishStatus());
        vo.setTagIds(getTagIds(poi.getId()));
        List<PoiI18nAdminVo> list = i18nList == null ? Collections.emptyList() : i18nList.stream()
            .map(this::toI18nAdminVo)
            .toList();
        vo.setI18nList(list);
        return vo;
    }

    private List<Long> getTagIds(Long poiId) {
        return poiTagMapper.selectList(Wrappers.<ApecPoiTag>lambdaQuery().eq(ApecPoiTag::getPoiId, poiId)).stream()
            .map(ApecPoiTag::getTagId)
            .toList();
    }

    private void validateMediaRefs(PoiSaveBo bo, Long streetId) {
        ensureMediaExists(bo.getCoverMediaId(), streetId);
        ensureMediaExists(bo.getCoverVideoId(), streetId);
        ensureMediaExists(bo.getGlbMediaId(), streetId);
        ensurePanoramaExists(bo.getPanoramaId(), streetId);
    }

    private void ensureMediaExists(Long mediaId, Long streetId) {
        if (mediaId == null) {
            return;
        }
        ApecMedia media = mediaMapper.selectById(mediaId);
        if (media == null) {
            throw new ServiceException("media not found: " + mediaId);
        }
        if (!Objects.equals(media.getStreetId(), streetId)) {
            throw new ServiceException("media must belong to the same street: " + mediaId);
        }
    }

    private void ensurePanoramaExists(Long panoramaId, Long streetId) {
        if (panoramaId == null) {
            return;
        }
        ApecPanorama panorama = panoramaMapper.selectById(panoramaId);
        if (panorama == null) {
            throw new ServiceException("panorama not found: " + panoramaId);
        }
        if (!Objects.equals(panorama.getStreetId(), streetId)) {
            throw new ServiceException("panorama must belong to the same street: " + panoramaId);
        }
    }

    private Poi toEntity(PoiSaveBo bo) {
        Poi poi = new Poi();
        poi.setId(bo.getId());
        poi.setCode(bo.getCode());
        poi.setCategory(bo.getCategory());
        poi.setStreetId(bo.getStreetId());
        poi.setCountryCode(bo.getCountryCode());
        poi.setLat(bo.getLat());
        poi.setLng(bo.getLng());
        poi.setAltitude(bo.getAltitude());
        poi.setRotationY(bo.getRotationY());
        poi.setScale(bo.getScale());
        poi.setGlbMediaId(bo.getGlbMediaId());
        poi.setCoverMediaId(bo.getCoverMediaId());
        poi.setCoverVideoId(bo.getCoverVideoId());
        poi.setPanoramaId(bo.getPanoramaId());
        poi.setIconEmoji(bo.getIconEmoji());
        poi.setThemeColor(bo.getThemeColor());
        poi.setRecommendTime(bo.getRecommendTime());
        poi.setSortOrder(bo.getSortOrder());
        poi.setEnabled(bo.getEnabled());
        poi.setPublishStatus(normalizePublishStatus(bo.getPublishStatus()));
        return poi;
    }

    private String normalizePublishStatus(String publishStatus) {
        if (StringUtils.isBlank(publishStatus)) {
            return PUBLISH_DRAFT;
        }
        String value = publishStatus.trim();
        if (PUBLISH_DRAFT.equals(value) || PUBLISH_PUBLISHED.equals(value) || PUBLISH_OFFLINE.equals(value)) {
            return value;
        }
        throw new ServiceException("unsupported publish status: " + publishStatus);
    }

    private PoiI18n toI18nEntity(PoiI18nSaveBo item) {
        PoiI18n poiI18n = new PoiI18n();
        poiI18n.setLocale(item.getLocale());
        poiI18n.setLangCode(item.getLangCode());
        poiI18n.setName(item.getName());
        poiI18n.setSubtitle(item.getSubtitle());
        poiI18n.setKeyword(item.getKeyword());
        poiI18n.setDescPlain(item.getDescPlain());
        poiI18n.setDescRich(item.getDescRich());
        return poiI18n;
    }

    private PoiI18nAdminVo toI18nAdminVo(PoiI18n item) {
        PoiI18nAdminVo vo = new PoiI18nAdminVo();
        vo.setLocale(item.getLocale());
        vo.setLangCode(item.getLangCode());
        vo.setName(item.getName());
        vo.setSubtitle(item.getSubtitle());
        vo.setKeyword(item.getKeyword());
        vo.setDescPlain(item.getDescPlain());
        vo.setDescRich(item.getDescRich());
        return vo;
    }
}
