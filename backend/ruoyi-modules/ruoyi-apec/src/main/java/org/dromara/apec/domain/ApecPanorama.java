package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("t_panorama")
public class ApecPanorama implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long streetId;
    private Long mediaId;
    private String type;
    private BigDecimal initialYaw;
    private BigDecimal initialPitch;
    private String hotspotsJson;

    @TableLogic
    private Integer delFlag;

    private Date createTime;
    private Date updateTime;
}
