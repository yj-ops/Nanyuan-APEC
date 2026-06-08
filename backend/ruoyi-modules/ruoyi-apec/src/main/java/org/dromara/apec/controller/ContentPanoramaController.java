package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.ApecPanoramaSaveBo;
import org.dromara.apec.domain.vo.ApecPanoramaVo;
import org.dromara.apec.service.IApecPanoramaService;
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
@RequestMapping("/content/panorama")
public class ContentPanoramaController extends BaseController {

    private final IApecPanoramaService panoramaService;

    @SaCheckPermission("content:pano:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<ApecPanoramaVo> list(@RequestParam(required = false) Long streetId,
                                              @RequestParam(required = false) Long mediaId,
                                              PageQuery pageQuery) {
        List<ApecPanoramaVo> list = panoramaService.list(streetId, mediaId);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:pano:query")
    @GetMapping("/{id}")
    public R<ApecPanoramaVo> getInfo(@PathVariable Long id) {
        ApecPanoramaVo vo = panoramaService.getById(id);
        return vo == null ? R.fail("Panorama not found") : R.ok(vo);
    }

    @SaCheckPermission("content:pano:add")
    @Log(title = "Panorama", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody ApecPanoramaSaveBo bo) {
        return R.ok(panoramaService.create(bo));
    }

    @SaCheckPermission("content:pano:edit")
    @Log(title = "Panorama", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody ApecPanoramaSaveBo bo) {
        panoramaService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("content:pano:edit")
    @Log(title = "Panorama Hotspots", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/hotspots")
    public R<Void> updateHotspots(@PathVariable Long id, @RequestBody Map<String, String> body) {
        panoramaService.updateHotspots(id, body.get("hotspotsJson"));
        return R.ok();
    }

    @SaCheckPermission("content:pano:remove")
    @Log(title = "Panorama", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        panoramaService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }
}
