package org.dromara.apec.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.Poi;
import org.dromara.apec.domain.PoiI18n;
import org.dromara.apec.domain.vo.PoiVo;
import org.dromara.apec.mapper.PoiI18nMapper;
import org.dromara.apec.mapper.PoiMapper;
import org.dromara.apec.service.IPoiService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PoiServiceImpl implements IPoiService {

    private final PoiMapper poiMapper;
    private final PoiI18nMapper poiI18nMapper;

    @Override
    public List<PoiVo> listEnabled(String category) {
        LambdaQueryWrapper<Poi> qw = new LambdaQueryWrapper<>();
        qw.eq(Poi::getEnabled, 1);
        if (category != null && !category.isBlank()) {
            qw.eq(Poi::getCategory, category);
        }
        qw.orderByAsc(Poi::getSortOrder);
        List<Poi> pois = poiMapper.selectList(qw);
        if (pois.isEmpty()) return Collections.emptyList();

        List<Long> poiIds = pois.stream().map(Poi::getId).toList();
        List<PoiI18n> i18ns = poiI18nMapper.selectList(
            new LambdaQueryWrapper<PoiI18n>().in(PoiI18n::getPoiId, poiIds));
        Map<Long, Map<String, PoiI18n>> i18nMap = i18ns.stream()
            .collect(Collectors.groupingBy(PoiI18n::getPoiId,
                Collectors.toMap(PoiI18n::getLocale, v -> v, (a, b) -> a)));

        return pois.stream().map(p -> toVo(p, i18nMap.get(p.getId()))).toList();
    }

    @Override
    public PoiVo getDetail(Long id) {
        Poi p = poiMapper.selectById(id);
        if (p == null || p.getEnabled() == null || p.getEnabled() != 1) return null;
        List<PoiI18n> i18ns = poiI18nMapper.selectList(
            new LambdaQueryWrapper<PoiI18n>().eq(PoiI18n::getPoiId, id));
        Map<String, PoiI18n> map = i18ns.stream()
            .collect(Collectors.toMap(PoiI18n::getLocale, v -> v, (a, b) -> a));
        return toVo(p, map);
    }

    private PoiVo toVo(Poi p, Map<String, PoiI18n> i18nMap) {
        PoiVo vo = new PoiVo();
        vo.setId(p.getId());
        vo.setCode(p.getCode());
        vo.setCategory(p.getCategory());
        vo.setCountryCode(p.getCountryCode());
        vo.setLat(p.getLat());
        vo.setLng(p.getLng());
        vo.setIconEmoji(p.getIconEmoji());
        vo.setThemeColor(p.getThemeColor());
        vo.setRecommendTime(p.getRecommendTime());
        vo.setSortOrder(p.getSortOrder());
        vo.setEnabled(p.getEnabled());

        Map<String, PoiVo.I18nField> out = new LinkedHashMap<>();
        if (i18nMap != null) {
            i18nMap.forEach((locale, v) -> {
                PoiVo.I18nField f = new PoiVo.I18nField();
                f.setName(v.getName());
                f.setSubtitle(v.getSubtitle());
                f.setKeyword(v.getKeyword());
                f.setDescPlain(v.getDescPlain());
                out.put(locale, f);
            });
        }
        vo.setI18n(out);
        vo.setTags(Collections.emptyList());
        return vo;
    }
}
