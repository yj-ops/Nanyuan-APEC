package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ApecPanoramaSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;

    @NotNull(message = "mediaId is required")
    private Long mediaId;

    private String type;
    private BigDecimal initialYaw;
    private BigDecimal initialPitch;
    private String hotspotsJson;
}
