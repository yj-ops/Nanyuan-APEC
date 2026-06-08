package org.dromara.apec.service;

import org.dromara.apec.domain.bo.ApecActivitySaveBo;
import org.dromara.apec.domain.vo.ApecActivityVo;

import java.util.List;

public interface IApecActivityService {

    List<ApecActivityVo> listPublic(Long streetId, String status);

    List<ApecActivityVo> listBanner(Long streetId);

    List<ApecActivityVo> listAdmin(Long streetId, String type, String status, String keyword);

    ApecActivityVo getById(Long id);

    Long create(ApecActivitySaveBo bo);

    void update(ApecActivitySaveBo bo);

    void updateStatus(Long id, String status);

    void removeByIds(List<Long> ids);
}
