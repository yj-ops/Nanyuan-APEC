package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TagSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long streetId;

    @NotBlank(message = "标签编码不能为空")
    private String code;

    @NotBlank(message = "中文名称不能为空")
    private String nameZh;

    private String nameEn;
    private String color;
    private Integer sortOrder;
}
