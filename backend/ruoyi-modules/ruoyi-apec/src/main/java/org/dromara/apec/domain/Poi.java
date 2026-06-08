package org.dromara.apec.domain;

import com.baomidou.mybatisplus.annotation.OrderBy;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * POI 点位主表
 *
 * @author APEC Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_poi")
public class Poi extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 业务编码（如 APEC-CN / NY-INPLAZA） */
    private String code;

    /** 分类：apec / nanyuan */
    private String category;

    /** 街道ID，多街道模式使用 */
    private Long streetId;

    /** APEC 经济体 ISO 代码（仅 category=apec） */
    private String countryCode;

    private BigDecimal lat;
    private BigDecimal lng;
    private Integer altitude;
    private BigDecimal rotationY;
    private BigDecimal scale;

    private Long glbMediaId;
    private Long coverMediaId;
    private Long coverVideoId;
    private Long panoramaId;

    private String iconEmoji;
    private String themeColor;
    private String recommendTime;

    @OrderBy(asc = true, sort = 1)
    private Integer sortOrder;

    private Integer enabled;

    private String publishStatus;

    @TableLogic
    private Integer delFlag;
}
