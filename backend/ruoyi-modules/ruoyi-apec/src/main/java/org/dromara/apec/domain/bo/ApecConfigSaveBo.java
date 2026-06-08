package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ApecConfigSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long streetId;

    @NotBlank(message = "cfgKey is required")
    private String cfgKey;

    private String cfgValue;
    private String cfgType;
    private String scope;
    private String remark;
}
