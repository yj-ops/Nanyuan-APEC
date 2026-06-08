package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ApecActivityVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String titleZh;
    private String titleEn;
    private String type;
    private Long coverMediaId;
    private String coverUrl;
    private String linkUrl;
    private Long poiId;
    private String poiCode;
    private String poiName;
    private Date startTime;
    private Date endTime;
    private String status;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
}
