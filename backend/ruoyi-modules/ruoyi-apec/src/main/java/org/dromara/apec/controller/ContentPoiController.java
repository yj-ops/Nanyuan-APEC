package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.PoiSaveBo;
import org.dromara.apec.domain.vo.PoiAdminVo;
import org.dromara.apec.service.IPoiService;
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
@RequestMapping({"/content/poi", "/admin/cms/poi"})
public class ContentPoiController extends BaseController {

    private final IPoiService poiService;

    @SaCheckPermission("content:poi:list")
    @GetMapping("/list")
    public TableDataInfo<PoiAdminVo> list(@RequestParam(required = false) Long streetId,
                                          @RequestParam(required = false) String category,
                                          @RequestParam(required = false) Integer enabled,
                                          @RequestParam(required = false) String publishStatus,
                                          @RequestParam(required = false) String keyword,
                                          PageQuery pageQuery) {
        List<PoiAdminVo> list = poiService.listAdmin(streetId, category, enabled, publishStatus, keyword);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:poi:query")
    @GetMapping("/{id}")
    public R<PoiAdminVo> getInfo(@PathVariable Long id) {
        PoiAdminVo vo = poiService.getAdminDetail(id);
        return vo == null ? R.fail("POI not found") : R.ok(vo);
    }

    @SaCheckPermission("content:poi:add")
    @Log(title = "POI", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody PoiSaveBo bo) {
        return R.ok(poiService.create(bo));
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody PoiSaveBo bo) {
        poiService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/enabled")
    public R<Void> updateEnabled(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        poiService.updateEnabled(id, body.get("enabled"));
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/publish-status")
    public R<Void> updatePublishStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        poiService.updatePublishStatus(id, body == null ? null : body.get("publishStatus"));
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI Publish", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/publish")
    public R<Void> publish(@PathVariable Long id) {
        poiService.updatePublishStatus(id, "published");
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI Offline", businessType = BusinessType.UPDATE)
    @PostMapping("/{id}/offline")
    public R<Void> offline(@PathVariable Long id) {
        poiService.updatePublishStatus(id, "offline");
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/sort")
    public R<Void> updateSort(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        poiService.updateSort(id, body.get("sortOrder"));
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/media/{field}")
    public R<Void> updateMedia(@PathVariable Long id,
                               @PathVariable String field,
                               @RequestBody Map<String, Long> body) {
        poiService.updateMedia(id, field, body.get("refId"));
        return R.ok();
    }

    @SaCheckPermission("content:poi:edit")
    @Log(title = "POI", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/tags")
    public R<Void> updateTags(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        poiService.updateTags(id, body.get("tagIds"));
        return R.ok();
    }

    @SaCheckPermission("content:poi:remove")
    @Log(title = "POI", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        poiService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }
}
