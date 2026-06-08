package org.dromara.apec.service;

import org.dromara.apec.domain.vo.ApecQrcodeVo;

import java.util.List;

public interface IApecQrcodeService {

    List<ApecQrcodeVo> list(Long streetId, String bizType, Long bizId);

    ApecQrcodeVo generate(Long streetId, String bizType, Long bizId, String baseUrl);

    List<ApecQrcodeVo> generateBatch(Long streetId, String bizType, List<Long> bizIds, String baseUrl);

    ApecQrcodeVo getById(Long id);
}
