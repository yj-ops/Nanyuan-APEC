package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.extra.qrcode.QrCodeUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.vo.PoiVo;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.apec.service.IPoiService;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class PublicPoiController extends BaseController {

    private final IPoiService poiService;
    private final IStreetScopeService streetScopeService;

    @GetMapping({"/poi", "/poi/list"})
    public R<List<PoiVo>> list(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                               @RequestParam(required = false) String category,
                               @RequestParam(required = false) String tag,
                               @RequestParam(required = false) String q,
                               HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        return R.ok(poiService.listEnabled(street.getId(), category, tag, q));
    }

    @GetMapping("/poi/search")
    public R<List<PoiVo>> search(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                 @RequestParam String q,
                                 HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        return R.ok(poiService.search(street.getId(), q));
    }

    @GetMapping("/poi/{id}")
    public R<PoiVo> detail(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                           @PathVariable Long id,
                           HttpServletRequest request) {
        CmsStreet street = resolveStreet(streetCode, request);
        PoiVo vo = poiService.getDetail(street.getId(), id);
        return vo == null ? R.fail("点位不存在或已隐藏") : R.ok(vo);
    }

    @GetMapping("/poi/{id}/qrcode.png")
    public void qrcode(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                       @PathVariable Long id,
                       @RequestParam(required = false, defaultValue = "512") Integer size,
                       HttpServletRequest request,
                       HttpServletResponse response) throws IOException {
        CmsStreet street = resolveStreet(streetCode, request);
        PoiVo vo = poiService.getDetail(street.getId(), id);
        if (vo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int imageSize = size == null ? 512 : Math.max(160, Math.min(size, 1024));
        String url = request.getScheme() + "://" + request.getServerName()
            + (request.getServerPort() > 0 ? ":" + request.getServerPort() : "")
            + "/poi/" + id + "?street=" + street.getStreetCode();
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "public, max-age=3600");
        QrCodeUtil.generate(url, imageSize, imageSize, "png", response.getOutputStream());
    }

    @GetMapping("/ping")
    public R<String> ping() {
        return R.ok("pong");
    }

    private CmsStreet resolveStreet(String streetCode, HttpServletRequest request) {
        return streetScopeService.resolvePublicStreet(streetCode, request.getHeader("Host"), request.getRequestURI());
    }
}
