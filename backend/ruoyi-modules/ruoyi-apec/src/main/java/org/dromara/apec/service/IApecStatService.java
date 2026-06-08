package org.dromara.apec.service;

import org.dromara.apec.domain.bo.StatEventBo;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IApecStatService {

    Long record(Long streetId, StatEventBo bo);

    Map<String, Object> overview(Long streetId, Date from, Date to);

    List<Map<String, Object>> topPoi(Long streetId, Integer n, Date from, Date to);
}
