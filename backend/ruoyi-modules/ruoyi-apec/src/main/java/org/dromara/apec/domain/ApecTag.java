package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.OrderBy;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@TableName("t_tag")
public class ApecTag implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long streetId;
    private String code;
    private String nameZh;
    private String nameEn;
    private String color;

    @OrderBy(asc = true, sort = 1)
    private Integer sortOrder;

    @TableLogic
    private Integer delFlag;
}
