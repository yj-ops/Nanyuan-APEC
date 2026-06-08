package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.domain.CmsStreet;
import org.dromara.apec.domain.ApecTag;
import org.dromara.apec.domain.vo.TagVo;
import org.dromara.apec.mapper.ApecTagMapper;
import org.dromara.apec.service.IStreetScopeService;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@SaIgnore
@RequiredArgsConstructor
@RequestMapping("/public/tag")
public class PublicTagController {

    private final ApecTagMapper tagMapper;
    private final IStreetScopeService streetScopeService;

    @GetMapping
    public R<List<TagVo>> list(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                               HttpServletRequest request) {
        CmsStreet street = streetScopeService.resolvePublicStreet(streetCode, request.getHeader("Host"), request.getRequestURI());
        List<TagVo> list = tagMapper.selectList(
                Wrappers.<ApecTag>lambdaQuery()
                    .eq(ApecTag::getStreetId, street.getId())
                    .orderByAsc(ApecTag::getSortOrder, ApecTag::getId)
            )
            .stream()
            .map(this::toVo)
            .collect(Collectors.toList());
        return R.ok(list);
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
}
