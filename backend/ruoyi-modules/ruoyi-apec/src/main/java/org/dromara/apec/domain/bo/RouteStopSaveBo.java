package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RouteStopSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "poiId is required")
    private Long poiId;

    @NotNull(message = "stopOrder is required")
    private Integer stopOrder;

    private Integer staySeconds;
    private Integer flightDurationMs;
    private BigDecimal flightMaxLift;
    private Integer flightSkipable;
}
