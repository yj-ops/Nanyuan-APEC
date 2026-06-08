package org.dromara.apec.service;

import org.dromara.apec.domain.bo.CmsStreetSaveBo;
import org.dromara.apec.domain.bo.CmsStreetUserAuthBo;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;
import org.dromara.apec.domain.vo.CmsStreetVo;
import org.dromara.apec.domain.CmsUserStreetRel;

import java.util.List;

public interface ICmsStreetService {

    List<CmsStreetVo> list(String keyword, Integer status);

    List<CmsStreetVo> listManageable();

    CmsStreetVo getById(Long id);

    void create(CmsStreetSaveBo bo);

    void update(CmsStreetSaveBo bo);

    void removeByIds(List<Long> ids);

    void updateStatus(Long id, Integer status);

    List<CmsUserStreetRel> listAuthUsers(Long streetId);

    List<CmsStreetAuthUserOptionVo> listAuthUserOptions(Long streetId);

    void authUsers(CmsStreetUserAuthBo bo);

    void revokeAuthUsers(Long streetId, List<Long> userIds);
}
