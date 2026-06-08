package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.ApecTag;
import org.dromara.apec.domain.bo.TagSaveBo;
import org.dromara.apec.domain.vo.TagVo;
import org.dromara.apec.mapper.ApecTagMapper;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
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
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping({"/content/tag", "/admin/cms/tag"})
public class ContentTagController extends BaseController {

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final Pattern SHORT_HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{3}$");
    private static final Pattern RGB_COLOR = Pattern.compile("^rgba?\\s*\\(\\s*(\\d{1,3})\\s*,\\s*(\\d{1,3})\\s*,\\s*(\\d{1,3}).*\\)$", Pattern.CASE_INSENSITIVE);

    private final ApecTagMapper tagMapper;
    private final IStreetScopeService streetScopeService;

    @SaCheckPermission("content:tag:list")
    @GetMapping({"", "/list"})
    public TableDataInfo<TagVo> list(@RequestParam(required = false) Long streetId,
                                     @RequestParam(required = false) String keyword,
                                     PageQuery pageQuery) {
        Long resolvedStreetId = resolveAdminStreetId(streetId);
        streetScopeService.checkStreetScope(resolvedStreetId);
        LambdaQueryWrapper<ApecTag> lqw = Wrappers.lambdaQuery();
        lqw.eq(ApecTag::getStreetId, resolvedStreetId);
        lqw.and(StringUtils.isNotBlank(keyword), w -> w.like(ApecTag::getCode, keyword)
            .or().like(ApecTag::getNameZh, keyword)
            .or().like(ApecTag::getNameEn, keyword));
        lqw.orderByAsc(ApecTag::getSortOrder, ApecTag::getId);
        List<TagVo> list = tagMapper.selectList(lqw).stream().map(this::toVo).toList();
        return TableDataInfo.build(list, pageQuery.build());
    }

    @SaCheckPermission("content:tag:query")
    @GetMapping("/{id}")
    public R<TagVo> getInfo(@PathVariable Long id) {
        ApecTag tag = tagMapper.selectById(id);
        if (tag != null) {
            streetScopeService.checkStreetScope(tag.getStreetId());
        }
        return tag == null ? R.fail("标签不存在") : R.ok(toVo(tag));
    }

    @SaCheckPermission("content:tag:add")
    @Log(title = "Tag", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody TagSaveBo bo) {
        Long streetId = resolveAdminStreetId(bo.getStreetId());
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        ensureCodeUnique(null, streetId, bo.getCode());
        ApecTag tag = toEntity(bo);
        tag.setDelFlag(0);
        tagMapper.insert(tag);
        return R.ok(tag.getId());
    }

    @SaCheckPermission("content:tag:edit")
    @Log(title = "Tag", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody TagSaveBo bo) {
        ApecTag current = bo.getId() == null ? null : tagMapper.selectById(bo.getId());
        if (current == null) {
            throw new ServiceException("标签不存在");
        }
        streetScopeService.checkStreetScope(current.getStreetId());
        Long streetId = bo.getStreetId() == null ? current.getStreetId() : bo.getStreetId();
        streetScopeService.checkStreetScope(streetId);
        bo.setStreetId(streetId);
        ensureCodeUnique(bo.getId(), streetId, bo.getCode());
        tagMapper.updateById(toEntity(bo));
        return R.ok();
    }

    @SaCheckPermission("content:tag:remove")
    @Log(title = "Tag", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable Long[] ids) {
        List<Long> idList = Arrays.asList(ids);
        tagMapper.selectBatchIds(idList).forEach(tag -> streetScopeService.checkStreetScope(tag.getStreetId()));
        tagMapper.deleteByIds(idList);
        return R.ok();
    }

    private void ensureCodeUnique(Long id, Long streetId, String code) {
        boolean exists = tagMapper.exists(Wrappers.<ApecTag>lambdaQuery()
            .eq(ApecTag::getStreetId, streetId)
            .eq(ApecTag::getCode, code)
            .ne(id != null, ApecTag::getId, id));
        if (exists) {
            throw new ServiceException("标签编码已存在");
        }
    }

    private ApecTag toEntity(TagSaveBo bo) {
        ApecTag tag = new ApecTag();
        tag.setId(bo.getId());
        tag.setStreetId(bo.getStreetId());
        tag.setCode(bo.getCode());
        tag.setNameZh(bo.getNameZh());
        tag.setNameEn(bo.getNameEn());
        tag.setColor(normalizeColor(bo.getColor()));
        tag.setSortOrder(bo.getSortOrder() == null ? 0 : bo.getSortOrder());
        return tag;
    }

    private String normalizeColor(String color) {
        if (StringUtils.isBlank(color)) {
            return null;
        }
        String value = color.trim();
        if (HEX_COLOR.matcher(value).matches()) {
            return value.toUpperCase(Locale.ROOT);
        }
        if (SHORT_HEX_COLOR.matcher(value).matches()) {
            char r = value.charAt(1);
            char g = value.charAt(2);
            char b = value.charAt(3);
            return ("#" + r + r + g + g + b + b).toUpperCase(Locale.ROOT);
        }
        Matcher rgbMatcher = RGB_COLOR.matcher(value);
        if (rgbMatcher.matches()) {
            int r = parseColorChannel(rgbMatcher.group(1));
            int g = parseColorChannel(rgbMatcher.group(2));
            int b = parseColorChannel(rgbMatcher.group(3));
            return String.format(Locale.ROOT, "#%02X%02X%02X", r, g, b);
        }
        throw new ServiceException("标签颜色请使用 #RRGGBB 格式");
    }

    private int parseColorChannel(String channel) {
        int value = Integer.parseInt(channel);
        if (value < 0 || value > 255) {
            throw new ServiceException("标签颜色 RGB 数值必须在 0-255 之间");
        }
        return value;
    }

    private TagVo toVo(ApecTag tag) {
        TagVo vo = new TagVo();
        vo.setId(tag.getId());
        vo.setStreetId(tag.getStreetId());
        vo.setCode(tag.getCode());
        vo.setNameZh(tag.getNameZh());
        vo.setNameEn(tag.getNameEn());
        vo.setColor(tag.getColor());
        vo.setSortOrder(tag.getSortOrder());
        return vo;
    }

    private Long resolveAdminStreetId(Long streetId) {
        if (streetId != null) {
            return streetId;
        }
        return streetScopeService.getManageableStreetIds().stream()
            .findFirst()
            .orElseThrow(() -> new ServiceException("当前用户未绑定可管理街道"));
    }
}
