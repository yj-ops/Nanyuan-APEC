package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class PoiI18nSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "locale is required")
    private String locale;

    private String langCode;

    @NotBlank(message = "name is required")
    private String name;

    private String subtitle;
    private String keyword;
    private String descPlain;
    private String descRich;
}
