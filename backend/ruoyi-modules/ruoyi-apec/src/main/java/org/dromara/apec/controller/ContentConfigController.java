package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.bo.ApecConfigSaveBo;
import org.dromara.apec.domain.vo.ApecConfigVo;
import org.dromara.apec.service.IApecConfigService;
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

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/content/config")
public class ContentConfigController extends BaseController {

    private final IApecConfigService configService;

    @SaCheckPermission("content:config:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<ApecConfigVo> list(@RequestParam(required = false) Long streetId,
                                            @RequestParam(required = false) String scope,
                                            @RequestParam(required = false) String keyword,
                                            PageQuery pageQuery) {
        List<ApecConfigVo> list = configService.list(streetId, scope, keyword);
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:config:query")
    @GetMapping("/{id}")
    public R<ApecConfigVo> getInfo(@PathVariable Long id) {
        ApecConfigVo vo = configService.getById(id);
        return vo == null ? R.fail("Config not found") : R.ok(vo);
    }

    @SaCheckPermission("content:config:add")
    @Log(title = "Config", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Void> add(@Validated @RequestBody ApecConfigSaveBo bo) {
        configService.create(bo);
        return R.ok();
    }

    @SaCheckPermission("content:config:edit")
    @Log(title = "Config", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody ApecConfigSaveBo bo) {
        configService.update(bo);
        return R.ok();
    }

    @SaCheckPermission("content:config:edit")
    @Log(title = "Config", businessType = BusinessType.UPDATE)
    @PutMapping("/{key}")
    public R<Void> editByKey(@PathVariable String key,
                             @RequestParam(required = false) Long streetId,
                             @RequestBody ApecConfigSaveBo bo) {
        configService.updateByKey(streetId, key, bo);
        return R.ok();
    }

    @SaCheckPermission("content:config:remove")
    @Log(title = "Config", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        configService.removeByIds(Arrays.asList(ids));
        return R.ok();
    }
}
