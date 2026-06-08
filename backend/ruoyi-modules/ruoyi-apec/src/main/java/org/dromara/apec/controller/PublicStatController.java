package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.bo.StatEventBo;
import org.dromara.apec.service.IApecStatService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SaIgnore
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/stat")
public class PublicStatController extends BaseController {

    private final IApecStatService statService;
    private final IStreetScopeService streetScopeService;

    @PostMapping("/event")
    public R<Map<String, Long>> event(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                      @Validated @RequestBody StatEventBo bo,
                                      HttpServletRequest request) {
        CmsStreet street = streetScopeService.resolvePublicStreet(streetCode, request.getHeader("Host"), request.getRequestURI());
        return R.ok(Map.of("id", statService.record(street.getId(), bo)));
    }
}
