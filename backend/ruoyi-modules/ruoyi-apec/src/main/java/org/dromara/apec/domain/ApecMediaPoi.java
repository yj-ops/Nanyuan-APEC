package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@TableName("t_media_poi")
public class ApecMediaPoi implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long mediaId;
    private Long poiId;
    private String usageType;
    private Integer sortOrder;
}
