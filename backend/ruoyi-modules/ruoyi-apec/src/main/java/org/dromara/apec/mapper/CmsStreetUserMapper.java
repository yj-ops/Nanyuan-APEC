package org.dromara.apec.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.dromara.apec.domain.vo.CmsStreetUserStreetVo;
import org.dromara.apec.domain.vo.CmsStreetUserVo;

import java.util.List;

public interface CmsStreetUserMapper {

    @Select("""
        <script>
        select distinct
            u.user_id,
            u.user_name,
            u.nick_name,
            u.phonenumber,
            u.status,
            u.create_time
        from sys_user u
        left join cms_user_street_rel rel on rel.user_id = u.user_id
        left join cms_street s on s.id = rel.street_id and s.del_flag = 0
        where u.del_flag = '0'
        <if test="userName != null and userName != ''">
            and u.user_name like concat('%', #{userName}, '%')
        </if>
        <if test="phonenumber != null and phonenumber != ''">
            and u.phonenumber like concat('%', #{phonenumber}, '%')
        </if>
        <if test="status != null and status != ''">
            and u.status = #{status}
        </if>
        <if test="streetId != null">
            and rel.street_id = #{streetId}
        </if>
        <if test="roleType != null and roleType != ''">
            and rel.role_type = #{roleType}
        </if>
        <if test="manageableStreetIds != null and manageableStreetIds.size() > 0">
            and rel.street_id in
            <foreach collection="manageableStreetIds" item="id" open="(" separator="," close=")">
                #{id}
            </foreach>
        </if>
        order by u.user_id asc
        </script>
        """)
    List<CmsStreetUserVo> selectStreetUsers(@Param("userName") String userName,
                                            @Param("phonenumber") String phonenumber,
                                            @Param("status") String status,
                                            @Param("streetId") Long streetId,
                                            @Param("roleType") String roleType,
                                            @Param("manageableStreetIds") List<Long> manageableStreetIds);

    @Select("""
        <script>
        select
            rel.id as rel_id,
            rel.user_id,
            rel.street_id,
            s.street_code,
            s.street_name,
            s.short_name,
            rel.role_type,
            rel.create_time
        from cms_user_street_rel rel
        inner join cms_street s on s.id = rel.street_id and s.del_flag = 0
        where rel.user_id = #{userId}
        <if test="manageableStreetIds != null and manageableStreetIds.size() > 0">
            and rel.street_id in
            <foreach collection="manageableStreetIds" item="id" open="(" separator="," close=")">
                #{id}
            </foreach>
        </if>
        order by s.sort_order asc, s.id asc
        </script>
        """)
    List<CmsStreetUserStreetVo> selectStreetsByUserId(@Param("userId") Long userId,
                                                      @Param("manageableStreetIds") List<Long> manageableStreetIds);

    @Select("""
        <script>
        select
            rel.id as rel_id,
            rel.user_id,
            rel.street_id,
            s.street_code,
            s.street_name,
            s.short_name,
            rel.role_type,
            rel.create_time
        from cms_user_street_rel rel
        inner join cms_street s on s.id = rel.street_id and s.del_flag = 0
        where rel.user_id in
        <foreach collection="userIds" item="id" open="(" separator="," close=")">
            #{id}
        </foreach>
        <if test="manageableStreetIds != null and manageableStreetIds.size() > 0">
            and rel.street_id in
            <foreach collection="manageableStreetIds" item="id" open="(" separator="," close=")">
                #{id}
            </foreach>
        </if>
        order by rel.user_id asc, s.sort_order asc, s.id asc
        </script>
        """)
    List<CmsStreetUserStreetVo> selectStreetsByUserIds(@Param("userIds") List<Long> userIds,
                                                       @Param("manageableStreetIds") List<Long> manageableStreetIds);

    @Select("""
        select
            u.user_id,
            u.user_name,
            u.nick_name,
            u.phonenumber,
            u.status,
            u.create_time
        from sys_user u
        where u.del_flag = '0'
          and u.user_id = #{userId}
        limit 1
        """)
    CmsStreetUserVo selectUserById(@Param("userId") Long userId);
}
