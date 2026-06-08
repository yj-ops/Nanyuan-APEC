package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class StatEventBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "event is required")
    private String event;

    private Long streetId;
    private String bizType;
    private Long bizId;
    private String sessionId;
    private String device;
    private String locale;
    private String payloadJson;
}
