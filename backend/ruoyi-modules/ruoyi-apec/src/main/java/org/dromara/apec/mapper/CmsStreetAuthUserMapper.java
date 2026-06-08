package org.dromara.apec.mapper;

import org.apache.ibatis.annotations.Select;
import org.dromara.apec.domain.vo.CmsStreetAuthUserOptionVo;

import java.util.List;

public interface CmsStreetAuthUserMapper {

    @Select("""
        select user_id, user_name, nick_name, status
        from sys_user
        where del_flag = '0'
          and status = '0'
        order by user_id asc
        """)
    List<CmsStreetAuthUserOptionVo> selectAuthUserOptions();
}
