package org.dromara.apec.service;

import org.dromara.apec.domain.CmsStreet;

import java.util.List;

public interface IStreetScopeService {

    boolean isPlatformAdmin();

    List<Long> getManageableStreetIds();

    void checkStreetScope(Long streetId);

    CmsStreet resolvePublicStreet(String streetCode, String host, String path);
}
