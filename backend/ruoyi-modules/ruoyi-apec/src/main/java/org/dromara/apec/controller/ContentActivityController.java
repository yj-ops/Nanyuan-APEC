package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.ApecActivitySaveBo;
import org.dromara.apec.domain.vo.ApecActivityVo;
import org.dromara.apec.service.IApecActivityService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping({"/content/activity", "/admin/cms/activity"})
public class ContentActivityController extends BaseController {

    private final IApecActivityService activityService;

    @SaCheckPermission("content:activity:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<ApecActivityVo> list(@RequestParam(required = false) Long streetId,
                                              @RequestParam(required = false) String type,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String keyword,
                                              PageQuery pageQuery) {
        List<ApecActivityVo> list = activityService.listAdmin(streetId, type, status, keyword);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:activity:query")
    @GetMapping("/{id}")
    public R<ApecActivityVo> getInfo(@PathVariable Long id) {
        ApecActivityVo vo = activityService.getById(id);
        return vo == null ? R.fail("Activity not found") : R.ok(vo);
    }

    @SaCheckPermission("content:activity:add")
    @Log(title = "Activity", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody ApecActivitySaveBo bo) {
        return R.ok(activityService.create(bo));
    }

    @SaCheckPermission("content:activity:edit")
    @Log(title = "Activity", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody ApecActivitySaveBo bo) {
        activityService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("content:activity:edit")
    @Log(title = "Activity Status", businessType = BusinessType.UPDATE)
    @PatchMapping("/{id}/status")
    public R<Void> status(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body == null ? null : body.get("status");
        if (StringUtils.isBlank(status)) {
            return R.fail("status is required");
        }
        activityService.updateStatus(id, status);
        return R.ok();
    }

    @SaCheckPermission("content:activity:remove")
    @Log(title = "Activity", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        activityService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }
}
