package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class CmsStreetSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "街道编码不能为空")
    private String streetCode;

    @NotBlank(message = "街道名称不能为空")
    private String streetName;

    private String shortName;
    private String domain;
    private String pathPrefix;
    private String logoUrl;
    private String contactName;
    private String contactPhone;
    private Integer status;
    private Integer sortOrder;
    private String remark;
}
