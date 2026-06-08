package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.vo.ApecActivityVo;
import org.dromara.apec.service.IApecActivityService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/activity")
public class PublicActivityController extends BaseController {

    private final IApecActivityService activityService;
    private final IStreetScopeService streetScopeService;

    @GetMapping({"", "/list"})
    public R<List<ApecActivityVo>> list(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                        @RequestParam(required = false) String status,
                                        HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        return R.ok(activityService.listPublic(street.getId(), status));
    }

    @GetMapping("/banner")
    public R<List<ApecActivityVo>> banner(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                          HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        return R.ok(activityService.listBanner(street.getId()));
    }

    private CmsStreet resolveStreet(String streetCode, HttpServletRequest request) {
        return streetScopeService.resolvePublicStreet(streetCode, request.getHeader("Host"), request.getRequestURI());
    }
}
