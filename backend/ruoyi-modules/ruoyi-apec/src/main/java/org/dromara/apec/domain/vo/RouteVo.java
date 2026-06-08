package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Data
public class RouteVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String code;
    private String nameZh;
    private String nameEn;
    private Integer durationMin;
    private String descZh;
    private String descEn;
    private Integer enabled;
    private String publishStatus;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    private List<RouteStopVo> stops = Collections.emptyList();
}
