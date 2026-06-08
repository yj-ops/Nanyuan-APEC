package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.OrderBy;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 推荐路线主表
 */
@Data
@TableName("t_route")
public class ApecRoute implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String code;
    private String nameZh;
    private String nameEn;
    private Integer durationMin;
    private String descZh;
    private String descEn;
    private Long streetId;
    private Integer enabled;
    private String publishStatus;

    @OrderBy(asc = true, sort = 1)
    private Integer sortOrder;

    @TableLogic
    private Integer delFlag;

    private String tenantId;
    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
}
