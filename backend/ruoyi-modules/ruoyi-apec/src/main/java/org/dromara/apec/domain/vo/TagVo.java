package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TagVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String code;
    private String nameZh;
    private String nameEn;
    private String color;
    private Integer sortOrder;
}
