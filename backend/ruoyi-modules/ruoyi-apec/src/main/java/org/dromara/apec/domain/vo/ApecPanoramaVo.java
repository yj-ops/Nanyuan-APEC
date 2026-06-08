package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ApecPanoramaVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private Long mediaId;
    private String type;
    private BigDecimal initialYaw;
    private BigDecimal initialPitch;
    private String hotspotsJson;
    private Date createTime;
    private Date updateTime;
}
