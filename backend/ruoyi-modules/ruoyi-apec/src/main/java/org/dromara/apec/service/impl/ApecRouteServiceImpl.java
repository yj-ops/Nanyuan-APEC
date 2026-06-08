package org.dromara.apec.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecRoute;
import org.dromara.apec.domain.ApecRouteStop;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.PoiI18n;
import org.dromara.apec.domain.bo.RouteSaveBo;
import org.dromara.apec.domain.bo.RouteStopSaveBo;
import org.dromara.apec.domain.vo.RouteStopVo;
import org.dromara.apec.domain.vo.RouteVo;
import org.dromara.apec.mapper.ApecRouteMapper;
import org.dromara.apec.mapper.ApecRouteStopMapper;
import org.dromara.apec.mapper.PoiI18nMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.IApecRouteService;
import org.dromara.apec.service.ICmsPublishRecordService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApecRouteServiceImpl implements IApecRouteService {

    private static final String PUBLISH_DRAFT = "draft";
    private static final String PUBLISH_PUBLISHED = "published";
    private static final String PUBLISH_OFFLINE = "offline";

    private final ApecRouteMapper routeMapper;
    private final ApecRouteStopMapper routeStopMapper;
    private final PoiMapper poiMapper;
    private final PoiI18nMapper poiI18nMapper;
    private final IStreetScopeService streetScopeService;
    private final ICmsPublishRecordService publishRecordService;

    @Override
    public List<RouteVo> listPublic(Long streetId) {
        List<ApecRoute> routes = routeMapper.selectList(baseQuery()
            .eq(ApecRoute::getStreetId, streetId)
            .eq(ApecRoute::getEnabled, 1)
            .eq(ApecRoute::getPublishStatus, PUBLISH_PUBLISHED));
        return toVoList(routes, true);
    }

    @Override
    public RouteVo getPublicByCode(Long streetId, String code) {
        ApecRoute route = routeMapper.selectOne(baseQuery()
            .eq(ApecRoute::getStreetId, streetId)
            .eq(ApecRoute::getEnabled, 1)
            .eq(ApecRoute::getPublishStatus, PUBLISH_PUBLISHED)
            .eq(ApecRoute::getCode, code));
        return route == null ? null : toVo(route, getStopsByRouteIds(List.of(route.getId())).get(route.getId()));
    }

    @Override
    public List<RouteVo> listAdmin(Long streetId, Integer enabled, String publishStatus, String keyword) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        LambdaQueryWrapper<ApecRoute> lqw = baseQuery();
        lqw.eq(ApecRoute::getStreetId, resolvedStreetId);
        lqw.eq(enabled != null, ApecRoute::getEnabled, enabled);
        lqw.eq(StringUtils.isNotBlank(publishStatus), ApecRoute::getPublishStatus, publishStatus);
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(ApecRoute::getCode, keyword)
                .or().like(ApecRoute::getNameZh, keyword)
                .or().like(ApecRoute::getNameEn, keyword)
                .or().like(ApecRoute::getDescZh, keyword)
                .or().like(ApecRoute::getDescEn, keyword));
        }
        return toVoList(routeMapper.selectList(lqw), true);
    }

    @Override
    public RouteVo getById(Long id) {
        ApecRoute route = routeMapper.selectById(id);
        if (route != null) {
            streetScopeService.checkStreetScope(route.getStreetId());
        }
        return route == null ? null : toVo(route, getStopsByRouteIds(List.of(id)).get(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RouteSaveBo bo) {
        Long streetId = resolveAdminStreetId(bo.getStreetId());
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        checkCodeUnique(bo.getCode(), null, streetId);
        validateStops(bo.getStops(), streetId);
        ApecRoute route = toEntity(bo);
        applyDefaults(route);
        routeMapper.insert(route);
        replaceStops(route.getId(), bo.getStops());
        recordPublishStatusIfNeeded(route.getStreetId(), route.getId(), route.getPublishStatus());
        return route.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RouteSaveBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("route id is required");
        }
        ApecRoute current = routeMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("route not found");
        }
        streetScopeService.checkStreetScope(current.getStreetId());
        Long streetId = bo.getStreetId() == null ? current.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        checkCodeUnique(bo.getCode(), bo.getId(), streetId);
        validateStops(bo.getStops(), streetId);
        ApecRoute route = toEntity(bo);
        applyDefaults(route);
        if (routeMapper.updateById(route) == 0) {
            throw new ServiceException("failed to update route");
        }
        if (bo.getStops() != null) {
            replaceStops(bo.getId(), bo.getStops());
        }
        recordPublishStatusIfChanged(route.getStreetId(), bo.getId(), current.getPublishStatus(), route.getPublishStatus());
    }

    @Override
    public void updateEnabled(Long id, Integer enabled) {
        ApecRoute route = routeMapper.selectById(id);
        if (route == null) {
            throw new ServiceException("route not found");
        }
        streetScopeService.checkStreetScope(route.getStreetId());
        route.setEnabled(enabled == null ? 0 : enabled);
        routeMapper.updateById(route);
    }

    @Override
    public void updatePublishStatus(Long id, String publishStatus) {
        ApecRoute route = routeMapper.selectById(id);
        if (route == null) {
            throw new ServiceException("route not found");
        }
        streetScopeService.checkStreetScope(route.getStreetId());
        String oldStatus = route.getPublishStatus();
        route.setPublishStatus(normalizePublishStatus(publishStatus));
        routeMapper.updateById(route);
        recordPublishStatusIfChanged(route.getStreetId(), id, oldStatus, route.getPublishStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceStops(Long id, List<RouteStopSaveBo> stops) {
        ApecRoute route = routeMapper.selectById(id);
        if (route == null) {
            throw new ServiceException("route not found");
        }
        streetScopeService.checkStreetScope(route.getStreetId());
        validateStops(stops, route.getStreetId());
        routeStopMapper.delete(Wrappers.<ApecRouteStop>lambdaQuery().eq(ApecRouteStop::getRouteId, id));
        if (CollUtil.isEmpty(stops)) {
            return;
        }
        for (RouteStopSaveBo item : stops) {
            ApecRouteStop stop = toStopEntity(id, item);
            routeStopMapper.insert(stop);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        routeMapper.selectBatchIds(ids).forEach(route -> streetScopeService.checkStreetScope(route.getStreetId()));
        routeStopMapper.delete(Wrappers.<ApecRouteStop>lambdaQuery().in(ApecRouteStop::getRouteId, ids));
        routeMapper.deleteByIds(ids);
    }

    private LambdaQueryWrapper<ApecRoute> baseQuery() {
        return Wrappers.<ApecRoute>lambdaQuery().orderByAsc(ApecRoute::getSortOrder, ApecRoute::getId);
    }

    private List<RouteVo> toVoList(List<ApecRoute> routes, boolean withStops) {
        if (CollUtil.isEmpty(routes)) {
            return Collections.emptyList();
        }
        Map<Long, List<ApecRouteStop>> stopMap = withStops
            ? getStopsByRouteIds(routes.stream().map(ApecRoute::getId).toList())
            : Collections.emptyMap();
        return routes.stream()
            .map(route -> toVo(route, stopMap.get(route.getId())))
            .collect(Collectors.toList());
    }

    private Map<Long, List<ApecRouteStop>> getStopsByRouteIds(List<Long> routeIds) {
        if (CollUtil.isEmpty(routeIds)) {
            return Collections.emptyMap();
        }
        List<ApecRouteStop> stops = routeStopMapper.selectList(
            Wrappers.<ApecRouteStop>lambdaQuery()
                .in(ApecRouteStop::getRouteId, routeIds)
                .orderByAsc(ApecRouteStop::getRouteId, ApecRouteStop::getStopOrder, ApecRouteStop::getId)
        );
        return stops.stream().collect(Collectors.groupingBy(ApecRouteStop::getRouteId));
    }

    private RouteVo toVo(ApecRoute route, List<ApecRouteStop> stops) {
        RouteVo vo = new RouteVo();
        vo.setId(route.getId());
        vo.setStreetId(route.getStreetId());
        vo.setCode(route.getCode());
        vo.setNameZh(route.getNameZh());
        vo.setNameEn(route.getNameEn());
        vo.setDurationMin(route.getDurationMin());
        vo.setDescZh(route.getDescZh());
        vo.setDescEn(route.getDescEn());
        vo.setEnabled(route.getEnabled());
        vo.setPublishStatus(route.getPublishStatus());
        vo.setSortOrder(route.getSortOrder());
        vo.setCreateTime(route.getCreateTime());
        vo.setUpdateTime(route.getUpdateTime());
        vo.setStops(toStopVos(stops));
        return vo;
    }

    private List<RouteStopVo> toStopVos(List<ApecRouteStop> stops) {
        if (CollUtil.isEmpty(stops)) {
            return Collections.emptyList();
        }
        List<Long> poiIds = stops.stream().map(ApecRouteStop::getPoiId).filter(Objects::nonNull).distinct().toList();
        Map<Long, Poi> poiMap = poiIds.isEmpty()
            ? Collections.emptyMap()
            : poiMapper.selectBatchIds(poiIds).stream().collect(Collectors.toMap(Poi::getId, Function.identity()));
        Map<Long, String> nameMap = getZhNameMap(poiIds);
        return stops.stream()
            .sorted(Comparator.comparing(ApecRouteStop::getStopOrder))
            .map(stop -> toStopVo(stop, poiMap.get(stop.getPoiId()), nameMap.get(stop.getPoiId())))
            .collect(Collectors.toList());
    }

    private Map<Long, String> getZhNameMap(List<Long> poiIds) {
        if (CollUtil.isEmpty(poiIds)) {
            return Collections.emptyMap();
        }
        Map<Long, String> result = new HashMap<>();
        List<PoiI18n> i18nList = poiI18nMapper.selectList(
            Wrappers.<PoiI18n>lambdaQuery()
                .in(PoiI18n::getPoiId, poiIds)
                .in(PoiI18n::getLocale, List.of("zh-CN", "en-US", "local"))
        );
        for (PoiI18n item : i18nList) {
            if (!result.containsKey(item.getPoiId()) || "zh-CN".equals(item.getLocale())) {
                result.put(item.getPoiId(), item.getName());
            }
        }
        return result;
    }

    private void validateStops(List<RouteStopSaveBo> stops, Long streetId) {
        if (CollUtil.isEmpty(stops)) {
            return;
        }
        Set<Integer> usedOrders = new HashSet<>();
        for (RouteStopSaveBo stop : stops) {
            if (stop == null || stop.getPoiId() == null) {
                throw new ServiceException("route stop poiId is required");
            }
            Poi poi = poiMapper.selectById(stop.getPoiId());
            if (poi == null) {
                throw new ServiceException("poi not found: " + stop.getPoiId());
            }
            if (!Objects.equals(poi.getStreetId(), streetId)) {
                throw new ServiceException("route stop poi must belong to the same street: " + stop.getPoiId());
            }
            if (stop.getStopOrder() == null) {
                throw new ServiceException("route stop order is required");
            }
            if (!usedOrders.add(stop.getStopOrder())) {
                throw new ServiceException("duplicate route stop order: " + stop.getStopOrder());
            }
        }
    }

    private RouteStopVo toStopVo(ApecRouteStop stop, Poi poi, String poiName) {
        RouteStopVo vo = new RouteStopVo();
        vo.setId(stop.getId());
        vo.setRouteId(stop.getRouteId());
        vo.setPoiId(stop.getPoiId());
        vo.setStopOrder(stop.getStopOrder());
        vo.setStaySeconds(stop.getStaySeconds());
        vo.setFlightDurationMs(stop.getFlightDurationMs());
        vo.setFlightMaxLift(stop.getFlightMaxLift());
        vo.setFlightSkipable(stop.getFlightSkipable());
        if (poi != null) {
            vo.setPoiCode(poi.getCode());
            vo.setPoiName(StringUtils.isNotBlank(poiName) ? poiName : poi.getCode());
            vo.setCategory(poi.getCategory());
            vo.setLat(poi.getLat());
            vo.setLng(poi.getLng());
        }
        return vo;
    }

    private ApecRoute toEntity(RouteSaveBo bo) {
        ApecRoute route = new ApecRoute();
        route.setId(bo.getId());
        route.setStreetId(bo.getStreetId());
        route.setCode(bo.getCode());
        route.setNameZh(bo.getNameZh());
        route.setNameEn(bo.getNameEn());
        route.setDurationMin(bo.getDurationMin());
        route.setDescZh(bo.getDescZh());
        route.setDescEn(bo.getDescEn());
        route.setEnabled(bo.getEnabled());
        route.setPublishStatus(normalizePublishStatus(bo.getPublishStatus()));
        route.setSortOrder(bo.getSortOrder());
        return route;
    }

    private ApecRouteStop toStopEntity(Long routeId, RouteStopSaveBo bo) {
        ApecRouteStop stop = new ApecRouteStop();
        stop.setRouteId(routeId);
        stop.setPoiId(bo.getPoiId());
        stop.setStopOrder(bo.getStopOrder());
        stop.setStaySeconds(bo.getStaySeconds() == null ? 10 : bo.getStaySeconds());
        stop.setFlightDurationMs(bo.getFlightDurationMs() == null ? 4500 : bo.getFlightDurationMs());
        stop.setFlightMaxLift(bo.getFlightMaxLift() == null ? BigDecimal.valueOf(25) : bo.getFlightMaxLift());
        stop.setFlightSkipable(bo.getFlightSkipable() == null ? 1 : bo.getFlightSkipable());
        return stop;
    }

    private void applyDefaults(ApecRoute route) {
        if (route.getEnabled() == null) {
            route.setEnabled(1);
        }
        if (StringUtils.isBlank(route.getPublishStatus())) {
            route.setPublishStatus(PUBLISH_DRAFT);
        }
        if (route.getSortOrder() == null) {
            route.setSortOrder(0);
        }
        if (route.getDurationMin() == null) {
            route.setDurationMin(0);
        }
    }

    private void checkCodeUnique(String code, Long id, Long streetId) {
        boolean exists = routeMapper.exists(Wrappers.<ApecRoute>lambdaQuery()
            .eq(ApecRoute::getStreetId, streetId)
            .eq(ApecRoute::getCode, code)
            .ne(id != null, ApecRoute::getId, id));
        if (exists) {
            throw new ServiceException("route code already exists");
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

    private void recordPublishStatusIfChanged(Long streetId, Long routeId, String oldStatus, String newStatus) {
        if (Objects.equals(oldStatus, newStatus)) {
            return;
        }
        recordPublishStatusIfNeeded(streetId, routeId, newStatus);
    }

    private void recordPublishStatusIfNeeded(Long streetId, Long routeId, String publishStatus) {
        String action = publishAction(publishStatus);
        if (action == null) {
            return;
        }
        RouteVo snapshot = getById(routeId);
        publishRecordService.record(streetId, "route", routeId, action, snapshot, actionRemark("路线", action));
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
}
