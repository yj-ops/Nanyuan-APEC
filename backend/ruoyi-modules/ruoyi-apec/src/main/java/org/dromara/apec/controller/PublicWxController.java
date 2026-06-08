package org.dromara.apec.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.apec.service.IApecConfigService;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/public/wx")
public class PublicWxController extends BaseController {

    private final IApecConfigService configService;

    @GetMapping("/jssdk-config")
    public R<Map<String, Object>> jssdkConfig(@RequestHeader(value = "X-Street-Code", required = false) String streetCode,
                                              @RequestParam String url,
                                              HttpServletRequest request) {
        Map<String, Object> config = configService.getPublicConfig("wechat", streetCode, request.getHeader("Host"), request.getRequestURI());
        String appId = toStr(config.get("wx.app_id"));
        String ticket = toStr(config.get("wx.jsapi_ticket"));
        String nonceStr = UUID.randomUUID().toString().replace("-", "");
        long timestamp = Instant.now().getEpochSecond();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("enabled", StringUtils.isNotBlank(appId) && StringUtils.isNotBlank(ticket));
        result.put("appId", appId);
        result.put("timestamp", timestamp);
        result.put("nonceStr", nonceStr);
        result.put("signature", StringUtils.isBlank(ticket) ? "" : sha1("jsapi_ticket=" + ticket
            + "&noncestr=" + nonceStr + "&timestamp=" + timestamp + "&url=" + url));
        result.put("url", url);
        return R.ok(result);
    }

    private String toStr(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String sha1(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
