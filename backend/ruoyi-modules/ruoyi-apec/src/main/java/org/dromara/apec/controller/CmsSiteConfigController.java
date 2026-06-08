package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.CmsSiteConfigSaveBo;
import org.dromara.apec.domain.vo.CmsSiteConfigVo;
import org.dromara.apec.service.ICmsSiteConfigService;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/cms/site/config")
public class CmsSiteConfigController {

    private final ICmsSiteConfigService siteConfigService;

    @SaCheckPermission("cms:siteConfig:query")
    @GetMapping
    public R<CmsSiteConfigVo> getConfig(@RequestParam(required = false) Long streetId) {
        return R.ok(siteConfigService.getAdminConfig(streetId));
    }

    @SaCheckPermission("cms:siteConfig:edit")
    @Log(title = "站点配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> saveDraft(@Validated @RequestBody CmsSiteConfigSaveBo bo) {
        siteConfigService.saveDraft(bo);
        return R.ok();
    }

    @SaCheckPermission("cms:siteConfig:publish")
    @Log(title = "站点配置发布", businessType = BusinessType.UPDATE)
    @PostMapping("/publish")
    public R<Void> publish(@RequestParam Long streetId) {
        siteConfigService.publish(streetId);
        return R.ok();
    }

    @SaCheckPermission("cms:siteConfig:publish")
    @Log(title = "站点配置下架", businessType = BusinessType.UPDATE)
    @PostMapping("/offline")
    public R<Void> offline(@RequestParam Long streetId) {
        siteConfigService.offline(streetId);
        return R.ok();
    }

    @SaCheckPermission("cms:siteConfig:query")
    @PostMapping("/preview")
    public R<CmsSiteConfigVo> preview(@Validated @RequestBody CmsSiteConfigSaveBo bo) {
        return R.ok(siteConfigService.getAdminConfig(bo.getStreetId()));
    }
}
