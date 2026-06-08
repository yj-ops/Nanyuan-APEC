package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ApecActivitySaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;

    @NotBlank(message = "titleZh is required")
    private String titleZh;

    private String titleEn;

    @NotBlank(message = "type is required")
    private String type;

    private Long coverMediaId;
    private String linkUrl;
    private Long poiId;

    @NotNull(message = "startTime is required")
    private Date startTime;

    @NotNull(message = "endTime is required")
    private Date endTime;

    private String status;
    private Integer sortOrder;
}
