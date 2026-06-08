package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CmsSiteConfigSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "街道ID不能为空")
    private Long streetId;

    @NotBlank(message = "站点中文名不能为空")
    private String siteNameZh;

    private String siteNameEn;
    private String siteSlogan;
    private String homeTitle;
    private String homeSubtitle;
    private String homeIntro;
    private String logoUrl;
    private String faviconUrl;
    private String shareTitle;
    private String shareDesc;
    private String shareImage;
    private String defaultTheme;
    private String themeConfig;
    private BigDecimal defaultLng;
    private BigDecimal defaultLat;
    private BigDecimal defaultZoom;
    private Integer enableThemeSwitch;
    private Integer enableLanguageSwitch;
    private String footerText;
    private String icpText;
    private Integer status;
    private String remark;
}
