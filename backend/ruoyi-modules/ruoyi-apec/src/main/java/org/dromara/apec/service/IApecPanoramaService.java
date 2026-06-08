package org.dromara.apec.service;

import org.dromara.apec.domain.bo.ApecPanoramaSaveBo;
import org.dromara.apec.domain.vo.ApecPanoramaVo;

import java.util.List;

public interface IApecPanoramaService {

    List<ApecPanoramaVo> list(Long streetId, Long mediaId);

    ApecPanoramaVo getById(Long id);

    Long create(ApecPanoramaSaveBo bo);

    void update(ApecPanoramaSaveBo bo);

    void updateHotspots(Long id, String hotspotsJson);

    void removeByIds(List<Long> ids);
}
