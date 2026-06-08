package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class PoiI18nAdminVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String locale;
    private String langCode;
    private String name;
    private String subtitle;
    private String keyword;
    private String descPlain;
    private String descRich;
}
