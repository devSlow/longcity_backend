package com.longcheng.langxi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.longcheng.langxi.model.entity.LikeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {

    @Select("SELECT COUNT(*) FROM post_like WHERE post_id = #{postId}")
    int countLikesByPostId(@Param("postId") String postId);

    @Select("SELECT *, TRUE AS liked FROM post_like WHERE post_id = #{postId} AND device_id = #{deviceId} LIMIT 1")
    LikeRecord findByPostIdAndDeviceId(@Param("postId") String postId,
                                       @Param("deviceId") String deviceId);

    @Update("UPDATE heritage_post SET like_count = (SELECT COUNT(*) FROM post_like WHERE post_id = #{postId}) WHERE id = #{postId}")
    int refreshPostLikeCount(@Param("postId") String postId);
}
