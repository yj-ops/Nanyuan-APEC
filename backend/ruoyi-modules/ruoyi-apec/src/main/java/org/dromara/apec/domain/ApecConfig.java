package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("t_config")
public class ApecConfig implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long streetId;
    private String cfgKey;
    private String cfgValue;
    private String cfgType;
    private String scope;
    private String remark;
    private Long updateBy;
    private Date updateTime;
}
