package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("t_media")
public class ApecMedia implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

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
    private Long streetId;

    @TableLogic
    private Integer delFlag;

    private String tenantId;
    private Long createBy;
    private Date createTime;
    private Date updateTime;
}
