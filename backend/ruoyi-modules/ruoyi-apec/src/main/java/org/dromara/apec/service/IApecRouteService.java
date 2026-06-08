package org.dromara.apec.service;

import org.dromara.apec.domain.bo.RouteSaveBo;
import org.dromara.apec.domain.bo.RouteStopSaveBo;
import org.dromara.apec.domain.vo.RouteVo;

import java.util.List;

public interface IApecRouteService {

    List<RouteVo> listPublic(Long streetId);

    RouteVo getPublicByCode(Long streetId, String code);

    List<RouteVo> listAdmin(Long streetId, Integer enabled, String publishStatus, String keyword);

    RouteVo getById(Long id);

    Long create(RouteSaveBo bo);

    void update(RouteSaveBo bo);

    void updateEnabled(Long id, Integer enabled);

    void updatePublishStatus(Long id, String publishStatus);

    void replaceStops(Long id, List<RouteStopSaveBo> stops);

    void removeByIds(List<Long> ids);
}
