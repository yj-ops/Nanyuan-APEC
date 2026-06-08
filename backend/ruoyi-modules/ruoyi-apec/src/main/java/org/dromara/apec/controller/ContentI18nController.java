package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.ApecConfigSaveBo;
import org.dromara.apec.service.IApecConfigService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/content/i18n")
public class ContentI18nController {

    private final IApecConfigService configService;

    @SaCheckPermission("content:i18n:list")
    @GetMapping("/bundle")
    public R<Map<String, Object>> bundle(@RequestParam(required = false) Long streetId,
                                         @RequestParam(required = false, defaultValue = "zh-CN") String locale) {
        Map<String, Object> config = configService.getAdminConfig(streetId, "i18n");
        Map<String, Object> result = new LinkedHashMap<>();
        String prefix = (StringUtils.isBlank(locale) ? "zh-CN" : locale) + ".";
        for (Map.Entry<String, Object> item : config.entrySet()) {
            if (item.getKey().startsWith(prefix)) {
                result.put(item.getKey().substring(prefix.length()), item.getValue());
            }
        }
        return R.ok(result);
    }

    @SaCheckPermission("content:i18n:edit")
    @Log(title = "I18n Bundle", businessType = BusinessType.UPDATE)
    @PutMapping("/bundle")
    public R<Void> saveBundle(@RequestParam(required = false) Long streetId,
                              @RequestParam(required = false, defaultValue = "zh-CN") String locale,
                              @RequestBody Map<String, String> bundle) {
        String prefix = (StringUtils.isBlank(locale) ? "zh-CN" : locale) + ".";
        bundle.forEach((key, value) -> {
            ApecConfigSaveBo bo = new ApecConfigSaveBo();
            bo.setStreetId(streetId);
            bo.setCfgKey(prefix + key);
            bo.setCfgValue(value);
            bo.setCfgType("string");
            bo.setScope("i18n");
            bo.setRemark("UI 词条");
            configService.updateByKey(streetId, prefix + key, bo);
        });
        return R.ok();
    }
}
