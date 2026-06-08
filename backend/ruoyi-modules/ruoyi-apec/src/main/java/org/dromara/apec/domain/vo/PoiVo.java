package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * POI 详情 VO（前台公开接口返回）
 */
@Data
public class PoiVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String code;
    private String category;
    private Long streetId;
    private String countryCode;
    private BigDecimal lat;
    private BigDecimal lng;
    private String iconEmoji;
    private String themeColor;
    private String recommendTime;
    private Integer sortOrder;
    private Integer enabled;
    private String publishStatus;
    private MediaRef cover;
    private MediaRef video;
    private MediaRef glb;
    private MediaRef panorama;

    /** 三语字段，key = locale (zh-CN / en-US / local) */
    private Map<String, I18nField> i18n;

    private List<TagVo> tags;

    @Data
    public static class I18nField implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String name;
        private String subtitle;
        private String keyword;
        private String descPlain;
        private String descRich;
    }

    @Data
    public static class TagVo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private String code;
        private String name;
        private String color;
    }

    @Data
    public static class MediaRef implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
        private Long id;
        private String type;
        private String title;
        private String url;
        private String coverUrl;
        private Integer durationMs;
        private Integer width;
        private Integer height;
    }
}
