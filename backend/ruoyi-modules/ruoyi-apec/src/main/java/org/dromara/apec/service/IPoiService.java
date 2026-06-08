package org.dromara.apec.service;

import org.dromara.apec.domain.bo.PoiSaveBo;
import org.dromara.apec.domain.vo.PoiAdminVo;
import org.dromara.apec.domain.vo.PoiVo;

import java.util.List;

public interface IPoiService {

    List<PoiVo> listEnabled(Long streetId, String category, String tag, String q);

    List<PoiVo> search(Long streetId, String q);

    PoiVo getDetail(Long streetId, Long id);

    List<PoiAdminVo> listAdmin(Long streetId, String category, Integer enabled, String publishStatus, String keyword);

    PoiAdminVo getAdminDetail(Long id);

    Long create(PoiSaveBo bo);

    void update(PoiSaveBo bo);

    void updateEnabled(Long id, Integer enabled);

    void updatePublishStatus(Long id, String publishStatus);

    void updateSort(Long id, Integer sortOrder);

    void updateMedia(Long id, String field, Long refId);

    void updateTags(Long id, List<Long> tagIds);

    void removeByIds(List<Long> ids);
}
