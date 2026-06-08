package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.vo.RouteVo;
import org.dromara.apec.service.IApecRouteService;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@SaIgnore
@RequiredArgsConstructor
@RequestMapping("/public/route")
public class PublicRouteController {

    private final IApecRouteService routeService;
    private final IStreetScopeService streetScopeService;

    @GetMapping({"", "/list"})
    public R<List<RouteVo>> list(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                 HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        return R.ok(routeService.listPublic(street.getId()));
    }

    @GetMapping("/{code}")
    public R<RouteVo> detail(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                             @PathVariable String code,
                             HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        RouteVo vo = routeService.getPublicByCode(street.getId(), code);
        return vo == null ? R.fail("Route not found") : R.ok(vo);
    }

    private CmsStreet resolveStreet(String streetCode, HttpServletRequest request) {
        return streetScopeService.resolvePublicStreet(streetCode, request.getHeader("Host"), request.getRequestURI());
    }
}
