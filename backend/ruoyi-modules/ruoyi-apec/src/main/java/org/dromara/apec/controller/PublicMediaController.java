package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.service.IApecMediaService;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@SaIgnore
@RequiredArgsConstructor
@RequestMapping("/public/media")
public class PublicMediaController {

    private final IApecMediaService mediaService;

    @GetMapping("/{id}/play-url")
    public R<Map<String, String>> playUrl(@PathVariable Long id) {
        return R.ok(Map.of("url", mediaService.getPlayUrl(id)));
    }
}
