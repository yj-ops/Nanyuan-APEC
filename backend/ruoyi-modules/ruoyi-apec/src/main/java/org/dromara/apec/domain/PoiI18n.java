package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * POI 三语字段
 */
@Data
@TableName("t_poi_i18n")
public class PoiI18n implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long poiId;
    private String locale;
    private String langCode;
    private String name;
    private String subtitle;
    private String keyword;
    private String descPlain;
    private String descRich;

    private Date createTime;
    private Date updateTime;
}
