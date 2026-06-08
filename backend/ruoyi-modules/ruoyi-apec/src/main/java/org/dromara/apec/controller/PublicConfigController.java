package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.service.IApecConfigService;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/config")
public class PublicConfigController {

    private final IApecConfigService configService;

    @GetMapping
    public R<Map<String, Object>> getConfig(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                            @RequestParam(required = false, defaultValue = "global") String scope,
                                            HttpServletRequest request) {
        return R.ok(configService.getPublicConfig(scope, streetCode, request.getHeader("Host"), request.getRequestURI()));
    }
}
