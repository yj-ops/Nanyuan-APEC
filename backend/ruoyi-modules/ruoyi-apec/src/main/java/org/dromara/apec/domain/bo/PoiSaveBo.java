package org.dromara.apec.domain.bo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PoiSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "code is required")
    private String code;

    @NotBlank(message = "category is required")
    private String category;

    private Long streetId;

    private String countryCode;

    @NotNull(message = "lat is required")
    @DecimalMin(value = "-90.0", message = "lat is out of range")
    @DecimalMax(value = "90.0", message = "lat is out of range")
    private BigDecimal lat;

    @NotNull(message = "lng is required")
    @DecimalMin(value = "-180.0", message = "lng is out of range")
    @DecimalMax(value = "180.0", message = "lng is out of range")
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

    @Valid
    @NotEmpty(message = "at least one i18n item is required")
    private List<PoiI18nSaveBo> i18nList;
}
