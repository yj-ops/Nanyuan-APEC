package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class CmsStreetUserAuthBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long streetId;

    @NotEmpty(message = "用户ID不能为空")
    private List<Long> userIds;

    private String roleType;
}
