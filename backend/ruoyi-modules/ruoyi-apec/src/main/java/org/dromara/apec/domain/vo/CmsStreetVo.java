package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class CmsStreetVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String streetCode;
    private String streetName;
    private String shortName;
    private String domain;
    private String pathPrefix;
    private String logoUrl;
    private String contactName;
    private String contactPhone;
    private Integer status;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    private String remark;
}
