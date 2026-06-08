package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@TableName("t_poi_tag")
public class ApecPoiTag implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long poiId;
    private Long tagId;
}
