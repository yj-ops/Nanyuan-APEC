package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.service.IApecStatService;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/stat")
public class StatController extends BaseController {

    private final IApecStatService statService;

    @SaCheckPermission("content:stat:query")
    @GetMapping("/overview")
    public R<Map<String, Object>> overview(
        @RequestParam(required = false) Long streetId,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date from,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date to) {
        return R.ok(statService.overview(streetId, from, to));
    }

    @SaCheckPermission("content:stat:query")
    @GetMapping("/poi/top")
    public R<List<Map<String, Object>>> topPoi(
        @RequestParam(required = false) Long streetId,
        @RequestParam(required = false) Integer n,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date from,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date to) {
        return R.ok(statService.topPoi(streetId, n, from, to));
    }
}
