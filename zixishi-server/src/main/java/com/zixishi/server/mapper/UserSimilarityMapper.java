package com.zixishi.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zixishi.server.entity.UserSimilarity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserSimilarityMapper extends BaseMapper<UserSimilarity> {

    @Select("SELECT * FROM user_similarity WHERE (user_id1 = #{userId} OR user_id2 = #{userId}) AND similarity_score >= #{threshold} ORDER BY similarity_score DESC")
    List<UserSimilarity> findSimilarUsers(Long userId, Double threshold);

    @Select("SELECT * FROM user_similarity WHERE user_id1 = #{userId1} AND user_id2 = #{userId2}")
    UserSimilarity findByUserPair(Long userId1, Long userId2);
}
