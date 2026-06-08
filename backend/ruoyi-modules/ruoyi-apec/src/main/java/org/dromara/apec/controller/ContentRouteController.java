package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.RouteSaveBo;
import org.dromara.apec.domain.bo.RouteStopSaveBo;
import org.dromara.apec.domain.vo.RouteVo;
import org.dromara.apec.service.IApecRouteService;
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
import java.util.Map;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping({"/content/route", "/admin/cms/route"})
public class ContentRouteController extends BaseController {

    private final IApecRouteService routeService;

    @SaCheckPermission("content:route:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<RouteVo> list(@RequestParam(required = false) Long streetId,
                                       @RequestParam(required = false) Integer enabled,
                                       @RequestParam(required = false) String publishStatus,
                                       @RequestParam(required = false) String keyword,
                                       PageQuery pageQuery) {
        List<RouteVo> list = routeService.listAdmin(streetId, enabled, publishStatus, keyword);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:route:query")
    @GetMapping("/{id}")
    public R<RouteVo> getInfo(@PathVariable Long id) {
        RouteVo vo = routeService.getById(id);
        return vo == null ? R.fail("Route not found") : R.ok(vo);
    }

    @SaCheckPermission("content:route:add")
    @Log(title = "Route", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody RouteSaveBo bo) {
        return R.ok(routeService.create(bo));
    }

    @SaCheckPermission("content:route:edit")
    @Log(title = "Route", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}")
    public R<Void> edit(@PathVariable Long id, @Validated @RequestBody RouteSaveBo bo) {
        bo.setId(id);
        routeService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("content:route:edit")
    @Log(title = "Route", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/enabled")
    public R<Void> updateEnabled(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        routeService.updateEnabled(id, body.get("enabled"));
        return R.ok();
    }

    @SaCheckPermission("content:route:edit")
    @Log(title = "Route", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/publish-status")
    public R<Void> updatePublishStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        routeService.updatePublishStatus(id, body == null ? null : body.get("publishStatus"));
        return R.ok();
    }

    @SaCheckPermission("content:route:edit")
    @Log(title = "Route Publish", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/publish")
    public R<Void> publish(@PathVariable Long id) {
        routeService.updatePublishStatus(id, "published");
        return R.ok();
    }

    @SaCheckPermission("content:route:edit")
    @Log(title = "Route Offline", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/offline")
    public R<Void> offline(@PathVariable Long id) {
        routeService.updatePublishStatus(id, "offline");
        return R.ok();
    }

    @SaCheckPermission("content:route:edit")
    @Log(title = "Route Stops", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/stops")
    public R<Void> replaceStops(@PathVariable Long id, @Validated @RequestBody List<RouteStopSaveBo> stops) {
        routeService.replaceStops(id, stops);
        return R.ok();
    }

    @SaCheckPermission("content:route:remove")
    @Log(title = "Route", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        routeService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }
}
