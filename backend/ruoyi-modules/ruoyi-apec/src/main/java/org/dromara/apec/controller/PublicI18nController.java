package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.service.IApecConfigService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/i18n")
public class PublicI18nController {

    private final IApecConfigService configService;

    @GetMapping("/bundle")
    public R<Map<String, Object>> bundle(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                         @RequestParam(required = false, defaultValue = "zh-CN") String locale,
                                         HttpServletRequest request) {
        Map<String, Object> config = configService.getPublicConfig("i18n", streetCode, request.getHeader("Host"), request.getRequestURI());
        Map<String, Object> result = new LinkedHashMap<>();
        String prefix = (StringUtils.isBlank(locale) ? "zh-CN" : locale) + ".";
        for (Map.Entry<String, Object> item : config.entrySet()) {
            if (item.getKey().startsWith(prefix)) {
                result.put(item.getKey().substring(prefix.length()), item.getValue());
            }
        }
        return R.ok(result);
    }
}
