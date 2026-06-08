package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("t_stat_event")
public class ApecStatEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long streetId;
    private String event;
    private String bizType;
    private Long bizId;
    private String sessionId;
    private String device;
    private String locale;
    private String ip;
    private String ua;
    private String payloadJson;
    private Date createTime;
}
