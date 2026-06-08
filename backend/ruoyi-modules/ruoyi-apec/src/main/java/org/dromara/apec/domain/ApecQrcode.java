package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("t_qrcode")
public class ApecQrcode implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;
    private Long streetId;
    private String bizType;
    private Long bizId;
    private String url;
    private String pngOssKey;
    private Integer hasLogo;
    private Integer version;
    private Date createTime;
}
