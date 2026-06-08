package org.dromara.apec.service;

import org.dromara.apec.domain.bo.ApecMediaSaveBo;
import org.dromara.apec.domain.vo.ApecMediaVo;

import java.util.List;

public interface IApecMediaService {

    List<ApecMediaVo> list(Long streetId, String type, String status, String keyword);

    ApecMediaVo getById(Long id);

    Long create(ApecMediaSaveBo bo);

    void update(ApecMediaSaveBo bo);

    void removeByIds(List<Long> ids);

    String getPlayUrl(Long id);

    void bindPois(Long mediaId, String usageType, List<Long> poiIds);

    List<Long> listBoundPoiIds(Long mediaId, String usageType);
}
