package org.dromara.apec.service;

import org.dromara.apec.domain.bo.ApecConfigSaveBo;
import org.dromara.apec.domain.vo.ApecConfigVo;

import java.util.List;
import java.util.Map;

public interface IApecConfigService {

    List<ApecConfigVo> list(Long streetId, String scope, String keyword);

    ApecConfigVo getById(Long id);

    void create(ApecConfigSaveBo bo);

    void update(ApecConfigSaveBo bo);

    void updateByKey(Long streetId, String cfgKey, ApecConfigSaveBo bo);

    void removeByIds(List<Long> ids);

    Map<String, Object> getAdminConfig(Long streetId, String scope);

    Map<String, Object> getPublicConfig(String scope, String streetCode, String host, String path);
}
