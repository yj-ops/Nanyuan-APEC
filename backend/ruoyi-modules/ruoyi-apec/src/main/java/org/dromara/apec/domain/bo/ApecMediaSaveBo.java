package org.dromara.apec.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ApecMediaSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long streetId;

    @NotBlank(message = "type is required")
    private String type;

    private String title;

    @NotBlank(message = "ossKey is required")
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
}
