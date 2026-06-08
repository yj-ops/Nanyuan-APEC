package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RouteStopVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long routeId;
    private Long poiId;
    private String poiCode;
    private String poiName;
    private String category;
    private BigDecimal lat;
    private BigDecimal lng;
    private Integer stopOrder;
    private Integer staySeconds;
    private Integer flightDurationMs;
    private BigDecimal flightMaxLift;
    private Integer flightSkipable;
}
