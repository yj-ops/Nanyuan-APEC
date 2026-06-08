package org.dromara.apec.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class CmsStreetUserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;

    private String userName;

    private String nickName;

    private String phonenumber;

    private String status;

    private Date createTime;

    private String streetNames;

    private String roleTypes;

    private List<CmsStreetUserStreetVo> streets = List.of();
}
