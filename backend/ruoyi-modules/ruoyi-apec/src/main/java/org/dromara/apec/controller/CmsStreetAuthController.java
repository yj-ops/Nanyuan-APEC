package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.CmsStreetAuthSaveBo;
import org.dromara.apec.domain.vo.CmsStreetUserVo;
import org.dromara.apec.service.ICmsStreetUserService;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/cms/street-auth")
public class CmsStreetAuthController extends BaseController {

    private final ICmsStreetUserService streetUserService;

    @SaCheckPermission("cms:streetAuth:list")
    @GetMapping("/list")
    public TableDataInfo<CmsStreetUserVo> list(@RequestParam("streetId") Long streetId,
                                               @RequestParam(value = "userName", required = false) String userName,
                                               @RequestParam(value = "phonenumber", required = false) String phonenumber,
                                               @RequestParam(value = "roleType", required = false) String roleType,
                                               @RequestParam(value = "status", required = false) String status,
                                               PageQuery pageQuery) {
        List<CmsStreetUserVo> list = streetUserService.listStreetAuthUsers(streetId, userName, phonenumber, roleType, status);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("cms:streetAuth:auth")
    @Log(title = "街道授权管理", businessType = BusinessType.GRANT)
    @PostMapping("/add-user")
    public R<Void> addUser(@Validated @RequestBody CmsStreetAuthSaveBo bo) {
        streetUserService.addStreetUser(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:streetAuth:auth")
    @Log(title = "街道授权管理", businessType = BusinessType.UPDATE)
    @PutMapping("/update-role-type")
    public R<Void> updateRoleType(@Validated @RequestBody CmsStreetAuthSaveBo bo) {
        streetUserService.updateStreetUserRoleType(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:streetAuth:auth")
    @Log(title = "街道授权管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove-user")
    public R<Void> removeUser(@Validated @RequestBody CmsStreetAuthSaveBo bo) {
        streetUserService.removeStreetUser(bo);
        return R.ok();
    }
}
