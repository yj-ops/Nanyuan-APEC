package org.dromara.apec.service.impl;

import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecStatEvent;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.PoiI18n;
import org.dromara.apec.domain.bo.StatEventBo;
import org.dromara.apec.mapper.ApecStatEventMapper;
import org.dromara.apec.mapper.PoiI18nMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.IApecStatService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.ServletUtils;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApecStatServiceImpl implements IApecStatService {

    private final ApecStatEventMapper statEventMapper;
    private final PoiMapper poiMapper;
    private final PoiI18nMapper poiI18nMapper;
    private final IStreetScopeService streetScopeService;

    @Override
    public Long record(Long streetId, StatEventBo bo) {
        Long resolvedStreetId = streetId != null ? streetId : bo.getStreetId();
        if (resolvedStreetId == null) {
            throw new ServiceException("streetId is required");
        }
        validateBizStreet(resolvedStreetId, bo.getBizType(), bo.getBizId());
        ApecStatEvent event = new ApecStatEvent();
        event.setStreetId(resolvedStreetId);
        event.setEvent(limit(bo.getEvent(), 32));
        event.setBizType(limit(bo.getBizType(), 16));
        event.setBizId(bo.getBizId());
        event.setSessionId(limit(bo.getSessionId(), 64));
        event.setDevice(limit(bo.getDevice(), 16));
        event.setLocale(limit(bo.getLocale(), 16));
        event.setPayloadJson(bo.getPayloadJson());
        event.setIp(maskIp(ServletUtils.getClientIP()));
        event.setUa(limit(ServletUtils.getRequest().getHeader("User-Agent"), 255));
        statEventMapper.insert(event);
        return event.getId();
    }

    @Override
    public Map<String, Object> overview(Long streetId, Date from, Date to) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("streetId", resolvedStreetId);
        result.put("totalEvents", statEventMapper.selectCount(dateQuery(resolvedStreetId, from, to)));
        result.put("pageViews", statEventMapper.selectCount(dateQuery(resolvedStreetId, from, to).eq(ApecStatEvent::getEvent, "view")));
        result.put("shares", statEventMapper.selectCount(dateQuery(resolvedStreetId, from, to).eq(ApecStatEvent::getEvent, "share")));
        result.put("uniqueSessions", countDistinctSessions(resolvedStreetId, from, to));
        result.put("from", from);
        result.put("to", to);
        return result;
    }

    @Override
    public List<Map<String, Object>> topPoi(Long streetId, Integer n, Date from, Date to) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        int limit = n == null || n <= 0 ? 10 : Math.min(n, 50);
        QueryWrapper<ApecStatEvent> query = new QueryWrapper<>();
        query.select("biz_id AS bizId", "COUNT(*) AS pv");
        query.eq("street_id", resolvedStreetId);
        query.eq("biz_type", "poi");
        query.ge(from != null, "create_time", from);
        query.le(to != null, "create_time", to);
        query.isNotNull("biz_id");
        query.groupBy("biz_id");
        query.orderByDesc("pv");
        query.last("LIMIT " + limit);
        List<Map<String, Object>> list = statEventMapper.selectMaps(query);
        if (list.isEmpty()) {
            return list;
        }
        List<Long> poiIds = list.stream()
            .map(item -> Convert.toLong(item.get("bizId"), null))
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toCollection(LinkedHashSet::new))
            .stream()
            .toList();
        Map<Long, Poi> poiMap = poiMapper.selectBatchIds(poiIds).stream()
            .collect(Collectors.toMap(Poi::getId, poi -> poi));
        Map<Long, String> poiNameMap = poiI18nMapper.selectList(Wrappers.<PoiI18n>lambdaQuery()
                .in(PoiI18n::getPoiId, poiIds)
                .eq(PoiI18n::getLocale, "zh-CN"))
            .stream()
            .collect(Collectors.toMap(PoiI18n::getPoiId, PoiI18n::getName, (left, right) -> left));
        for (Map<String, Object> item : list) {
            Long poiId = Convert.toLong(item.get("bizId"), null);
            if (poiId == null) {
                continue;
            }
            Poi poi = poiMap.get(poiId);
            if (poi != null) {
                item.put("poiCode", poi.getCode());
                item.put("poiName", StringUtils.isNotBlank(poiNameMap.get(poiId)) ? poiNameMap.get(poiId) : poi.getCode());
                item.put("category", poi.getCategory());
            }
        }
        return list;
    }

    private LambdaQueryWrapper<ApecStatEvent> dateQuery(Long streetId, Date from, Date to) {
        LambdaQueryWrapper<ApecStatEvent> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecStatEvent::getStreetId, streetId);
        lqw.ge(from != null, ApecStatEvent::getCreateTime, from);
        lqw.le(to != null, ApecStatEvent::getCreateTime, to);
        return lqw;
    }

    private Long countDistinctSessions(Long streetId, Date from, Date to) {
        QueryWrapper<ApecStatEvent> query = new QueryWrapper<>();
        query.select("COUNT(DISTINCT session_id)");
        query.eq("street_id", streetId);
        query.isNotNull("session_id");
        query.ge(from != null, "create_time", from);
        query.le(to != null, "create_time", to);
        Object value = statEventMapper.selectObjs(query).stream().findFirst().orElse(0L);
        return Convert.toLong(value, 0L);
    }

    private Long resolveAdminStreetId(Long streetId) {
        if (streetId != null) {
            return streetId;
        }
        return streetScopeService.getManageableStreetIds().stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("当前用户未绑定可管理街道"));
    }

    private void validateBizStreet(Long streetId, String bizType, Long bizId) {
        if (StringUtils.isBlank(bizType) || bizId == null || !"poi".equals(bizType.trim().toLowerCase())) {
            return;
        }
        Poi poi = poiMapper.selectById(bizId);
        if (poi != null && !Objects.equals(poi.getStreetId(), streetId)) {
            throw new ServiceException("poi must belong to the current street: " + bizId);
        }
    }

    private String maskIp(String ip) {
        if (StringUtils.isBlank(ip)) {
            return null;
        }
        String[] parts = ip.split("\\.");
        if (parts.length == 4) {
            return parts[0] + "." + parts[1] + "." + parts[2] + ".0";
        }
        return limit(ip, 45);
    }

    private String limit(String value, int maxLength) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
