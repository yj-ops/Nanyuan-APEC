package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 推荐路线途经点
 */
@Data
@TableName("t_route_stop")
public class ApecRouteStop implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long routeId;
    private Long poiId;
    private Integer stopOrder;
    private Integer staySeconds;
    private Integer flightDurationMs;
    private BigDecimal flightMaxLift;
    private Integer flightSkipable;
}
