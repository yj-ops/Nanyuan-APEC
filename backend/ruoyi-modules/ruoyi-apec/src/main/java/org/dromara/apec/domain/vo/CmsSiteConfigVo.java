package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class CmsSiteConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String streetCode;
    private String streetName;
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
    private String publishStatus;
    private Date publishedTime;
    private Date createTime;
    private Date updateTime;
    private String remark;
}
