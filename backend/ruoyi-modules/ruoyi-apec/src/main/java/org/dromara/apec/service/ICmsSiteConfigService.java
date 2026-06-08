package org.dromara.apec.service;

import org.dromara.apec.domain.bo.CmsSiteConfigSaveBo;
import org.dromara.apec.domain.vo.CmsSiteConfigVo;
import org.dromara.apec.domain.vo.PublicSiteConfigVo;

public interface ICmsSiteConfigService {

    CmsSiteConfigVo getAdminConfig(Long streetId);

    void saveDraft(CmsSiteConfigSaveBo bo);

    void publish(Long streetId);

    void offline(Long streetId);

    PublicSiteConfigVo getPublicConfig(String streetCode, String host, String path);
}
