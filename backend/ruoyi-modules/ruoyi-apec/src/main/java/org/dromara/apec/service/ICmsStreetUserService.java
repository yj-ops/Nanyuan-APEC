package org.dromara.apec.service;

import org.dromara.apec.domain.bo.CmsStreetAuthSaveBo;
import org.dromara.apec.domain.bo.CmsStreetUserBindBo;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;
import org.dromara.apec.domain.vo.CmsStreetUserVo;

import java.util.List;

public interface ICmsStreetUserService {

    List<CmsStreetUserVo> listUsers(String userName, String phonenumber, String status, Long streetId, String roleType);

    CmsStreetUserVo getUserDetail(Long userId);

    void bindUserStreets(CmsStreetUserBindBo bo);

    void removeUserStreet(Long userId, Long streetId);

    List<CmsStreetUserVo> listStreetAuthUsers(Long streetId, String userName, String phonenumber, String roleType, String status);

    void addStreetUser(CmsStreetAuthSaveBo bo);

    void updateStreetUserRoleType(CmsStreetAuthSaveBo bo);

    void removeStreetUser(CmsStreetAuthSaveBo bo);

    List<CmsStreetAuthUserOptionVo> listUserOptions(String keyword);
}
