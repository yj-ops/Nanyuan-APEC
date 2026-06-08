package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.ApecMediaSaveBo;
import org.dromara.apec.domain.vo.ApecMediaVo;
import org.dromara.apec.service.IApecMediaService;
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
@RequestMapping({"/content/media", "/admin/cms/media"})
public class ContentMediaController extends BaseController {

    private final IApecMediaService mediaService;

    @SaCheckPermission("content:media:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<ApecMediaVo> list(@RequestParam(required = false) Long streetId,
                                           @RequestParam(required = false) String type,
                                           @RequestParam(required = false) String status,
                                           @RequestParam(required = false) String keyword,
                                           PageQuery pageQuery) {
        List<ApecMediaVo> list = mediaService.list(streetId, type, status, keyword);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:media:query")
    @GetMapping("/{id}")
    public R<ApecMediaVo> getInfo(@PathVariable Long id) {
        ApecMediaVo vo = mediaService.getById(id);
        return vo == null ? R.fail("Media not found") : R.ok(vo);
    }

    @SaCheckPermission("content:media:add")
    @Log(title = "Media", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody ApecMediaSaveBo bo) {
        return R.ok(mediaService.create(bo));
    }

    @SaCheckPermission("content:media:edit")
    @Log(title = "Media", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody ApecMediaSaveBo bo) {
        mediaService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("content:media:remove")
    @Log(title = "Media", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        mediaService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }

    @SaCheckPermission("content:media:query")
    @GetMapping("/{id}/play-url")
    public R<Map<String, String>> playUrl(@PathVariable Long id) {
        return R.ok(Map.of("url", mediaService.getPlayUrl(id)));
    }

    @SaCheckPermission("content:media:edit")
    @Log(title = "Media Poi Bind", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/pois")
    public R<Void> bindPois(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Object rawUsageType = body.get("usageType");
        String usageType = rawUsageType == null ? "" : String.valueOf(rawUsageType);
        Object rawPoiIds = body.get("poiIds");
        List<Long> poiIds = rawPoiIds instanceof List<?> list
            ? list.stream().map(item -> Long.valueOf(String.valueOf(item))).toList()
            : List.of();
        mediaService.bindPois(id, usageType, poiIds);
        return R.ok();
    }

    @SaCheckPermission("content:media:query")
    @GetMapping("/{id}/pois")
    public R<Map<String, List<Long>>> boundPois(@PathVariable Long id,
                                                @RequestParam(required = false) String usageType) {
        return R.ok(Map.of("poiIds", mediaService.listBoundPoiIds(id, usageType)));
    }
}
