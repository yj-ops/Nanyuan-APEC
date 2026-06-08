package org.dromara.apec.controller;

import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.vo.ApecQrcodeVo;
import org.dromara.apec.service.IApecQrcodeService;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping({"/content/qrcode", "/admin/cms/qrcode"})
public class ContentQrcodeController extends BaseController {

    private final IApecQrcodeService qrcodeService;

    @SaCheckPermission("content:qrcode:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<ApecQrcodeVo> list(@RequestParam(required = false) Long streetId,
                                            @RequestParam(required = false) String bizType,
                                            @RequestParam(required = false) Long bizId,
                                            PageQuery pageQuery) {
        return TableDataInfo.build(qrcodeService.list(streetId, bizType, bizId), pageQuery.build());
    }

    @SaCheckPermission("content:qrcode:add")
    @Log(title = "Qrcode", businessType = BusinessType.INSERT)
    @PostMapping("/gen")
    public R<ApecQrcodeVo> generate(@RequestParam(required = false) Long streetId,
                                    @RequestParam String bizType,
                                    @RequestParam Long bizId,
                                    HttpServletRequest request) {
        return R.ok(qrcodeService.generate(streetId, bizType, bizId, baseUrl(request)));
    }

    @SaCheckPermission("content:qrcode:add")
    @Log(title = "Qrcode Batch", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public R<List<ApecQrcodeVo>> generateBatch(@RequestBody Map<String, Object> body,
                                               HttpServletRequest request) {
        String bizType = String.valueOf(body.get("bizType"));
        Object rawIds = body.get("bizIds");
        List<Long> bizIds = rawIds instanceof List<?> list
            ? list.stream().map(item -> Long.valueOf(String.valueOf(item))).toList()
            : List.of();
        Long streetId = body.get("streetId") == null ? null : Long.valueOf(String.valueOf(body.get("streetId")));
        return R.ok(qrcodeService.generateBatch(streetId, bizType, bizIds, baseUrl(request)));
    }

    @SaCheckPermission("content:qrcode:query")
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) throws IOException {
        ApecQrcodeVo vo = qrcodeService.getById(id);
        if (vo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType("image/png");
        response.setHeader("Content-Disposition", "attachment; filename=\"qrcode-" + id + ".png\"");
        QrCodeUtil.generate(vo.getUrl(), 512, 512, "png", response.getOutputStream());
    }

    private String baseUrl(HttpServletRequest request) {
        return request.getScheme() + "://" + request.getServerName()
            + (request.getServerPort() > 0 ? ":" + request.getServerPort() : "");
    }
}
