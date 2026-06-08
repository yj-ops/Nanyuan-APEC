package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.vo.PublicSiteConfigVo;
import org.dromara.apec.service.ICmsSiteConfigService;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/site/config")
public class PublicSiteConfigController {

    private final ICmsSiteConfigService siteConfigService;

    @GetMapping
    public R<PublicSiteConfigVo> getConfig(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                           HttpServletRequest request) {
        return R.ok(siteConfigService.getPublicConfig(streetCode, request.getHeader("Host"), request.getRequestURI()));
    }
}
