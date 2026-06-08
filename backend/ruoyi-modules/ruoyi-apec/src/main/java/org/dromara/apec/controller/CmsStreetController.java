package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsUserStreetRel;
import org.dromara.apec.domain.bo.CmsStreetSaveBo;
import org.dromara.apec.domain.bo.CmsStreetUserAuthBo;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;
import org.dromara.apec.domain.vo.CmsStreetVo;
import org.dromara.apec.service.ICmsStreetService;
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

import java.util.Arrays;
import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/cms/street")
public class CmsStreetController extends BaseController {

    private final ICmsStreetService streetService;

    @SaCheckPermission("cms:street:list")
    @GetMapping("/list")
    public TableDataInfo<CmsStreetVo> list(@RequestParam(value = "keyword", required = false) String keyword,
                                           @RequestParam(value = "status", required = false) Integer status,
                                           PageQuery pageQuery) {
        return TableDataInfo.build(streetService.list(keyword, status), pageQuery.build());
    }

    @SaCheckPermission("cms:street:list")
    @GetMapping("/manageable")
    public R<List<CmsStreetVo>> manageable() {
        return R.ok(streetService.listManageable());
    }

    @SaCheckPermission("cms:street:auth")
    @GetMapping("/{id}/auth-user/options")
    public R<List<CmsStreetAuthUserOptionVo>> authUserOptions(@PathVariable("id") Long id) {
        return R.ok(streetService.listAuthUserOptions(id));
    }

    @SaCheckPermission("cms:street:auth")
    @GetMapping("/auth-user/options")
    public R<List<CmsStreetAuthUserOptionVo>> authUserOptions() {
        return R.ok(streetService.listAuthUserOptions(null));
    }

    @SaCheckPermission("cms:street:query")
    @GetMapping("/{id}")
    public R<CmsStreetVo> getInfo(@PathVariable("id") Long id) {
        CmsStreetVo vo = streetService.getById(id);
        return vo == null ? R.fail("街道不存在") : R.ok(vo);
    }

    @SaCheckPermission("cms:street:add")
    @Log(title = "街道管理", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody CmsStreetSaveBo bo) {
        streetService.create(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:street:edit")
    @Log(title = "街道管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody CmsStreetSaveBo bo) {
        streetService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:street:remove")
    @Log(title = "街道管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable("ids") Long[] ids) {
        streetService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }

    @SaCheckPermission("cms:street:edit")
    @Log(title = "街道管理", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/enable")
    public R<Void> enable(@PathVariable("id") Long id) {
        streetService.updateStatus(id, 1);
        return R.ok();
    }

    @SaCheckPermission("cms:street:edit")
    @Log(title = "街道管理", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/disable")
    public R<Void> disable(@PathVariable("id") Long id) {
        streetService.updateStatus(id, 0);
        return R.ok();
    }

    @SaCheckPermission("cms:street:auth")
    @Log(title = "街道授权", businessType = BusinessType.INSERT)
    @GetMapping("/{id}/auth-user")
    public R<List<CmsUserStreetRel>> authUsers(@PathVariable("id") Long id) {
        return R.ok(streetService.listAuthUsers(id));
    }

    @SaCheckPermission("cms:street:auth")
    @Log(title = "琛楅亾鎺堟潈", businessType = BusinessType.INSERT)
    @PostMapping("/{id}/auth-user")
    public R<Void> authUser(@PathVariable("id") Long id, @Validated @RequestBody CmsStreetUserAuthBo bo) {
        bo.setStreetId(id);
        streetService.authUsers(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:street:auth")
    @Log(title = "street auth", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}/auth-user/{userIds}")
    public R<Void> revokeAuthUsers(@PathVariable("id") Long id, @PathVariable("userIds") Long[] userIds) {
        streetService.revokeAuthUsers(id, Arrays.asList(userIds));
        return R.ok();
    }
}
