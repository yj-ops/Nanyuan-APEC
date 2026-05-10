package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.vo.PoiVo;
import org.dromara.apec.service.IPoiService;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台公开接口（无需登录）
 * 路径前缀：/public/*
 */
@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public")
public class PublicPoiController extends BaseController {

    private final IPoiService poiService;

    /**
     * 点位列表 GET /public/poi?category=apec|nanyuan
     */
    @GetMapping("/poi")
    public R<List<PoiVo>> list(@RequestParam(required = false) String category) {
        return R.ok(poiService.listEnabled(category));
    }

    /**
     * 点位详情 GET /public/poi/{id}
     */
    @GetMapping("/poi/{id}")
    public R<PoiVo> detail(@PathVariable Long id) {
        PoiVo vo = poiService.getDetail(id);
        if (vo == null) return R.fail("点位不存在或已隐藏");
        return R.ok(vo);
    }

    /**
     * 健康检查 GET /public/ping
     */
    @GetMapping("/ping")
    public R<String> ping() {
        return R.ok("pong");
    }
}
