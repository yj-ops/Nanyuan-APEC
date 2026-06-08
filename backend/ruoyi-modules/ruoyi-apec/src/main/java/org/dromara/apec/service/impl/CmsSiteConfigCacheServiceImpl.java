package org.dromara.apec.service.impl;

import org.dromara.apec.domain.vo.PublicSiteConfigVo;
import org.dromara.apec.service.ICmsSiteConfigCacheService;
import org.dromara.common.redis.utils.RedisUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class CmsSiteConfigCacheServiceImpl implements ICmsSiteConfigCacheService {

    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    @Override
    public PublicSiteConfigVo get(String streetCode) {
        return RedisUtils.getCacheObject(cacheKey(streetCode));
    }

    @Override
    public void put(String streetCode, PublicSiteConfigVo vo) {
        RedisUtils.setCacheObject(cacheKey(streetCode), vo, CACHE_TTL);
    }

    @Override
    public void evict(String streetCode) {
        RedisUtils.deleteObject(cacheKey(streetCode));
    }

    private String cacheKey(String streetCode) {
        return "cms:site:config:" + streetCode;
    }
}
