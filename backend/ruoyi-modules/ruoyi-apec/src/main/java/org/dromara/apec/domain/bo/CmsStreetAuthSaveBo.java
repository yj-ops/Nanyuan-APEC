package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CmsStreetAuthSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "街道ID不能为空")
    private Long streetId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    private String roleType;
}
