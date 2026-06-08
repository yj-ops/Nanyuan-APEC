package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.OrderBy;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("cms_street")
public class CmsStreet implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String streetCode;
    private String streetName;
    private String shortName;
    private String domain;
    private String pathPrefix;
    private String logoUrl;
    private String contactName;
    private String contactPhone;
    private Integer status;

    @OrderBy(asc = true, sort = 1)
    private Integer sortOrder;

    private Long createBy;
    private Date createTime;
    private Long updateBy;
    private Date updateTime;
    private String remark;

    @TableLogic
    private Integer delFlag;
}
