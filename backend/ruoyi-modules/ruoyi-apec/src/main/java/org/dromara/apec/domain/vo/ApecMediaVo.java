package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class ApecMediaVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;
    private String type;
    private String title;
    private String ossKey;
    private String vodId;
    private String hlsUrl;
    private String coverUrl;
    private Integer width;
    private Integer height;
    private Integer durationMs;
    private Long sizeBytes;
    private String mime;
    private String status;
    private String copyright;
    private String sourceUrl;
    private Date createTime;
    private Date updateTime;
}
