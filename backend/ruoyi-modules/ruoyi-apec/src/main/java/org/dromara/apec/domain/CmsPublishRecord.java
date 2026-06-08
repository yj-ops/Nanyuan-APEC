package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("cms_publish_record")
public class CmsPublishRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long streetId;
    private String bizType;
    private Long bizId;
    private String publishAction;
    private String snapshotJson;
    private Integer versionNo;
    private Long publishBy;
    private Date publishTime;
    private String remark;
}
