package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.CmsStreetUserBindBo;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/cms/street-user")
public class CmsStreetUserController extends BaseController {

    private final ICmsStreetUserService streetUserService;

    @SaCheckPermission("cms:streetUser:list")
    @GetMapping("/list")
    public TableDataInfo<CmsStreetUserVo> list(@RequestParam(value = "userName", required = false) String userName,
                                               @RequestParam(value = "phonenumber", required = false) String phonenumber,
                                               @RequestParam(value = "status", required = false) String status,
                                               @RequestParam(value = "streetId", required = false) Long streetId,
                                               @RequestParam(value = "roleType", required = false) String roleType,
                                               PageQuery pageQuery) {
        List<CmsStreetUserVo> list = streetUserService.listUsers(userName, phonenumber, status, streetId, roleType);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("cms:streetUser:query")
    @GetMapping("/{userId}")
    public R<CmsStreetUserVo> getInfo(@PathVariable("userId") Long userId) {
        return R.ok(streetUserService.getUserDetail(userId));
    }

    @SaCheckPermission("cms:streetUser:auth")
    @GetMapping("/user-options")
    public R<List<CmsStreetAuthUserOptionVo>> userOptions(@RequestParam(value = "keyword", required = false) String keyword) {
        return R.ok(streetUserService.listUserOptions(keyword));
    }

    @SaCheckPermission("cms:streetUser:auth")
    @Log(title = "街道人员授权", businessType = BusinessType.GRANT)
    @PostMapping("/bind")
    public R<Void> bind(@Validated @RequestBody CmsStreetUserBindBo bo) {
        streetUserService.bindUserStreets(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:streetUser:auth")
    @Log(title = "街道人员授权", businessType = BusinessType.UPDATE)
    @PutMapping("/bind")
    public R<Void> updateBind(@Validated @RequestBody CmsStreetUserBindBo bo) {
        streetUserService.bindUserStreets(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:streetUser:auth")
    @Log(title = "街道人员授权", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userId}/street/{streetId}")
    public R<Void> removeStreet(@PathVariable("userId") Long userId, @PathVariable("streetId") Long streetId) {
        streetUserService.removeUserStreet(userId, streetId);
        return R.ok();
    }
}
