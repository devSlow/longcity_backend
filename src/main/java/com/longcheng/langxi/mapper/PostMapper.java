package com.longcheng.langxi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.longcheng.langxi.model.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface PostMapper extends BaseMapper<Post> {

    @Select("SELECT DISTINCT date FROM heritage_post WHERE review_status = 'approved' " +
            "AND YEAR(date) = #{year} AND MONTH(date) = #{month} " +
            "ORDER BY date DESC")
    List<LocalDate> selectDistinctDatesByMonth(@Param("year") int year, @Param("month") int month);

    @Select("SELECT COUNT(*) FROM heritage_post WHERE review_status = 'approved' " +
            "AND YEAR(date) = #{year} AND MONTH(date) = #{month}")
    int countByMonth(@Param("year") int year, @Param("month") int month);

    @Select("SELECT COUNT(*) FROM heritage_post WHERE review_status = 'approved' " +
            "AND YEAR(date) = #{year}")
    int countByYear(@Param("year") int year);

    @Select("SELECT MAX(date) FROM heritage_post WHERE team_id = #{accountId} " +
            "AND activity_type = #{activityType} AND review_status != 'rejected'")
    LocalDate findLastRitualDate(@Param("accountId") String accountId,
                                   @Param("activityType") String activityType);
}
