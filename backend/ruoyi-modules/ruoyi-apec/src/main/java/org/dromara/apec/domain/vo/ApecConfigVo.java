package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ApecConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String cfgKey;
    private String cfgValue;
    private String cfgType;
    private String scope;
    private String remark;
    private Date updateTime;
}
