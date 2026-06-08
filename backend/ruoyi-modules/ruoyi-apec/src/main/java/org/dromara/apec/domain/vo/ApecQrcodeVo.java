package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ApecQrcodeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String bizType;
    private Long bizId;
    private String bizCode;
    private String bizName;
    private String url;
    private Integer version;
    private Date createTime;
}
