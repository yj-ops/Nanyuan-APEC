package org.dromara.apec.service;

import org.dromara.apec.domain.vo.PublicSiteConfigVo;

public interface ICmsSiteConfigCacheService {

    PublicSiteConfigVo get(String streetCode);

    void put(String streetCode, PublicSiteConfigVo vo);

    void evict(String streetCode);
}
