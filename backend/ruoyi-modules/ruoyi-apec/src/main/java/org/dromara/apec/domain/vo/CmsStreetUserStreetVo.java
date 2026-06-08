package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class CmsStreetUserStreetVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long relId;

    private Long userId;

    private Long streetId;

    private String streetCode;

    private String streetName;

    private String shortName;

    private String roleType;

    private Date createTime;
}
