package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cms_site_config")
public class CmsSiteConfig implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long streetId;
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
    private String publishedSnapshot;
    private Date publishedTime;
    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
    private String remark;

    @TableLogic
    private Integer delFlag;
}
