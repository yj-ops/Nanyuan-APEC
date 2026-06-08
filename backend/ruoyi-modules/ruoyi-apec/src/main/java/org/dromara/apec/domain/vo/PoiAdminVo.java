package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PoiAdminVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String code;
    private String category;
    private Long streetId;
    private String countryCode;
    private BigDecimal lat;
    private BigDecimal lng;
    private Integer altitude;
    private BigDecimal rotationY;
    private BigDecimal scale;
    private Long glbMediaId;
    private Long coverMediaId;
    private Long coverVideoId;
    private Long panoramaId;
    private String iconEmoji;
    private String themeColor;
    private String recommendTime;
    private Integer sortOrder;
    private Integer enabled;
    private String publishStatus;
    private List<Long> tagIds;
    private List<PoiI18nAdminVo> i18nList;
}
