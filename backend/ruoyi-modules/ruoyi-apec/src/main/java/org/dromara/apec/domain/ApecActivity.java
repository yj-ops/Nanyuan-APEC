package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("t_activity")
public class ApecActivity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String titleZh;
    private String titleEn;
    private String type;
    private Long coverMediaId;
    private String linkUrl;
    private Long poiId;
    private Long streetId;
    private Date startTime;
    private Date endTime;
    private String status;
    private Integer sortOrder;

    @TableLogic
    private Integer delFlag;

    private String tenantId;
    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
}
