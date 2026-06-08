package org.dromara.apec.domain.bo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class RouteSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long streetId;

    @NotBlank(message = "code is required")
    private String code;

    @NotBlank(message = "nameZh is required")
    private String nameZh;

    @NotBlank(message = "nameEn is required")
    private String nameEn;

    @NotNull(message = "durationMin is required")
    private Integer durationMin;

    private String descZh;
    private String descEn;
    private Integer enabled;
    private String publishStatus;
    private Integer sortOrder;

    @Valid
    private List<RouteStopSaveBo> stops;
}
